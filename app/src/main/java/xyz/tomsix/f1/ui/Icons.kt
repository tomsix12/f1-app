package xyz.tomsix.f1.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private fun buildIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
    ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

private fun ImageVector.Builder.stroked(block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) =
    path(
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.9f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathFillType = androidx.compose.ui.graphics.PathFillType.NonZero,
        pathBuilder = block,
    )

val CalendarIcon: ImageVector = buildIcon("calendar") {
    stroked {
        moveTo(3f, 5f)
        lineTo(21f, 5f)
        lineTo(21f, 21f)
        lineTo(3f, 21f)
        close()
        moveTo(8f, 3f)
        lineTo(8f, 7f)
        moveTo(16f, 3f)
        lineTo(16f, 7f)
        moveTo(3f, 10f)
        lineTo(21f, 10f)
    }
}

val TrophyIcon: ImageVector = buildIcon("trophy") {
    stroked {
        moveTo(8f, 4f)
        lineTo(16f, 4f)
        lineTo(16f, 7f)
        curveTo(16f, 9.2f, 14.2f, 11f, 12f, 11f)
        curveTo(9.8f, 11f, 8f, 9.2f, 8f, 7f)
        close()
        moveTo(8f, 5f)
        lineTo(5f, 5f)
        lineTo(5f, 7f)
        curveTo(5f, 9f, 6.6f, 10f, 8f, 10f)
        moveTo(16f, 5f)
        lineTo(19f, 5f)
        lineTo(19f, 7f)
        curveTo(19f, 9f, 17.4f, 10f, 16f, 10f)
        moveTo(12f, 11f)
        lineTo(12f, 16f)
        moveTo(9f, 20f)
        lineTo(15f, 20f)
        moveTo(10f, 16f)
        lineTo(14f, 16f)
        lineTo(14f, 20f)
        lineTo(10f, 20f)
        close()
    }
}

val PulseIcon: ImageVector = buildIcon("pulse") {
    stroked {
        moveTo(3f, 17f)
        curveTo(5.5f, 17f, 6.5f, 8f, 9f, 8f)
        curveTo(11.5f, 8f, 12.5f, 17f, 15f, 17f)
        curveTo(17.5f, 17f, 18.5f, 8f, 21f, 8f)
    }
    path(fill = SolidColor(Color.Black)) {
        moveTo(3f, 15.4f)
        curveTo(3.9f, 15.4f, 4.6f, 16.1f, 4.6f, 17f)
        curveTo(4.6f, 17.9f, 3.9f, 18.6f, 3f, 18.6f)
        curveTo(2.1f, 18.6f, 1.4f, 17.9f, 1.4f, 17f)
        curveTo(1.4f, 16.1f, 2.1f, 15.4f, 3f, 15.4f)
        close()
        moveTo(21f, 6.4f)
        curveTo(21.9f, 6.4f, 22.6f, 7.1f, 22.6f, 8f)
        curveTo(22.6f, 8.9f, 21.9f, 9.6f, 21f, 9.6f)
        curveTo(20.1f, 9.6f, 19.4f, 8.9f, 19.4f, 8f)
        curveTo(19.4f, 7.1f, 20.1f, 6.4f, 21f, 6.4f)
        close()
    }
}

val ClockIcon: ImageVector = buildIcon("clock") {
    stroked {
        moveTo(12f, 3f)
        arcTo(9f, 9f, 0f, true, true, 12f, 21f)
        arcTo(9f, 9f, 0f, true, true, 12f, 3f)
        close()
        moveTo(12f, 7.5f)
        lineTo(12f, 12.3f)
        lineTo(15.2f, 14.2f)
    }
}

