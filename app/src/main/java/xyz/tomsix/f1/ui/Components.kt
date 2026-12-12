package xyz.tomsix.f1.ui

import android.graphics.BitmapFactory
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val avatarCache = HashMap<String, ImageBitmap?>()
private val bannerCache = HashMap<String, ImageBitmap?>()

fun loadDriverImage(code: String, hero: Boolean): ImageBitmap? {
    if (code.isBlank()) return null
    val key = code.lowercase()
    val cache = if (hero) bannerCache else avatarCache
    if (cache.containsKey(key)) return cache[key]
    val bitmap = runCatching {
        val ctx = appContext ?: return null
        ctx.assets.open(if (hero) "drivers/banner/$key.webp" else "drivers/head/$key.webp")
            .use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
    }.getOrNull()
    cache[key] = bitmap
    return bitmap
}

/** Set once from MainActivity so asset loading does not need a CompositionLocal. */
var appContext: android.content.Context? = null

@Composable
fun DriverAvatar(code: String, size: Dp = 34.dp, modifier: Modifier = Modifier) {
    val c = LocalF1.current
    val bmp = remember(code) { loadDriverImage(code, hero = false) }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(c.surface3),
        contentAlignment = Alignment.Center,
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = code.take(1),
                color = c.text2,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.4f).sp,
            )
        }
    }
}

@Composable
fun Flag(text: String, size: Float = 20.sp.value, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        fontSize = size.sp,
        lineHeight = (size * 1.1f).sp,
    )
}

@Composable
fun Pill(
    text: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
    border: Color? = null,
    fontSize: Float = 9.5f,
    letterSpacing: Float = 1.2f,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .then(if (border != null) Modifier.border(1.dp, border, RoundedCornerShape(999.dp)) else Modifier)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text.uppercase(),
            color = fg,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = letterSpacing.sp,
            maxLines = 1,
        )
    }
}

@Composable
fun CardSurface(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    bg: Color? = null,
    border: Color? = null,
    content: @Composable () -> Unit,
) {
    val c = LocalF1.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius))
            .background(bg ?: c.surface)
            .border(1.dp, border ?: c.line, RoundedCornerShape(radius)),
    ) { content() }
}

@Composable
fun IconButton42(
    onClick: () -> Unit,
    active: Boolean = false,
    content: @Composable () -> Unit,
) {
    val c = LocalF1.current
    val bg by animateColorAsState(if (active) c.primary else c.surface2, tween(220), label = "navbtn")
    val fg by animateColorAsState(if (active) c.onPrimary else c.text2, tween(220), label = "navbtnfg")
    androidx.compose.material3.Surface(
        onClick = onClick,
        modifier = Modifier.size(42.dp),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, if (active) Color.Transparent else c.line),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides fg,
            ) { content() }
        }
    }
}

@Composable
fun SectionHeading(text: String, trailing: String? = null) {
    val c = LocalF1.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text.uppercase(),
            color = c.text2,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.4.sp,
        )
        if (trailing != null) {
            Spacer(Modifier.width(9.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(c.surface3)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
            ) {
                Text(trailing, color = c.text2, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PageTitle(eyebrow: String, title: String) {
    val c = LocalF1.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = eyebrow.uppercase(),
            color = c.text3,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.3.sp,
        )
        Text(
            text = title,
            color = c.text,
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun Segmented(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    icons: Map<String, androidx.compose.ui.graphics.vector.ImageVector> = emptyMap(),
    compact: Boolean = false,
) {
    val c = LocalF1.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(c.surface2)
            .border(1.dp, c.line, RoundedCornerShape(999.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEach { option ->
            val active = option == selected
            val bg by animateColorAsState(
                if (active) c.primaryContainer else Color.Transparent,
                tween(260),
                label = "seg",
            )
            val fg by animateColorAsState(
                if (active) c.onPrimaryContainer else c.text2,
                tween(260),
                label = "segfg",
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(bg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelect(option) }
                    .padding(horizontal = if (compact) 13.dp else 12.dp, vertical = if (compact) 7.dp else 9.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                icons[option]?.let {
                    Icon(it, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = option,
                    color = fg,
                    fontSize = if (compact) 12.sp else 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val c = LocalF1.current
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(999.dp))
            .padding(start = 14.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = c.text3, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(placeholder, color = c.text3, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = c.text, fontSize = 14.sp),
                cursorBrush = SolidColor(c.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (value.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable { onValueChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = c.text3, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
fun MedalPosition(pos: Int, size: Dp = 36.dp, fontSize: Float = 12.5f) {
    val c = LocalF1.current
    val (bg, fg) = when (pos) {
        1 -> Color(0xFFE7C14C) to Color(0xFF2A1D00)
        2 -> Color(0xFFC9CDD3) to Color(0xFF1F2226)
        3 -> Color(0xFFC98A5B) to Color(0xFF2A1503)
        else -> c.surface2 to c.text2
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = pos.toString(),
            color = fg,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.ExtraBold,
            style = TextStyle(fontFamily = MaterialTheme.typography.displayLarge.fontFamily),
        )
    }
}

@Composable
fun FractionBar(fraction: Float, color: Color, height: Dp = 4.dp, modifier: Modifier = Modifier) {
    val c = LocalF1.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(c.surface3),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                .height(height)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
fun Chevron(open: Boolean, tint: Color, modifier: Modifier = Modifier) {
    Icon(
        ChevronIcon,
        contentDescription = null,
        tint = tint,
        modifier = modifier
            .size(18.dp)
            .rotate(if (open) 90f else 0f),
    )
}

@Composable
fun Label(text: String, color: Color = LocalF1.current.text3, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = color,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.2.sp,
        modifier = modifier,
    )
}

@Composable
fun CheckBadge(visible: Boolean, tint: Color) {
    if (visible) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun EmptyNote(text: String) {
    val c = LocalF1.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 30.dp, horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = c.text3, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun Scrim(onDismiss: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onDismiss() },
    )
}
