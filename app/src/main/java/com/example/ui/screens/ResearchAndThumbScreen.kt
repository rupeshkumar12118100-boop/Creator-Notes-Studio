package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ResearchEntity
import com.example.data.local.entity.ThumbnailPlanEntity
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioFilterChip
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.StudioBorders
import com.example.ui.theme.StudioRadius
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun ResearchAndThumbScreen(
    viewModel: CreatorViewModel,
    showAddDialogInitially: Boolean = false,
    onDismissAddDialog: () -> Unit = {}
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val researchList by viewModel.allResearch.collectAsState()
    val thumbList by viewModel.allThumbnails.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Research, 1: Thumbnails

    var isAddingResearch by remember { mutableStateOf(false) }
    var isAddingThumb by remember { mutableStateOf(false) }
    var researchToEdit by remember { mutableStateOf<ResearchEntity?>(null) }
    var thumbToEdit by remember { mutableStateOf<ThumbnailPlanEntity?>(null) }
    var itemToDeleteResearch by remember { mutableStateOf<ResearchEntity?>(null) }
    var itemToDeleteThumb by remember { mutableStateOf<ThumbnailPlanEntity?>(null) }

    LaunchedEffect(showAddDialogInitially) {
        if (showAddDialogInitially) {
            if (selectedTab == 0) isAddingResearch = true else isAddingThumb = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("research_thumb_screen")
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = colors.background,
            contentColor = colors.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = colors.primary
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Text(
                        text = strings.tabResearchCount(researchList.size),
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium
                    )
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Text(
                        text = strings.tabThumbnailsCount(thumbList.size),
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium
                    )
                }
            )
        }

        if (selectedTab == 0) {
            if (researchList.isEmpty()) {
                StudioEmptyState(
                    icon = Icons.Rounded.Psychology,
                    title = strings.noResearchTitle,
                    subtitle = strings.researchEmptySubtitle,
                    actionLabel = strings.addResearchAction,
                    onActionClick = { isAddingResearch = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(StudioSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    items(researchList, key = { it.id }) { item ->
                        StudioCard(onClick = { researchToEdit = item }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudioBadge(text = item.creatorName, color = colors.primary)
                                Row {
                                    IconButton(onClick = { researchToEdit = item }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = strings.edit,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { itemToDeleteResearch = item }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = strings.delete,
                                            tint = colors.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(StudioSpacing.xs))
                            Text(
                                text = item.videoTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )

                            if (item.whatILearned.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = colors.warning,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${strings.whatILearnedLabel}: ${item.whatILearned}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }

                            if (item.strongPoints.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.success,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${strings.strengthsPrefix} ${item.strongPoints}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.success
                                    )
                                }
                            }

                            if (item.opportunities.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RocketLaunch,
                                        contentDescription = null,
                                        tint = colors.cyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${strings.opportunityPrefix} ${item.opportunities}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.cyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (thumbList.isEmpty()) {
                StudioEmptyState(
                    icon = Icons.Rounded.Image,
                    title = strings.noThumbsTitle,
                    subtitle = strings.thumbsEmptySubtitle,
                    actionLabel = strings.newThumbPlanAction,
                    onActionClick = { isAddingThumb = true }
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(StudioSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(StudioSpacing.md)
                ) {
                    items(thumbList, key = { it.id }) { item ->
                        StudioCard(onClick = { thumbToEdit = item }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StudioBadge(
                                    text = strings.statusBadgeLabel(item.designStatus),
                                    color = if (item.designStatus.equals("Ready", true)) colors.success else colors.violet
                                )
                                Row {
                                    IconButton(onClick = { thumbToEdit = item }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = strings.edit,
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { itemToDeleteThumb = item }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = strings.delete,
                                            tint = colors.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(StudioSpacing.xs))

                            Text(
                                text = item.videoTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Surface(
                                shape = RoundedCornerShape(StudioRadius.sm),
                                color = colors.surfaceInput,
                                border = BorderStroke(StudioBorders.hairline, colors.borderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${strings.thumbnailTextPrefix} \"${item.thumbnailText}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.error,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            if (item.designConcept.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "${strings.conceptPrefix} ${item.designConcept}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }

                            if (item.colorCombination.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = null,
                                        tint = colors.cyan,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${strings.colorsPrefix} ${item.colorCombination}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.cyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isAddingResearch || researchToEdit != null) {
        val current = researchToEdit
        ResearchEditDialog(
            research = current,
            onDismiss = {
                isAddingResearch = false
                researchToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveResearch(toSave)
                isAddingResearch = false
                researchToEdit = null
                onDismissAddDialog()
            }
        )
    }

    if (isAddingThumb || thumbToEdit != null) {
        ThumbnailEditDialog(
            plan = thumbToEdit,
            onDismiss = {
                isAddingThumb = false
                thumbToEdit = null
                onDismissAddDialog()
            },
            onSave = { toSave ->
                viewModel.saveThumbnailPlan(toSave)
                isAddingThumb = false
                thumbToEdit = null
                onDismissAddDialog()
            }
        )
    }

    itemToDeleteResearch?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDeleteResearch = null },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.deleteResearchTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteResearchConfirmMessage(item.videoTitle)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteResearch(item)
                        itemToDeleteResearch = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDeleteResearch = null }) { Text(strings.cancel) }
            }
        )
    }

    itemToDeleteThumb?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDeleteThumb = null },
            containerColor = colors.surfaceElevated,
            title = { Text(strings.deleteThumbnailTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.deleteThumbnailConfirmMessage(item.videoTitle)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteThumbnailPlan(item)
                        itemToDeleteThumb = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDeleteThumb = null }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun ResearchEditDialog(
    research: ResearchEntity?,
    onDismiss: () -> Unit,
    onSave: (ResearchEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var creatorName by remember { mutableStateOf(research?.creatorName ?: "") }
    var videoTitle by remember { mutableStateOf(research?.videoTitle ?: "") }
    var whatILearned by remember { mutableStateOf(research?.whatILearned ?: "") }
    var strongPoints by remember { mutableStateOf(research?.strongPoints ?: "") }
    var opportunities by remember { mutableStateOf(research?.opportunities ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(if (research == null) strings.addResearchAction else strings.editResearchTitle, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = creatorName,
                        onValueChange = { creatorName = it },
                        label = { Text(strings.creatorChannelLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = videoTitle,
                        onValueChange = { videoTitle = it },
                        label = { Text(strings.videoTopicLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = whatILearned,
                        onValueChange = { whatILearned = it },
                        label = { Text(strings.whatILearnedLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth().height(90.dp)
                    )
                }
                item {
                    OutlinedTextField(
                        value = strongPoints,
                        onValueChange = { strongPoints = it },
                        label = { Text(strings.strongPointsLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = opportunities,
                        onValueChange = { opportunities = it },
                        label = { Text(strings.newOpportunityLabel) },
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(StudioRadius.md),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (creatorName.isNotBlank() && videoTitle.isNotBlank()) {
                        val toSave = research?.copy(
                            creatorName = creatorName.trim(),
                            videoTitle = videoTitle.trim(),
                            whatILearned = whatILearned,
                            strongPoints = strongPoints,
                            opportunities = opportunities
                        ) ?: ResearchEntity(
                            creatorName = creatorName.trim(),
                            videoTitle = videoTitle.trim(),
                            whatILearned = whatILearned,
                            strongPoints = strongPoints,
                            opportunities = opportunities
                        )
                        onSave(toSave)
                    }
                },
                enabled = creatorName.isNotBlank() && videoTitle.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun ThumbnailEditDialog(
    plan: ThumbnailPlanEntity?,
    onDismiss: () -> Unit,
    onSave: (ThumbnailPlanEntity) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    var title by remember { mutableStateOf(plan?.videoTitle ?: "") }
    var text by remember { mutableStateOf(plan?.thumbnailText ?: "") }
    var concept by remember { mutableStateOf(plan?.designConcept ?: "") }
    var colorScheme by remember { mutableStateOf(plan?.colorCombination ?: "") }
    var status by remember { mutableStateOf(plan?.designStatus ?: "Concept") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        title = { Text(if (plan == null) strings.newThumbPlanAction else strings.editThumbnailTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.videoTitleLabel) },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(strings.thumbBoldTextLabel) },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = concept,
                    onValueChange = { concept = it },
                    label = { Text(strings.designConceptLabel) },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth().height(80.dp)
                )
                OutlinedTextField(
                    value = colorScheme,
                    onValueChange = { colorScheme = it },
                    label = { Text(strings.colorComboLabel) },
                    colors = studioTextFieldColors(),
                    shape = RoundedCornerShape(StudioRadius.md),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(StudioSpacing.sm)) {
                    listOf("Concept", "In Progress", "Ready").forEach { st ->
                        StudioFilterChip(
                            selected = status.equals(st, true),
                            onClick = { status = st },
                            label = strings.statusBadgeLabel(st),
                            selectedTint = if (st == "Ready") colors.success else colors.violet
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val toSave = plan?.copy(
                            videoTitle = title.trim(),
                            thumbnailText = text,
                            designConcept = concept,
                            colorCombination = colorScheme,
                            designStatus = status
                        ) ?: ThumbnailPlanEntity(
                            videoTitle = title.trim(),
                            thumbnailText = text,
                            designConcept = concept,
                            colorCombination = colorScheme,
                            designStatus = status
                        )
                        onSave(toSave)
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(StudioRadius.sm),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) { Text(strings.cancel) }
        }
    )
}
