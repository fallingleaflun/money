package dev.money.ledger.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import dev.money.ledger.data.settings.AppTheme
import dev.money.ledger.data.settings.AppearanceSettings
import dev.money.ledger.data.settings.ThemeMode

data class ThemeOption(
    val theme: AppTheme,
    val label: String,
    val description: String,
    val lightPrimary: Color,
    val lightSecondary: Color,
    val darkPrimary: Color,
    val darkSecondary: Color,
    val lightBackground: Color,
    val darkBackground: Color,
)

val availableThemeOptions: List<ThemeOption> by lazy {
    listOf(
        option(AppTheme.JADE, "青瓷", "温润青绿", JadeLight, JadeDark),
        option(AppTheme.INDIGO, "靛蓝", "沉静蓝灰", IndigoLight, IndigoDark),
        option(AppTheme.PLUM, "紫藤", "经典 Material", PlumLight, PlumDark),
        option(AppTheme.FOREST, "松林", "自然绿意", ForestLight, ForestDark),
        option(AppTheme.CORAL, "珊瑚", "柔和玫红", CoralLight, CoralDark),
        option(AppTheme.AMBER, "琥珀", "温暖金黄", AmberLight, AmberDark),
    )
}

@Composable
fun MoneyTheme(
    appearance: AppearanceSettings,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (appearance.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = colorSchemeFor(appearance.theme, darkTheme)
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}

fun colorSchemeFor(theme: AppTheme, darkTheme: Boolean): ColorScheme =
    when (theme) {
        AppTheme.JADE -> if (darkTheme) JadeDark else JadeLight
        AppTheme.INDIGO -> if (darkTheme) IndigoDark else IndigoLight
        AppTheme.PLUM -> if (darkTheme) PlumDark else PlumLight
        AppTheme.FOREST -> if (darkTheme) ForestDark else ForestLight
        AppTheme.CORAL -> if (darkTheme) CoralDark else CoralLight
        AppTheme.AMBER -> if (darkTheme) AmberDark else AmberLight
    }

private data class ThemeTones(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
)

private fun lightScheme(tones: ThemeTones): ColorScheme =
    lightColorScheme(
        primary = tones.primary,
        onPrimary = tones.onPrimary,
        primaryContainer = tones.primaryContainer,
        onPrimaryContainer = tones.onPrimaryContainer,
        secondary = tones.secondary,
        onSecondary = tones.onSecondary,
        secondaryContainer = tones.secondaryContainer,
        onSecondaryContainer = tones.onSecondaryContainer,
        tertiary = tones.tertiary,
        onTertiary = tones.onTertiary,
        tertiaryContainer = tones.tertiaryContainer,
        onTertiaryContainer = tones.onTertiaryContainer,
        background = tones.background,
        onBackground = tones.onBackground,
        surface = tones.surface,
        onSurface = tones.onSurface,
        surfaceVariant = tones.surfaceVariant,
        onSurfaceVariant = tones.onSurfaceVariant,
        outline = tones.outline,
        outlineVariant = tones.outlineVariant,
        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),
        inverseSurface = Color(0xFF30312E),
        inverseOnSurface = Color(0xFFF2F1EC),
        inversePrimary = tones.tertiary,
        surfaceTint = tones.primary,
        scrim = Color.Black,
    )

private fun darkScheme(tones: ThemeTones): ColorScheme =
    darkColorScheme(
        primary = tones.primary,
        onPrimary = tones.onPrimary,
        primaryContainer = tones.primaryContainer,
        onPrimaryContainer = tones.onPrimaryContainer,
        secondary = tones.secondary,
        onSecondary = tones.onSecondary,
        secondaryContainer = tones.secondaryContainer,
        onSecondaryContainer = tones.onSecondaryContainer,
        tertiary = tones.tertiary,
        onTertiary = tones.onTertiary,
        tertiaryContainer = tones.tertiaryContainer,
        onTertiaryContainer = tones.onTertiaryContainer,
        background = tones.background,
        onBackground = tones.onBackground,
        surface = tones.surface,
        onSurface = tones.onSurface,
        surfaceVariant = tones.surfaceVariant,
        onSurfaceVariant = tones.onSurfaceVariant,
        outline = tones.outline,
        outlineVariant = tones.outlineVariant,
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        inverseSurface = Color(0xFFE3E2DE),
        inverseOnSurface = Color(0xFF30312E),
        inversePrimary = tones.tertiary,
        surfaceTint = tones.primary,
        scrim = Color.Black,
    )

