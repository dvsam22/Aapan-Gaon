package com.dv.apna.core.catalog

import androidx.annotation.DrawableRes
import com.dv.apna.R

object ServiceIconMapper {

    @DrawableRes
    fun resolve(iconKey: String?): Int {
        return when (iconKey?.lowercase()?.trim()) {
            // Top-level categories
            "construction" -> R.drawable.construction
            "labour" -> R.drawable.labour
            "mandi" -> R.drawable.mandi
            "transport" -> R.drawable.transport
            "news", "local_news" -> R.drawable.local_news
            "health" -> R.drawable.health
            "family_function", "ic_family_function" -> R.drawable.ic_family_function
            "education", "ic_education" -> R.drawable.ic_education
            "legal_panchayat", "ic_lawyer_leader" -> R.drawable.ic_lawyer_leader
            "daily_food", "ic_catering" -> R.drawable.ic_catering
            "electronic", "ic_lightbulb" -> R.drawable.ic_lightbulb
            "fashion", "tailor" -> R.drawable.tailor
            "other_daily_needs", "ic_shopping_checklist" -> R.drawable.ic_shopping_checklist

            // Sub-category icons
            "bricks" -> R.drawable.iv_bricks
            "sand" -> R.drawable.construction
            "hardware" -> R.drawable.hardware_shops
            "electrician" -> R.drawable.electrician
            "ic_cooking_pot" -> R.drawable.ic_cooking_pot
            "market" -> R.drawable.market
            "person" -> R.drawable.person
            "crops" -> R.drawable.crops
            "ic_camera" -> R.drawable.ic_camera
            "ic_decor" -> R.drawable.ic_decor
            "ic_document_munshi" -> R.drawable.ic_document_munshi
            "local_buyer" -> R.drawable.local_buyer
            "ic_marriage_hall" -> R.drawable.ic_marriage_hall
            "receipt" -> R.drawable.receipt
            "doctor" -> R.drawable.doctor
            "hospital" -> R.drawable.hospital
            "medical_store" -> R.drawable.pharmecy
            "ambulance" -> R.drawable.ambulance
            "ic_tent" -> R.drawable.ic_family_function
            "ic_dj_sound" -> R.drawable.ic_family_function

            else -> R.drawable.ic_shopping_checklist
        }
    }
}
