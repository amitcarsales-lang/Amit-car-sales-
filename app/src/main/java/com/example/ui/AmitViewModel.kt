package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AmitDatabase
import com.example.data.AmitRepository
import com.example.data.*
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.pow
import kotlin.math.roundToInt

class AmitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AmitRepository

    init {
        val database = AmitDatabase.getDatabase(application)
        repository = AmitRepository(database.amitDao())
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    val allModels: StateFlow<List<CarModel>> = repository.allModels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVariants: StateFlow<List<CarVariant>> = repository.allVariants
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allEngineSpecs: StateFlow<List<EngineSpec>> = repository.allEngineSpecs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allColours: StateFlow<List<CarColour>> = repository.allColours
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOffers: StateFlow<List<MonthlyOffer>> = repository.allOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeOffers: StateFlow<List<MonthlyOffer>> = repository.activeOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiredOffers: StateFlow<List<MonthlyOffer>> = repository.expiredOffers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<CustomerQuestion>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLeads: StateFlow<List<CustomerLead>> = repository.allLeads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTestDrives: StateFlow<List<TestDrive>> = repository.allTestDrives
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDeliveryChecklists: StateFlow<List<DeliveryChecklist>> = repository.allDeliveryChecklists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPdiChecklists: StateFlow<List<PdiChecklist>> = repository.allPdiChecklists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotifications: StateFlow<List<AppNotification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Model filtering state
    private val _selectedModelFilter = MutableStateFlow("All")
    val selectedModelFilter: StateFlow<String> = _selectedModelFilter.asStateFlow()

    fun setModelFilter(filter: String) {
        _selectedModelFilter.value = filter
    }

    val filteredModels: StateFlow<List<CarModel>> = combine(allModels, selectedModelFilter) { models, filter ->
        when (filter) {
            "All" -> models
            "SUV", "Sedan", "Hatchback" -> models.filter { it.bodyType.equals(filter, ignoreCase = true) }
            "Petrol", "Diesel", "CNG" -> models.filter { it.fuelTypes.contains(filter, ignoreCase = true) }
            "Manual", "Automatic" -> models.filter { 
                if (filter == "Automatic") {
                    it.transmissions.contains("Automatic", ignoreCase = true) || 
                    it.transmissions.contains("IVT", ignoreCase = true) || 
                    it.transmissions.contains("DCT", ignoreCase = true) || 
                    it.transmissions.contains("AMT", ignoreCase = true)
                } else {
                    it.transmissions.contains("Manual", ignoreCase = true)
                }
            }
            else -> models
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Global Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    @OptIn(FlowPreview::class)
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            if (query.isBlank()) {
                _searchResults.value = SearchResults()
            } else {
                _searchResults.value = repository.globalSearch(query.trim())
            }
        }
    }

    // Helper queries for specific screens
    fun getVariantsForModel(modelId: String): Flow<List<CarVariant>> = repository.getVariantsByModel(modelId)
    fun getEngineSpecsForModel(modelId: String): Flow<List<EngineSpec>> = repository.getEngineSpecsByModel(modelId)
    fun getColoursForModel(modelId: String): Flow<List<CarColour>> = repository.getColoursByModel(modelId)
    fun getModelById(modelId: String): Flow<CarModel?> = repository.getModelById(modelId)
    fun getVariantById(variantId: String): Flow<CarVariant?> = repository.getVariantById(variantId)

    // CRM Actions
    fun addLead(lead: CustomerLead) = viewModelScope.launch { repository.insertLead(lead) }
    fun updateLead(lead: CustomerLead) = viewModelScope.launch { repository.updateLead(lead) }
    fun deleteLead(lead: CustomerLead) = viewModelScope.launch { repository.deleteLead(lead) }

    fun addTestDrive(testDrive: TestDrive) = viewModelScope.launch { repository.insertTestDrive(testDrive) }
    fun updateTestDrive(testDrive: TestDrive) = viewModelScope.launch { repository.updateTestDrive(testDrive) }

    fun addDeliveryChecklist(checklist: DeliveryChecklist) = viewModelScope.launch { repository.insertDeliveryChecklist(checklist) }
    fun updateDeliveryChecklist(checklist: DeliveryChecklist) = viewModelScope.launch { repository.updateDeliveryChecklist(checklist) }

    fun addPdiChecklist(checklist: PdiChecklist) = viewModelScope.launch { repository.insertPdiChecklist(checklist) }
    fun updatePdiChecklist(checklist: PdiChecklist) = viewModelScope.launch { repository.updatePdiChecklist(checklist) }

    fun markNotificationsRead() = viewModelScope.launch { repository.markAllNotificationsRead() }

    // Admin Panel Actions
    fun adminAddModel(model: CarModel) = viewModelScope.launch {
        repository.insertModel(model)
        addNotification("🚗 New Car Model Added", "${model.name} (${model.bodyType}) has been added to showroom inventory with starting price ${model.startingPrice}.", "Model")
    }

    fun adminDeleteModel(model: CarModel) = viewModelScope.launch { repository.deleteModel(model) }

    fun adminAddVariant(variant: CarVariant) = viewModelScope.launch {
        repository.insertVariant(variant)
        addNotification("📋 New Variant Added", "${variant.name} variant added with price ${variant.price}.", "Model")
    }

    fun adminAddOffer(offer: MonthlyOffer) = viewModelScope.launch {
        repository.insertOffer(offer)
        addNotification("💰 New Offer Update", "${offer.carModelName} ${offer.category}: ${offer.amount} available now (${offer.validity}).", "Offer")
    }

    fun adminUpdateOfferStatus(offer: MonthlyOffer, expired: Boolean) = viewModelScope.launch {
        repository.updateOffer(offer.copy(isExpired = expired))
    }

    fun adminAddEngineSpec(spec: EngineSpec) = viewModelScope.launch { repository.insertEngineSpec(spec) }
    fun adminAddColour(colour: CarColour) = viewModelScope.launch { repository.insertColour(colour) }

    fun addNotification(title: String, msg: String, category: String) = viewModelScope.launch {
        val notif = AppNotification(title = title, message = msg, timestamp = "Just now", category = category, isRead = false)
        val db = AmitDatabase.getDatabase(getApplication())
        db.amitDao().insertNotification(notif)
    }

    fun addNotification(notif: AppNotification) = viewModelScope.launch {
        val db = AmitDatabase.getDatabase(getApplication())
        db.amitDao().insertNotification(notif)
    }

    fun insertModel(model: CarModel) = adminAddModel(model)
    fun addOffer(offer: MonthlyOffer) = adminAddOffer(offer)
    fun addQuestion(question: CustomerQuestion) = viewModelScope.launch { repository.insertQuestion(question) }

    // Calculators
    fun calculateEmi(carPrice: Double, downPayment: Double, interestRate: Double, tenureYears: Int): EmiResult {
        val loanAmount = carPrice - downPayment
        if (loanAmount <= 0) return EmiResult(0.0, 0.0, downPayment)
        val r = (interestRate / 12.0) / 100.0
        val n = tenureYears * 12
        val emi = if (r > 0) {
            loanAmount * r * ((1 + r).pow(n)) / (((1 + r).pow(n)) - 1)
        } else {
            loanAmount / n
        }
        val totalPayable = (emi * n) + downPayment
        val totalInterest = (emi * n) - loanAmount
        return EmiResult(emi.roundToInt().toDouble(), totalInterest.roundToInt().toDouble(), totalPayable.roundToInt().toDouble(), loanAmount.roundToInt().toDouble())
    }

    fun calculateOnRoadPrice(exShowroom: Double, rtoPercent: Double, insurancePercent: Double, accessories: Double, warranty: Double, other: Double): OnRoadResult {
        val rto = exShowroom * (rtoPercent / 100.0)
        val insurance = exShowroom * (insurancePercent / 100.0)
        val total = exShowroom + rto + insurance + accessories + warranty + other
        return OnRoadResult(total.roundToInt().toDouble(), rto.roundToInt().toDouble(), insurance.roundToInt().toDouble())
    }

    fun calculateExchangeValue(year: Int, kmDriven: Int, condition: String, originalPrice: Double = 600000.0): ExchangeResult {
        val currentYear = 2026
        val age = (currentYear - year).coerceAtLeast(0)
        // Base depreciation ~10% per year
        var depFactor = (1.0 - (age * 0.09)).coerceAtLeast(0.20)
        // KM penalty if over 10k km per year
        val avgKm = age * 10000
        if (kmDriven > avgKm) {
            val extraKm = kmDriven - avgKm
            depFactor -= (extraKm / 10000) * 0.02
        }
        val condMultiplier = when (condition) {
            "Excellent" -> 1.05
            "Good" -> 1.0
            "Average" -> 0.90
            "Needs Repair" -> 0.75
            else -> 1.0
        }
        val estValue = (originalPrice * depFactor * condMultiplier).coerceAtLeast(50000.0)
        val minVal = (estValue * 0.92).roundToInt().toDouble()
        val maxVal = (estValue * 1.08).roundToInt().toDouble()
        return ExchangeResult(minVal, maxVal, estValue.roundToInt().toDouble())
    }
}

data class EmiResult(val emi: Double, val totalInterest: Double, val totalPayable: Double, val loanAmount: Double = 0.0)
data class OnRoadResult(val totalOnRoad: Double, val rtoAmount: Double, val insuranceAmount: Double)
data class ExchangeResult(val minValue: Double, val maxValue: Double, val estimatedValue: Double)
