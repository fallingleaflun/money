package dev.money.ledger.ui.components

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset
import java.time.LocalDate

fun periodSlideTransition(
    initialStart: LocalDate,
    targetStart: LocalDate,
): ContentTransform {
    val duration = 300
    if (initialStart == targetStart) {
        return ContentTransform(
            targetContentEnter = EnterTransition.None,
            initialContentExit = ExitTransition.None,
            sizeTransform = SizeTransform(clip = true),
        )
    }

    val movingForward = targetStart > initialStart
    val animationSpec = tween<IntOffset>(
        durationMillis = duration,
        easing = FastOutSlowInEasing,
    )
    return ContentTransform(
        targetContentEnter = slideInHorizontally(
            animationSpec = animationSpec,
            initialOffsetX = { width -> if (movingForward) width else -width },
        ),
        initialContentExit = slideOutHorizontally(
            animationSpec = animationSpec,
            targetOffsetX = { width -> if (movingForward) -width else width },
        ),
        sizeTransform = SizeTransform(clip = true),
    )
}
