package com.northfield.quillindex.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.quillindex.R
import com.northfield.quillindex.domain.IndexAndExportEngine
import com.northfield.quillindex.domain.IndexEntryType
import com.northfield.quillindex.domain.IndexedEntityHit
import com.northfield.quillindex.ui.QuillUiState

@Composable
fun IndexScreen(
    state: QuillUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterTypeToggle: (IndexEntryType?) -> Unit,
    onJumpToHit: (IndexedEntityHit) -> Unit,
    onOpenGlossary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeDocId = state.activeDocument?.id
    val scopedHits = remember(state.allIndexHits, state.billing.isPro, activeDocId) {
        if (state.billing.isPro || activeDocId == null) {
            state.allIndexHits
        } else {
            state.allIndexHits.filter { it.documentId == activeDocId }
        }
    }
    val visibleHits = remember(scopedHits, state.indexSearchQuery, state.indexFilterType) {
        IndexAndExportEngine.filterHits(scopedHits, state.indexSearchQuery, state.indexFilterType)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            IndexHeaderBanner(isPro = state.billing.isPro)
        }
        item {
            OutlinedTextField(
                value = state.indexSearchQuery,
                onValueChange = onSearchQueryChange,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.index_search_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_index_search"),
            )
        }
        item {
            IndexFilterBar(
                selectedType = state.indexFilterType,
                onFilterTypeToggle = onFilterTypeToggle,
                onOpenGlossary = onOpenGlossary,
            )
        }
        if (visibleHits.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.index_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            itemsIndexed(visibleHits, key = { _, hit -> hit.id }) { idx, hit ->
                IndexHitCard(idx = idx, hit = hit, onJumpToHit = onJumpToHit)
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun IndexHeaderBanner(isPro: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.index_title),
            style = MaterialTheme.typography.titleLarge,
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isPro) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(if (isPro) R.string.index_scope_pro else R.string.index_scope_free),
                style = MaterialTheme.typography.bodySmall,
                color = if (isPro) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IndexFilterBar(
    selectedType: IndexEntryType?,
    onFilterTypeToggle: (IndexEntryType?) -> Unit,
    onOpenGlossary: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilterChip(
            selected = selectedType == null,
            onClick = { onFilterTypeToggle(null) },
            label = { Text(stringResource(R.string.index_filter_all)) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("chip_index_all"),
        )
        FilterChip(
            selected = selectedType == IndexEntryType.SURNAME,
            onClick = { onFilterTypeToggle(IndexEntryType.SURNAME) },
            label = { Text(stringResource(R.string.index_filter_surname)) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("chip_index_surname"),
        )
        FilterChip(
            selected = selectedType == IndexEntryType.DATE,
            onClick = { onFilterTypeToggle(IndexEntryType.DATE) },
            label = { Text(stringResource(R.string.index_filter_date)) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("chip_index_date"),
        )
        FilterChip(
            selected = selectedType == IndexEntryType.PLACE,
            onClick = { onFilterTypeToggle(IndexEntryType.PLACE) },
            label = { Text(stringResource(R.string.index_filter_place)) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("chip_index_place"),
        )
        OutlinedButton(
            onClick = onOpenGlossary,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_open_glossary"),
        ) {
            Icon(Icons.Rounded.Book, contentDescription = null)
            Text(stringResource(R.string.action_glossary), modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@Composable
private fun IndexHitCard(
    idx: Int,
    hit: IndexedEntityHit,
    onJumpToHit: (IndexedEntityHit) -> Unit,
) {
    Card(
        onClick = { onJumpToHit(hit) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("index_hit_$idx"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = hit.term,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Text(
                    text = hit.lineRef,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Text(
                text = hit.documentTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = hit.snippet, style = MaterialTheme.typography.bodySmall)
        }
    }
}
