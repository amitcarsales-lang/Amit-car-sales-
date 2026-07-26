package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CarColour
import com.example.data.CarModel
import com.example.data.CarVariant
import com.example.data.EngineSpec
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun CarFeaturesTabContent(variants: List<CarVariant>, carName: String) {
    val topVariant = variants.lastOrNull() ?: variants.firstOrNull()
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            color = AutoRed.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AutoRed.copy(alpha = 0.3f))
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, contentDescription = null, tint = AutoRed)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Showing comprehensive features available across $carName variants (Up to ${topVariant?.name ?: "Top Variant"}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        FeatureCategoryCard(
            title = "Exterior Features",
            icon = Icons.Default.BrightnessHigh,
            items = listOf("Quad Beam LED Headlamps & Connecting Taillamps", "Signature LED DRLs & Turn Indicators", "17-inch & 18-inch Diamond Cut Alloy Wheels", "Integrated Roof Rails & Shark Fin Antenna", "Chrome Radiator Grille & Door Handles")
        )
        FeatureCategoryCard(
            title = "Interior & Comfort",
            icon = Icons.Default.Chair,
            items = listOf("Dual Integrated 10.25-inch HD Touchscreen & Cluster", "8-Way Powered Driver Seat & Ventilated Front Seats", "Voice Enabled Panoramic Sunroof", "Dual Zone Automatic Temperature Control with Rear Vents", "Two-tone Leatherette Upholstery & Ambient Lighting")
        )
        FeatureCategoryCard(
            title = "Safety Suite (Level 2 ADAS)",
            icon = Icons.Default.Security,
            items = listOf("6 Airbags Standard across ALL variants", "Level 2 ADAS (19 Autonomous Active Safety Features)", "360-Degree Surround View Monitor with Blind Spot View", "Electronic Stability Control (ESC) & Vehicle Stability Management", "All 4 Disc Brakes & Hill-Start Assist Control")
        )
        FeatureCategoryCard(
            title = "Technology & Connectivity",
            icon = Icons.Default.Memory,
            items = listOf("Bluelink Connected Car Tech (60+ smart features)", "Bose 8-Speaker Premium Sound System with Subwoofer", "Wireless Apple CarPlay & Android Auto", "Wireless Smartphone Charger & USB Type-C Fast Ports", "Home-to-car Voice Connectivity with Alexa / Google")
        )
    }
}

@Composable
fun FeatureCategoryCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, items: List<String>) {
    AutoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AutoRed.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = AutoRed, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        items.forEach { feature ->
            Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                Text("•", color = AutoRed, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 8.dp))
                Text(feature, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun CarEngineTabContent(engineSpecs: List<EngineSpec>) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (engineSpecs.isEmpty()) {
            Text("Engine specifications loading or unavailable.", color = AutoTextGrey)
        } else {
            engineSpecs.forEach { spec ->
                AutoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = spec.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = spec.engineType + " • " + spec.capacity,
                                style = MaterialTheme.typography.labelSmall,
                                color = AutoTextGrey
                            )
                        }
                        if (spec.isTurbo) {
                            BadgePill(text = "TURBO", color = AutoRed)
                        } else {
                            BadgePill(text = "NATURAL", color = AutoGold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SpecGridItem("Max Power", spec.maxPower, Modifier.weight(1f))
                        SpecGridItem("Max Torque", spec.maxTorque, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SpecGridItem("Transmission", spec.transmission, Modifier.weight(1f))
                        SpecGridItem("Mileage", spec.mileage, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.Top) {
                            Text("💡", fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                            Column {
                                Text("Best For:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = AutoRed)
                                Text(spec.bestFor, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpecGridItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
        Text(text = value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun CarColoursTabContent(colours: List<CarColour>, carName: String) {
    var selectedColorIndex by remember { mutableStateOf(0) }
    val context = LocalContext.current

    val selectedColor = if (colours.isNotEmpty()) colours[selectedColorIndex.coerceIn(0, colours.size - 1)] else null

    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (selectedColor != null) {
            // Hero Swatch Display
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = getCarImageResource(selectedColor.imageResName)),
                        contentDescription = selectedColor.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)),
                                    startY = 140f
                                )
                            )
                    )
                    if (selectedColor.isDualTone) {
                        BadgePill(
                            text = "DUAL TONE",
                            color = AutoGold,
                            modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                    ) {
                        Text(
                            text = selectedColor.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = Color.White)
                        )
                        Text(
                            text = "Official Factory Finish • $carName",
                            style = MaterialTheme.typography.labelSmall,
                            color = AutoTextGrey
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Color Swatches Row
            Text(
                text = "Select Colour (${selectedColorIndex + 1}/${colours.size})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(colours.size) { idx ->
                    val col = colours[idx]
                    val isSelected = idx == selectedColorIndex
                    val parsedColor = try {
                        Color(android.graphics.Color.parseColor(col.hexCode))
                    } catch (e: Exception) {
                        AutoRed
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedColorIndex = idx }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(parsedColor)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) AutoRed else Color.Gray,
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = col.name.take(8) + if (col.name.length > 8) ".." else "",
                            fontSize = 10.sp,
                            color = if (isSelected) AutoRed else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            // Share Colour Button
            Button(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "$carName Colour - ${selectedColor.name}")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "🚗 AMIT CAR SALES Assistant:\nCheck out the official Hyundai $carName in '${selectedColor.name}' finish!\n\nContact AMIT CAR SALES for ready showroom availability and exclusive offers today!"
                        )
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Colour with Customer"))
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AutoRed),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Colour with Customer", fontWeight = FontWeight.Bold)
            }
        } else {
            Text("No colour swatches available for this model.", color = AutoTextGrey)
        }
    }
}

@Composable
fun CarCompareTabContent(car: CarModel, allModels: List<CarModel>, onNavigateToCompare: () -> Unit) {
    val otherModels = allModels.filter { it.id != car.id }.take(3)
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            color = AutoRed.copy(alpha = 0.1f),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, AutoRed.copy(alpha = 0.3f))
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CompareArrows, contentDescription = null, tint = AutoRed)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Quick showroom comparisons against popular segment competitors.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        otherModels.forEach { compCar ->
            AutoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${car.name} vs ${compCar.name}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${car.startingPrice} vs ${compCar.startingPrice}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AutoGold
                        )
                    }
                    Button(
                        onClick = onNavigateToCompare,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Compare →", color = AutoRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Boot: ${car.bootSpace} vs ${compCar.bootSpace}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Seats: ${car.seatingCapacity}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Button(
            onClick = onNavigateToCompare,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = AutoRed),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Open Complete Car & Variant Compare Tool", fontWeight = FontWeight.Bold)
        }
    }
}