private val JadeLight = lightScheme(
    ThemeTones(
        primary = Color(0xFF0F766E),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD4F2ED),
        onPrimaryContainer = Color(0xFF073B37),
        secondary = Color(0xFFB4653C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFDCCB),
        onSecondaryContainer = Color(0xFF3E1C0B),
        tertiary = Color(0xFF457B9D),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD1E4FF),
        onTertiaryContainer = Color(0xFF001D36),
        background = Color(0xFFF8F6F1),
        onBackground = Color(0xFF1E2422),
        surface = Color(0xFFFFFDF8),
        onSurface = Color(0xFF1E2422),
        surfaceVariant = Color(0xFFE9EEEB),
        onSurfaceVariant = Color(0xFF46534F),
        outline = Color(0xFF75827E),
        outlineVariant = Color(0xFFC9D2CE),
    ),
)

private val JadeDark = darkScheme(
    ThemeTones(
        primary = Color(0xFF83D5CA),
        onPrimary = Color(0xFF003732),
        primaryContainer = Color(0xFF005048),
        onPrimaryContainer = Color(0xFF9DF2E6),
        secondary = Color(0xFFFFB693),
        onSecondary = Color(0xFF592D16),
        secondaryContainer = Color(0xFF75432A),
        onSecondaryContainer = Color(0xFFFFDCCB),
        tertiary = Color(0xFFA9C7FF),
        onTertiary = Color(0xFF003258),
        tertiaryContainer = Color(0xFF00497D),
        onTertiaryContainer = Color(0xFFD1E4FF),
        background = Color(0xFF111614),
        onBackground = Color(0xFFE1E9E5),
        surface = Color(0xFF171D1B),
        onSurface = Color(0xFFE1E9E5),
        surfaceVariant = Color(0xFF3F4946),
        onSurfaceVariant = Color(0xFFBEC9C5),
        outline = Color(0xFF89938F),
        outlineVariant = Color(0xFF3F4946),
    ),
)

private val IndigoLight = lightScheme(
    ThemeTones(
        primary = Color(0xFF445E91),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD9E2FF),
        onPrimaryContainer = Color(0xFF001A41),
        secondary = Color(0xFF575E71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDBE2F9),
        onSecondaryContainer = Color(0xFF141B2C),
        tertiary = Color(0xFF715573),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFBD7FC),
        onTertiaryContainer = Color(0xFF2A122D),
        background = Color(0xFFF9F9FF),
        onBackground = Color(0xFF1A1C20),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1C20),
        surfaceVariant = Color(0xFFE1E2EC),
        onSurfaceVariant = Color(0xFF44464F),
        outline = Color(0xFF757780),
        outlineVariant = Color(0xFFC5C6D0),
    ),
)

private val IndigoDark = darkScheme(
    ThemeTones(
        primary = Color(0xFFADC6FF),
        onPrimary = Color(0xFF102F60),
        primaryContainer = Color(0xFF2B4678),
        onPrimaryContainer = Color(0xFFD9E2FF),
        secondary = Color(0xFFBFC6DC),
        onSecondary = Color(0xFF293041),
        secondaryContainer = Color(0xFF3F4759),
        onSecondaryContainer = Color(0xFFDBE2F9),
        tertiary = Color(0xFFDEBCDF),
        onTertiary = Color(0xFF402843),
        tertiaryContainer = Color(0xFF58405A),
        onTertiaryContainer = Color(0xFFFBD7FC),
        background = Color(0xFF111318),
        onBackground = Color(0xFFE2E2E9),
        surface = Color(0xFF191C22),
        onSurface = Color(0xFFE2E2E9),
        surfaceVariant = Color(0xFF44464F),
        onSurfaceVariant = Color(0xFFC5C6D0),
        outline = Color(0xFF8F9099),
        outlineVariant = Color(0xFF44464F),
    ),
)

