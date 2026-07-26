package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "car_models")
data class CarModel(
    @PrimaryKey val id: String,
    val name: String,
    val bodyType: String, // "Hatchback", "Sedan", "SUV"
    val startingPrice: String, // e.g. "₹11.00 Lakh"
    val startingPriceValue: Int = 1000000, // e.g. 1100000 for sorting/filtering
    val fuelTypes: String, // e.g. "Petrol, Diesel"
    val transmissions: String, // e.g. "Manual, Automatic, IVT"
    val variantsCount: Int,
    val imageResName: String, // e.g. "img_car_creta"
    val seatingCapacity: String = "5 Seater",
    val bootSpace: String = "433 Litres",
    val overview: String = "The undisputed leader in the SUV segment with commanding road presence, futuristic tech, and supreme comfort.",
    val brand: String = "Hyundai"
)

@Entity(tableName = "car_variants")
data class CarVariant(
    @PrimaryKey val id: String,
    val modelId: String, // e.g. "creta"
    val name: String, // e.g. "S(O)", "SX(O)"
    val price: String, // e.g. "₹14.32 Lakh"
    val priceValue: Int, // e.g. 1432000
    val fuel: String, // "Petrol" or "Diesel" or "CNG"
    val engine: String, // e.g. "1.5L MPi Petrol"
    val transmission: String, // "Manual", "IVT", "Automatic", "DCT"
    val keyFeatures: String, // comma separated summary
    val exteriorFeatures: String, // e.g. "LED Headlamps, LED DRLs, Roof Rails, 17-inch Diamond Cut Alloy Wheels"
    val interiorFeatures: String, // e.g. "10.25-inch HD Touchscreen, Digital Cluster, Wireless Phone Charging, Ambient Lighting"
    val comfortFeatures: String, // e.g. "Automatic Dual Zone AC, Ventilated Seats, Panoramic Sunroof, Rear AC Vents"
    val safetyFeatures: String, // e.g. "6 Airbags, ESC, ADAS Level 2, 360-degree Camera, TPMS"
    val techFeatures: String, // e.g. "Bluelink Connected Car, Apple CarPlay, Android Auto, Bose Premium Sound"
    val whatsExtra: String // Comparison vs previous variant e.g. "Panoramic Sunroof, 17-inch Alloys, Wireless Charger"
)

@Entity(tableName = "engine_specs")
data class EngineSpec(
    @PrimaryKey val id: String,
    val modelId: String,
    val name: String, // e.g. "1.5L U2 CRDi Diesel"
    val capacity: String, // "1493 cc"
    val engineType: String, // "4 Cylinder Inline DOHC"
    val fuelType: String, // "Diesel"
    val cylinders: Int = 4,
    val maxPower: String, // "116 PS @ 4000 RPM"
    val maxTorque: String, // "250 Nm @ 1500-2750 RPM"
    val transmission: String, // "6-Speed Manual / 6-Speed Automatic"
    val mileage: String, // "19.1 km/l"
    val isTurbo: Boolean = true,
    val bestFor: String = "Best for customers who drive long distances and want better highway performance with high fuel efficiency."
)

@Entity(tableName = "car_colours")
data class CarColour(
    @PrimaryKey val id: String,
    val modelId: String,
    val name: String, // e.g. "Abyss Black Pearl", "Atlas White with Black Roof"
    val hexCode: String, // e.g. "#111111"
    val isDualTone: Boolean = false,
    val imageResName: String = "img_car_creta"
)

@Entity(tableName = "monthly_offers")
data class MonthlyOffer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val carModelName: String,
    val variantName: String,
    val category: String, // "Cash Discount", "Exchange Bonus", "Corporate Offer", "Finance Offer", "Special Offer"
    val amount: String, // e.g. "₹35,000"
    val details: String, // e.g. "₹20k Cash Discount + ₹15k Exchange Bonus for existing Hyundai owners"
    val validity: String = "Valid till 31st July 2026",
    val terms: String = "Applicable on select retail deliveries. Check showroom for stock availability.",
    val isExpired: Boolean = false,
    val lastUpdated: String = "26 July 2026"
)

@Entity(tableName = "customer_questions")
data class CustomerQuestion(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val question: String,
    val answer: String,
    val category: String = "General",
    val carModel: String = "ALL MODELS",
    val keyTalkingPoint: String = "Emphasize high reliability, standard warranty, and ready showroom availability."
)

@Entity(tableName = "customer_leads")
data class CustomerLead(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val mobile: String,
    val interestedCar: String,
    val variant: String,
    val budget: String,
    val timeline: String, // e.g. "Within 15 days", "This month", "Next month"
    val status: String = "New", // "New", "Contacted", "Follow-Up", "Test Drive", "Negotiation", "Booked", "Delivered", "Lost"
    val followUpDate: String,
    val reminderTime: String = "10:30 AM",
    val notes: String = "Customer looking for White color with Sunroof. Exchange old i10."
)

@Entity(tableName = "test_drives")
data class TestDrive(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val mobile: String,
    val carModel: String,
    val variant: String,
    val date: String,
    val time: String,
    val status: String = "Scheduled" // "Scheduled", "Completed", "Cancelled"
)

@Entity(tableName = "delivery_checklists")
data class DeliveryChecklist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val carModel: String,
    val deliveryDate: String,
    val docInvoice: Boolean = false,
    val docInsurance: Boolean = false,
    val docRto: Boolean = false,
    val docRegistration: Boolean = false,
    val vehPdi: Boolean = false,
    val vehFuel: Boolean = false,
    val vehAccessories: Boolean = false,
    val vehSpareWheel: Boolean = false,
    val vehToolkit: Boolean = false,
    val vehManual: Boolean = false,
    val custFeatures: Boolean = false,
    val custInfotainment: Boolean = false,
    val custConnectedCar: Boolean = false,
    val custWarranty: Boolean = false,
    val notes: String = "",
    val isSigned: Boolean = false
)

@Entity(tableName = "pdi_checklists")
data class PdiChecklist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val carModel: String,
    val vinNumber: String,
    val engineNumber: String,
    val regNumber: String = "",
    val extPaint: Boolean = true,
    val extScratches: Boolean = true,
    val extDents: Boolean = true,
    val extGlass: Boolean = true,
    val intSeats: Boolean = true,
    val intDash: Boolean = true,
    val intInfotainment: Boolean = true,
    val mechEngine: Boolean = true,
    val mechBattery: Boolean = true,
    val mechTyres: Boolean = true,
    val overallStatus: String = "Pass", // "Pass", "Fail", "Pending"
    val notes: String = "PDI Inspected. Battery voltage 12.6V. Paint condition pristine."
)

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: String = "Just now",
    val category: String = "Offer", // "Offer", "Price", "Model", "General"
    val isRead: Boolean = false
)
