package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun CarDetailsScreen(
    modelId: String,
    viewModel: AmitViewModel,
    onBackClick: () -> Unit,
    onNavigateToVariant: (String) -> Unit,
    onNavigateToCompare: () -> Unit,
    onNavigateToTools: (String) -> Unit
) {
    val carModel by viewModel.getModelById(modelId).collectAsState(initial = null)
    val variants by viewModel.getVariantsForModel(modelId).collectAsState(initial = emptyList())
    val engineSpecs by viewModel.getEngineSpecsForModel(modelId).collectAsState(initial = emptyList())
    val colours by viewModel.getColoursForModel(modelId).collectAsState(initial = emptyList())
    val allModels by viewModel.allModels.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabTitles = listOf("Overview", "Variants", "Features", "Engine", "Colours", "Price", "Compare")
    val context = LocalContext.current

    if (carModel == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AutoRed)
        }
        return
    }

    val car = carModel!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = car.name,
            subtitle = "${car.bodyType} • Starting at ${car.startingPrice}",
            onBackClick = onBackClick
        ) {
            IconButton(onClick = {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Hyundai ${car.name} Showroom Details")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "🚗 AMIT CAR SALES Assistant:\nExplore the new Hyundai ${car.name} (${car.bodyType})!\n\nStarting Price: ${car.startingPrice}\nFuel Options: ${car.fuelTypes}\nTransmission: ${car.transmissions}\nSeating: ${car.seatingCapacity}\nBoot Space: ${car.bootSpace}\n\nContact AMIT CAR SALES for ready delivery and best monthly offers!"
                    )
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Car Info"))
            }) {
                Icon(Icons.Default.Share, contentDescription = "Share", tint = AutoRed)
            }
        }

        // Hero Header & Quick Specs Bar
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                ) {
                    Image(
                        painter = painterResource(id = getCarImageResource(car.imageResName)),
                        contentDescription = car.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                    startY = 120f
                                )
                            )
                    )
                    BadgePill(
                        text = "${variants.size} VARIANTS",
                        color = AutoRed,
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                    )
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                        Text(
                            text = car.name,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = Color.White)
                        )
                        Text(
                            text = "Starting Price: ${car.startingPrice}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AutoGold)
                        )
                    }
                }

                // Specs Grid Ribbon
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SpecRibbonItem("Fuel", car.fuelTypes)
                        SpecRibbonItem("Trans", car.transmissions)
                        SpecRibbonItem("Seats", car.seatingCapacity)
                        SpecRibbonItem("Boot", car.bootSpace)
                    }
                }

                // 7 Tabs Bar
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    edgePadding = 16.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = AutoRed,
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = AutoRed,
                                height = 3.dp
                            )
                        }
                    }
                ) {
                    tabTitles.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTabIndex == idx,
                            onClick = { selectedTabIndex = idx },
                            text = {
                                Text(
                                    title,
                                    fontWeight = if (selectedTabIndex == idx) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = if (selectedTabIndex == idx) AutoRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }

            // Tab Content
            item {
                when (selectedTabIndex) {
                    0 -> CarOverviewTab(car = car, onShare = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Hyundai ${car.name} Showroom Details")
                            putExtra(Intent.EXTRA_TEXT, "🚗 AMIT CAR SALES:\nHyundai ${car.name}\n${car.overview}\n\nStarting at ${car.startingPrice}. Contact us for best offers!")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Info"))
                    })
                    1 -> CarVariantsTab(variants = variants, onVariantClick = onNavigateToVariant)
                    2 -> CarFeaturesTabContent(variants = variants, carName = car.name)
                    3 -> CarEngineTabContent(engineSpecs = engineSpecs)
                    4 -> CarColoursTabContent(colours = colours, carName = car.name)
                    5 -> CarPriceTab(car = car, onOpenEmi = { onNavigateToTools("EMI") }, onOpenOnRoad = { onNavigateToTools("OnRoad") })
                    6 -> CarCompareTabContent(car = car, allModels = allModels, onNavigateToCompare = onNavigateToCompare)
                }
            }
        }
    }
}

@Composable
fun SpecRibbonItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
        Text(
            text = value.split(",").first().trim(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun CarOverviewTab(car: CarModel, onShare: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AutoCard {
            Text(
                text = "Commanding Showroom Presence",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = AutoRed
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = car.overview,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        AutoCard {
            Text(
                text = "Key Showroom Selling Points",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            val sellingPoints = listOf(
                "Segment Leading Design & Aerodynamics",
                "Standard 6 Airbags & High Tensile Steel Structure",
                "High Fuel Efficiency across Petrol, Diesel & CNG",
                "Best-in-class Connected Car Technology & Infotainment",
                "Low Cost of Maintenance & 3 Year Unlimited KM Warranty"
            )
            sellingPoints.forEach { point ->
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AutoGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(point, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Button(
            onClick = onShare,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AutoRed),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Share Showroom Brochure & Specs", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CarVariantsTab(variants: List<CarVariant>, onVariantClick: (String) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (variants.isEmpty()) {
            Text("No variant list found for this model.", color = AutoTextGrey)
        } else {
            Text(
                text = "Select any variant for deep-dive comparison and 'What's Extra?' breakdown.",
                style = MaterialTheme.typography.labelSmall,
                color = AutoTextGrey
            )
            variants.forEach { variant ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVariantClick(variant.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = variant.name,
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
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = variant.price,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = AutoGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AutoRed)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CarPriceTab(car: CarModel, onOpenEmi: () -> Unit, onOpenOnRoad: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AutoCard {
            Text(
                text = "On-Road Price Breakdown (Estimate)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ex-Showroom Price", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(car.startingPrice, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("RTO & Registration (~10%)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Est. ₹1.10 Lakh+", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Comprehensive Insurance (~4%)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Est. ₹45,000+", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Estimated On-Road Price", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AutoRed)
                Text("₹12.55 Lakh+", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = AutoGold)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onOpenEmi,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = AutoRed),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("🧮 EMI Calculator", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onOpenOnRoad,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("💵 On-Road Calc", color = AutoRed, fontWeight = FontWeight.Bold)
            }
        }
    }
}
