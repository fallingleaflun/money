package dev.money.ledger.data.sync

import android.util.Base64
import dev.money.ledger.data.FinanceSnapshot
import dev.money.ledger.data.MoneyRepository
import dev.money.ledger.data.settings.SyncConfig
import dev.money.ledger.data.settings.SyncSettingsRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class SyncStatus(
    val running: Boolean = false,
    val message: String? = null,
    val successful: Boolean? = null,
)

sealed interface SyncResult {
    data class Success(val mergedCategories: Int, val mergedTransactions: Int) : SyncResult
    data class Failed(val message: String) : SyncResult
}

class GitHubSyncService(
    private val repository: MoneyRepository,
    private val settingsRepository: SyncSettingsRepository,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }
    private val client = HttpClient(OkHttp)
    private val mutableStatus = MutableStateFlow(SyncStatus())
    val status: StateFlow<SyncStatus> = mutableStatus.asStateFlow()

    suspend fun syncNow(): SyncResult {
        mutableStatus.value = SyncStatus(running = true, message = "正在同步…")
        val config = settingsRepository.readConfig()
        if (!config.isConfigured) {
            return fail("请先填写 GitHub 仓库和 PAT")
        }
        validateConfig(config)?.let { return fail(it) }

        return runCatching {
            repeat(MAX_ATTEMPTS) { attempt ->
                val remoteFile = readRemote(config)
                val remote = remoteFile?.file?.toSnapshot()
                    ?: FinanceSnapshot(emptyList(), emptyList())
                val local = repository.syncSnapshot()
                val merged = SyncMerger.merge(local = local, remote = remote)

                // Apply first so a network interruption after upload cannot leave this device stale.
                repository.applySnapshot(merged)

                val uploadStatus = upload(config, merged, remoteFile?.sha)
                if (uploadStatus in setOf(HttpStatusCode.OK, HttpStatusCode.Created)) {
                    val result = SyncResult.Success(
                        mergedCategories = merged.categories.count { it.deletedAt == null },
                        mergedTransactions = merged.transactions.count { it.deletedAt == null },
                    )
                    mutableStatus.value = SyncStatus(
                        message = "同步完成 · ${result.mergedCategories} 个分类 / " +
                            "${result.mergedTransactions} 笔账目",
                        successful = true,
                    )
                    return result
                }
                if (uploadStatus in setOf(HttpStatusCode.Conflict, HttpStatusCode.UnprocessableEntity)) {
                    if (attempt == MAX_ATTEMPTS - 1) {
                        return fail("GitHub 并发冲突，请稍后重试")
                    }
                } else {
                    return fail(statusMessage(uploadStatus))
                }
            }
            fail("同步失败，请稍后重试")
        }.getOrElse { error ->
            fail(friendlyError(error))
        }
    }

    private suspend fun readRemote(config: SyncConfig): RemoteFile? {
        val response = client.get(contentsUrl(config)) {
            githubHeaders(config)
            parameter("ref", config.branch)
        }
        return when (response.status) {
            HttpStatusCode.OK -> {
                val body = response.bodyAsText()
                val content = runCatching {
                    json.decodeFromString<GitHubContentResponse>(body)
                }.getOrElse {
                    throw IllegalStateException("GitHub 返回了无法解析的文件信息")
                }
                val raw = content.content
                    ?: throw IllegalStateException("同步文件过大，GitHub 未返回正文")
                val decoded = Base64.decode(raw.replace("\n", ""), Base64.DEFAULT)
                    .toString(Charsets.UTF_8)
                RemoteFile(
                    sha = content.sha,
                    file = json.decodeFromString<FinanceFile>(decoded),
                )
            }
            HttpStatusCode.NotFound -> null
            HttpStatusCode.Unauthorized -> throw IllegalStateException("PAT 无效或已过期")
            HttpStatusCode.Forbidden -> throw IllegalStateException("PAT 权限不足或触发 GitHub 限流")
            else -> throw IllegalStateException("读取 GitHub 文件失败：HTTP ${response.status.value}")
        }
    }

    private suspend fun upload(
        config: SyncConfig,
        snapshot: FinanceSnapshot,
        sha: String?,
    ): HttpStatusCode {
        val content = json.encodeToString(snapshot.toFinanceFile(System.currentTimeMillis()))
        val payload = GitHubPutRequest(
            message = "chore(sync): 同步简账数据",
            content = Base64.encodeToString(content.toByteArray(Charsets.UTF_8), Base64.NO_WRAP),
            branch = config.branch,
            sha = sha,
        )
        val response = client.put(contentsUrl(config)) {
            githubHeaders(config)
            contentType(ContentType.Application.Json)
            setBody(json.encodeToString(payload))
        }
        return response.status
    }

    private fun validateConfig(config: SyncConfig): String? {
        val validPart = Regex("^[A-Za-z0-9._-]+$")
        if (!validPart.matches(config.owner)) return "GitHub owner 格式无效"
        if (!validPart.matches(config.repo)) return "GitHub 仓库名格式无效"
        if (config.branch.isBlank() || ".." in config.branch) return "GitHub 分支名格式无效"
        return null
    }

    private fun contentsUrl(config: SyncConfig): String =
        "https://api.github.com/repos/${config.owner}/${config.repo}/contents/$FILE_PATH"

    private fun io.ktor.client.request.HttpRequestBuilder.githubHeaders(config: SyncConfig) {
        header("Authorization", "Bearer ${config.token}")
        header("Accept", "application/vnd.github+json")
        header("X-GitHub-Api-Version", "2022-11-28")
        header("User-Agent", "Money-Android")
    }

    private fun statusMessage(status: HttpStatusCode): String =
        when (status) {
            HttpStatusCode.Unauthorized -> "PAT 无效或已过期"
            HttpStatusCode.Forbidden -> "PAT 权限不足或触发 GitHub 限流"
            HttpStatusCode.Conflict, HttpStatusCode.UnprocessableEntity ->
                "GitHub 并发冲突，请稍后重试"
            else -> "写入 GitHub 失败：HTTP ${status.value}"
        }

    private fun friendlyError(error: Throwable): String {
        val message = error.message.orEmpty()
        return when {
            "Unable to resolve host" in message -> "无法连接 GitHub，请检查网络或代理"
            "timeout" in message.lowercase() -> "GitHub 连接超时"
            message.isNotBlank() -> message.take(180)
            else -> "同步失败，请稍后重试"
        }
    }

    private fun fail(message: String): SyncResult {
        mutableStatus.value = SyncStatus(message = message, successful = false)
        return SyncResult.Failed(message)
    }

    private data class RemoteFile(
        val sha: String,
        val file: FinanceFile,
    )

    @Serializable
    private data class GitHubContentResponse(
        val sha: String,
        val content: String? = null,
        val encoding: String? = null,
    )

    @Serializable
    private data class GitHubPutRequest(
        val message: String,
        val content: String,
        val branch: String,
        val sha: String? = null,
    )

    private companion object {
        const val FILE_PATH = "money/v1/finance.json"
        const val MAX_ATTEMPTS = 3
    }
}

