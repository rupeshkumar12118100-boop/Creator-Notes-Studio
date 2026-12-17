package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.StudioBadge
import com.example.ui.components.StudioCard
import com.example.ui.components.StudioEmptyState
import com.example.ui.components.StudioSearchField
import com.example.ui.theme.StudioSpacing
import com.example.ui.theme.StudioTheme
import com.example.ui.viewmodel.CreatorViewModel

@Composable
fun GlobalSearchScreen(
    viewModel: CreatorViewModel,
    onNavigate: (String) -> Unit
) {
    val colors = StudioTheme.colors
    val strings = StudioTheme.strings
    val query by viewModel.searchQuery.collectAsState()
    val results by viewModel.searchResults.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("global_search_screen")
    ) {
        StudioSearchField(
            value = query,
            onValueChange = { viewModel.setSearchQuery(it) },
            placeholder = strings.globalSearchPlaceholder,
            modifier = Modifier.padding(StudioSpacing.lg)
        )

        if (query.isBlank()) {
            StudioEmptyState(
                icon = Icons.Rounded.Search,
                title = strings.globalSearchEmptyTitle,
                subtitle = strings.globalSearchEmptySubtitle
            )
        } else if (results.totalCount == 0) {
            StudioEmptyState(
                icon = Icons.Rounded.SearchOff,
                title = strings.noResultsFoundTitle,
                subtitle = strings.globalSearchNoResultsSubtitle(query)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = StudioSpacing.lg, vertical = StudioSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(StudioSpacing.sm)
            ) {
                item(key = "header_count") {
                    Text(
                        text = strings.globalSearchFoundHeader(results.totalCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(results.notes, key = { "note_${it.id}" }) { note ->
                    SearchItemCard(
                        category = strings.searchCategoryNote(note.folder),
                        title = note.title,
                        subtitle = note.content,
                        badgeColor = colors.primary,
                        onClick = { onNavigate("notes") }
                    )
                }

                items(results.ideas, key = { "idea_${it.id}" }) { idea ->
                    SearchItemCard(
                        category = strings.searchCategoryIdea,
                        title = idea.title,
                        subtitle = idea.description,
                        badgeColor = colors.secondary,
                        onClick = { onNavigate("ideas") }
                    )
                }

                items(results.titles, key = { "title_${it.id}" }) { titleItem ->
                    SearchItemCard(
                        category = strings.searchCategoryTitle,
                        title = titleItem.videoTitle,
                        subtitle = titleItem.description,
                        badgeColor = colors.cyan,
                        onClick = { onNavigate("titles") }
                    )
                }

                items(results.scripts, key = { "script_${it.id}" }) { script ->
                    SearchItemCard(
                        category = strings.searchCategoryScript,
                        title = script.videoTitle,
                        subtitle = script.hook,
                        badgeColor = colors.violet,
                        onClick = { onNavigate("scripts") }
                    )
                }

                items(results.projects, key = { "project_${it.id}" }) { project ->
                    SearchItemCard(
                        category = strings.searchCategoryProject(project.currentStage),
                        title = project.title,
                        subtitle = "${project.platform} • ${project.notes}",
                        badgeColor = colors.success,
                        onClick = { onNavigate("production") }
                    )
                }

                items(results.research, key = { "research_${it.id}" }) { item ->
                    SearchItemCard(
                        category = strings.searchCategoryResearch(item.creatorName),
                        title = item.videoTitle,
                        subtitle = item.whatILearned,
                        badgeColor = colors.info,
                        onClick = { onNavigate("research") }
                    )
                }

                items(results.thumbnails, key = { "thumb_${it.id}" }) { thumb ->
                    SearchItemCard(
                        category = strings.searchCategoryThumbnail,
                        title = thumb.videoTitle,
                        subtitle = thumb.thumbnailText,
                        badgeColor = colors.warning,
                        onClick = { onNavigate("research") }
                    )
                }

                items(results.tasks, key = { "task_${it.id}" }) { task ->
                    SearchItemCard(
                        category = strings.searchCategoryTask(task.category),
                        title = task.title,
                        subtitle = task.description,
                        badgeColor = if (task.isCompleted) colors.success else colors.error,
                        onClick = { onNavigate("tasks") }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchItemCard(
    category: String,
    title: String,
    subtitle: String,
    badgeColor: Color,
    onClick: () -> Unit
) {
    val colors = StudioTheme.colors
    StudioCard(
        onClick = onClick,
        contentPadding = PaddingValues(StudioSpacing.md)
    ) {
        StudioBadge(text = category, color = badgeColor)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
        if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
