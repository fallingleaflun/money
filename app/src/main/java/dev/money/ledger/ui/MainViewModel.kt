package dev.money.ledger.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.money.ledger.MoneyApplication
import dev.money.ledger.data.db.CategoryEntity
import dev.money.ledger.data.db.EntryType
import dev.money.ledger.data.db.TransactionEntity
import dev.money.ledger.data.settings.AppearanceSettings
import dev.money.ledger.data.settings.AppTheme
import dev.money.ledger.data.settings.SyncConfigView
import dev.money.ledger.data.settings.ThemeMode
import dev.money.ledger.data.sync.SyncScheduler
import dev.money.ledger.data.sync.SyncStatus
import dev.money.ledger.domain.CategoryStat
import dev.money.ledger.domain.StatsCalculator
import dev.money.ledger.domain.StatsPeriod
import dev.money.ledger.domain.StatsRange
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val application: MoneyApplication,
) : ViewModel() {
    private val repository = application.container.moneyRepository
    private val syncSettings = application.container.syncSettingsRepository
    private val appearanceSettings = application.container.appearanceSettingsRepository
    private val syncService = application.container.githubSyncService

    val categories: StateFlow<List<CategoryEntity>> = repository.categories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val monthAnchor = MutableStateFlow(LocalDate.now())
    val currentMonth: StateFlow<LocalDate> = monthAnchor.asStateFlow()

    val monthTransactions: StateFlow<List<TransactionEntity>> = monthAnchor
        .flatMapLatest { anchor ->
            val range = StatsCalculator.monthRange(anchor)
            repository.observeTransactions(range.start, range.endExclusive)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val statsPeriod = MutableStateFlow(StatsPeriod.MONTH)
    val currentStatsPeriod: StateFlow<StatsPeriod> = statsPeriod.asStateFlow()

    private val statsAnchor = MutableStateFlow(LocalDate.now())
    val currentStatsAnchor: StateFlow<LocalDate> = statsAnchor.asStateFlow()

    val statsRange: StateFlow<StatsRange> = combine(statsPeriod, statsAnchor) { period, anchor ->
        StatsCalculator.range(period, anchor)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsCalculator.range(StatsPeriod.MONTH, LocalDate.now()),
    )

    val statsTransactions: StateFlow<List<TransactionEntity>> = statsRange
        .flatMapLatest { range ->
            repository.observeTransactions(range.start, range.endExclusive)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val selectedStatsType = MutableStateFlow(EntryType.EXPENSE)
    val currentStatsType: StateFlow<EntryType> = selectedStatsType.asStateFlow()

    val categoryStats: StateFlow<List<CategoryStat>> = combine(
        statsTransactions,
        categories,
        selectedStatsType,
    ) { transactions, allCategories, type ->
        StatsCalculator.categoryStats(transactions, allCategories, type)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val mutableAmountsVisible = MutableStateFlow(true)
    val amountsVisible: StateFlow<Boolean> = mutableAmountsVisible.asStateFlow()

    val syncConfig: StateFlow<SyncConfigView> = syncSettings.configView.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SyncConfigView(),
    )

    val syncStatus: StateFlow<SyncStatus> = syncService.status
    val appearance: StateFlow<AppearanceSettings> = appearanceSettings.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppearanceSettings(),
    )

    private val mutableEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = mutableEvents.asSharedFlow()

    fun shiftMonth(amount: Long) {
        monthAnchor.value = monthAnchor.value.plusMonths(amount)
    }

    fun showCurrentMonth() {
        monthAnchor.value = LocalDate.now()
    }

    fun selectStatsPeriod(period: StatsPeriod) {
        statsPeriod.value = period
    }

    fun shiftStats(amount: Long) {
        statsAnchor.value = StatsCalculator.shift(statsAnchor.value, statsPeriod.value, amount)
    }

    fun showCurrentStats() {
        statsAnchor.value = LocalDate.now()
    }

    fun selectStatsType(type: EntryType) {
        selectedStatsType.value = type
    }

    fun toggleAmountsVisible() {
        mutableAmountsVisible.value = !mutableAmountsVisible.value
    }

    fun selectTheme(theme: AppTheme) {
        viewModelScope.launch {
            appearanceSettings.setTheme(theme)
        }
    }

    fun selectThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            appearanceSettings.setMode(mode)
        }
    }

    fun addTransaction(
        type: EntryType,
        amountMinor: Long,
        categoryId: String,
        note: String,
        date: LocalDate,
        onSaved: () -> Unit,
    ) {
        viewModelScope.launch {
            runCatching {
                repository.addTransaction(
                    type = type,
                    amountMinor = amountMinor,
                    categoryId = categoryId,
                    note = note,
                    date = date,
                )
            }.onSuccess {
                onSaved()
            }.onFailure {
                mutableEvents.emit(it.message ?: "记账失败")
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            runCatching { repository.deleteTransaction(transaction) }
                .onFailure { mutableEvents.emit(it.message ?: "删除失败") }
        }
    }

    fun addCategory(name: String, type: EntryType, colorHex: String) {
        viewModelScope.launch {
            runCatching { repository.addCategory(name, type, colorHex) }
                .onSuccess { mutableEvents.emit("分类已创建") }
                .onFailure { mutableEvents.emit(it.message ?: "创建分类失败") }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            runCatching { repository.deleteCategory(category) }
                .onSuccess { deleted ->
                    mutableEvents.emit(
                        if (deleted) {
                            "分类已删除"
                        } else {
                            "该分类已有账目，暂时不能删除"
                        },
                    )
                }
                .onFailure { mutableEvents.emit(it.message ?: "删除分类失败") }
        }
    }

    fun saveSyncConfig(
        owner: String,
        repo: String,
        branch: String,
        token: String,
    ) {
        viewModelScope.launch {
            runCatching {
                if (owner.isBlank() || repo.isBlank()) {
                    error("请填写 GitHub owner 和仓库名")
                }
                val existing = syncSettings.readConfig()
                if (token.isBlank() && existing.token.isBlank()) {
                    error("首次配置需要填写 PAT")
                }
                syncSettings.save(owner, repo, branch, token)
            }.onSuccess {
                SyncScheduler.schedule(application)
                mutableEvents.emit("GitHub 配置已保存")
            }.onFailure {
                mutableEvents.emit(it.message ?: "保存 GitHub 配置失败")
            }
        }
    }

    fun syncNow() {
        if (syncStatus.value.running) return
        viewModelScope.launch {
            val result = syncService.syncNow()
            if (result is dev.money.ledger.data.sync.SyncResult.Failed) {
                mutableEvents.emit(result.message)
            }
        }
    }

    companion object {
        fun factory(application: MoneyApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    MainViewModel(application) as T
            }
    }
}

