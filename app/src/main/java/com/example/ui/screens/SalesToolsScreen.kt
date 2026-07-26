package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.AmitViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesToolsScreen(
    viewModel: AmitViewModel,
    initialTab: String = "EMI", // "EMI", "OnRoad", "Exchange"
    onBackClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(
        when(initialTab) {
            "OnRoad" -> 1
            "Exchange" -> 2
            else -> 0
        }
    )}

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AmitTopBar(
            title = "Automotive Sales Tools",
            subtitle = "Instant financial calculators for customer closure",
            onBackClick = onBackClick
        )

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
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("🧮 EMI Calc", fontWeight = FontWeight.Bold, fontSize = 13.sp) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("💵 On-Road", fontWeight = FontWeight.Bold, fontSize = 13.sp) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("🔄 Exchange", fontWeight = FontWeight.Bold, fontSize = 13.sp) })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                0 -> item { EmiCalculatorTab(viewModel) }
                1 -> item { OnRoadPriceTab(viewModel) }
                2 -> item { ExchangeCalculatorTab(viewModel) }
            }
        }
    }
}

@Composable
fun EmiCalculatorTab(viewModel: AmitViewModel) {
    var carPrice by remember { mutableFloatStateOf(1400000f) }
    var downPayment by remember { mutableFloatStateOf(300000f) }
    var interestRate by remember { mutableFloatStateOf(8.75f) }
    var tenureYears by remember { mutableFloatStateOf(5f) }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    val res = viewModel.calculateEmi(carPrice.toDouble(), downPayment.toDouble(), interestRate.toDouble(), tenureYears.toInt())

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Result Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ESTIMATED MONTHLY EMI", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey)
                Spacer(modifier = Modifier.height(4.dp))
                Text(format.format(res.emi), style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, color = AutoGold))
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Loan Amount", style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
                        Text(format.format(res.loanAmount), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Interest", style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
                        Text(format.format(res.totalInterest), fontWeight = FontWeight.Bold, color = AutoRed)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Total Payable", style = MaterialTheme.typography.labelSmall, color = AutoTextGrey)
                        Text(format.format(res.totalPayable), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Sliders
        AutoCard {
            Text("Car Price: " + format.format(carPrice), fontWeight = FontWeight.Bold)
            Slider(value = carPrice, onValueChange = { carPrice = it }, valueRange = 500000f..3000000f, steps = 50, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(10.dp))
            Text("Down Payment: " + format.format(downPayment), fontWeight = FontWeight.Bold)
            Slider(value = downPayment, onValueChange = { downPayment = it.coerceAtMost(carPrice - 50000f) }, valueRange = 50000f..1500000f, steps = 30, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(10.dp))
            Text("Interest Rate: ${String.format("%.2f", interestRate)}% p.a.", fontWeight = FontWeight.Bold)
            Slider(value = interestRate, onValueChange = { interestRate = it }, valueRange = 6.5f..15.0f, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(10.dp))
            Text("Loan Tenure: ${tenureYears.toInt()} Years (${tenureYears.toInt() * 12} Months)", fontWeight = FontWeight.Bold)
            Slider(value = tenureYears, onValueChange = { tenureYears = it }, valueRange = 1f..7f, steps = 5, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))
        }
    }
}

@Composable
fun OnRoadPriceTab(viewModel: AmitViewModel) {
    var exShowroom by remember { mutableFloatStateOf(1436000f) }
    var rtoPercent by remember { mutableFloatStateOf(10f) }
    var insurancePercent by remember { mutableFloatStateOf(4f) }
    var accessories by remember { mutableFloatStateOf(25000f) }
    var warranty by remember { mutableFloatStateOf(15000f) }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    val res = viewModel.calculateOnRoadPrice(exShowroom.toDouble(), rtoPercent.toDouble(), insurancePercent.toDouble(), accessories.toDouble(), warranty.toDouble(), 5000.0)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(18.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ESTIMATED ON-ROAD PRICE", style = MaterialTheme.typography.labelMedium, color = AutoTextGrey)
                Spacer(modifier = Modifier.height(4.dp))
                Text(format.format(res.totalOnRoad), style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, color = AutoGold))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Includes Ex-showroom, RTO, Comprehensive Insurance, Accessories & Shield Warranty", fontSize = 11.sp, color = AutoTextGrey, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }

        AutoCard {
            Text("Ex-Showroom Price: " + format.format(exShowroom), fontWeight = FontWeight.Bold)
            Slider(value = exShowroom, onValueChange = { exShowroom = it }, valueRange = 500000f..2500000f, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(10.dp))
            Text("RTO & Registration: ${rtoPercent.toInt()}% (" + format.format(res.rtoAmount) + ")", fontWeight = FontWeight.Bold)
            Slider(value = rtoPercent, onValueChange = { rtoPercent = it }, valueRange = 6f..14f, steps = 8, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(10.dp))
            Text("Comprehensive Insurance: ${insurancePercent.toInt()}% (" + format.format(res.insuranceAmount) + ")", fontWeight = FontWeight.Bold)
            Slider(value = insurancePercent, onValueChange = { insurancePercent = it }, valueRange = 3f..6f, steps = 3, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(10.dp))
            Text("Genuine Accessories & Shield Warranty: " + format.format(accessories + warranty), fontWeight = FontWeight.Bold)
            Slider(value = accessories, onValueChange = { accessories = it }, valueRange = 0f..100000f, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))
        }
    }
}

@Composable
fun ExchangeCalculatorTab(viewModel: AmitViewModel) {
    var modelName by remember { mutableStateOf("Hyundai i20") }
    var year by remember { mutableFloatStateOf(2021f) }
    var kmDriven by remember { mutableFloatStateOf(45000f) }
    var condition by remember { mutableStateOf("Good") }

    val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    format.maximumFractionDigits = 0

    val res = viewModel.calculateExchangeValue(year.toInt(), kmDriven.toInt(), condition)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AutoRed.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(18.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("ESTIMATED EXCHANGE VALUATION", style = MaterialTheme.typography.labelMedium, color = AutoRed, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("${format.format(res.minValue)} - ${format.format(res.maxValue)}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Estimated median trade-in price: ${format.format(res.estimatedValue)}", fontSize = 12.sp, color = AutoTextGrey)
            }
        }

        AutoCard {
            Text("Old Car Model Year: ${year.toInt()}", fontWeight = FontWeight.Bold)
            Slider(value = year, onValueChange = { year = it }, valueRange = 2012f..2025f, steps = 12, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(10.dp))
            Text("Kilometers Driven: ${kmDriven.toInt()} KM", fontWeight = FontWeight.Bold)
            Slider(value = kmDriven, onValueChange = { kmDriven = it }, valueRange = 5000f..150000f, colors = SliderDefaults.colors(thumbColor = AutoRed, activeTrackColor = AutoRed))

            Spacer(modifier = Modifier.height(14.dp))
            Text("Vehicle Condition:", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Excellent", "Good", "Average").forEach { cond ->
                    FilterChip(
                        selected = condition == cond,
                        onClick = { condition = cond },
                        label = { Text(cond) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AutoRed, selectedLabelColor = Color.White)
                    )
                }
            }
        }
    }
}