private val PlumLight = lightScheme(
    ThemeTones(
        primary = Color(0xFF6750A4),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEADDFF),
        onPrimaryContainer = Color(0xFF21005D),
        secondary = Color(0xFF625B71),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE8DEF8),
        onSecondaryContainer = Color(0xFF1D192B),
        tertiary = Color(0xFF7D5260),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFD8E4),
        onTertiaryContainer = Color(0xFF31111D),
        background = Color(0xFFFFFBFE),
        onBackground = Color(0xFF1C1B1F),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1C1B1F),
        surfaceVariant = Color(0xFFE7E0EC),
        onSurfaceVariant = Color(0xFF49454F),
        outline = Color(0xFF79747E),
        outlineVariant = Color(0xFFCAC4D0),
    ),
)

private val PlumDark = darkScheme(
    ThemeTones(
        primary = Color(0xFFD0BCFF),
        onPrimary = Color(0xFF381E72),
        primaryContainer = Color(0xFF4F378B),
        onPrimaryContainer = Color(0xFFEADDFF),
        secondary = Color(0xFFCCC2DC),
        onSecondary = Color(0xFF332D41),
        secondaryContainer = Color(0xFF4A4458),
        onSecondaryContainer = Color(0xFFE8DEF8),
        tertiary = Color(0xFFEFB8C8),
        onTertiary = Color(0xFF492532),
        tertiaryContainer = Color(0xFF633B48),
        onTertiaryContainer = Color(0xFFFFD8E4),
        background = Color(0xFF141218),
        onBackground = Color(0xFFE6E1E5),
        surface = Color(0xFF1D1B20),
        onSurface = Color(0xFFE6E1E5),
        surfaceVariant = Color(0xFF49454F),
        onSurfaceVariant = Color(0xFFCAC4D0),
        outline = Color(0xFF938F99),
        outlineVariant = Color(0xFF49454F),
    ),
)

private val ForestLight = lightScheme(
    ThemeTones(
        primary = Color(0xFF386A20),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFB7F397),
        onPrimaryContainer = Color(0xFF042100),
        secondary = Color(0xFF55624C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD9E7CB),
        onSecondaryContainer = Color(0xFF131F0D),
        tertiary = Color(0xFF386667),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFBBEBEC),
        onTertiaryContainer = Color(0xFF002020),
        background = Color(0xFFF8FAF1),
        onBackground = Color(0xFF191D17),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF191D17),
        surfaceVariant = Color(0xFFE0E4D6),
        onSurfaceVariant = Color(0xFF44483D),
        outline = Color(0xFF74796C),
        outlineVariant = Color(0xFFC4C8BA),
    ),
)

private val ForestDark = darkScheme(
    ThemeTones(
        primary = Color(0xFF9CD67D),
        onPrimary = Color(0xFF0B3900),
        primaryContainer = Color(0xFF215106),
        onPrimaryContainer = Color(0xFFB7F397),
        secondary = Color(0xFFBDCBB0),
        onSecondary = Color(0xFF283421),
        secondaryContainer = Color(0xFF3E4A35),
        onSecondaryContainer = Color(0xFFD9E7CB),
        tertiary = Color(0xFFA0CFD0),
        onTertiary = Color(0xFF003737),
        tertiaryContainer = Color(0xFF1F4E4F),
        onTertiaryContainer = Color(0xFFBBEBEC),
        background = Color(0xFF11140E),
        onBackground = Color(0xFFE1E4D8),
        surface = Color(0xFF191D17),
        onSurface = Color(0xFFE1E4D8),
        surfaceVariant = Color(0xFF44483D),
        onSurfaceVariant = Color(0xFFC4C8BA),
        outline = Color(0xFF8E9284),
        outlineVariant = Color(0xFF44483D),
    ),
)

