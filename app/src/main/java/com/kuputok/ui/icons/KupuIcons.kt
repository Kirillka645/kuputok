package com.kuputok.ui.icons

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp

/**
 * Собственная иконография KupuTok.
 */
object KupuIcons {

    /** Telegram — бумажный самолётик (собственная отрисовка). */
    val Telegram: ImageVector by lazy {
        ImageVector.Builder(
            name = "KupuTelegram",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(fill = SolidColor(Color.White)) {
            moveTo(21.9f, 4.3f)
            lineTo(18.8f, 19.1f)
            curveTo(18.6f, 20.0f, 18.1f, 20.2f, 17.4f, 19.8f)
            lineTo(13.5f, 16.9f)
            lineTo(11.6f, 18.7f)
            curveTo(11.4f, 18.9f, 11.2f, 19.1f, 10.8f, 19.1f)
            lineTo(11.1f, 15.2f)
            lineTo(18.3f, 8.7f)
            curveTo(18.6f, 8.4f, 18.3f, 8.3f, 17.9f, 8.5f)
            lineTo(9.0f, 14.1f)
            lineTo(5.2f, 12.9f)
            curveTo(4.4f, 12.6f, 4.4f, 12.1f, 5.4f, 11.7f)
            lineTo(20.3f, 5.9f)
            curveTo(21.0f, 5.6f, 21.6f, 6.0f, 21.9f, 4.3f)
            close()
        }.build()
    }

    /** Фирменный знак: нота с поднимающимся паром. */
    val KupuLogo: ImageVector by lazy {
        ImageVector.Builder(
            name = "KupuLogo",
            defaultWidth = 48.dp,
            defaultHeight = 48.dp,
            viewportWidth = 48f,
            viewportHeight = 48f
        ).apply {
            // левая струйка пара
            path(
                stroke = SolidColor(Color(0xFF25F4EE)),
                strokeLineWidth = 2.4f
            ) {
                moveTo(15f, 14f)
                curveTo(11.5f, 10.5f, 15.5f, 8f, 13f, 4f)
            }
            // правая струйка пара
            path(
                stroke = SolidColor(Color(0xFFFE2C55)),
                strokeLineWidth = 2.4f
            ) {
                moveTo(23f, 13f)
                curveTo(19.5f, 9.5f, 23.5f, 7f, 21f, 3f)
            }
            // бирюзовая тень ноты
            path(fill = SolidColor(Color(0xFF25F4EE))) {
                moveTo(20f, 27f)
                curveTo(20f, 23.7f, 23.1f, 21f, 27f, 21f)
                curveTo(29.4f, 21f, 31.4f, 22.1f, 32.6f, 23.7f)
                lineTo(32.6f, 12f)
                lineTo(41f, 10f)
                lineTo(41f, 16.4f)
                lineTo(36.6f, 17.4f)
                lineTo(36.6f, 31f)
                curveTo(36.6f, 34.9f, 33.2f, 38f, 29f, 38f)
                curveTo(25.1f, 38f, 22f, 35.3f, 22f, 32f)
                curveTo(22f, 30.1f, 22.8f, 28.3f, 20f, 27f)
                close()
            }
            // красная тень ноты
            path(fill = SolidColor(Color(0xFFFE2C55))) {
                moveTo(27f, 26f)
                curveTo(27f, 22.7f, 30.1f, 20f, 34f, 20f)
                curveTo(36.4f, 20f, 38.4f, 21.1f, 39.6f, 22.7f)
                lineTo(39.6f, 11f)
                lineTo(48f, 9f)
                lineTo(48f, 15.4f)
                lineTo(43.6f, 16.4f)
                lineTo(43.6f, 30f)
                curveTo(43.6f, 33.9f, 40.2f, 37f, 36f, 37f)
                curveTo(32.1f, 37f, 29f, 34.3f, 29f, 31f)
                curveTo(29f, 29.6f, 27f, 28.6f, 27f, 26f)
                close()
            }
            // белая нота
            path(fill = SolidColor(Color.White)) {
                moveTo(24f, 25f)
                curveTo(24f, 21.7f, 27.1f, 19f, 31f, 19f)
                curveTo(33.4f, 19f, 35.4f, 20.1f, 36.6f, 21.7f)
                lineTo(36.6f, 10f)
                lineTo(45f, 8f)
                lineTo(45f, 14.4f)
                lineTo(40.6f, 15.4f)
                lineTo(40.6f, 29f)
                curveTo(40.6f, 32.9f, 37.2f, 36f, 33f, 36f)
                curveTo(29.1f, 36f, 26f, 33.3f, 26f, 30f)
                curveTo(26f, 28.6f, 24f, 27.6f, 24f, 25f)
                close()
            }
        }.build()
    }
}

/**
 * Многоцветный логотип KupuTok без тонирования.
 */
@Composable
fun KupuLogoImage(modifier: Modifier = Modifier, contentDescription: String? = "KupuTok") {
    Image(
        painter = rememberVectorPainter(KupuIcons.KupuLogo),
        contentDescription = contentDescription,
        modifier = modifier
    )
}
