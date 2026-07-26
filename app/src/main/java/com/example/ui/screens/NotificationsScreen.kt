package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun NotificationsScreen(
    viewModel: AmitViewModel,
    onBackClick: () -> Unit,
    onNavigateToOffers: () -> Unit,
    onNavigateToCars: () -> Unit
) {
    val notifs by viewModel.allNotifications.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Showroom Announcements",
            subtitle = "Live dealer alerts, new launches & instant updates",
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (notifs.isEmpty()) {
                item { Text("No announcements currently available.", color = AutoTextGrey, modifier = Modifier.padding(20.dp)) }
            }

            items(notifs, key = { it.id }) { notif ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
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
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                BadgePill(text = notif.category.uppercase(), color = when (notif.category) { "Offer" -> AutoRed; "Model" -> AutoGold; else -> AutoGreen })
                            }
                            Text(notif.timestamp, style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(notif.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(notif.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        if (notif.category == "Offer" || notif.category == "Model") {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { if (notif.category == "Offer") onNavigateToOffers() else onNavigateToCars() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(if (notif.category == "Offer") "View Monthly Offers →" else "Explore Showroom Models →", color = AutoRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
