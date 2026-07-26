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
import com.example.data.DeliveryChecklist
import com.example.data.PdiChecklist
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun ChecklistsScreen(
    viewModel: AmitViewModel,
    initialTab: String = "Delivery", // "Delivery" or "PDI"
    onBackClick: () -> Unit
) {
    val deliveryChecklists by viewModel.allDeliveryChecklists.collectAsState()
    val pdiChecklists by viewModel.allPdiChecklists.collectAsState()

    var selectedTab by remember { mutableStateOf(if (initialTab == "PDI") 1 else 0) }
    var showNewDeliveryDialog by remember { mutableStateOf(false) }
    var showNewPdiDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = if (selectedTab == 0) "Digital Delivery Checklist" else "Pre-Delivery Inspection (PDI)",
            subtitle = if (selectedTab == 0) "Ensure 100% showroom handover perfection" else "Technical inspection before delivery",
            onBackClick = onBackClick
        ) {
            IconButton(onClick = { if (selectedTab == 0) showNewDeliveryDialog = true else showNewPdiDialog = true }) {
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
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("📋 Delivery (${deliveryChecklists.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("🔧 PDI Check (${pdiChecklists.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp) })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (selectedTab == 0) {
                if (deliveryChecklists.isEmpty()) {
                    item { Text("No delivery checklists yet. Tap + to create one.", color = AutoTextGrey, modifier = Modifier.padding(20.dp)) }
                }
                items(deliveryChecklists, key = { it.id }) { chk ->
                    DeliveryChecklistCard(chk = chk, onToggle = { updated -> viewModel.updateDeliveryChecklist(updated) })
                }
            } else {
                if (pdiChecklists.isEmpty()) {
                    item { Text("No PDI checklists yet. Tap + to inspect a vehicle.", color = AutoTextGrey, modifier = Modifier.padding(20.dp)) }
                }
                items(pdiChecklists, key = { it.id }) { pdi ->
                    PdiChecklistCard(pdi = pdi, onToggle = { updated -> viewModel.updatePdiChecklist(updated) })
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showNewDeliveryDialog) {
        var customer by remember { mutableStateOf("") }
        var car by remember { mutableStateOf("CRETA SX(O)") }
        var date by remember { mutableStateOf("Today") }

        AlertDialog(
            onDismissRequest = { showNewDeliveryDialog = false },
            title = { Text("New Delivery Checklist", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = customer, onValueChange = { customer = it }, label = { Text("Customer Name") }, singleLine = true)
                    OutlinedTextField(value = car, onValueChange = { car = it }, label = { Text("Car Model & Variant") }, singleLine = true)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Delivery Date") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (customer.isNotBlank()) {
                            viewModel.addDeliveryChecklist(DeliveryChecklist(customerName = customer, carModel = car, deliveryDate = date))
                            showNewDeliveryDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AutoRed)
                ) { Text("Start Checklist") }
            },
            dismissButton = { TextButton(onClick = { showNewDeliveryDialog = false }) { Text("Cancel") } }
        )
    }

    if (showNewPdiDialog) {
        var car by remember { mutableStateOf("CRETA SX(O) Diesel") }
        var vin by remember { mutableStateOf("MALC381...") }
        var eng by remember { mutableStateOf("D4FA...") }

        AlertDialog(
            onDismissRequest = { showNewPdiDialog = false },
            title = { Text("New PDI Inspection", fontWeight = FontWeight.Bold, color = AutoRed) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = car, onValueChange = { car = it }, label = { Text("Car Model & Color") }, singleLine = true)
                    OutlinedTextField(value = vin, onValueChange = { vin = it }, label = { Text("VIN Number") }, singleLine = true)
                    OutlinedTextField(value = eng, onValueChange = { eng = it }, label = { Text("Engine Number") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (car.isNotBlank()) {
                            viewModel.addPdiChecklist(PdiChecklist(carModel = car, vinNumber = vin, engineNumber = eng))
                            showNewPdiDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AutoRed)
                ) { Text("Start PDI") }
            },
            dismissButton = { TextButton(onClick = { showNewPdiDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun DeliveryChecklistCard(chk: DeliveryChecklist, onToggle: (DeliveryChecklist) -> Unit) {
    AutoCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(chk.customerName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onSurface)
                Text("${chk.carModel} • ${chk.deliveryDate}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AutoGold)
            }
            BadgePill(
                text = if (chk.isSigned) "HANDOVER COMPLETE" else "IN PROGRESS",
                color = if (chk.isSigned) AutoGreen else AutoRed
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text("1. Documents Verification", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AutoRed)
        CheckItem("Invoice Copy Verified", chk.docInvoice) { onToggle(chk.copy(docInvoice = it)) }
        CheckItem("Insurance Cover Note", chk.docInsurance) { onToggle(chk.copy(docInsurance = it)) }
        CheckItem("RTO & Registration Receipt", chk.docRto) { onToggle(chk.copy(docRto = it)) }

        Spacer(modifier = Modifier.height(8.dp))
        Text("2. Vehicle Readiness & Kit", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AutoRed)
        CheckItem("PDI Completed & Washed", chk.vehPdi) { onToggle(chk.copy(vehPdi = it)) }
        CheckItem("Fuel Level Checked (Min 5L)", chk.vehFuel) { onToggle(chk.copy(vehFuel = it)) }
        CheckItem("Spare Wheel & Toolkit Present", chk.vehSpareWheel && chk.vehToolkit) { onToggle(chk.copy(vehSpareWheel = it, vehToolkit = it)) }

        Spacer(modifier = Modifier.height(8.dp))
        Text("3. Customer Handover Explanation", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = AutoRed)
        CheckItem("Bluelink / Infotainment Explained", chk.custInfotainment) { onToggle(chk.copy(custInfotainment = it)) }
        CheckItem("Warranty & Service Schedule Explained", chk.custWarranty) { onToggle(chk.copy(custWarranty = it)) }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = { onToggle(chk.copy(isSigned = !chk.isSigned)) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = if (chk.isSigned) AutoGreen else AutoRed),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(if (chk.isSigned) Icons.Default.CheckCircle else Icons.Default.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (chk.isSigned) "Digital Signature Recorded ✓" else "Record Customer Digital Signature & Complete", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PdiChecklistCard(pdi: PdiChecklist, onToggle: (PdiChecklist) -> Unit) {
    AutoCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(pdi.carModel, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = MaterialTheme.colorScheme.onSurface)
                Text("VIN: ${pdi.vinNumber} • ENG: ${pdi.engineNumber}", style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
            }
            BadgePill(text = pdi.overallStatus.uppercase(), color = if (pdi.overallStatus == "Pass") AutoGreen else AutoRed)
        }
        Spacer(modifier = Modifier.height(12.dp))
        CheckItem("Exterior Paint, Scratches & Dents Inspected", pdi.extPaint && pdi.extScratches && pdi.extDents) { onToggle(pdi.copy(extPaint = it, extScratches = it, extDents = it)) }
        CheckItem("Interior Seats, Dashboard & Infotainment Checked", pdi.intSeats && pdi.intDash && pdi.intInfotainment) { onToggle(pdi.copy(intSeats = it, intDash = it, intInfotainment = it)) }
        CheckItem("Engine Bay, Battery Voltage (12.6V+) & Tyres Checked", pdi.mechEngine && pdi.mechBattery && pdi.mechTyres) { onToggle(pdi.copy(mechEngine = it, mechBattery = it, mechTyres = it)) }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Notes: " + pdi.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CheckItem(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 4.dp)) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange, colors = CheckboxDefaults.colors(checkedColor = AutoRed))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 13.sp, color = if (checked) MaterialTheme.colorScheme.onSurface else AutoTextGrey)
    }
}
