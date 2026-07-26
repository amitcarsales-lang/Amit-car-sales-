package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

@Composable
fun MoreScreen(
    viewModel: AmitViewModel,
    onNavigateToTools: (String) -> Unit,
    onNavigateToCompare: () -> Unit
) {
    val notifs by viewModel.allNotifications.collectAsState()
    val leads by viewModel.allLeads.collectAsState()
    val testDrives by viewModel.allTestDrives.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Sales Consultant Hub",
            subtitle = "Everything else to manage, calculate & convert"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Consultant Profile Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, AutoRed.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(AutoRed, shape = RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("ACS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Amit Kumar", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onSurface)
                            Text("Senior Automotive Sales Consultant", style = MaterialTheme.typography.labelMedium, color = AutoGold)
                            Text("No login required • Standalone offline mode", style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
                        }
                    }
                }
            }

            // Sales Tools Group
            item {
                Text("FINANCIAL CALCULATORS & TOOLS", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                AutoCard {
                    MoreMenuItem("EMI Calculator", "Calculate monthly loan installments & interest", Icons.Default.Calculate, AutoRed) { onNavigateToTools("EMI") }
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    MoreMenuItem("On-Road Price Calculator", "Ex-showroom, RTO, Insurance & Accessories", Icons.Default.AttachMoney, AutoGold) { onNavigateToTools("OnRoad") }
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    MoreMenuItem("Exchange Value Calculator", "Valuation estimator for customer trade-ins", Icons.Default.SwapHoriz, AutoGreen) { onNavigateToTools("Exchange") }
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    MoreMenuItem("Compare Cars & Variants", "Side-by-side showroom specification comparator", Icons.Default.CompareArrows, AutoRed) { onNavigateToCompare() }
                }
            }

            // Customer & CRM Group
            item {
                Text("CUSTOMER MANAGEMENT (MINI CRM)", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                AutoCard {
                    MoreMenuItem("Customer Enquiries (${leads.size})", "Track lead status, follow-up dates & budgets", Icons.Default.ContactPhone, AutoRed) { onNavigateToTools("CRM") }
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    MoreMenuItem("Test Drive Management (${testDrives.size})", "Schedule and manage customer test rides", Icons.Default.DirectionsCar, AutoGold) { onNavigateToTools("TestDrive") }
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    MoreMenuItem("Customer Questions (FAQ)", "Authoritative answers for quick sales closure", Icons.Default.HelpOutline, AutoGreen) { onNavigateToTools("FAQ") }
                }
            }

            // Delivery & Checklists Group
            item {
                Text("HANDOVER & INSPECTION CHECKLISTS", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                AutoCard {
                    MoreMenuItem("Delivery Checklist", "Ensure 100% document & kit perfection at handover", Icons.Default.Checklist, AutoRed) { onNavigateToTools("DeliveryChecklist") }
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    MoreMenuItem("Pre-Delivery Inspection (PDI)", "Technical verification of VIN, engine & body", Icons.Default.Build, AutoGold) { onNavigateToTools("PdiChecklist") }
                }
            }

            // Notifications & Admin
            item {
                Text("SYSTEM & ADMINISTRATION", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                AutoCard {
                    MoreMenuItem("Showroom Announcements (${notifs.size})", "Live deal alerts, new model launches & events", Icons.Default.Notifications, AutoGreen) { onNavigateToTools("Notifications") }
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 4.dp))
                    MoreMenuItem("Admin Panel", "Manage models, offers, prices & announcements", Icons.Default.AdminPanelSettings, AutoRed) { onNavigateToTools("Admin") }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MoreMenuItem(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconTint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconTint.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AutoTextGrey)
    }
}
