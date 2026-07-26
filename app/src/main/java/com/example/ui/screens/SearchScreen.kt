package com.example.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: AmitViewModel,
    initialQuery: String = "",
    onNavigateToCarDetails: (String) -> Unit,
    onNavigateToVariant: (String) -> Unit
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()

    val keywords = listOf("ADAS", "Sunroof", "CNG", "Diesel", "Automatic", "Turbo", "Boot Space", "7 Seater", "Wireless Charging")

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotEmpty()) {
            viewModel.setSearchQuery(initialQuery)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Global Search",
            subtitle = "Search showroom models, variants, offers & specs"
        )

        // Search Box Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("🔍 Search 'Creta Diesel', 'Sunroof', 'CNG'...", color = AutoTextGrey, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = AutoRed) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = AutoTextGrey)
                                }
                            }
                            // Optional voice search icon
                            IconButton(onClick = { /* Optional future feature */ }) {
                                Icon(Icons.Default.Mic, contentDescription = "Voice Search", tint = AutoRed)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AutoRed,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text("Suggested Keywords:", style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(keywords) { kw ->
                        Surface(
                            color = if (searchQuery.equals(kw, ignoreCase = true)) AutoRed else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { viewModel.setSearchQuery(kw) }
                        ) {
                            Text(
                                text = kw,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (searchQuery.equals(kw, ignoreCase = true)) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Search Results Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (searchQuery.isBlank()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("⚡", fontSize = 54.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Instant Showroom Knowledge Engine",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Type or tap a keyword above to search models, variants, EMI offers, and FAQ specifications.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AutoTextGrey,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                }
            } else if (searchResults.models.isEmpty() && searchResults.variants.isEmpty() && searchResults.offers.isEmpty() && searchResults.questions.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔍", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No results found for '$searchQuery'",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            } else {
                // Models Section
                if (searchResults.models.isNotEmpty()) {
                    item {
                        Text(
                            text = "🚗 CAR MODELS (${searchResults.models.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AutoRed
                        )
                    }
                    items(searchResults.models, key = { "mod_" + it.id }) { car ->
                        CarModelCard(car = car, onClick = { onNavigateToCarDetails(car.id) })
                    }
                }

                // Variants Section
                if (searchResults.variants.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "📋 VARIANTS (${searchResults.variants.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AutoRed
                        )
                    }
                    items(searchResults.variants, key = { "var_" + it.id }) { variant ->
                        AutoCard(onClick = { onNavigateToVariant(variant.id) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = variant.modelId.uppercase() + " " + variant.name,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        BadgePill(text = variant.fuel.split("/").first().trim(), color = AutoRed)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = variant.keyFeatures,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                                Text(
                                    text = variant.price,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AutoGold
                                )
                            }
                        }
                    }
                }

                // Offers Section
                if (searchResults.offers.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "💰 MONTHLY OFFERS (${searchResults.offers.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AutoRed
                        )
                    }
                    items(searchResults.offers, key = { "off_" + it.id }) { offer ->
                        AutoCard(onClick = { onNavigateToCarDetails(offer.carModelName.lowercase()) }) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    BadgePill(text = offer.category, color = AutoRed)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(offer.carModelName + " - " + offer.amount, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AutoGold)
                                    Text(offer.details, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                // FAQs Section
                if (searchResults.questions.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "❓ QUICK SHOWROOM ANSWERS (${searchResults.questions.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = AutoRed
                        )
                    }
                    items(searchResults.questions, key = { "faq_" + it.id }) { faq ->
                        AutoCard {
                            Row(verticalAlignment = Alignment.Top) {
                                Text("Q.", fontWeight = FontWeight.ExtraBold, color = AutoRed, fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                                Column {
                                    Text(faq.question, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(faq.answer, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
