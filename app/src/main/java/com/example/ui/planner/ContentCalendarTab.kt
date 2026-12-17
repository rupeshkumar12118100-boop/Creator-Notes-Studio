package com.example.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CalendarEventEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContentCalendarTab(
    events: List<CalendarEventEntity>,
    availablePlatforms: List<String>,
    onAddEvent: (Long) -> Unit,
    onEditEvent: (CalendarEventEntity) -> Unit,
    onRescheduleEvent: (CalendarEventEntity) -> Unit,
    onConfirmPublished: (CalendarEventEntity) -> Unit,
    onDeleteEvent: (CalendarEventEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val pStrings = StudioTheme.plannerStrings
    val now = remember { System.currentTimeMillis() }

    var viewMode by remember { mutableStateOf(CalendarViewMode.WEEKLY) }
    var anchorDate by remember { mutableLongStateOf(PlannerDateUtils.startOfDayMillis(now)) }

    var platformFilter by remember { mutableStateOf("All") }
    var statusFilter by remember { mutableStateOf("All") }
    var priorityFilter by remember { mutableStateOf("All") }
    var categoryFilter by remember { mutableStateOf("All") }

    val categories = remember(events) {
        listOf("All") + events.map { it.category.ifBlank { "General" } }.distinct().sorted()
    }

    val filteredEvents = remember(events, platformFilter, statusFilter, priorityFilter, categoryFilter, now) {
        events.filter { ev ->
            val effStatus = PlannerDateUtils.effectiveCalendarStatus(ev, now)
            val matchPlatform = platformFilter == "All" || ev.platform.equals(platformFilter, ignoreCase = true)
            val matchStatus = statusFilter == "All" || effStatus.equals(statusFilter, ignoreCase = true)
            val matchPriority = priorityFilter == "All" || ev.priority.equals(priorityFilter, ignoreCase = true)
            val matchCategory = categoryFilter == "All" || ev.category.equals(categoryFilter, ignoreCase = true)
            matchPlatform && matchStatus && matchPriority && matchCategory
        }
    }

    val windowStart = when (viewMode) {
        CalendarViewMode.DAILY -> PlannerDateUtils.startOfDayMillis(anchorDate)
        CalendarViewMode.WEEKLY -> PlannerDateUtils.startOfWeekMillis(anchorDate)
        CalendarViewMode.MONTHLY -> PlannerDateUtils.startOfMonthMillis(anchorDate)
    }
    val windowEnd = when (viewMode) {
        CalendarViewMode.DAILY -> PlannerDateUtils.endOfDayMillis(anchorDate)
        CalendarViewMode.WEEKLY -> PlannerDateUtils.endOfWeekMillis(anchorDate)
        CalendarViewMode.MONTHLY -> PlannerDateUtils.endOfMonthMillis(anchorDate)
    }

    val visibleEvents = remember(filteredEvents, windowStart, windowEnd, viewMode) {
        filteredEvents.filter { ev ->
            val inWindow = ev.scheduledDate in windowStart..windowEnd
            val eff = PlannerDateUtils.effectiveCalendarStatus(ev, now)
            // Never silently hide overdue tasks on the current period!
            inWindow || eff == "Overdue"
        }.sortedBy { it.scheduledDate }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planner_calendar_tab"),
        verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
    ) {
        // View mode switcher + Add Event button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)) {
                StudioFilterChip(
                    selected = viewMode == CalendarViewMode.DAILY,
                    onClick = { viewMode = CalendarViewMode.DAILY },
                    label = pStrings.calendarDaily,
                    modifier = Modifier.testTag("calendar_mode_daily")
                )
                StudioFilterChip(
                    selected = viewMode == CalendarViewMode.WEEKLY,
                    onClick = { viewMode = CalendarViewMode.WEEKLY },
                    label = pStrings.calendarWeekly,
                    modifier = Modifier.testTag("calendar_mode_weekly")
                )
                StudioFilterChip(
                    selected = viewMode == CalendarViewMode.MONTHLY,
                    onClick = { viewMode = CalendarViewMode.MONTHLY },
                    label = pStrings.calendarMonthly,
                    modifier = Modifier.testTag("calendar_mode_monthly")
                )
            }

            Button(
                onClick = { onAddEvent(anchorDate) },
                shape = RoundedCornerShape(StudioRadius.md),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("btn_add_calendar_task")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(pStrings.addCalendarTask, maxLines = 1)
            }
        }

        // Date navigation header + Week/Month Grid
        StudioCard(contentPadding = PaddingValues(StudioSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    anchorDate = when (viewMode) {
                        CalendarViewMode.DAILY -> PlannerDateUtils.addDays(anchorDate, -1)
                        CalendarViewMode.WEEKLY -> PlannerDateUtils.addDays(anchorDate, -7)
                        CalendarViewMode.MONTHLY -> PlannerDateUtils.addDays(PlannerDateUtils.startOfMonthMillis(anchorDate), -1)
                    }
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = pStrings.calendarPrev)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (viewMode) {
                            CalendarViewMode.DAILY -> PlannerDateUtils.formatMediumDate(anchorDate)
                            CalendarViewMode.WEEKLY -> "${PlannerDateUtils.formatShortDate(windowStart)} - ${PlannerDateUtils.formatShortDate(windowEnd)}"
                            CalendarViewMode.MONTHLY -> PlannerDateUtils.formatMonthYear(anchorDate)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    TextButton(
                        onClick = { anchorDate = PlannerDateUtils.startOfDayMillis(System.currentTimeMillis()) },
                        modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                    ) {
                        Text(pStrings.calendarToday, style = MaterialTheme.typography.labelSmall)
                    }
                }

                IconButton(onClick = {
                    anchorDate = when (viewMode) {
                        CalendarViewMode.DAILY -> PlannerDateUtils.addDays(anchorDate, 1)
                        CalendarViewMode.WEEKLY -> PlannerDateUtils.addDays(anchorDate, 7)
                        CalendarViewMode.MONTHLY -> PlannerDateUtils.addDays(PlannerDateUtils.endOfMonthMillis(anchorDate), 1)
                    }
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = pStrings.calendarNext)
                }
            }

            if (viewMode == CalendarViewMode.WEEKLY) {
                Spacer(modifier = Modifier.height(StudioSpacing.sm))
                val weekDays = PlannerDateUtils.daysInWeek(anchorDate)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    weekDays.forEach { dayMillis ->
                        val dayEnd = PlannerDateUtils.endOfDayMillis(dayMillis)
                        val count = filteredEvents.count { it.scheduledDate in dayMillis..dayEnd }
                        val isSelected = PlannerDateUtils.startOfDayMillis(anchorDate) == dayMillis
                        Surface(
                            shape = RoundedCornerShape(StudioRadius.sm),
                            color = if (isSelected) colors.primary.copy(alpha = 0.16f) else colors.surfaceInput,
                            border = BorderStroke(
                                StudioBorders.hairline,
                                if (isSelected) colors.primary else colors.borderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    anchorDate = dayMillis
                                    viewMode = CalendarViewMode.DAILY
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = PlannerDateUtils.dayNumber(dayMillis).toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSelected) colors.primary else colors.textPrimary
                                )
                                if (count > 0) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(colors.cyan)
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (viewMode == CalendarViewMode.MONTHLY) {
                Spacer(modifier = Modifier.height(StudioSpacing.sm))
                val monthDays = PlannerDateUtils.daysInMonth(anchorDate)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    monthDays.forEach { dayMillis ->
                        val dayEnd = PlannerDateUtils.endOfDayMillis(dayMillis)
                        val dayCount = filteredEvents.count { it.scheduledDate in dayMillis..dayEnd }
                        val isSelected = PlannerDateUtils.startOfDayMillis(anchorDate) == dayMillis
                        Surface(
                            shape = RoundedCornerShape(StudioRadius.sm),
                            color = when {
                                isSelected -> colors.primary.copy(alpha = 0.2f)
                                dayCount > 0 -> colors.cyan.copy(alpha = 0.12f)
                                else -> colors.surfaceInput
                            },
                            border = BorderStroke(
                                StudioBorders.hairline,
                                if (isSelected) colors.primary else colors.borderSubtle
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    anchorDate = dayMillis
                                    viewMode = CalendarViewMode.DAILY
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = PlannerDateUtils.dayNumber(dayMillis).toString(),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) colors.primary else colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                if (dayCount > 0) {
                                    Text(
                                        text = "($dayCount)",
                                        fontSize = 10.sp,
                                        color = colors.cyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Filters (Platform, Status, Priority, Category)
        StudioCard(contentPadding = PaddingValues(StudioSpacing.md)) {
            Text(
                text = "${pStrings.filterPlatform} • ${pStrings.filterStatus} • ${pStrings.filterPriority} • ${pStrings.filterCategory}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.height(StudioSpacing.xs))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)
            ) {
                listOf("All").plus(availablePlatforms).distinct().forEach { plat ->
                    StudioFilterChip(
                        selected = platformFilter == plat,
                        onClick = { platformFilter = plat },
                        label = if (plat == "All") strings.allLabel else plat
                    )
                }
            }
            Spacer(modifier = Modifier.height(StudioSpacing.xs))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)
            ) {
                listOf("All").plus(PlannerConstants.STATUSES).forEach { st ->
                    StudioFilterChip(
                        selected = statusFilter == st,
                        onClick = { statusFilter = st },
                        label = if (st == "All") strings.allLabel else pStrings.statusLabel(st)
                    )
                }
            }
            Spacer(modifier = Modifier.height(StudioSpacing.xs))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(StudioSpacing.xs)
            ) {
                listOf("All").plus(PlannerConstants.PRIORITIES).forEach { pr ->
                    StudioFilterChip(
                        selected = priorityFilter == pr,
                        onClick = { priorityFilter = pr },
                        label = if (pr == "All") strings.allLabel else pStrings.priorityLabel(pr),
                        selectedTint = colors.warning
                    )
                }
                categories.forEach { cat ->
                    StudioFilterChip(
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = cat },
                        label = if (cat == "All") strings.allLabel else cat,
                        selectedTint = colors.violet
                    )
                }
            }
        }

        // Scheduled & Overdue Events List
        if (visibleEvents.isEmpty()) {
            StudioEmptyState(
                icon = Icons.Rounded.CalendarMonth,
                title = pStrings.calendarEmptyTitle,
                subtitle = pStrings.calendarEmptySubtitle,
                actionLabel = pStrings.addCalendarTask,
                onActionClick = { onAddEvent(anchorDate) }
            )
        } else {
            visibleEvents.forEach { event ->
                val effStatus = PlannerDateUtils.effectiveCalendarStatus(event, now)
                val isOverdue = effStatus == "Overdue"
                val statusColor = when (effStatus) {
                    "Published" -> colors.success
                    "Overdue" -> colors.error
                    "Scheduled" -> colors.cyan
                    "Ready" -> colors.primary
                    else -> colors.warning
                }

                StudioCard(
                    modifier = Modifier.testTag("calendar_event_card_${event.id}"),
                    borderColor = if (isOverdue) colors.error.copy(alpha = 0.6f) else colors.border
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = event.videoName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (event.topic.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${event.topic} • ${event.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                        Row {
                            IconButton(onClick = { onEditEvent(event) }) {
                                Icon(Icons.Rounded.Edit, contentDescription = strings.edit, tint = colors.primary)
                            }
                            IconButton(onClick = { onDeleteEvent(event) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = colors.error)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.xs))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StudioBadge(text = event.platform, color = colors.primary)
                        StudioBadge(text = pStrings.taskTypeLabel(event.taskType), color = colors.violet)
                        StudioBadge(text = pStrings.statusLabel(effStatus), color = statusColor)
                        StudioBadge(text = pStrings.priorityLabel(event.priority), color = colors.warning)
                    }

                    Spacer(modifier = Modifier.height(StudioSpacing.xs))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isOverdue) Icons.Rounded.WarningAmber else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isOverdue) colors.error else colors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${PlannerDateUtils.formatMediumDate(event.scheduledDate)} • ${event.scheduledTime}" +
                                if (isOverdue) " — ${pStrings.calendarOverdueWarning}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOverdue) colors.error else colors.textSecondary
                        )
                    }

                    if (event.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = event.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (effStatus != "Published") {
                        Spacer(modifier = Modifier.height(StudioSpacing.sm))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
                        ) {
                            OutlinedButton(
                                onClick = { onRescheduleEvent(event) },
                                shape = RoundedCornerShape(StudioRadius.sm),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(pStrings.rescheduleAction, maxLines = 1)
                            }
                            Button(
                                onClick = { onConfirmPublished(event) },
                                shape = RoundedCornerShape(StudioRadius.sm),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(pStrings.markPublishedAction, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}
