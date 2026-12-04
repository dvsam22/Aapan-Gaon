package com.dv.apna.core.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data class Splash(
        val notificationId: String? = null,
        val notificationType: String? = null
    ) : Route

    @Serializable
    data object ChangeVillage : Route

    @Serializable
    data object Login : Route

    @Serializable
    data object MainGraph : Route

    @Serializable
    data object Home : Route

    @Serializable
    data object Posts : Route

    @Serializable
    data object CreatePost : Route

    @Serializable
    data object ReportPost : Route

    @Serializable
    data object EditProfile : Route

    @Serializable
    data object Health : Route

    @Serializable
    data object Doctors : Route

    @Serializable
    data object Hospitals : Route

    @Serializable
    data object Pharmacy : Route

    @Serializable
    data class HealthCategory(val categoryId: String, val title: String) : Route

    @Serializable
    data object Ambulance : Route

    @Serializable
    data object Police : Route

    @Serializable
    data object Mandi : Route

    @Serializable
    data object TodayMarket : Route

    @Serializable
    data object LocalBuyers : Route

    @Serializable
    data class MandiCategory(val categoryId: String, val title: String) : Route

    @Serializable
    data object DailyFood : Route

    @Serializable
    data class DailyFoodCategory(val categoryId: String, val title: String) : Route

    @Serializable
    data object Electronic : Route

    @Serializable
    data class ElectronicCategory(val categoryId: String, val title: String) : Route

    @Serializable
    data object Fashion : Route

    @Serializable
    data class FashionCategory(val categoryId: String, val title: String) : Route

    @Serializable
    data object OtherDailyNeeds : Route

    @Serializable
    data class OtherDailyNeedsCategory(val categoryId: String, val title: String) : Route

    @Serializable
    data object Construction : Route

    @Serializable
    data object BricksSuppliers : Route

    @Serializable
    data object MaterialShops : Route

    @Serializable
    data object HardwareShops : Route

    @Serializable
    data class ConstructionDetail(val categoryId: String, val title: String) : Route

    @Serializable
    data class LabourDetails(val category: String) : Route

    @Serializable
    data object Transport : Route

    @Serializable
    data class TransportDetails(val categoryId: String, val categoryName: String) : Route

    @Serializable
    data object FamilyFunction : Route

    @Serializable
    data class FamilyFunctionDetails(val categoryId: String) : Route

    @Serializable
    data object Education : Route

    @Serializable
    data class EducationDetails(val categoryId: String, val title: String) : Route

    @Serializable
    data object LegalPanchayat : Route

    @Serializable
    data class LegalPanchayatDetails(val categoryId: String, val title: String) : Route

    @Serializable
    data object News : Route

    @Serializable
    data class NewsDetails(val id: String) : Route

    @Serializable
    data class NoticeDetails(val id: String) : Route

    @Serializable
    data object Notifications : Route

    @Serializable
    data class NotificationDetails(val id: String) : Route

    @Serializable
    data object Settings : Route

    @Serializable
    data object AboutUs : Route

    @Serializable
    data object PrivacyPolicy : Route

    @Serializable
    data object TermsAndConditions : Route

    @Serializable
    data object AddBusiness : Route

    @Serializable
    data class DynamicHub(val categoryId: String, val title: String) : Route

    @Serializable
    data class DynamicServiceList(
        val categoryId: String,
        val subCategoryId: String,
        val title: String,
        val collectionName: String? = null
    ) : Route
}
