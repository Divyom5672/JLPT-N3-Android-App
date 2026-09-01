package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Category
import com.example.data.model.FlashcardEntity
import com.example.data.seed.InitialData
import com.example.ui.components.AddCardBottomSheet
import com.example.ui.components.SwipeableCardDeck
import com.example.ui.viewmodel.FlashcardUiState
import com.example.ui.viewmodel.FlashcardViewModel

@Composable
fun SectionDetailScreen(
    category: Category,
    state: FlashcardUiState,
    viewModel: FlashcardViewModel,
    onBackToCategories: () -> Unit,
    modifier: Modifier = Modifier
) {
    var viewMode by remember { mutableStateOf("List") } // "List" or "Flashcards"
    var showAddDialog by remember { mutableStateOf(false) }

    // Filter cards for this category
    val isVocab = category.sectionType == "vocab" || category.id.startsWith("v_") || category.id == "custom_vocab"

    val cards = when (category.id) {
        "custom_kanji" -> state.allCards.filter { it.categoryId == "custom_kanji" || (it.isCustom && !it.categoryId.startsWith("v_") && it.categoryId != "custom_vocab") }
        "custom_vocab" -> state.allCards.filter { it.categoryId == "custom_vocab" || (it.isCustom && (it.categoryId.startsWith("v_") || it.categoryId == "custom_vocab")) }
        "custom" -> state.allCards.filter { it.isCustom || it.categoryId == "custom" }
        else -> state.allCards.filter { it.categoryId == category.id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // Deep Navy Background
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBackToCategories,
                    modifier = Modifier.testTag("section_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFFE2B670)
                    )
                }

                val breadcrumb = when (category.id) {
                    "custom_kanji" -> "漢字 Kanji · あなたの漢字 (Your Kanji)"
                    "custom_vocab" -> "単語 Vocab · あなたの単語 (Your Vocab)"
                    else -> "${if (isVocab) "単語 Vocab" else "漢字 Kanji"} · 第${category.weekNumber}週 / ${category.jpName} (${category.enName})"
                }

                Text(
                    text = breadcrumb,
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Hero Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Japanese Category Title
                Text(
                    text = category.jpName,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFFE2B670), // Warm Gold
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(2.dp))

                // English Title
                Text(
                    text = category.enName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFFF8FAFC),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Item count caption
                Text(
                    text = "${cards.size} words in this set",
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Control Toggle Bar (List | Flashcards | + Button)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Pill toggle container
                    Surface(
                        color = Color(0xFF1E293B),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            // List Button
                            Button(
                                onClick = { viewMode = "List" },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (viewMode == "List") Color(0xFFC0392B) else Color.Transparent,
                                    contentColor = Color.White
                                ),
                                elevation = null,
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("toggle_list_mode")
                            ) {
                                Text(
                                    text = "List",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Flashcards Button
                            Button(
                                onClick = {
                                    viewModel.selectCategory(category.id)
                                    viewModel.randomizeDeck()
                                    viewMode = "Flashcards"
                                },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (viewMode == "Flashcards") Color(0xFFC0392B) else Color.Transparent,
                                    contentColor = Color.White
                                ),
                                elevation = null,
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("toggle_flashcards_mode")
                            ) {
                                Text(
                                    text = "Flashcards",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Add Custom Word Button "+"
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1E293B))
                            .border(1.5.dp, Color(0xFFE2B670), CircleShape)
                            .testTag("add_custom_word_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Custom Word",
                            tint = Color(0xFFE2B670)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Main Content Body (List or Flashcards)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (viewMode == "List") {
                    // Cream/Paper List Container matching Image 3
                    Surface(
                        color = Color(0xFFFBF8EE), // Warm Off-White / Cream Paper
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (cards.isEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize().padding(32.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "No words in this set yet.",
                                        color = Color(0xFF7A7060),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { showAddDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B))
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add First Kanji")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                // Fixed Column Header Bar
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "WORD",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = Color(0xFF8C8272),
                                            modifier = Modifier.width(if (isVocab) 110.dp else 76.dp)
                                        )

                                        if (!isVocab) {
                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text(
                                                text = "READING",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp,
                                                color = Color(0xFF8C8272),
                                                modifier = Modifier.width(84.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text(
                                            text = "ENGLISH MEANING",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = Color(0xFF8C8272),
                                            modifier = Modifier.weight(1f)
                                        )

                                        Spacer(modifier = Modifier.width(6.dp))

                                        Text(
                                            text = "#",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF8C8272),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(48.dp)
                                        )
                                    }

                                    HorizontalDivider(
                                        color = Color(0xFFE2DAC8),
                                        thickness = 1.5.dp,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }

                                itemsIndexed(cards, key = { _, card -> card.id }) { index, card ->
                                    WordListItemRow(
                                        indexNumber = String.format("%02d", index + 1),
                                        card = card,
                                        showReading = !isVocab,
                                        onToggleBookmark = { viewModel.toggleBookmark(card) }
                                    )

                                    if (index < cards.size - 1) {
                                        HorizontalDivider(
                                            color = Color(0xFFEBE5D5),
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Flashcards Swipeable Deck View
                    StudyDeckScreen(
                        state = state,
                        viewModel = viewModel,
                        onGoBack = onBackToCategories
                    )
                }
            }
        }

        // Add Custom Card BottomSheet / Dialog
        if (showAddDialog) {
            AddCardBottomSheet(
                categories = InitialData.CATEGORIES,
                initialCategoryId = category.id,
                onDismiss = { showAddDialog = false },
                onAddCard = { kanji, hiragana, meaning, selectedCatId ->
                    viewModel.addCustomCard(kanji, hiragana, meaning, selectedCatId)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
private fun WordListItemRow(
    indexNumber: String,
    card: FlashcardEntity,
    showReading: Boolean,
    onToggleBookmark: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Japanese Word Column (Fixed width: 110.dp if no reading, 76.dp if with reading)
        val wordColWidth = if (showReading) 76.dp else 110.dp
        Box(
            modifier = Modifier.width(wordColWidth),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = card.kanji,
                fontSize = if (showReading) getWordFontSize(card.kanji) else getVocabWordFontSize(card.kanji),
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = Color(0xFF1E212B),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 2. Reading Column (Only shown for Kanji, removed for Vocabulary)
        if (showReading) {
            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier.width(84.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = card.hiragana,
                    fontSize = getReadingFontSize(card.hiragana),
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC0392B), // Terracotta Red Reading
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 3. English Meaning Column (Flexible width: weight(1f), Starts at exactly same X)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = card.meaning,
                fontSize = getListMeaningFontSize(card.meaning),
                fontWeight = FontWeight.Normal,
                color = Color(0xFF333745),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // 4. Item Number & Bookmark Column (Fixed width: 48.dp, Starts at exactly same X)
        Row(
            modifier = Modifier.width(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = if (card.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (card.isBookmarked) Color(0xFFC0392B) else Color(0xFFB0A696),
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = indexNumber,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF9E9484),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun getVocabWordFontSize(text: String): androidx.compose.ui.unit.TextUnit {
    return when {
        text.length <= 4 -> 19.sp
        text.length <= 7 -> 16.sp
        text.length <= 10 -> 13.5.sp
        else -> 11.5.sp
    }
}

private fun getWordFontSize(text: String): TextUnit {
    return when {
        text.length <= 2 -> 20.sp
        text.length <= 4 -> 16.sp
        text.length <= 6 -> 13.sp
        else -> 11.sp
    }
}

private fun getReadingFontSize(text: String): TextUnit {
    return when {
        text.length <= 4 -> 13.sp
        text.length <= 7 -> 11.5.sp
        text.length <= 10 -> 10.sp
        else -> 8.5.sp
    }
}

private fun getListMeaningFontSize(text: String): TextUnit {
    return when {
        text.length <= 16 -> 13.sp
        text.length <= 24 -> 11.5.sp
        text.length <= 35 -> 10.sp
        text.length <= 48 -> 8.5.sp
        else -> 7.5.sp
    }
}