private val CoralLight = lightScheme(
    ThemeTones(
        primary = Color(0xFF984061),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFD9E2),
        onPrimaryContainer = Color(0xFF3E001E),
        secondary = Color(0xFF74565F),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFD9E2),
        onSecondaryContainer = Color(0xFF2B151C),
        tertiary = Color(0xFF7C5635),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFFDCC1),
        onTertiaryContainer = Color(0xFF2E1500),
        background = Color(0xFFFFF8F8),
        onBackground = Color(0xFF22191C),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF22191C),
        surfaceVariant = Color(0xFFF2DDE2),
        onSurfaceVariant = Color(0xFF514347),
        outline = Color(0xFF837377),
        outlineVariant = Color(0xFFD5C2C6),
    ),
)

private val CoralDark = darkScheme(
    ThemeTones(
        primary = Color(0xFFFFB0C8),
        onPrimary = Color(0xFF5E1133),
        primaryContainer = Color(0xFF7B294B),
        onPrimaryContainer = Color(0xFFFFD9E2),
        secondary = Color(0xFFE3BDC6),
        onSecondary = Color(0xFF422931),
        secondaryContainer = Color(0xFF5B3F47),
        onSecondaryContainer = Color(0xFFFFD9E2),
        tertiary = Color(0xFFEFBD94),
        onTertiary = Color(0xFF48290B),
        tertiaryContainer = Color(0xFF623F1F),
        onTertiaryContainer = Color(0xFFFFDCC1),
        background = Color(0xFF1A1113),
        onBackground = Color(0xFFF0DEE1),
        surface = Color(0xFF24191C),
        onSurface = Color(0xFFF0DEE1),
        surfaceVariant = Color(0xFF514347),
        onSurfaceVariant = Color(0xFFD5C2C6),
        outline = Color(0xFF9D8C90),
        outlineVariant = Color(0xFF514347),
    ),
)

private val AmberLight = lightScheme(
    ThemeTones(
        primary = Color(0xFF7A5900),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDF9C),
        onPrimaryContainer = Color(0xFF261A00),
        secondary = Color(0xFF665E40),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFEDE2BC),
        onSecondaryContainer = Color(0xFF211B04),
        tertiary = Color(0xFF4C6545),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFCEEBC2),
        onTertiaryContainer = Color(0xFF0A2007),
        background = Color(0xFFFFF9EE),
        onBackground = Color(0xFF1F1B10),
        surface = Color(0xFFFFFDF7),
        onSurface = Color(0xFF1F1B10),
        surfaceVariant = Color(0xFFEAE2CF),
        onSurfaceVariant = Color(0xFF4B4639),
        outline = Color(0xFF7C7666),
        outlineVariant = Color(0xFFCDC6B4),
    ),
)

private val AmberDark = darkScheme(
    ThemeTones(
        primary = Color(0xFFF9BF25),
        onPrimary = Color(0xFF402D00),
        primaryContainer = Color(0xFF5D4300),
        onPrimaryContainer = Color(0xFFFFDF9C),
        secondary = Color(0xFFD1C6A1),
        onSecondary = Color(0xFF363018),
        secondaryContainer = Color(0xFF4E462C),
        onSecondaryContainer = Color(0xFFEDE2BC),
        tertiary = Color(0xFFB2CFA8),
        onTertiary = Color(0xFF1F371B),
        tertiaryContainer = Color(0xFF354E30),
        onTertiaryContainer = Color(0xFFCEEBC2),
        background = Color(0xFF16130A),
        onBackground = Color(0xFFEAE2D1),
        surface = Color(0xFF211D14),
        onSurface = Color(0xFFEAE2D1),
        surfaceVariant = Color(0xFF4B4639),
        onSurfaceVariant = Color(0xFFCDC6B4),
        outline = Color(0xFF969080),
        outlineVariant = Color(0xFF4B4639),
    ),
)

private fun option(
    theme: AppTheme,
    label: String,
    description: String,
    light: ColorScheme,
    dark: ColorScheme,
): ThemeOption =
    ThemeOption(
        theme = theme,
        label = label,
        description = description,
        lightPrimary = light.primary,
        lightSecondary = light.secondary,
        darkPrimary = dark.primary,
        darkSecondary = dark.secondary,
        lightBackground = light.background,
        darkBackground = dark.background,
    )

