package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomerLead
import com.example.data.TestDrive
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrmScreen(
    viewModel: AmitViewModel,
    initialTab: String = "CRM", // "CRM" or "TestDrive"
    onBackClick: () -> Unit
) {
    val leads by viewModel.allLeads.collectAsState()
    val testDrives by viewModel.allTestDrives.collectAsState()

    var selectedTab by remember { mutableStateOf(if (initialTab == "TestDrive") 1 else 0) }
    var showAddLeadDialog by remember { mutableStateOf(false) }
    var showAddTestDriveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = if (selectedTab == 0) "Customer Enquiries (Mini CRM)" else "Test Drive Management",
            subtitle = if (selectedTab == 0) "${leads.size} Active showroom customer leads" else "${testDrives.size} Scheduled & completed test drives",
            onBackClick = onBackClick
        ) {
            IconButton(onClick = { if (selectedTab == 0) showAddLeadDialog = true else showAddTestDriveDialog = true }) {
                Icon(Icons.Default.AddCircle, contentDescription = "Add", tint = AutoRed, modifier = Modifier.size(30.dp))
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = AutoRed,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = AutoRed,
                    height = 3.dp
                )
            }
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("📞 Customer Leads (${leads.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("🚘 Test Drives (${testDrives.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (selectedTab == 0) {
                if (leads.isEmpty()) {
                    item { Text("No customer leads yet. Tap + to add an enquiry.", color = AutoTextGrey, modifier = Modifier.padding(20.dp)) }
                }
                items(leads, key = { it.id }) { lead ->
                    CustomerLeadCard(lead = lead, onStatusChange = { newStatus ->
                        viewModel.updateLead(lead.copy(status = newStatus))
                    })
                }
            } else {
                if (testDrives.isEmpty()) {
                    item { Text("No test drives scheduled. Tap + to book a test drive.", color = AutoTextGrey, modifier = Modifier.padding(20.dp)) }
                }
                items(testDrives, key = { it.id }) { td ->
                    TestDriveCard(td = td, onStatusChange = { newStatus ->
                        viewModel.updateTestDrive(td.copy(status = newStatus))
                    })
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Add Lead Dialog
    if (showAddLeadDialog) {
        var name by remember { mutableStateOf("") }
        var mobile by remember { mutableStateOf("") }
        var car by remember { mutableStateOf("CRETA") }
        var variant by remember { mutableStateOf("SX(O)") }
        var budget by remember { mutableStateOf("₹15-18 Lakhs") }
        var timeline by remember { mutableStateOf("Within 15 days") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddLeadDialog = false },
            title = { Text("Add Customer Enquiry", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, singleLine = true)
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, singleLine = true)
                    OutlinedTextField(value = car, onValueChange = { car = it }, label = { Text("Interested Car Model") }, singleLine = true)
                    OutlinedTextField(value = variant, onValueChange = { variant = it }, label = { Text("Variant & Fuel") }, singleLine = true)
                    OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Estimated Budget") }, singleLine = true)
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes & Requirements") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && mobile.isNotBlank()) {
                            viewModel.addLead(CustomerLead(name = name, mobile = mobile, interestedCar = car, variant = variant, budget = budget, timeline = timeline, status = "New", followUpDate = "Tomorrow", notes = notes))
                            showAddLeadDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AutoRed)
                ) {
                    Text("Save Enquiry")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLeadDialog = false }) { Text("Cancel", color = AutoTextGrey) }
            }
        )
    }

    // Add Test Drive Dialog
    if (showAddTestDriveDialog) {
        var name by remember { mutableStateOf("") }
        var mobile by remember { mutableStateOf("") }
        var car by remember { mutableStateOf("CRETA") }
        var variant by remember { mutableStateOf("SX(O) Diesel") }
        var date by remember { mutableStateOf("Tomorrow") }
        var time by remember { mutableStateOf("11:30 AM") }

        AlertDialog(
            onDismissRequest = { showAddTestDriveDialog = false },
            title = { Text("Schedule Test Drive", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") }, singleLine = true)
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, singleLine = true)
                    OutlinedTextField(value = car, onValueChange = { car = it }, label = { Text("Car Model") }, singleLine = true)
                    OutlinedTextField(value = variant, onValueChange = { variant = it }, label = { Text("Variant") }, singleLine = true)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && mobile.isNotBlank()) {
                            viewModel.addTestDrive(TestDrive(customerName = name, mobile = mobile, carModel = car, variant = variant, date = date, time = time, status = "Scheduled"))
                            showAddTestDriveDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AutoRed)
                ) {
                    Text("Schedule Test Drive")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTestDriveDialog = false }) { Text("Cancel", color = AutoTextGrey) }
            }
        )
    }
}

@Composable
fun CustomerLeadCard(lead: CustomerLead, onStatusChange: (String) -> Unit) {
    val statuses = listOf("New", "Contacted", "Test Drive", "Negotiation", "Booked", "Delivered")
    var expanded by remember { mutableStateOf(false) }

    AutoCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text(lead.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onSurface)
                Text(lead.mobile, style = MaterialTheme.typography.bodySmall, color = AutoTextGrey)
            }
            Box {
                BadgePill(
                    text = lead.status.uppercase(),
                    color = when (lead.status) {
                        "Booked", "Delivered" -> AutoGreen
                        "Negotiation", "Test Drive" -> AutoGold
                        else -> AutoRed
                    }
                )
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    statuses.forEach { st ->
                        DropdownMenuItem(text = { Text(st) }, onClick = { onStatusChange(st); expanded = false })
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Interested: ${lead.interestedCar} (${lead.variant})", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AutoGold)
            Text("Budget: ${lead.budget}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Timeline: ${lead.timeline} • Next Follow-Up: ${lead.followUpDate}", fontSize = 12.sp, color = AutoTextGrey)
        if (lead.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                Text("📝 " + lead.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(8.dp).fillMaxWidth())
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { expanded = true }) { Text("Change Status ▾", color = AutoRed, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun TestDriveCard(td: TestDrive, onStatusChange: (String) -> Unit) {
    AutoCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("${td.customerName} (${td.mobile})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                Text("${td.carModel} - ${td.variant}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AutoGold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("📅 ${td.date} at ${td.time}", fontSize = 12.sp, color = AutoTextGrey)
            }
            Column(horizontalAlignment = Alignment.End) {
                BadgePill(
                    text = td.status.uppercase(),
                    color = when (td.status) {
                        "Completed" -> AutoGreen
                        "Cancelled" -> Color.Gray
                        else -> AutoRed
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (td.status == "Scheduled") {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(onClick = { onStatusChange("Completed") }, colors = ButtonDefaults.buttonColors(containerColor = AutoGreen), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp), shape = RoundedCornerShape(8.dp)) {
                            Text("Complete", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
