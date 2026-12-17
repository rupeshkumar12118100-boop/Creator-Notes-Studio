package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.analytics.ChartBarPoint
import com.example.ui.analytics.ChartLinePoint
import com.example.ui.analytics.ChartSlice
import com.example.ui.analytics.CircularProgressMetric
import com.example.ui.analytics.DateRangeFilter
import com.example.ui.analytics.FunnelStageMetric
import com.example.ui.analytics.PlatformTitleUsagePoint
import com.example.ui.analytics.StatSemanticTone
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun toneColor(tone: StatSemanticTone): Color {
    val colors = StudioTheme.colors
    return when (tone) {
        StatSemanticTone.INDIGO -> colors.primary
        StatSemanticTone.VIOLET -> colors.violet
        StatSemanticTone.BLUE -> colors.secondary
        StatSemanticTone.CYAN -> colors.cyan
        StatSemanticTone.EMERALD -> colors.success
        StatSemanticTone.AMBER -> colors.warning
        StatSemanticTone.ROSE -> colors.error
    }
}

@Composable
fun CircularProgressMetricCard(
    metric: CircularProgressMetric,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    val ringColor = toneColor(metric.tone)
    val animatedPct by animateFloatAsState(
        targetValue = (metric.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700),
        label = "ring_${metric.id}"
    )

    StudioCard(
        modifier = modifier.testTag("circular_metric_${metric.id}"),
        contentPadding = PaddingValues(StudioSpacing.md)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(74.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 7.dp.toPx()
                    val diameter = size.minDimension - stroke
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = colors.chartTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )

                    if (animatedPct > 0f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedPct,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Text(
                    text = "${metric.percentage.roundToInt()}%",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = colors.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(StudioSpacing.sm))

            Text(
                text = metric.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = metric.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveDonutChartCard(
    title: String,
    subtitle: String,
    slices: List<ChartSlice>,
    onSliceInspect: (ChartSlice) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val palette = colors.chartPalette
    var selectedIndex by remember(slices) { mutableIntStateOf(-1) }
    val totalCount = remember(slices) { slices.sumOf { it.count } }

    StudioCard(modifier = modifier.testTag("donut_chart_${title.lowercase().replace(" ", "_")}")) {
        StudioSectionHeader(
            title = title,
            subtitle = subtitle,
            icon = Icons.Rounded.DonutLarge,
            iconTint = colors.primary
        )

        Spacer(modifier = Modifier.height(StudioSpacing.lg))

        if (slices.isEmpty() || totalCount == 0) {
            ChartEmptyPlaceholder()
        } else {
            val activeSlice = slices.getOrNull(selectedIndex)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.lg)
            ) {
                // Donut Canvas with tap detection
                Box(
                    modifier = Modifier.size(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(slices) {
                                detectTapGestures { offset ->
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = offset.x - cx
                                    val dy = offset.y - cy
                                    val radius = size.width.coerceAtMost(size.height) / 2f
                                    val dist = hypot(dx, dy)
                                    if (dist in (radius * 0.35f)..radius) {
                                        var angle = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                                        angle = (angle + 90f + 360f) % 360f
                                        var acc = 0f
                                        slices.forEachIndexed { index, slice ->
                                            val sweep = (slice.count.toFloat() / totalCount.toFloat()) * 360f
                                            if (angle in acc..(acc + sweep)) {
                                                selectedIndex = if (selectedIndex == index) -1 else index
                                                return@detectTapGestures
                                            }
                                            acc += sweep
                                        }
                                    } else {
                                        selectedIndex = -1
                                    }
                                }
                            }
                    ) {
                        val baseStroke = 20.dp.toPx()
                        val selectedStroke = 24.dp.toPx()
                        val diameter = size.minDimension - selectedStroke
                        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                        val arcSize = Size(diameter, diameter)

                        var startAngle = -90f
                        slices.forEachIndexed { idx, slice ->
                            val rawSweep = (slice.count.toFloat() / totalCount.toFloat()) * 360f
                            val gap = if (slices.size > 1) 2.5f else 0f
                            val sweep = (rawSweep - gap).coerceAtLeast(1f)
                            val sliceColor = palette[idx % palette.size]
                            val isSelected = selectedIndex == idx
                            val alpha = if (selectedIndex == -1 || isSelected) 1f else 0.35f

                            drawArc(
                                color = sliceColor.copy(alpha = alpha),
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isSelected) selectedStroke else baseStroke,
                                    cap = StrokeCap.Butt
                                )
                            )
                            startAngle += rawSweep
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = (activeSlice?.count ?: totalCount).toString(),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = colors.textPrimary
                        )
                        Text(
                            text = activeSlice?.label ?: strings.totalLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }

                // Legend Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    slices.forEachIndexed { idx, slice ->
                        val color = palette[idx % palette.size]
                        val isSelected = selectedIndex == idx
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(StudioRadius.sm))
                                .background(
                                    if (isSelected) color.copy(alpha = 0.14f) else Color.Transparent
                                )
                                .clickable {
                                    selectedIndex = if (selectedIndex == idx) -1 else idx
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Text(
                                    text = slice.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${slice.count} (${slice.percentage.roundToInt()}%)",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Interactive Selection Tooltip + Drill-down button
            if (activeSlice != null) {
                Spacer(modifier = Modifier.height(StudioSpacing.md))
                Surface(
                    shape = RoundedCornerShape(StudioRadius.sm),
                    color = colors.surfaceElevated,
                    border = BorderStroke(StudioBorders.hairline, colors.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSliceInspect(activeSlice) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.donutTooltip(
                                label = activeSlice.label,
                                count = activeSlice.count,
                                pct = activeSlice.percentage.roundToInt()
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.view,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = strings.openFilteredViewDesc,
                                tint = colors.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveBarChartCard(
    title: String,
    subtitle: String,
    bars: List<ChartBarPoint>,
    barColor: Color,
    onBarInspect: ((ChartBarPoint) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var selectedIdx by remember(bars) { mutableIntStateOf(-1) }
    val maxVal = remember(bars) { (bars.maxOfOrNull { it.value } ?: 0).coerceAtLeast(1) }
    val totalSum = remember(bars) { bars.sumOf { it.value } }

    StudioCard(modifier = modifier.testTag("bar_chart_${title.lowercase().replace(" ", "_")}")) {
        StudioSectionHeader(
            title = title,
            subtitle = subtitle,
            icon = Icons.Rounded.BarChart,
            iconTint = barColor
        )

        Spacer(modifier = Modifier.height(StudioSpacing.md))

        val selectedPoint = bars.getOrNull(selectedIdx)
        if (selectedPoint != null) {
            Surface(
                shape = RoundedCornerShape(StudioRadius.sm),
                color = barColor.copy(alpha = 0.12f),
                border = BorderStroke(StudioBorders.hairline, barColor.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .let { mod ->
                        if (onBarInspect != null && selectedPoint.targetRoute != null) {
                            mod.clickable { onBarInspect(selectedPoint) }
                        } else mod
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedPoint.secondaryLabel.ifBlank { "${selectedPoint.label}: ${selectedPoint.value}" },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (onBarInspect != null && selectedPoint.targetRoute != null) {
                        Text(
                            text = strings.openArrow,
                            style = MaterialTheme.typography.labelMedium,
                            color = barColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(StudioSpacing.sm))
        }

        if (bars.isEmpty() || totalSum == 0) {
            ChartEmptyPlaceholder()
        } else {
            val canvasHeight = 140.dp
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(canvasHeight)
                    .pointerInput(bars) {
                        detectTapGestures { offset ->
                            val slotWidth = size.width / bars.size.toFloat()
                            val tapped = (offset.x / slotWidth).toInt().coerceIn(0, bars.lastIndex)
                            selectedIdx = if (selectedIdx == tapped) -1 else tapped
                        }
                    }
            ) {
                val topPad = 14.dp.toPx()
                val bottomPad = 6.dp.toPx()
                val chartHeight = (size.height - topPad - bottomPad).coerceAtLeast(10f)

                // Subtle horizontal guide lines (3 steps)
                for (step in 0..2) {
                    val y = topPad + (chartHeight / 2f) * step
                    drawLine(
                        color = colors.chartGrid,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val slotWidth = size.width / bars.size.toFloat()
                val barWidth = (slotWidth * 0.54f).coerceIn(14.dp.toPx(), 42.dp.toPx())

                bars.forEachIndexed { index, point ->
                    val ratio = point.value.toFloat() / maxVal.toFloat()
                    val barHeight = if (point.value == 0) 3.dp.toPx() else (chartHeight * ratio).coerceAtLeast(6.dp.toPx())
                    val left = index * slotWidth + (slotWidth - barWidth) / 2f
                    val top = topPad + (chartHeight - barHeight)
                    val isSelected = selectedIdx == index
                    val fillColor = when {
                        point.value == 0 -> colors.chartTrack
                        selectedIdx == -1 || isSelected -> barColor
                        else -> barColor.copy(alpha = 0.42f)
                    }

                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Value & Axis labels row
            Row(modifier = Modifier.fillMaxWidth()) {
                bars.forEachIndexed { index, point ->
                    val isSelected = selectedIdx == index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selectedIdx = if (selectedIdx == index) -1 else index }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = point.value.toString(),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected || point.value > 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) barColor else colors.textPrimary
                        )
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (isSelected) barColor else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (totalSum == 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.zeroItemsLoggedPeriod,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }
        }
    }
}

@Composable
fun InteractiveLineChartCard(
    title: String,
    subtitle: String,
    points: List<ChartLinePoint>,
    selectedRange: DateRangeFilter,
    onRangeChange: (DateRangeFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val lineColor = colors.cyan
    var selectedIdx by remember(points) { mutableIntStateOf(-1) }
    val maxVal = remember(points) { (points.maxOfOrNull { it.value } ?: 0).coerceAtLeast(1) }

    StudioCard(modifier = modifier.testTag("line_chart_content_trend")) {
        StudioSectionHeader(
            title = title,
            subtitle = subtitle,
            icon = Icons.AutoMirrored.Rounded.ShowChart,
            iconTint = lineColor
        )

        Spacer(modifier = Modifier.height(StudioSpacing.md))

        // Date Range Filter Chips (7d / 30d / 90d)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
        ) {
            DateRangeFilter.entries.forEach { range ->
                StudioFilterChip(
                    selected = selectedRange == range,
                    onClick = { onRangeChange(range) },
                    label = strings.dateRangeLabel(range),
                    selectedTint = lineColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        val activePoint = points.getOrNull(selectedIdx)
        if (activePoint != null) {
            Spacer(modifier = Modifier.height(StudioSpacing.sm))
            Surface(
                shape = RoundedCornerShape(StudioRadius.sm),
                color = lineColor.copy(alpha = 0.14f),
                border = BorderStroke(StudioBorders.hairline, lineColor.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = activePoint.tooltipDetail,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(StudioSpacing.md))

        if (points.isEmpty() || points.all { it.value == 0 }) {
            ChartEmptyPlaceholder()
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val stepX = if (points.size <= 1) size.width.toFloat() else size.width / (points.size - 1).toFloat()
                            val tapped = if (points.size <= 1) 0 else ((offset.x + stepX / 2f) / stepX).toInt().coerceIn(0, points.lastIndex)
                            selectedIdx = if (selectedIdx == tapped) -1 else tapped
                        }
                    }
            ) {
                val hPad = 14.dp.toPx()
                val topPad = 16.dp.toPx()
                val bottomPad = 12.dp.toPx()
                val drawWidth = (size.width - hPad * 2f).coerceAtLeast(10f)
                val drawHeight = (size.height - topPad - bottomPad).coerceAtLeast(10f)

                // Horizontal Grid
                for (step in 0..2) {
                    val y = topPad + (drawHeight / 2f) * step
                    drawLine(
                        color = colors.chartGrid,
                        start = Offset(hPad, y),
                        end = Offset(size.width - hPad, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                val coords = points.mapIndexed { idx, pt ->
                    val x = if (points.size == 1) hPad + drawWidth / 2f
                    else hPad + (drawWidth / (points.size - 1).toFloat()) * idx
                    val ratio = pt.value.toFloat() / maxVal.toFloat()
                    val y = topPad + drawHeight * (1f - ratio)
                    Offset(x, y)
                }

                // Area gradient fill
                if (coords.size >= 2) {
                    val fillPath = Path().apply {
                        moveTo(coords.first().x, topPad + drawHeight)
                        coords.forEach { lineTo(it.x, it.y) }
                        lineTo(coords.last().x, topPad + drawHeight)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                lineColor.copy(alpha = 0.28f),
                                lineColor.copy(alpha = 0.02f)
                            ),
                            startY = topPad,
                            endY = topPad + drawHeight
                        )
                    )

                    val strokePath = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 1 until coords.size) {
                            val prev = coords[i - 1]
                            val curr = coords[i]
                            val ctrlX = (prev.x + curr.x) / 2f
                            cubicTo(ctrlX, prev.y, ctrlX, curr.y, curr.x, curr.y)
                        }
                    }
                    drawPath(
                        path = strokePath,
                        color = lineColor,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Points
                coords.forEachIndexed { idx, pt ->
                    val isSelected = selectedIdx == idx
                    if (isSelected) {
                        drawLine(
                            color = lineColor.copy(alpha = 0.45f),
                            start = Offset(pt.x, topPad),
                            end = Offset(pt.x, topPad + drawHeight),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                    drawCircle(
                        color = colors.surfaceCard,
                        radius = if (isSelected) 7.dp.toPx() else 5.dp.toPx(),
                        center = pt
                    )
                    drawCircle(
                        color = if (isSelected) colors.primary else lineColor,
                        radius = if (isSelected) 5.dp.toPx() else 3.5.dp.toPx(),
                        center = pt
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                points.forEachIndexed { idx, pt ->
                    val isSelected = selectedIdx == idx
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { selectedIdx = if (selectedIdx == idx) -1 else idx }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = pt.value.toString(),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) lineColor else colors.textPrimary
                        )
                        Text(
                            text = pt.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (isSelected) lineColor else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoProductionFunnelCard(
    stages: List<FunnelStageMetric>,
    totalProjects: Int,
    onStageClick: (FunnelStageMetric) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val palette = colors.chartPalette
    val maxStageCount = remember(stages) { (stages.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1) }

    StudioCard(modifier = modifier.testTag("video_production_funnel_card")) {
        StudioSectionHeader(
            title = strings.funnelTitle,
            subtitle = if (totalProjects == 0) {
                strings.funnelEmptySubtitle
            } else {
                strings.funnelActiveProjectsSubtitle(totalProjects)
            },
            icon = Icons.Rounded.FilterList,
            iconTint = colors.violet
        )

        Spacer(modifier = Modifier.height(StudioSpacing.lg))

        if (totalProjects == 0) {
            ChartEmptyPlaceholder()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            stages.forEachIndexed { idx, stage ->
                val stageColor = palette[idx % palette.size]
                val barFraction = if (stage.count == 0) 0.04f else (stage.count.toFloat() / maxStageCount.toFloat()).coerceIn(0.08f, 1f)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(StudioRadius.sm))
                        .clickable { onStageClick(stage) }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(stageColor.copy(alpha = 0.16f))
                                    .border(StudioBorders.hairline, stageColor.copy(alpha = 0.35f), RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${stage.stageNumber}",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = stageColor
                                )
                            }
                            Text(
                                text = stage.stageLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = "${stage.count} (${stage.percentageOfTotal.roundToInt()}%)",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (stage.count > 0) stageColor else colors.textMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(5.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(StudioRadius.pill))
                            .background(colors.chartTrack)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(barFraction)
                                .height(8.dp)
                                .clip(RoundedCornerShape(StudioRadius.pill))
                                .background(
                                    if (stage.count > 0) stageColor else colors.chartTrack
                                )
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
fun PlatformTitleUsageCard(
    platforms: List<PlatformTitleUsagePoint>,
    onPlatformClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    StudioCard(modifier = modifier.testTag("platform_title_usage_card")) {
        StudioSectionHeader(
            title = strings.chartPlatformTitleUsageTitle,
            subtitle = strings.chartPlatformTitleUsageSubtitle,
            icon = Icons.Rounded.BarChart,
            iconTint = colors.primary
        )

        Spacer(modifier = Modifier.height(StudioSpacing.sm))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UsageLegendDot(color = colors.success, label = strings.legendUsed)
            UsageLegendDot(color = colors.warning, label = strings.legendPartial)
            UsageLegendDot(color = colors.cyan, label = strings.legendUnused)
        }

        Spacer(modifier = Modifier.height(StudioSpacing.md))

        if (platforms.isEmpty() || platforms.all { it.totalCount == 0 }) {
            ChartEmptyPlaceholder()
        } else {
            val maxTotal = remember(platforms) { (platforms.maxOfOrNull { it.totalCount } ?: 0).coerceAtLeast(1) }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                platforms.forEach { point ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(StudioRadius.sm))
                            .clickable { onPlatformClick(point.platform) }
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = point.platform,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (point.isCustomPlatform) {
                                    StudioBadge(text = strings.customBadge, color = colors.violet)
                                }
                            }
                            Text(
                                text = strings.platformBreakdownCounts(
                                    used = point.usedCount,
                                    partial = point.partialCount,
                                    unused = point.unusedCount,
                                    total = point.totalCount
                                ),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(StudioRadius.pill))
                                .background(colors.chartTrack)
                        ) {
                            if (point.totalCount > 0) {
                                val overallFraction = (point.totalCount.toFloat() / maxTotal.toFloat()).coerceIn(0.08f, 1f)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth(overallFraction)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(StudioRadius.pill))
                                ) {
                                    if (point.usedCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .weight(point.usedCount.toFloat())
                                                .height(10.dp)
                                                .background(colors.success)
                                        )
                                    }
                                    if (point.partialCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .weight(point.partialCount.toFloat())
                                                .height(10.dp)
                                                .background(colors.warning)
                                        )
                                    }
                                    if (point.unusedCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .weight(point.unusedCount.toFloat())
                                                .height(10.dp)
                                                .background(colors.cyan)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChartEmptyPlaceholder(
    message: String = StudioTheme.strings.chartNoRecordsYet
) {
    val colors = StudioTheme.colors
    Surface(
        shape = RoundedCornerShape(StudioRadius.md),
        color = colors.surfaceInput,
        border = BorderStroke(StudioBorders.hairline, colors.borderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .height(108.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = colors.textMuted,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textMuted,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun UsageLegendDot(color: Color, label: String) {
    val colors = StudioTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary
        )
    }
}

