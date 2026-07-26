package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppNotification
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AmitViewModel,
    onNavigateToCars: () -> Unit,
    onNavigateToOffers: () -> Unit,
    onNavigateToSearch: (String) -> Unit,
    onNavigateToCompare: () -> Unit,
    onNavigateToTools: (String) -> Unit, // e.g. "EMI", "OnRoad", "Exchange", "CRM", "TestDrive"
    onNavigateToCarDetails: (String) -> Unit
) {
    val models by viewModel.allModels.collectAsState()
    val offers by viewModel.activeOffers.collectAsState()
    val notifications by viewModel.allNotifications.collectAsState()
    var searchInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hero Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(AutoBlack, AutoDarkGrey)
                        )
                    )
                    .border(
                        1.dp,
                        androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(AutoRed, Color.Transparent)),
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AutoRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("ACS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "AMIT CAR SALES",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp
                                    ),
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Smart Information. Better Sales.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = AutoTextGrey
                            )
                        }

                        // Offline status indicator
                        Surface(
                            color = AutoGreen.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AutoGreen.copy(alpha = 0.5f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(AutoGreen)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Offline Ready", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AutoGreen)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Everything You Need to Sell Smarter.",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Universal Search Bar
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToSearch("") },
                        placeholder = {
                            Text(
                                "🔍 Search cars, variants, engines, features, colours...",
                                fontSize = 13.sp,
                                color = AutoTextGrey,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        readOnly = true, // Clicking opens full Global Search Screen
                        enabled = false, // Use click modifier
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledContainerColor = AutoCardGrey,
                            disabledBorderColor = AutoBorderGrey,
                            disabledTextColor = Color.White,
                            disabledPlaceholderColor = AutoTextGrey
                        )
                    )
                }
            }
        }

        // Main Categories Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(title = "Main Categories", subtitle = "Instant access to showroom data")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAccessTile(
                    title = "Car Models",
                    iconEmoji = "🚗",
                    onClick = onNavigateToCars,
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Monthly Offers",
                    iconEmoji = "💰",
                    onClick = onNavigateToOffers,
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Engine & Specs",
                    iconEmoji = "⚙️",
                    onClick = { onNavigateToTools("Specs") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAccessTile(
                    title = "Colours",
                    iconEmoji = "🎨",
                    onClick = { onNavigateToTools("Colours") },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Variants",
                    iconEmoji = "📋",
                    onClick = { onNavigateToTools("Variants") },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Compare Cars",
                    iconEmoji = "⚖️",
                    onClick = onNavigateToCompare,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Sales Tools Section
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(title = "Sales Tools", subtitle = "Calculate & convert leads on the spot")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAccessTile(
                    title = "EMI Calc",
                    iconEmoji = "🧮",
                    onClick = { onNavigateToTools("EMI") },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "On-Road Price",
                    iconEmoji = "💵",
                    onClick = { onNavigateToTools("OnRoad") },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Exchange Calc",
                    iconEmoji = "🔄",
                    onClick = { onNavigateToTools("Exchange") },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAccessTile(
                    title = "Enquiries",
                    iconEmoji = "📞",
                    onClick = { onNavigateToTools("CRM") },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Follow-Ups",
                    iconEmoji = "📅",
                    onClick = { onNavigateToTools("CRM") },
                    modifier = Modifier.weight(1f)
                )
                QuickAccessTile(
                    title = "Test Drive",
                    iconEmoji = "🚘",
                    onClick = { onNavigateToTools("TestDrive") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Featured Hero Car
        item {
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(
                title = "Spotlight Model",
                subtitle = "Top selling showroom flagship",
                actionText = "View All →",
                onActionClick = onNavigateToCars
            )
            val featuredCar = models.firstOrNull { it.id == "creta" } ?: models.firstOrNull()
            if (featuredCar != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigateToCarDetails(featuredCar.id) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        ) {
                            Image(
                                painter = painterResource(id = getCarImageResource(featuredCar.imageResName)),
                                contentDescription = featuredCar.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                            startY = 100f
                                        )
                                    )
                            )
                            BadgePill(
                                text = featuredCar.bodyType,
                                color = AutoRed,
                                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                            )
                            Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                                Text(
                                    text = featuredCar.name,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = Color.White)
                                )
                                Text(
                                    text = "Starts at ${featuredCar.startingPrice}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = AutoGold)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalGasStation, contentDescription = null, tint = AutoRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(featuredCar.fuelTypes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = AutoRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${featuredCar.variantsCount} Variants", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AirlineSeatReclineNormal, contentDescription = null, tint = AutoRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(featuredCar.seatingCapacity, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }
        }

        // Latest Updates Section
        item {
            Spacer(modifier = Modifier.height(20.dp))
            SectionHeader(title = "Latest Updates", subtitle = "Live announcements & offer alerts")
        }

        items(notifications.take(4)) { notif ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .clickable { 
                        when(notif.category) {
                            "Offer" -> onNavigateToOffers()
                            "Model" -> onNavigateToCars()
                            else -> onNavigateToTools("Notifications")
                        }
                    },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                when (notif.category) {
                                    "Offer" -> AutoRed.copy(alpha = 0.2f)
                                    "Model" -> AutoGold.copy(alpha = 0.2f)
                                    else -> AutoGreen.copy(alpha = 0.2f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (notif.category) {
                                "Offer" -> Icons.Default.LocalOffer
                                "Model" -> Icons.Default.DirectionsCar
                                else -> Icons.Default.NotificationsActive
                            },
                            contentDescription = null,
                            tint = when (notif.category) {
                                "Offer" -> AutoRed
                                "Model" -> AutoGold
                                else -> AutoGreen
                            }
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = notif.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = notif.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = notif.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
