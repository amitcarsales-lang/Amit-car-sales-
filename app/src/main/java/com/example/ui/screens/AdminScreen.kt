package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun AdminScreen(
    viewModel: AmitViewModel,
    onBackClick: () -> Unit
) {
    val models by viewModel.allModels.collectAsState()
    val offers by viewModel.activeOffers.collectAsState()
    val notifs by viewModel.allNotifications.collectAsState()

    var showAddCarDialog by remember { mutableStateOf(false) }
    var showAddOfferDialog by remember { mutableStateOf(false) }
    var showAddNotifDialog by remember { mutableStateOf(false) }
    var showAddFaqDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Dealership Admin Panel",
            subtitle = "Maintain showroom models, offers, FAQs & live alerts",
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    color = AutoRed.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AutoRed.copy(alpha = 0.4f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = AutoRed, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Dealership Management Mode", fontWeight = FontWeight.ExtraBold, color = AutoRed)
                            Text(
                                "No password required for local offline demonstration. Changes persist immediately across all sales consultant tools.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Quick Actions Grid
            item {
                Text("QUICK MANAGEMENT ACTIONS", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminActionTile("Add New Car Model", Icons.Default.DirectionsCar, Modifier.weight(1f)) { showAddCarDialog = true }
                    AdminActionTile("Add Monthly Offer", Icons.Default.LocalOffer, Modifier.weight(1f)) { showAddOfferDialog = true }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    AdminActionTile("Publish Live Alert", Icons.Default.Campaign, Modifier.weight(1f)) { showAddNotifDialog = true }
                    AdminActionTile("Add FAQ Answer", Icons.Default.HelpCenter, Modifier.weight(1f)) { showAddFaqDialog = true }
                }
            }

            // Live Catalog Summary
            item {
                Text("SHOWROOM CATALOG METRICS", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricBox("Active Models", "${models.size} Models", Modifier.weight(1f))
                    MetricBox("Active Offers", "${offers.size} Offers", Modifier.weight(1f))
                    MetricBox("Live Alerts", "${notifs.size} Alerts", Modifier.weight(1f))
                }
            }

            // Recent Models List
            item {
                Text("MANAGE SHOWROOM CAR MODELS", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey, fontWeight = FontWeight.Bold)
            }

            items(models, key = { it.id }) { car ->
                AutoCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(car.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onSurface)
                            Text("${car.bodyType} • Starts at ${car.startingPrice}", style = MaterialTheme.typography.bodySmall, color = AutoGold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(onClick = {
                                viewModel.insertModel(car.copy(startingPrice = car.startingPrice.replace("Lakh*", "Lakh+")))
                                Toast.makeText(context, "Price Updated!", Toast.LENGTH_SHORT).show()
                            }) { Text("Update Price", color = AutoRed, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddCarDialog) {
        var id by remember { mutableStateOf("new_car") }
        var name by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("SUV") }
        var price by remember { mutableStateOf("₹10.50 Lakh*") }

        AlertDialog(
            onDismissRequest = { showAddCarDialog = false },
            title = { Text("Add New Car Model", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it; id = it.lowercase().replace(" ", "_") }, label = { Text("Model Name") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Body Type (SUV, Sedan, etc.)") }, singleLine = true)
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Starting Price") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        viewModel.insertModel(CarModel(id = id, name = name, brand = "Hyundai", bodyType = body, startingPrice = price, fuelTypes = "Petrol / Diesel", transmissions = "6MT / IVT / DCT", variantsCount = 5, seatingCapacity = "5 Seater", bootSpace = "385 Litres", imageResName = "creta", overview = "New flagship model addition."))
                        showAddCarDialog = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = AutoRed)) { Text("Add Model") }
            },
            dismissButton = { TextButton(onClick = { showAddCarDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddOfferDialog) {
        var model by remember { mutableStateOf("CRETA") }
        var cat by remember { mutableStateOf("Cash Discount") }
        var amt by remember { mutableStateOf("₹35,000 OFF") }

        AlertDialog(
            onDismissRequest = { showAddOfferDialog = false },
            title = { Text("Add New Monthly Offer", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Car Model") }, singleLine = true)
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Offer Category") }, singleLine = true)
                    OutlinedTextField(value = amt, onValueChange = { amt = it }, label = { Text("Benefit Amount") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (model.isNotBlank()) {
                        viewModel.addOffer(MonthlyOffer(carModelName = model, variantName = "All Variants", category = cat, amount = amt, details = "Exclusive JULY 2026 Dealership Offer.", validity = "Valid till 31st July 2026", isExpired = false))
                        showAddOfferDialog = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = AutoRed)) { Text("Publish Offer") }
            },
            dismissButton = { TextButton(onClick = { showAddOfferDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddNotifDialog) {
        var title by remember { mutableStateOf("Special Showroom Event!") }
        var msg by remember { mutableStateOf("Exchange mela and test drive carnival this weekend at showroom!") }

        AlertDialog(
            onDismissRequest = { showAddNotifDialog = false },
            title = { Text("Publish Live Showroom Alert", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Alert Title") }, singleLine = true)
                    OutlinedTextField(value = msg, onValueChange = { msg = it }, label = { Text("Announcement Message") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addNotification(AppNotification(title = title, message = msg, timestamp = "Just Now", category = "Alert", isRead = false))
                        showAddNotifDialog = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = AutoRed)) { Text("Broadcast Alert") }
            },
            dismissButton = { TextButton(onClick = { showAddNotifDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddFaqDialog) {
        var q by remember { mutableStateOf("") }
        var a by remember { mutableStateOf("") }
        var talk by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddFaqDialog = false },
            title = { Text("Add FAQ Answer", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("Customer Question") })
                    OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("Expert Showroom Answer") })
                    OutlinedTextField(value = talk, onValueChange = { talk = it }, label = { Text("Key Talking Point") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (q.isNotBlank() && a.isNotBlank()) {
                        viewModel.addQuestion(CustomerQuestion(carModel = "ALL MODELS", category = "General", question = q, answer = a, keyTalkingPoint = talk))
                        showAddFaqDialog = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = AutoRed)) { Text("Save FAQ") }
            },
            dismissButton = { TextButton(onClick = { showAddFaqDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminActionTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = AutoRed, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun MetricBox(label: String, valText: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 11.sp, color = AutoTextGrey)
            Spacer(modifier = Modifier.height(4.dp))
            Text(valText, fontWeight = FontWeight.ExtraBold, color = AutoGold, fontSize = 14.sp)
        }
    }
}
