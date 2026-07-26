package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun VariantDetailsScreen(
    variantId: String,
    viewModel: AmitViewModel,
    onBackClick: () -> Unit
) {
    val variantState by viewModel.getVariantById(variantId).collectAsState(initial = null)
    val context = LocalContext.current

    if (variantState == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AutoRed)
        }
        return
    }

    val variant = variantState!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Variant: ${variant.name}",
            subtitle = "Price: ${variant.price} • ${variant.fuel}",
            onBackClick = onBackClick
        ) {
            IconButton(onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Hyundai ${variant.name} Variant Details")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "🚗 AMIT CAR SALES Assistant:\nCheck out the Hyundai Variant '${variant.name}'!\n\nPrice: ${variant.price}\nEngine: ${variant.engine}\nTransmission: ${variant.transmission}\n\nWhat's Extra: ${variant.whatsExtra}\n\nKey Features: ${variant.keyFeatures}\n\nContact AMIT CAR SALES for instant booking & offers!"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Variant Info"))
            }) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = AutoRed)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Price & Specs Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AutoRed.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = variant.name,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = variant.engine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AutoTextGrey
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = variant.price,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AutoGold
                                )
                                BadgePill(text = variant.transmission, color = AutoRed)
                            }
                        }
                    }
                }
            }

            // "What's Extra?" Highlight Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = AutoRed.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, AutoRed, RoundedCornerShape(20.dp))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Stars, contentDescription = null, tint = AutoGold, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "WHAT'S EXTRA?",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AutoRed
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Compared to previous variant:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = variant.whatsExtra,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Exterior
            item {
                FeatureCategoryCard(
                    title = "Exterior Features",
                    icon = Icons.Default.BrightnessHigh,
                    items = variant.exteriorFeatures.split(",").map { it.trim() }
                )
            }

            // Interior
            item {
                FeatureCategoryCard(
                    title = "Interior Features",
                    icon = Icons.Default.Chair,
                    items = variant.interiorFeatures.split(",").map { it.trim() }
                )
            }

            // Comfort
            item {
                FeatureCategoryCard(
                    title = "Comfort & Convenience",
                    icon = Icons.Default.AcUnit,
                    items = variant.comfortFeatures.split(",").map { it.trim() }
                )
            }

            // Safety
            item {
                FeatureCategoryCard(
                    title = "Safety & Security",
                    icon = Icons.Default.Security,
                    items = variant.safetyFeatures.split(",").map { it.trim() }
                )
            }

            // Technology
            item {
                FeatureCategoryCard(
                    title = "Technology & Infotainment",
                    icon = Icons.Default.Memory,
                    items = variant.techFeatures.split(",").map { it.trim() }
                )
            }

            item {
                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Hyundai ${variant.name} Variant Details")
                            putExtra(Intent.EXTRA_TEXT, "🚗 AMIT CAR SALES:\nVariant '${variant.name}' (${variant.price})\nWhat's Extra: ${variant.whatsExtra}\nKey Specs: ${variant.keyFeatures}\nContact us today!")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Variant"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AutoRed),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Variant Feature Sheet", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
