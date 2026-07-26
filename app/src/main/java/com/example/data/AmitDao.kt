package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface AmitDao {
    // Car Models
    @Query("SELECT * FROM car_models ORDER BY startingPriceValue ASC")
    fun getAllModels(): Flow<List<CarModel>>

    @Query("SELECT * FROM car_models WHERE id = :modelId")
    fun getModelById(modelId: String): Flow<CarModel?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModels(models: List<CarModel>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModel(model: CarModel)

    @Update
    suspend fun updateModel(model: CarModel)

    @Delete
    suspend fun deleteModel(model: CarModel)

    // Car Variants
    @Query("SELECT * FROM car_variants WHERE modelId = :modelId ORDER BY priceValue ASC")
    fun getVariantsByModel(modelId: String): Flow<List<CarVariant>>

    @Query("SELECT * FROM car_variants ORDER BY priceValue ASC")
    fun getAllVariants(): Flow<List<CarVariant>>

    @Query("SELECT * FROM car_variants WHERE id = :variantId")
    fun getVariantById(variantId: String): Flow<CarVariant?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariants(variants: List<CarVariant>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariant(variant: CarVariant)

    @Update
    suspend fun updateVariant(variant: CarVariant)

    @Delete
    suspend fun deleteVariant(variant: CarVariant)

    // Engine Specs
    @Query("SELECT * FROM engine_specs WHERE modelId = :modelId")
    fun getEngineSpecsByModel(modelId: String): Flow<List<EngineSpec>>

    @Query("SELECT * FROM engine_specs")
    fun getAllEngineSpecs(): Flow<List<EngineSpec>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEngineSpecs(specs: List<EngineSpec>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEngineSpec(spec: EngineSpec)

    @Update
    suspend fun updateEngineSpec(spec: EngineSpec)

    // Colours
    @Query("SELECT * FROM car_colours WHERE modelId = :modelId")
    fun getColoursByModel(modelId: String): Flow<List<CarColour>>

    @Query("SELECT * FROM car_colours")
    fun getAllColours(): Flow<List<CarColour>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertColours(colours: List<CarColour>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertColour(colour: CarColour)

    // Monthly Offers
    @Query("SELECT * FROM monthly_offers ORDER BY id DESC")
    fun getAllOffers(): Flow<List<MonthlyOffer>>

    @Query("SELECT * FROM monthly_offers WHERE isExpired = 0 ORDER BY id DESC")
    fun getActiveOffers(): Flow<List<MonthlyOffer>>

    @Query("SELECT * FROM monthly_offers WHERE isExpired = 1 ORDER BY id DESC")
    fun getExpiredOffers(): Flow<List<MonthlyOffer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<MonthlyOffer>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: MonthlyOffer)

    @Update
    suspend fun updateOffer(offer: MonthlyOffer)

    @Delete
    suspend fun deleteOffer(offer: MonthlyOffer)

    // Customer Questions (FAQs)
    @Query("SELECT * FROM customer_questions")
    fun getAllQuestions(): Flow<List<CustomerQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<CustomerQuestion>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: CustomerQuestion)

    // Customer Leads (Mini CRM)
    @Query("SELECT * FROM customer_leads ORDER BY id DESC")
    fun getAllLeads(): Flow<List<CustomerLead>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: CustomerLead)

    @Update
    suspend fun updateLead(lead: CustomerLead)

    @Delete
    suspend fun deleteLead(lead: CustomerLead)

    // Test Drives
    @Query("SELECT * FROM test_drives ORDER BY id DESC")
    fun getAllTestDrives(): Flow<List<TestDrive>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestDrive(testDrive: TestDrive)

    @Update
    suspend fun updateTestDrive(testDrive: TestDrive)

    // Checklists
    @Query("SELECT * FROM delivery_checklists ORDER BY id DESC")
    fun getAllDeliveryChecklists(): Flow<List<DeliveryChecklist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeliveryChecklist(checklist: DeliveryChecklist)

    @Update
    suspend fun updateDeliveryChecklist(checklist: DeliveryChecklist)

    @Query("SELECT * FROM pdi_checklists ORDER BY id DESC")
    fun getAllPdiChecklists(): Flow<List<PdiChecklist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdiChecklist(checklist: PdiChecklist)

    @Update
    suspend fun updatePdiChecklist(checklist: PdiChecklist)

    // Notifications
    @Query("SELECT * FROM app_notifications ORDER BY id DESC")
    fun getAllNotifications(): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<AppNotification>)

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    // Global Search Helpers
    @Query("SELECT * FROM car_models WHERE name LIKE '%' || :query || '%' OR bodyType LIKE '%' || :query || '%' OR fuelTypes LIKE '%' || :query || '%' OR overview LIKE '%' || :query || '%'")
    suspend fun searchModels(query: String): List<CarModel>

    @Query("SELECT * FROM car_variants WHERE name LIKE '%' || :query || '%' OR modelId LIKE '%' || :query || '%' OR fuel LIKE '%' || :query || '%' OR engine LIKE '%' || :query || '%' OR transmission LIKE '%' || :query || '%' OR keyFeatures LIKE '%' || :query || '%' OR safetyFeatures LIKE '%' || :query || '%' OR techFeatures LIKE '%' || :query || '%'")
    suspend fun searchVariants(query: String): List<CarVariant>

    @Query("SELECT * FROM monthly_offers WHERE carModelName LIKE '%' || :query || '%' OR variantName LIKE '%' || :query || '%' OR details LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%'")
    suspend fun searchOffers(query: String): List<MonthlyOffer>

    @Query("SELECT * FROM customer_questions WHERE question LIKE '%' || :query || '%' OR answer LIKE '%' || :query || '%'")
    suspend fun searchQuestions(query: String): List<CustomerQuestion>
}
