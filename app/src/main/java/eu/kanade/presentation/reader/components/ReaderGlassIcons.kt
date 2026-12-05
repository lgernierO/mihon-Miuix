package eu.kanade.presentation.reader.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object ReaderGlassIcons {

    private const val STROKE = 1.55f
    private const val INNER_STROKE = 1.45f
    private val FILL = SolidColor(Color.Black)

    private inline fun glassIcon(
        name: String,
        autoMirror: Boolean = false,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = "ReaderGlass.$name",
        defaultWidth = 28.dp,
        defaultHeight = 28.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
        autoMirror = autoMirror,
    ).apply(block).build()

    private inline fun ImageVector.Builder.strokePath(
        width: Float = STROKE,
        block: PathBuilder.() -> Unit,
    ) {
        path(
            stroke = FILL,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }

    private inline fun ImageVector.Builder.fillPath(
        block: PathBuilder.() -> Unit,
    ) {
        path(
            fill = FILL,
            pathBuilder = block,
        )
    }

    private fun PathBuilder.roundedRect(
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        radius: Float,
    ) {
        val cornerRadius = radius.coerceAtMost(minOf(right - left, bottom - top) / 2f)
        moveTo(left + cornerRadius, top)
        lineTo(right - cornerRadius, top)
        quadTo(right, top, right, top + cornerRadius)
        lineTo(right, bottom - cornerRadius)
        quadTo(right, bottom, right - cornerRadius, bottom)
        lineTo(left + cornerRadius, bottom)
        quadTo(left, bottom, left, bottom - cornerRadius)
        lineTo(left, top + cornerRadius)
        quadTo(left, top, left + cornerRadius, top)
        close()
    }

    private fun PathBuilder.circle(centerX: Float, centerY: Float, radius: Float) {
        moveTo(centerX + radius, centerY)
        arcTo(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, centerX - radius, centerY)
        arcTo(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, centerX + radius, centerY)
        close()
    }

    private fun ImageVector.Builder.centeredLock(
        centerX: Float,
        centerY: Float,
        bodyHalfWidth: Float = 2.65f,
        bodyHeight: Float = 3.8f,
        shackleRadius: Float = 1.55f,
        shackleLeg: Float = 1.15f,
    ) {
        val bodyTop = centerY - bodyHeight * 0.22f
        val bodyBottom = bodyTop + bodyHeight
        val shackleTopY = bodyTop - shackleLeg
        strokePath(INNER_STROKE) {
            roundedRect(
                left = centerX - bodyHalfWidth,
                top = bodyTop,
                right = centerX + bodyHalfWidth,
                bottom = bodyBottom,
                radius = 1.05f,
            )
            moveTo(centerX - shackleRadius, bodyTop)
            lineTo(centerX - shackleRadius, shackleTopY)
            arcTo(
                horizontalEllipseRadius = shackleRadius,
                verticalEllipseRadius = shackleRadius,
                theta = 0f,
                isMoreThanHalf = false,
                isPositiveArc = true,
                x1 = centerX + shackleRadius,
                y1 = shackleTopY,
            )
            lineTo(centerX + shackleRadius, bodyTop)
        }
    }

    val ChapterCatalog: ImageVector by lazy {
        glassIcon("ChapterCatalog") {
            fillPath {
                circle(5.0f, 6.4f, 1.05f)
                circle(5.0f, 12.0f, 1.05f)
                circle(5.0f, 17.6f, 1.05f)
            }
            strokePath {
                moveTo(8.8f, 6.4f)
                lineTo(19.6f, 6.4f)
                moveTo(8.8f, 12.0f)
                lineTo(19.6f, 12.0f)
                moveTo(8.8f, 17.6f)
                lineTo(16.2f, 17.6f)
            }
        }
    }

    val ReadingModeLeftToRight: ImageVector by lazy {
        glassIcon("ReadingModeLeftToRight") {
            strokePath {
                roundedRect(3.6f, 4.8f, 20.4f, 19.2f, 2.6f)
            }
            strokePath(INNER_STROKE) {
                moveTo(8.3f, 12.0f)
                lineTo(15.5f, 12.0f)
                moveTo(13.0f, 9.4f)
                lineTo(15.7f, 12.0f)
                lineTo(13.0f, 14.6f)
            }
        }
    }

    val ReadingModeRightToLeft: ImageVector by lazy {
        glassIcon("ReadingModeRightToLeft") {
            strokePath {
                roundedRect(3.6f, 4.8f, 20.4f, 19.2f, 2.6f)
            }
            strokePath(INNER_STROKE) {
                moveTo(15.7f, 12.0f)
                lineTo(8.5f, 12.0f)
                moveTo(11.0f, 9.4f)
                lineTo(8.3f, 12.0f)
                lineTo(11.0f, 14.6f)
            }
        }
    }

    val ReadingModeVertical: ImageVector by lazy {
        glassIcon("ReadingModeVertical") {
            strokePath {
                roundedRect(5.2f, 3.4f, 18.8f, 20.6f, 2.6f)
            }
            strokePath(INNER_STROKE) {
                moveTo(12.0f, 8.2f)
                lineTo(12.0f, 15.6f)
                moveTo(9.4f, 13.1f)
                lineTo(12.0f, 15.8f)
                lineTo(14.6f, 13.1f)
            }
        }
    }

    val ReadingModeWebtoon: ImageVector by lazy {
        glassIcon("ReadingModeWebtoon") {
            strokePath {
                roundedRect(5.4f, 3.2f, 18.6f, 20.8f, 2.6f)
            }
            strokePath(INNER_STROKE) {
                moveTo(5.6f, 8.8f)
                lineTo(18.4f, 8.8f)
                moveTo(5.6f, 15.2f)
                lineTo(18.4f, 15.2f)
            }
        }
    }

    val ReadingModeContinuousVertical: ImageVector by lazy {
        glassIcon("ReadingModeContinuousVertical") {
            strokePath {
                roundedRect(5.4f, 3.2f, 18.6f, 6.7f, 1.5f)
            }
            strokePath {
                roundedRect(5.4f, 9.6f, 18.6f, 14.4f, 1.5f)
            }
            strokePath {
                roundedRect(5.4f, 17.3f, 18.6f, 20.8f, 1.5f)
            }
        }
    }

    val OrientationAuto: ImageVector by lazy {
        glassIcon("OrientationAuto") {
            strokePath(INNER_STROKE) {
                moveTo(4.5f, 10.5f)
                arcTo(7.7f, 7.7f, 0f, isMoreThanHalf = false, isPositiveArc = true, 16.3f, 5.5f)
                moveTo(15.0f, 3.9f)
                lineTo(16.7f, 5.6f)
                lineTo(14.5f, 6.7f)
            }
            strokePath(INNER_STROKE) {
                moveTo(19.5f, 13.5f)
                arcTo(7.7f, 7.7f, 0f, isMoreThanHalf = false, isPositiveArc = true, 7.7f, 18.5f)
                moveTo(9.0f, 20.1f)
                lineTo(7.3f, 18.4f)
                lineTo(9.5f, 17.3f)
            }
            strokePath(INNER_STROKE) {
                roundedRect(8.8f, 7.7f, 15.2f, 16.3f, 1.6f)
            }
        }
    }

    val OrientationPortrait: ImageVector by lazy {
        glassIcon("OrientationPortrait") {
            strokePath {
                roundedRect(5.7f, 2.8f, 18.3f, 21.2f, 2.6f)
            }
            strokePath(INNER_STROKE) {
                moveTo(10.3f, 18.3f)
                lineTo(13.7f, 18.3f)
            }
        }
    }

    val OrientationLandscape: ImageVector by lazy {
        glassIcon("OrientationLandscape") {
            strokePath {
                roundedRect(3.6f, 5.7f, 20.4f, 18.3f, 2.6f)
            }
            strokePath(INNER_STROKE) {
                moveTo(17.7f, 10.3f)
                lineTo(17.7f, 13.7f)
            }
        }
    }

    val OrientationLockedPortrait: ImageVector by lazy {
        glassIcon("OrientationLockedPortrait") {
            strokePath {
                roundedRect(5.7f, 2.8f, 18.3f, 21.2f, 2.6f)
            }
            centeredLock(centerX = 12.0f, centerY = 12.3f)
        }
    }

    val OrientationLockedLandscape: ImageVector by lazy {
        glassIcon("OrientationLockedLandscape") {
            strokePath {
                roundedRect(3.6f, 5.7f, 20.4f, 18.3f, 2.6f)
            }
            centeredLock(
                centerX = 12.0f,
                centerY = 12.4f,
                bodyHalfWidth = 2.55f,
                bodyHeight = 3.5f,
                shackleRadius = 1.45f,
                shackleLeg = 1.05f,
            )
        }
    }

    val OrientationReversePortrait: ImageVector by lazy {
        glassIcon("OrientationReversePortrait") {
            strokePath {
                roundedRect(5.7f, 2.8f, 18.3f, 21.2f, 2.6f)
            }
            strokePath(INNER_STROKE) {
                moveTo(10.3f, 5.7f)
                lineTo(13.7f, 5.7f)
                moveTo(12.0f, 15.6f)
                lineTo(12.0f, 9.9f)
                moveTo(9.8f, 12.1f)
                lineTo(12.0f, 9.8f)
                lineTo(14.2f, 12.1f)
            }
        }
    }
}
