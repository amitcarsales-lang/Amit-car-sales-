package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CarModel
import com.example.data.CarVariant
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    viewModel: AmitViewModel,
    onBackClick: (() -> Unit)? = null
) {
    val allModels by viewModel.allModels.collectAsState()
    val allVariants by viewModel.allVariants.collectAsState()

    var compareMode by remember { mutableStateOf(0) } // 0: Models, 1: Variants

    // Model comparison selections
    var leftModelId by remember { mutableStateOf("creta") }
    var rightModelId by remember { mutableStateOf("alcazar") }

    // Variant comparison selections
    var leftVariantId by remember { mutableStateOf("creta_so") }
    var rightVariantId by remember { mutableStateOf("creta_sx") }

    var showLeftDropdown by remember { mutableStateOf(false) }
    var showRightDropdown by remember { mutableStateOf(false) }

    val leftModel = allModels.firstOrNull { it.id == leftModelId } ?: allModels.firstOrNull()
    val rightModel = allModels.firstOrNull { it.id == rightModelId } ?: allModels.lastOrNull()

    val leftVariant = allVariants.firstOrNull { it.id == leftVariantId } ?: allVariants.firstOrNull()
    val rightVariant = allVariants.firstOrNull { it.id == rightVariantId } ?: allVariants.lastOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Compare Cars & Variants",
            subtitle = "Side-by-side showroom specification comparator",
            onBackClick = onBackClick
        )

        // Tab selection: Models vs Variants
        TabRow(
            selectedTabIndex = compareMode,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = AutoRed,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[compareMode]),
                    color = AutoRed,
                    height = 3.dp
                )
            }
        ) {
            Tab(
                selected = compareMode == 0,
                onClick = { compareMode = 0 },
                text = { Text("Compare Models", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = compareMode == 1,
                onClick = { compareMode = 1 },
                text = { Text("Compare Variants", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selector Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Selector Box
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { showLeftDropdown = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (compareMode == 0) (leftModel?.name ?: "Select") else (leftVariant?.name ?: "Select"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AutoRed,
                                    fontSize = 14.sp
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = AutoTextGrey)
                            }
                        }
                        DropdownMenu(
                            expanded = showLeftDropdown,
                            onDismissRequest = { showLeftDropdown = false }
                        ) {
                            if (compareMode == 0) {
                                allModels.forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(m.name, fontWeight = FontWeight.Bold) },
                                        onClick = { leftModelId = m.id; showLeftDropdown = false }
                                    )
                                }
                            } else {
                                allVariants.forEach { v ->
                                    DropdownMenuItem(
                                        text = { Text("${v.modelId.uppercase()} ${v.name}", fontWeight = FontWeight.Bold) },
                                        onClick = { leftVariantId = v.id; showLeftDropdown = false }
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(AutoRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("VS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }

                    // Right Selector Box
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { showRightDropdown = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (compareMode == 0) (rightModel?.name ?: "Select") else (rightVariant?.name ?: "Select"),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AutoRed,
                                    fontSize = 14.sp
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = AutoTextGrey)
                            }
                        }
                        DropdownMenu(
                            expanded = showRightDropdown,
                            onDismissRequest = { showRightDropdown = false }
                        ) {
                            if (compareMode == 0) {
                                allModels.forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(m.name, fontWeight = FontWeight.Bold) },
                                        onClick = { rightModelId = m.id; showRightDropdown = false }
                                    )
                                }
                            } else {
                                allVariants.forEach { v ->
                                    DropdownMenuItem(
                                        text = { Text("${v.modelId.uppercase()} ${v.name}", fontWeight = FontWeight.Bold) },
                                        onClick = { rightVariantId = v.id; showRightDropdown = false }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Comparison Rows
            if (compareMode == 0 && leftModel != null && rightModel != null) {
                item {
                    CompareRowItem("Starting Price", leftModel.startingPrice, rightModel.startingPrice, isHighlight = true)
                    CompareRowItem("Body Type", leftModel.bodyType, rightModel.bodyType)
                    CompareRowItem("Fuel Options", leftModel.fuelTypes, rightModel.fuelTypes)
                    CompareRowItem("Transmission", leftModel.transmissions, rightModel.transmissions)
                    CompareRowItem("Seating", leftModel.seatingCapacity, rightModel.seatingCapacity)
                    CompareRowItem("Boot Space", leftModel.bootSpace, rightModel.bootSpace)
                    CompareRowItem("Variant Count", "${leftModel.variantsCount} Variants", "${rightModel.variantsCount} Variants")
                }

                // Key Differences Box
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = AutoRed.copy(alpha = 0.12f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Stars, contentDescription = null, tint = AutoGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("KEY DIFFERENCES SUMMARY", fontWeight = FontWeight.ExtraBold, color = AutoRed)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            val diffSummary = when {
                                leftModel.bodyType != rightModel.bodyType -> "${leftModel.name} is an urban ${leftModel.bodyType} built for daily maneuverability, while ${rightModel.name} is a commanding ${rightModel.bodyType} offering elevated road presence and higher luggage capacity."
                                leftModel.seatingCapacity != rightModel.seatingCapacity -> "${rightModel.name} offers executive 6/7 seating for extended families, whereas ${leftModel.name} focuses on standard 5-passenger luxury."
                                else -> "${leftModel.name} starts at an accessible ${leftModel.startingPrice} with ${leftModel.variantsCount} variants, whereas ${rightModel.name} offers premium segment positioning at ${rightModel.startingPrice}."
                            }
                            Text(diffSummary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            } else if (compareMode == 1 && leftVariant != null && rightVariant != null) {
                item {
                    CompareRowItem("Price", leftVariant.price, rightVariant.price, isHighlight = true)
                    CompareRowItem("Fuel", leftVariant.fuel, rightVariant.fuel)
                    CompareRowItem("Engine", leftVariant.engine, rightVariant.engine)
                    CompareRowItem("Transmission", leftVariant.transmission, rightVariant.transmission)
                    CompareRowItem("Key Features", leftVariant.keyFeatures, rightVariant.keyFeatures)
                    CompareRowItem("Safety Suite", leftVariant.safetyFeatures, rightVariant.safetyFeatures)
                    CompareRowItem("Infotainment", leftVariant.techFeatures, rightVariant.techFeatures)
                }

                // Key Differences Box
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = AutoGold.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = AutoRed)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("WHAT'S EXTRA IN HIGHER VARIANT", fontWeight = FontWeight.ExtraBold, color = AutoRed)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Stepping up to ${rightVariant.name} adds:\n\n• ${rightVariant.whatsExtra}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompareRowItem(label: String, leftVal: String, rightVal: String, isHighlight: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (isHighlight) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = if (isHighlight) AutoRed else AutoTextGrey, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = leftVal,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isHighlight) FontWeight.ExtraBold else FontWeight.Medium),
                    color = if (isHighlight) AutoGold else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start
                )
                Text(
                    text = "•",
                    color = AutoTextGrey,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Text(
                    text = rightVal,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isHighlight) FontWeight.ExtraBold else FontWeight.Medium),
                    color = if (isHighlight) AutoGold else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}