val MonitorIcon: ImageVector = buildIcon("monitor") {
    stroked {
        moveTo(4f, 4f)
        lineTo(20f, 4f)
        arcTo(2.5f, 2.5f, 0f, false, true, 22.5f, 6.5f)
        lineTo(22.5f, 14f)
        arcTo(2.5f, 2.5f, 0f, false, true, 20f, 16.5f)
        lineTo(4f, 16.5f)
        arcTo(2.5f, 2.5f, 0f, false, true, 1.5f, 14f)
        lineTo(1.5f, 6.5f)
        arcTo(2.5f, 2.5f, 0f, false, true, 4f, 4f)
        close()
        moveTo(9f, 20f)
        lineTo(15f, 20f)
        moveTo(12f, 16.5f)
        lineTo(12f, 20f)
    }
}

val SunIcon: ImageVector = buildIcon("sun") {
    stroked {
        moveTo(12f, 8f)
        arcTo(4f, 4f, 0f, true, true, 12f, 16f)
        arcTo(4f, 4f, 0f, true, true, 12f, 8f)
        close()
        moveTo(12f, 2.5f)
        lineTo(12f, 4.5f)
        moveTo(12f, 19.5f)
        lineTo(12f, 21.5f)
        moveTo(4.8f, 4.8f)
        lineTo(6.2f, 6.2f)
        moveTo(17.8f, 17.8f)
        lineTo(19.2f, 19.2f)
        moveTo(2.5f, 12f)
        lineTo(4.5f, 12f)
        moveTo(19.5f, 12f)
        lineTo(21.5f, 12f)
        moveTo(4.8f, 19.2f)
        lineTo(6.2f, 17.8f)
        moveTo(17.8f, 6.2f)
        lineTo(19.2f, 4.8f)
    }
}

val MoonIcon: ImageVector = buildIcon("moon") {
    stroked {
        moveTo(20.5f, 14.2f)
        curveTo(19.2f, 17.9f, 15.6f, 20.5f, 11.5f, 20.5f)
        curveTo(6.3f, 20.5f, 2f, 16.2f, 2f, 11f)
        curveTo(2f, 6.9f, 4.6f, 3.3f, 8.3f, 2f)
        curveTo(7.2f, 3.7f, 6.6f, 5.7f, 6.6f, 7.8f)
        curveTo(6.6f, 13.9f, 11.5f, 18.8f, 17.6f, 18.8f)
        curveTo(18.6f, 18.8f, 19.6f, 18.7f, 20.5f, 18.4f)
        close()
    }
}

val ChevronIcon: ImageVector = buildIcon("chevron") {
    stroked {
        moveTo(9f, 6f)
        lineTo(15f, 12f)
        lineTo(9f, 18f)
    }
}

val StarIcon: ImageVector = buildIcon("star") {
    path(
        fill = SolidColor(Color.Black),
        pathFillType = androidx.compose.ui.graphics.PathFillType.NonZero,
    ) {
        moveTo(12f, 2.6f)
        lineTo(14.9f, 8.5f)
        lineTo(21.4f, 9.4f)
        lineTo(16.7f, 14f)
        lineTo(17.8f, 20.5f)
        lineTo(12f, 17.4f)
        lineTo(6.2f, 20.5f)
        lineTo(7.3f, 14f)
        lineTo(2.6f, 9.4f)
        lineTo(9.1f, 8.5f)
        close()
    }
}

val GlobeIcon: ImageVector = buildIcon("globe") {
    stroked {
        moveTo(12f, 3f)
        arcTo(9f, 9f, 0f, true, true, 12f, 21f)
        arcTo(9f, 9f, 0f, true, true, 12f, 3f)
        close()
        moveTo(3f, 12f)
        lineTo(21f, 12f)
        moveTo(12f, 3f)
        curveTo(14.5f, 5.6f, 15.8f, 8.6f, 15.8f, 12f)
        curveTo(15.8f, 15.4f, 14.5f, 18.4f, 12f, 21f)
        curveTo(9.5f, 18.4f, 8.2f, 15.4f, 8.2f, 12f)
        curveTo(8.2f, 8.6f, 9.5f, 5.6f, 12f, 3f)
        close()
    }
}
