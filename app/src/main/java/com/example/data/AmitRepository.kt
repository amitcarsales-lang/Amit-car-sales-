package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AmitRepository(private val dao: AmitDao) {

    val allModels: Flow<List<CarModel>> = dao.getAllModels()
    val allVariants: Flow<List<CarVariant>> = dao.getAllVariants()
    val allEngineSpecs: Flow<List<EngineSpec>> = dao.getAllEngineSpecs()
    val allColours: Flow<List<CarColour>> = dao.getAllColours()
    val allOffers: Flow<List<MonthlyOffer>> = dao.getAllOffers()
    val activeOffers: Flow<List<MonthlyOffer>> = dao.getActiveOffers()
    val expiredOffers: Flow<List<MonthlyOffer>> = dao.getExpiredOffers()
    val allQuestions: Flow<List<CustomerQuestion>> = dao.getAllQuestions()
    val allLeads: Flow<List<CustomerLead>> = dao.getAllLeads()
    val allTestDrives: Flow<List<TestDrive>> = dao.getAllTestDrives()
    val allDeliveryChecklists: Flow<List<DeliveryChecklist>> = dao.getAllDeliveryChecklists()
    val allPdiChecklists: Flow<List<PdiChecklist>> = dao.getAllPdiChecklists()
    val allNotifications: Flow<List<AppNotification>> = dao.getAllNotifications()

    fun getModelById(modelId: String): Flow<CarModel?> = dao.getModelById(modelId)
    fun getVariantsByModel(modelId: String): Flow<List<CarVariant>> = dao.getVariantsByModel(modelId)
    fun getVariantById(variantId: String): Flow<CarVariant?> = dao.getVariantById(variantId)
    fun getEngineSpecsByModel(modelId: String): Flow<List<EngineSpec>> = dao.getEngineSpecsByModel(modelId)
    fun getColoursByModel(modelId: String): Flow<List<CarColour>> = dao.getColoursByModel(modelId)

    suspend fun insertModel(model: CarModel) = dao.insertModel(model)
    suspend fun updateModel(model: CarModel) = dao.updateModel(model)
    suspend fun deleteModel(model: CarModel) = dao.deleteModel(model)

    suspend fun insertVariant(variant: CarVariant) = dao.insertVariant(variant)
    suspend fun updateVariant(variant: CarVariant) = dao.updateVariant(variant)
    suspend fun deleteVariant(variant: CarVariant) = dao.deleteVariant(variant)

    suspend fun insertEngineSpec(spec: EngineSpec) = dao.insertEngineSpec(spec)
    suspend fun updateEngineSpec(spec: EngineSpec) = dao.updateEngineSpec(spec)

    suspend fun insertColour(colour: CarColour) = dao.insertColour(colour)

    suspend fun insertOffer(offer: MonthlyOffer) = dao.insertOffer(offer)
    suspend fun updateOffer(offer: MonthlyOffer) = dao.updateOffer(offer)
    suspend fun deleteOffer(offer: MonthlyOffer) = dao.deleteOffer(offer)

    suspend fun insertQuestion(question: CustomerQuestion) = dao.insertQuestion(question)

    suspend fun insertLead(lead: CustomerLead) = dao.insertLead(lead)
    suspend fun updateLead(lead: CustomerLead) = dao.updateLead(lead)
    suspend fun deleteLead(lead: CustomerLead) = dao.deleteLead(lead)

    suspend fun insertTestDrive(testDrive: TestDrive) = dao.insertTestDrive(testDrive)
    suspend fun updateTestDrive(testDrive: TestDrive) = dao.updateTestDrive(testDrive)

    suspend fun insertDeliveryChecklist(checklist: DeliveryChecklist) = dao.insertDeliveryChecklist(checklist)
    suspend fun updateDeliveryChecklist(checklist: DeliveryChecklist) = dao.updateDeliveryChecklist(checklist)

    suspend fun insertPdiChecklist(checklist: PdiChecklist) = dao.insertPdiChecklist(checklist)
    suspend fun updatePdiChecklist(checklist: PdiChecklist) = dao.updatePdiChecklist(checklist)

    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    suspend fun globalSearch(query: String): SearchResults = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext SearchResults()
        val models = dao.searchModels(query)
        val variants = dao.searchVariants(query)
        val offers = dao.searchOffers(query)
        val questions = dao.searchQuestions(query)
        SearchResults(models, variants, offers, questions)
    }

    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val currentModels = dao.getAllModels().first()
        if (currentModels.isEmpty()) {
            seedInitialData()
        }
    }

    private suspend fun seedInitialData() {
        // Seed Models
        val models = listOf(
            CarModel("creta", "CRETA", "SUV", "₹11.00 Lakh", 1100000, "Petrol, Diesel", "Manual, IVT, Automatic", 19, "img_car_creta", "5 Seater", "433 Litres", "The undisputed leader in the SUV segment with commanding road presence, futuristic tech, panoramic sunroof, and Level 2 ADAS."),
            CarModel("verna", "VERNA", "Sedan", "₹11.00 Lakh", 1100000, "Petrol, Turbo Petrol", "Manual, IVT, 7-DCT", 14, "img_car_verna", "5 Seater", "528 Litres", "Futuristic sedan with segment-best 528L boot space, dual integrated 10.25-inch displays, and thrilling 160 PS Turbo engine."),
            CarModel("exter", "EXTER", "SUV", "₹6.13 Lakh", 613000, "Petrol, CNG", "Manual, Smart AMT", 17, "img_car_exter", "5 Seater", "391 Litres", "India's favorite compact SUV with standard 6 airbags, voice-enabled sunroof, dashcam with dual cameras, and Hy-CNG option."),
            CarModel("i20", "i20", "Hatchback", "₹7.04 Lakh", 704000, "Petrol", "Manual, IVT", 12, "img_car_i20", "5 Seater", "311 Litres", "Premium hatchback with magnetic styling, Bose 7-speaker sound system, wireless charger, and sporty dynamics."),
            CarModel("alcazar", "ALCAZAR", "SUV", "₹14.99 Lakh", 1499000, "Petrol, Diesel", "Manual, 6-AT, 7-DCT", 16, "img_car_alcazar", "6/7 Seater", "577 Litres (3rd row down)", "Grand luxury 6 & 7 seater SUV crafted for executive comfort with 2nd row captain seats, fold-out tables, and dual panoramic sunroof."),
            CarModel("venue", "VENUE", "SUV", "₹7.94 Lakh", 794000, "Petrol, Diesel, Turbo", "Manual, 7-DCT", 16, "img_car_creta", "5 Seater", "350 Litres", "Sub-4m connected compact SUV with power driver seat, Alexa home-to-car connectivity, and sporty N-Line styling options."),
            CarModel("aura", "AURA", "Sedan", "₹6.49 Lakh", 649000, "Petrol, CNG", "Manual, AMT", 10, "img_car_verna", "5 Seater", "402 Litres", "Modern family sedan with best-in-class rear legroom, factory dual cylinder CNG, and 8-inch touchscreen infotainment."),
            CarModel("grandi10", "Grand i10 NIOS", "Hatchback", "₹5.92 Lakh", 592000, "Petrol, CNG", "Manual, AMT", 11, "img_car_i20", "5 Seater", "260 Litres", "Peppy urban hatchback with projector headlamps, 6 airbags standard, rear AC vents, and exceptional fuel economy.")
        )
        dao.insertModels(models)

        // Seed Variants for Creta
        val cretaVariants = listOf(
            CarVariant(
                id = "creta_e",
                modelId = "creta",
                name = "E",
                price = "₹11.00 Lakh",
                priceValue = 1100000,
                fuel = "Petrol / Diesel",
                engine = "1.5L MPi Petrol / 1.5L U2 CRDi Diesel",
                transmission = "6-Speed Manual",
                keyFeatures = "6 Airbags, ESC, LED DRLs, Projector Headlamps, All 4 Disc Brakes",
                exteriorFeatures = "Projector Headlamps, LED DRLs, Body Colored Bumpers, 16-inch Steel Wheels with Covers, Rear Spoiler",
                interiorFeatures = "Dual Tone Dark & Light Grey Interior, D-Cut Steering Wheel, Height Adjustable Driver Seat, Front Armrest with Storage",
                comfortFeatures = "Manual AC with Rear AC Vents, Front & Rear Power Windows, Remote Central Locking, Tilt & Telescopic Steering",
                safetyFeatures = "6 Airbags Standard, Electronic Stability Control (ESC), Vehicle Stability Management (VSM), Hill-Start Assist Control (HAC), ABS with EBD, All 4 Disc Brakes, Rear Parking Sensors",
                techFeatures = "Digital Instrument Cluster with Multi Information Display, USB Type-C Fast Chargers Front & Rear",
                whatsExtra = "Base Model — Loaded with 6 Airbags, ESC, and All 4 Disc Brakes as standard!"
            ),
            CarVariant(
                id = "creta_ex",
                modelId = "creta",
                name = "EX",
                price = "₹12.21 Lakh",
                priceValue = 1221000,
                fuel = "Petrol / Diesel",
                engine = "1.5L MPi Petrol / 1.5L U2 CRDi Diesel",
                transmission = "6-Speed Manual",
                keyFeatures = "8-inch Touchscreen, Wireless CarPlay & Android Auto, Steering Audio Controls, 4 Speakers",
                exteriorFeatures = "Shark Fin Antenna, ORVM with Turn Indicators, Electric Adjustable ORVMs",
                interiorFeatures = "Sunglass Holder, Passenger Vanity Mirror, Front Map Lamps",
                comfortFeatures = "Front & Rear Speakers (4), Steering Mounted Audio & Bluetooth Controls",
                safetyFeatures = "6 Airbags, ESC, VSM, HAC, TPMS (Highline), Speed Sensing Auto Door Lock",
                techFeatures = "8-inch Touchscreen Infotainment System, Wireless Apple CarPlay & Android Auto, Voice Recognition",
                whatsExtra = "8-inch Touchscreen + Wireless Apple CarPlay & Android Auto + Steering Mounted Audio Controls + Shark Fin Antenna"
            ),
            CarVariant(
                id = "creta_s",
                modelId = "creta",
                name = "S",
                price = "₹13.43 Lakh",
                priceValue = 1343000,
                fuel = "Petrol / Diesel",
                engine = "1.5L MPi Petrol / 1.5L U2 CRDi Diesel",
                transmission = "6-Speed Manual",
                keyFeatures = "Full LED Headlamps & Taillamps, Reverse Camera, Cruise Control, Roof Rails, Rear Wiper",
                exteriorFeatures = "Quad Beam LED Headlamps, LED Connecting Taillamps, Integrated Roof Rails, Rear Wiper & Washer",
                interiorFeatures = "Rear Window Sunshades, Cooled Glovebox, Leatherette Wrapped Gear Knob",
                comfortFeatures = "Cruise Control, Rear Parking Camera with Dynamic Guidelines, Rear Defogger, Driver Window Auto Down",
                safetyFeatures = "6 Airbags, Rear Camera, ESC, All 4 Disc Brakes, Automatic Headlamps",
                techFeatures = "8-inch Touchscreen, Bluetooth, USB Video Playback, OTA System Updates",
                whatsExtra = "Quad Beam LED Headlamps & Connecting Taillamps + Cruise Control + Reverse Camera + Integrated Roof Rails"
            ),
            CarVariant(
                id = "creta_so",
                modelId = "creta",
                name = "S(O)",
                price = "₹14.36 Lakh",
                priceValue = 1436000,
                fuel = "Petrol / Diesel",
                engine = "1.5L MPi Petrol / 1.5L U2 CRDi Diesel",
                transmission = "6-Speed Manual / IVT / 6-Speed AT",
                keyFeatures = "Panoramic Sunroof, 17-inch Diamond Cut Alloys, Dual Zone Auto AC, Push Button Start",
                exteriorFeatures = "17-inch Diamond Cut Alloy Wheels, Panoramic Sunroof, Chrome Radiator Grille",
                interiorFeatures = "Push Button Start/Stop, Smart Key, Ambient Lighting (Dashboard), LED Cabin Lights",
                comfortFeatures = "Dual Zone Automatic Temperature Control (AC), Electric Folding ORVMs with Auto Fold, Drive Mode Select (Eco, Normal, Sport)",
                safetyFeatures = "6 Airbags, Traction Control Modes (Snow, Mud, Sand - AT only), Electric Parking Brake with Auto Hold (AT/IVT)",
                techFeatures = "8-inch Touchscreen, Wireless Charging Pad, Push Button Start",
                whatsExtra = "Panoramic Sunroof + 17-inch Diamond Cut Alloy Wheels + Dual Zone Automatic AC + Push Button Start with Smart Key"
            ),
            CarVariant(
                id = "creta_sx",
                modelId = "creta",
                name = "SX",
                price = "₹15.30 Lakh",
                priceValue = 1530000,
                fuel = "Petrol / Diesel",
                engine = "1.5L MPi Petrol / 1.5L U2 CRDi Diesel",
                transmission = "6-Speed Manual / IVT",
                keyFeatures = "10.25-inch HD Touchscreen, 10.25-inch Digital Cluster, Bluelink Connected Car, Sequential Indicators",
                exteriorFeatures = "Sequential Front & Rear LED Turn Indicators, Chrome Door Handles, Matt Black & Silver Skid Plates",
                interiorFeatures = "Dual Integrated 10.25-inch Screens, Leatherette Seats, Leatherette Wrapped Steering Wheel, Metallic Scuff Plates",
                comfortFeatures = "Voice Enabled Sunroof Operation, 60:40 Split Rear Seats with Recline, Rear Seat Armrest with Cupholders",
                safetyFeatures = "6 Airbags, ESC, Burglar Alarm, SOS Emergency Button on IRVM, Puddle Lamps",
                techFeatures = "10.25-inch HD Infotainment, 10.25-inch Digital Instrument Cluster, Bluelink Connected Car (60+ features), Home-to-car Alexa/Google",
                whatsExtra = "Dual Integrated 10.25-inch HD Screens + Bluelink Connected Car Tech (60+ features) + Sequential LED Indicators + Leatherette Interiors"
            ),
            CarVariant(
                id = "creta_sxo",
                modelId = "creta",
                name = "SX(O)",
                price = "₹17.24 Lakh",
                priceValue = 1724000,
                fuel = "Petrol / Diesel / Turbo",
                engine = "1.5L MPi / 1.5L CRDi / 1.5L Turbo GDi",
                transmission = "Manual / IVT / 6-AT / 7-DCT",
                keyFeatures = "Level 2 ADAS (19 features), 360-degree Camera, Ventilated Seats, Bose 8-Speaker Audio, Power Driver Seat",
                exteriorFeatures = "18-inch Diamond Cut Alloy Wheels (Turbo/AT), Red Brake Calipers (Turbo), Chrome Window Beltline",
                interiorFeatures = "8-Way Powered Driver Seat, Ventilated Front Driver & Passenger Seats, Two-tone Black & Brown Leatherette Upholstery",
                comfortFeatures = "Ventilated Front Seats, Powered Driver Seat, Bose 8-Speaker Premium Audio with Subwoofer, Electrochromic Auto-dimming IRVM",
                safetyFeatures = "Level 2 ADAS (19 autonomous features: Forward Collision Avoidance, Lane Keep Assist, Adaptive Cruise Control, Blind Spot Collision Warning, Safe Exit Warning), 360-Degree Surround View Monitor, Blind-Spot View Monitor on Cluster",
                techFeatures = "Level 2 ADAS Radar & Camera suite, Bose Premium Audio, 360 Camera, Wireless Android Auto/CarPlay via WiFi",
                whatsExtra = "Level 2 ADAS (19 Safety Features) + 360-Degree Camera + Ventilated Front Seats + Bose 8-Speaker Sound System + 8-Way Powered Driver Seat!"
            ),
            // Sample Verna variant
            CarVariant(
                id = "verna_sxo_turbo",
                modelId = "verna",
                name = "SX(O) Turbo DCT",
                price = "₹17.42 Lakh",
                priceValue = 1742000,
                fuel = "Petrol",
                engine = "1.5L Turbo GDi Petrol",
                transmission = "7-Speed DCT Automatic",
                keyFeatures = "160 PS Power, ADAS Level 2, Heated & Ventilated Seats, Bose Audio, Black Alloy Wheels",
                exteriorFeatures = "Horizontally Integrated LED DRL, Black 16-inch Alloys, Red Brake Calipers, Dual Tone Roof Option",
                interiorFeatures = "All Black Interior with Red Stitching, Ambient Lighting, 64-color Switchable Mood Lights",
                comfortFeatures = "Heated & Ventilated Front Seats, Powered Driver Seat, Smart Trunk (Auto Open)",
                safetyFeatures = "Level 2 ADAS, 6 Airbags, Front Parking Sensors, All 4 Disc Brakes",
                techFeatures = "Dual 10.25-inch Screens, Bose 8-speaker Audio, Paddle Shifters",
                whatsExtra = "160 PS Turbo Engine + 7-Speed DCT + Heated & Ventilated Seats + Smart Auto Trunk"
            ),
            // Sample Exter variant
            CarVariant(
                id = "exter_sx_connect",
                modelId = "exter",
                name = "SX Connect AMT",
                price = "₹9.15 Lakh",
                priceValue = 915000,
                fuel = "Petrol",
                engine = "1.2L Kappa Petrol",
                transmission = "5-Speed Smart AMT",
                keyFeatures = "Voice Enabled Sunroof, Dashcam with Dual Cameras, 8-inch Touchscreen, 6 Airbags",
                exteriorFeatures = "H-Signature LED DRLs, Diamond Cut Alloys, Bridge-type Roof Rails, Skid Plates",
                interiorFeatures = "Semi-Leatherette Upholstery, Footwell Lighting, Digital Cluster",
                comfortFeatures = "Voice Enabled Sunroof, Automatic AC, Rear AC Vents, Cruise Control",
                safetyFeatures = "6 Airbags Standard, Dashcam (Front & Rear Recording), ESC, Hill Start Assist",
                techFeatures = "8-inch Touchscreen, Bluelink Connected Car, Dashcam with App Connectivity",
                whatsExtra = "Dashcam with Dual Cameras + Voice Enabled Sunroof + Bluelink Connected Car"
            )
        )
        dao.insertVariants(cretaVariants)

        // Seed Engine Specs
        val engineSpecs = listOf(
            EngineSpec("eng_creta_petrol", "creta", "1.5L MPi Petrol", "1497 cc", "4 Cylinder Inline DOHC 16V", "Petrol", 4, "115 PS @ 6300 RPM", "143.8 Nm @ 4500 RPM", "6-Speed Manual / IVT Automatic", "17.4 km/l", false, "Best for city commuters seeking smooth, refined, and quiet driving with seamless automatic IVT option."),
            EngineSpec("eng_creta_diesel", "creta", "1.5L U2 CRDi Diesel", "1493 cc", "4 Cylinder Inline Turbocharged DOHC", "Diesel", 4, "116 PS @ 4000 RPM", "250 Nm @ 1500-2750 RPM", "6-Speed Manual / 6-Speed Automatic", "19.1 km/l", true, "Best for highway cruising and high annual mileage drivers seeking massive torque and best-in-class fuel economy."),
            EngineSpec("eng_creta_turbo", "creta", "1.5L Turbo GDi Petrol", "1482 cc", "4 Cylinder Inline Turbocharged GDi", "Petrol", 4, "160 PS @ 5500 RPM", "253 Nm @ 1500-3500 RPM", "7-Speed Dual Clutch Transmission (DCT)", "18.4 km/l", true, "Best for driving enthusiasts and power seekers wanting exhilarating acceleration and rapid dual-clutch gear shifts."),
            EngineSpec("eng_exter_petrol", "exter", "1.2L Kappa Petrol", "1197 cc", "4 Cylinder Inline DOHC", "Petrol / CNG", 4, "83 PS (Petrol) / 69 PS (CNG)", "113.8 Nm (Petrol) / 95.2 Nm (CNG)", "5-Speed Manual / Smart AMT", "19.4 km/l (Petrol) / 27.1 km/kg (CNG)", false, "Best for urban stop-and-go traffic with ultra-low maintenance and available factory Hy-CNG dual cylinder efficiency.")
        )
        dao.insertEngineSpecs(engineSpecs)

        // Seed Colours
        val colours = listOf(
            CarColour("col_cr_black", "creta", "Abyss Black Pearl", "#111111", false, "img_car_creta"),
            CarColour("col_cr_white", "creta", "Atlas White", "#F5F5F5", false, "img_car_creta"),
            CarColour("col_cr_khaki", "creta", "Ranger Khaki with Black Roof", "#7C7564", true, "img_car_creta"),
            CarColour("col_cr_grey", "creta", "Titan Grey", "#5A5A5A", false, "img_car_creta"),
            CarColour("col_cr_red", "creta", "Fiery Red", "#D32F2F", false, "img_car_creta"),
            CarColour("col_ve_black", "verna", "Abyss Black", "#0A0A0A", false, "img_car_verna"),
            CarColour("col_ve_white", "verna", "Atlas White", "#FFFFFF", false, "img_car_verna"),
            CarColour("col_ex_blue", "exter", "Cosmic Blue", "#1976D2", false, "img_car_exter"),
            CarColour("col_ex_khaki", "exter", "Ranger Khaki", "#8D6E63", false, "img_car_exter"),
            CarColour("col_i20_red", "i20", "Fiery Red with Black Roof", "#C62828", true, "img_car_i20"),
            CarColour("col_al_green", "alcazar", "Robust Emerald Green", "#1B5E20", false, "img_car_alcazar")
        )
        dao.insertColours(colours)

        // Seed Monthly Offers
        val offers = listOf(
            MonthlyOffer(carModelName = "CRETA", variantName = "SX & SX(O) Diesel", category = "Cash Discount", amount = "₹25,000", details = "₹25k Direct Cash Discount + ₹20k Exchange Bonus for existing Hyundai owners. Total benefit up to ₹45,000!", validity = "Valid till 31st July 2026", terms = "Applicable on retail invoicing completed in July 2026."),
            MonthlyOffer(carModelName = "VERNA", variantName = "All Turbo DCT Variants", category = "Exchange Bonus", amount = "₹30,000", details = "₹30,000 Exchange Bonus when exchanging any old sedan or SUV + ₹10,000 Corporate Employee Benefit.", validity = "Valid till 31st July 2026", terms = "Valid RC copy of old vehicle required at time of booking."),
            MonthlyOffer(carModelName = "Grand i10 NIOS", variantName = "All CNG Variants", category = "Special Offer", amount = "₹45,000", details = "₹35,000 Cash Discount + ₹10,000 Exchange Bonus on factory-fitted dual cylinder CNG models.", validity = "Valid till 31st July 2026", terms = "Limited stock available across dealerships."),
            MonthlyOffer(carModelName = "EXTER", variantName = "Smart AMT Variants", category = "Finance Offer", amount = "6.99% Interest Rate", details = "Special low interest rate of 6.99% per annum from partner banks + Zero Loan Processing Fees.", validity = "Valid till 31st July 2026", terms = "Subject to credit approval from financing bank."),
            MonthlyOffer(carModelName = "VENUE", variantName = "S(O) & SX Petrol", category = "Special Offer", amount = "₹20k + Free Warranty", details = "₹20,000 Cash Discount + Free 4th Year / 1,00,000 KM Extended Warranty Package worth ₹8,500.", validity = "Valid till 31st July 2026", terms = "Applicable for bookings made through AMIT CAR SALES assistant."),
            // Expired offer for demonstration
            MonthlyOffer(carModelName = "CRETA", variantName = "All Petrol Variants", category = "Cash Discount", amount = "₹15,000", details = "June Summer Special Cash Discount on Creta Petrol models.", validity = "Expired on 30th June 2026", terms = "No longer applicable.", isExpired = true, lastUpdated = "30 June 2026")
        )
        dao.insertOffers(offers)

        // Seed FAQs
        val questions = listOf(
            CustomerQuestion("faq_1", "Which Hyundai has CNG?", "Hyundai offers factory-fitted Hy-CNG dual cylinder technology in Grand i10 NIOS, Aura, and Exter. They deliver high fuel efficiency (~27 km/kg) without sacrificing usable boot space thanks to twin cylinder packaging under the luggage floor.", "Fuel"),
            CustomerQuestion("faq_2", "Which car has the biggest boot space?", "Hyundai Verna has the largest boot space in the sedan segment at 528 Litres, followed by Creta (433 Litres) and Alcazar (577 Litres when 3rd row is folded down).", "Specs"),
            CustomerQuestion("faq_3", "Which Creta variant has ADAS?", "Hyundai Creta offers Level 2 ADAS (Advanced Driver Assistance System with 19 autonomous safety features including Autonomous Emergency Braking, Adaptive Cruise Control, and Lane Keep Assist) starting from the SX Tech and SX(O) top variants.", "Safety"),
            CustomerQuestion("faq_4", "Petrol vs Diesel – Which is better?", "Recommend Petrol for daily city driving under 40-50 km/day for quieter cabin refinement, smooth pickup, and lower initial purchase cost. Recommend Diesel if daily running exceeds 50 km or frequent highway touring for superior torque and 20%+ better fuel economy.", "General"),
            CustomerQuestion("faq_5", "Turbo vs Naturally Aspirated?", "Naturally Aspirated (MPi) engines deliver linear, predictable, and super smooth acceleration ideal for calm city traffic. Turbo GDi engines deliver an instant surge of power and high torque at low RPMs, perfect for enthusiastic drivers and effortless highway overtaking.", "Engine"),
            CustomerQuestion("faq_6", "Which automatic car is best for city driving?", "For pure city bumper-to-bumper driving, IVT (Intelligent Variable Transmission / CVT) in Creta/Verna and Smart AMT in Exter/NIOS are best for completely jerk-free, smooth stop-and-go driving without clutch fatigue.", "Transmission")
        )
        dao.insertQuestions(questions)

        // Seed Sample Mini CRM Leads
        val leads = listOf(
            CustomerLead(name = "Rajesh Kumar", mobile = "9876543210", interestedCar = "CRETA", variant = "SX(O) Diesel AT", budget = "₹18-20 Lakhs", timeline = "Within 15 days", status = "Test Drive", followUpDate = "28 July 2026", reminderTime = "11:00 AM", notes = "Loved the panoramic sunroof and 360 camera. Evaluating exchange for his old 2019 i20."),
            CustomerLead(name = "Priya Sharma", mobile = "9811223344", interestedCar = "EXTER", variant = "SX Connect AMT", budget = "₹9-10 Lakhs", timeline = "This month", status = "Negotiation", followUpDate = "27 July 2026", reminderTime = "04:30 PM", notes = "Wants Ranger Khaki color. Asking for ₹15k extra cash discount on insurance."),
            CustomerLead(name = "Vikram Singh", mobile = "9988776655", interestedCar = "VERNA", variant = "SX(O) Turbo DCT", budget = "₹18 Lakhs", timeline = "Next month", status = "Contacted", followUpDate = "02 Aug 2026", reminderTime = "10:00 AM", notes = "Enquired via WhatsApp about 160 PS power specs and ADAS features.")
        )
        leads.forEach { dao.insertLead(it) }

        // Seed Test Drives
        val testDrives = listOf(
            TestDrive(customerName = "Rajesh Kumar", mobile = "9876543210", carModel = "CRETA", variant = "SX(O) Diesel AT", date = "27 July 2026", time = "11:30 AM", status = "Scheduled"),
            TestDrive(customerName = "Ananya Desai", mobile = "9123456789", carModel = "EXTER", variant = "SX AMT", date = "26 July 2026", time = "03:00 PM", status = "Completed")
        )
        testDrives.forEach { dao.insertTestDrive(it) }

        // Seed Checklists
        val delivery = DeliveryChecklist(customerName = "Ananya Desai", carModel = "EXTER SX AMT Blue", deliveryDate = "28 July 2026", docInvoice = true, docInsurance = true, docRto = true, docRegistration = false, vehPdi = true, vehFuel = true, vehAccessories = true, vehSpareWheel = true, vehToolkit = true, vehManual = true, custFeatures = false, custInfotainment = false, custConnectedCar = false, custWarranty = false, notes = "Pending final registration number plate attachment tomorrow morning.", isSigned = false)
        dao.insertDeliveryChecklist(delivery)

        val pdi = PdiChecklist(carModel = "CRETA SX(O) White", vinNumber = "MALC381BLRM102934", engineNumber = "D4FA293841", regNumber = "Unregistered", extPaint = true, extScratches = true, extDents = true, extGlass = true, intSeats = true, intDash = true, intInfotainment = true, mechEngine = true, mechBattery = true, mechTyres = true, overallStatus = "Pass", notes = "PDI Inspected. Battery voltage 12.6V. Paint and interior condition pristine. Ready for showroom display.")
        dao.insertPdiChecklist(pdi)

        // Seed Notifications
        val notifications = listOf(
            AppNotification(title = "🔔 New Offer Update", message = "Creta July 2026 offers have been updated. Direct cash discount up to ₹25,000 available now.", timestamp = "26 Jul 2026", category = "Offer", isRead = false),
            AppNotification(title = "🚗 New Model Update", message = "Hyundai Alcazar 6 & 7 seater luxury SUV specification sheet and price list published.", timestamp = "25 Jul 2026", category = "Model", isRead = false),
            AppNotification(title = "💰 Finance Alert", message = "Special 6.99% low interest rate scheme introduced for Exter and Venue retail bookings.", timestamp = "24 Jul 2026", category = "Price", isRead = true),
            AppNotification(title = "⚡ System Ready", message = "AMIT CAR SALES assistant database loaded offline. Ready for instant showroom customer interactions!", timestamp = "23 Jul 2026", category = "General", isRead = true)
        )
        dao.insertNotifications(notifications)
    }
}

data class SearchResults(
    val models: List<CarModel> = emptyList(),
    val variants: List<CarVariant> = emptyList(),
    val offers: List<MonthlyOffer> = emptyList(),
    val questions: List<CustomerQuestion> = emptyList()
)
