package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NoorGlass

@Composable
fun LiquidGlassBackdrop(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val t = NoorGlass.tokens
  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush = Brush.linearGradient(
          colors = listOf(t.canvasTop, t.canvasMid, t.canvasBottom),
          start = Offset.Zero,
          end = Offset(size.width, size.height),
        )
      )
      // Ambient soft liquid orbs creating luminous sky-blue frosted refraction
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(t.orbSky.copy(alpha = if (t.isDark) 0.42f else 0.48f), Color.Transparent),
          center = Offset(size.width * 0.12f, size.height * 0.08f),
          radius = size.width * 0.72f,
        ),
        center = Offset(size.width * 0.12f, size.height * 0.08f),
        radius = size.width * 0.72f,
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(t.orbAqua.copy(alpha = if (t.isDark) 0.36f else 0.42f), Color.Transparent),
          center = Offset(size.width * 0.92f, size.height * 0.24f),
          radius = size.width * 0.65f,
        ),
        center = Offset(size.width * 0.92f, size.height * 0.24f),
        radius = size.width * 0.65f,
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(t.orbPearl.copy(alpha = if (t.isDark) 0.25f else 0.65f), Color.Transparent),
          center = Offset(size.width * 0.25f, size.height * 0.78f),
          radius = size.width * 0.75f,
        ),
        center = Offset(size.width * 0.25f, size.height * 0.78f),
        radius = size.width * 0.75f,
      )
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(t.orbSky.copy(alpha = if (t.isDark) 0.26f else 0.28f), Color.Transparent),
          center = Offset(size.width * 0.85f, size.height * 0.86f),
          radius = size.width * 0.58f,
        ),
        center = Offset(size.width * 0.85f, size.height * 0.86f),
        radius = size.width * 0.58f,
      )
    }
    content()
  }
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(24.dp),
  strong: Boolean = false,
  elevation: Dp = 8.dp,
  onClick: (() -> Unit)? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val t = NoorGlass.tokens
  val fillBrush = Brush.verticalGradient(
    colors = if (strong) {
      listOf(t.glassHighlight.copy(alpha = if (t.isDark) 0.16f else 0.92f), t.glassFillStrong)
    } else {
      listOf(t.glassFillStrong.copy(alpha = if (t.isDark) 0.72f else 0.82f), t.glassFill)
    }
  )
  val borderBrush = Brush.verticalGradient(
    colors = listOf(t.glassBorder, t.glassBorderSoft)
  )
  val shadowColor = if (t.isDark) Color.Black.copy(alpha = 0.40f) else t.accent.copy(alpha = 0.11f)

  val baseModifier = modifier
    .shadow(
      elevation = elevation,
      shape = shape,
      ambientColor = shadowColor,
      spotColor = shadowColor,
    )
    .clip(shape)
    .background(brush = fillBrush, shape = shape)
    .border(width = 1.dp, brush = borderBrush, shape = shape)

  val clickableModifier = if (onClick != null) {
    baseModifier.clickable(role = Role.Button, onClick = onClick)
  } else {
    baseModifier
  }

  Box(modifier = clickableModifier, content = content)
}

@Composable
fun GlassPillChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
) {
  val t = NoorGlass.tokens
  val containerColor by animateColorAsState(
    targetValue = if (selected) t.accent else t.glassFill,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "chipBg",
  )
  val contentColor by animateColorAsState(
    targetValue = if (selected) {
      if (t.isDark) Color(0xFF042235) else Color.White
    } else {
      t.inkPrimary
    },
    label = "chipFg",
  )
  val borderColor by animateColorAsState(
    targetValue = if (selected) t.accent else t.glassBorder,
    label = "chipBorder",
  )

  Surface(
    onClick = onClick,
    modifier = modifier.minimumInteractiveComponentSize(),
    shape = CircleShape,
    color = containerColor,
    border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
    shadowElevation = if (selected) 4.dp else 0.dp,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(15.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
fun GlassCircleIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
  tint: Color? = null,
  visualSize: Dp = 40.dp,
  iconSize: Dp = 20.dp,
) {
  val t = NoorGlass.tokens
  val resolvedTint = tint ?: if (highlighted) {
    if (t.isDark) Color(0xFF042235) else Color.White
  } else {
    t.inkPrimary
  }
  val bgColor = if (highlighted) t.accent else t.glassFillStrong
  val scale by animateFloatAsState(if (highlighted) 1.04f else 1f, label = "btnScale")

  Box(
    modifier = modifier
      .minimumInteractiveComponentSize()
      .clickable(role = Role.Button, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier = Modifier
        .size(visualSize * scale)
        .clip(CircleShape)
        .background(bgColor)
        .border(1.dp, if (highlighted) t.accent else t.glassBorder, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = resolvedTint,
        modifier = Modifier.size(iconSize),
      )
    }
  }
}
