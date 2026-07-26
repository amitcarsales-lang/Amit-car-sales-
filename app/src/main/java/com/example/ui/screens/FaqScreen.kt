package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomerQuestion
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun FaqScreen(
    viewModel: AmitViewModel,
    onBackClick: () -> Unit
) {
    val questions by viewModel.allQuestions.collectAsState()
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "CNG", "Automatic", "ADAS", "General", "Financing", "Warranty", "Service")
    val context = LocalContext.current

    val filteredList = if (selectedCategory == "All") questions else questions.filter { it.category.equals(selectedCategory, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Customer Questions & Quick Answers",
            subtitle = "Instant, authoritative showroom answers for sales closure",
            onBackClick = onBackClick
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { cat ->
                val isSelected = selectedCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = AutoRed,
                        selectedLabelColor = Color.White,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filteredList.isEmpty()) {
                item { Text("No questions found in this category.", color = AutoTextGrey, modifier = Modifier.padding(20.dp)) }
            }
            items(filteredList, key = { it.id }) { q ->
                FaqAccordionCard(q = q, onShare = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "AMIT CAR SALES - ${q.question}")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "❓ Customer Question: ${q.question}\n\n💡 AMIT CAR SALES Expert Answer:\n${q.answer}\n\nKey Talking Point: ${q.keyTalkingPoint}\n\nContact AMIT CAR SALES for any automotive inquiries today!"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Answer"))
                })
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun FaqAccordionCard(q: CustomerQuestion, onShare: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    AutoCard(onClick = { expanded = !expanded }) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                Text("Q.", fontWeight = FontWeight.ExtraBold, color = AutoRed, fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                Column {
                    Text(q.question, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BadgePill(text = q.category.uppercase(), color = AutoRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(q.carModel, fontSize = 12.sp, color = AutoGold, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = AutoRed
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "💡 Authoritative Showroom Answer:",
                    style = MaterialTheme.typography.labelSmall,
                    color = AutoTextGrey,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = q.answer,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = AutoGold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Text("🎯", fontSize = 14.sp, modifier = Modifier.padding(end = 6.dp))
                        Column {
                            Text("Key Showroom Talking Point:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = AutoRed)
                            Text(q.keyTalkingPoint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = onShare, modifier = Modifier.align(Alignment.End)) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = AutoRed)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Answer with Customer", color = AutoRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
