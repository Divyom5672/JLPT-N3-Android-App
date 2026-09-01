package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FlashcardEntity
import com.example.data.model.FlashcardFilter
import com.example.data.seed.InitialData
import com.example.ui.components.AddCardBottomSheet
import com.example.ui.viewmodel.FlashcardUiState
import com.example.ui.viewmodel.FlashcardViewModel

enum class LibrarySection(val label: String, val jpName: String) {
    ALL("All", "全て"),
    KANJI("Kanji", "漢字"),
    VOCABULARY("Vocabulary", "単語")
}

@Composable
fun LibraryScreen(
    state: FlashcardUiState,
    viewModel: FlashcardViewModel,
    modifier: Modifier = Modifier
) {
    var showAddCardSheet by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableStateOf(LibrarySection.ALL) }
    var activeFilter by remember { mutableStateOf(FlashcardFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    // 1. Filter by Section from the entire database (state.allCards)
    val sectionCards = when (selectedSection) {
        LibrarySection.ALL -> state.allCards
        LibrarySection.KANJI -> state.allCards.filter {
            !it.categoryId.startsWith("v_") && it.categoryId != "custom_vocab"
        }
        LibrarySection.VOCABULARY -> state.allCards.filter {
            it.categoryId.startsWith("v_") || it.categoryId == "custom_vocab"
        }
    }

    // 2. Filter by Learning Status
    val statusCards = when (activeFilter) {
        FlashcardFilter.ALL -> sectionCards
        FlashcardFilter.NEW -> sectionCards.filter { it.status == "NEW" }
        FlashcardFilter.REVIEW -> sectionCards.filter { it.status == "REVIEW" }
        FlashcardFilter.MASTERED -> sectionCards.filter { it.status == "MASTERED" }
        FlashcardFilter.BOOKMARKED -> sectionCards.filter { it.isBookmarked }
    }

    // 3. Filter by Search Query
    val displayedCards = if (searchQuery.isBlank()) {
        statusCards
    } else {
        val q = searchQuery.trim().lowercase()
        statusCards.filter { card ->
            card.kanji.lowercase().contains(q) ||
            card.hiragana.lowercase().contains(q) ||
            card.meaning.lowercase().contains(q)
        }
    }

    val kanjiTotal = state.allCards.count { !it.categoryId.startsWith("v_") && it.categoryId != "custom_vocab" }
    val vocabTotal = state.allCards.count { it.categoryId.startsWith("v_") || it.categoryId == "custom_vocab" }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddCardSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_card_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Flashcard")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search word, kanji or meaning...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("library_search_input")
            )

            // Primary Section Selector Tabs (All, Kanji, Vocabulary)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LibrarySection.entries.forEach { section ->
                        val isSelected = selectedSection == section
                        val count = when (section) {
                            LibrarySection.ALL -> state.allCards.size
                            LibrarySection.KANJI -> kanjiTotal
                            LibrarySection.VOCABULARY -> vocabTotal
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedSection = section }
                                .testTag("section_tab_${section.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${section.jpName} ${section.label}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$count",
                                    fontSize = 11.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            // Secondary Status Filter Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlashcardFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        FlashcardFilter.ALL -> sectionCards.size
                        FlashcardFilter.NEW -> sectionCards.count { it.status == "NEW" }
                        FlashcardFilter.REVIEW -> sectionCards.count { it.status == "REVIEW" }
                        FlashcardFilter.MASTERED -> sectionCards.count { it.status == "MASTERED" }
                        FlashcardFilter.BOOKMARKED -> sectionCards.count { it.isBookmarked }
                    }

                    val label = when (filter) {
                        FlashcardFilter.ALL -> "All ($count)"
                        FlashcardFilter.NEW -> "New ($count)"
                        FlashcardFilter.REVIEW -> "Review ($count)"
                        FlashcardFilter.MASTERED -> "Mastered ($count)"
                        FlashcardFilter.BOOKMARKED -> "Saved ($count)"
                    }

                    FilterChip(
                        selected = activeFilter == filter,
                        onClick = { activeFilter = filter },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            // Results List
            if (displayedCards.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No flashcards match your search filter.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = displayedCards,
                        key = { it.id }
                    ) { card ->
                        LibraryCardItem(
                            card = card,
                            onToggleBookmark = { viewModel.toggleBookmark(card) }
                        )
                    }
                }
            }
        }

        if (showAddCardSheet) {
            AddCardBottomSheet(
                categories = InitialData.CUSTOM_CATEGORIES,
                initialCategoryId = if (selectedSection == LibrarySection.VOCABULARY) "custom_vocab" else "custom_kanji",
                onDismiss = { showAddCardSheet = false },
                onAddCard = { kanji, hiragana, meaning, categoryId ->
                    viewModel.addCustomCard(kanji, hiragana, meaning, categoryId)
                }
            )
        }
    }
}

@Composable
fun LibraryCardItem(
    card: FlashcardEntity,
    onToggleBookmark: () -> Unit
) {
    val category = InitialData.getCategoryById(card.categoryId)
    val isVocab = card.categoryId.startsWith("v_") || card.categoryId == "custom_vocab"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Content
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = card.kanji,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Only show reading badge for Kanji cards; removed for Vocabulary
                    if (!isVocab && card.hiragana.isNotBlank() && card.hiragana != card.kanji) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = card.hiragana,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = card.meaning,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val categoryTag = when (card.categoryId) {
                        "custom_kanji" -> "漢字 · Your Kanji"
                        "custom_vocab" -> "単語 · Your Vocab"
                        else -> if (category != null) {
                            "${if (isVocab) "単語 Vocab" else "漢字 Kanji"} · Week ${category.weekNumber} · ${category.enName}"
                        } else {
                            if (isVocab) "単語 Vocab" else "漢字 Kanji"
                        }
                    }

                    Text(
                        text = categoryTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (card.status == "MASTERED") {
                        Text(
                            text = "• 覚えた (Mastered)",
                            style = MaterialTheme.typography.labelSmall,
                            color = com.example.ui.theme.MasteredText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Right Action Buttons
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (card.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (card.isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
