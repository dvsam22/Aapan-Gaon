package com.dv.apna.core.catalog.data

import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.catalog.domain.model.ServiceSubCategoryModel

object DefaultServiceCatalog {

    val categories: List<ServiceCategoryModel> = listOf(
        ServiceCategoryModel(
            id = "construction",
            title = "मकान निर्माण Construction",
            iconKey = "construction",
            order = 1,
            layoutType = "staggered",
            routeKey = "construction",
            subCategories = listOf(
                ServiceSubCategoryModel("construction_engineer", "Engineer नक्शा", "construction", order = 1, collectionName = "construction"),
                ServiceSubCategoryModel("construction_contractor", "Rajmistri राजमिस्त्री", "rajmistri", order = 2, collectionName = "construction"),
                ServiceSubCategoryModel("bricks", "Bricks ईंट-ब्लॉक", "bricks", order = 3, routeKey = "bricks", collectionName = "construction"),
                ServiceSubCategoryModel("materials", "Cement बालू-सरिया", "sand", order = 4, routeKey = "materials", collectionName = "construction"),
                ServiceSubCategoryModel("hardware", "Hardware हार्डवेयर-पेंट", "hardware", order = 5, routeKey = "hardware", collectionName = "construction"),
                ServiceSubCategoryModel("construction_tiles_sanitary", "Tiles मिस्त्री", "ic_decor", order = 6, collectionName = "construction"),
                ServiceSubCategoryModel("construction_water_tanker", "Water Tanker टैंकर", "transport", order = 7, collectionName = "construction"),
                ServiceSubCategoryModel("linter_machine", "Linter लिन्टर मशीन", "ic_linter_machine", order = 8, collectionName = "construction"),
                ServiceSubCategoryModel("shuttering", "Shuttering शटरिंग", "ic_shuttering", order = 9, collectionName = "construction"),
                ServiceSubCategoryModel("construction_electrician", "Electrician बिजली", "electrician", order = 10, collectionName = "construction"),
                ServiceSubCategoryModel("construction_plumber", "Plumber नल मिस्त्री", "plumber", order = 11, collectionName = "construction"),
                ServiceSubCategoryModel("construction_painter", "Painter पेंटर", "painter", order = 12, collectionName = "construction"),
                ServiceSubCategoryModel("construction_carpenter_furniture", "Carpenter बढ़ई", "carpenter", order = 13, collectionName = "construction"),
                ServiceSubCategoryModel("labour", "Labour मजदूर", "labour", order = 14, collectionName = "construction"),
                ServiceSubCategoryModel("construction_glass_aluminium", "Glass & Aluminium", "ic_decor", order = 15, collectionName = "construction"),
                ServiceSubCategoryModel("construction_pop_pvc", "POP & PVC सीलिंग", "construction", order = 16, collectionName = "construction"),
                ServiceSubCategoryModel("construction_welding", "Welding वेल्डिंग", "construction", order = 17, collectionName = "construction"),
                ServiceSubCategoryModel("construction_rcc_tank", "RCC Tank पानी टंकी", "construction", order = 18, collectionName = "construction"),
                ServiceSubCategoryModel("construction_tin_shed", "Tin Shed टीन शेड", "construction", order = 19, collectionName = "construction")
            )
        ),
        ServiceCategoryModel(
            id = "mandi",
            title = "किसान मंडी Mandi",
            iconKey = "mandi",
            order = 3,
            layoutType = "staggered",
            routeKey = "mandi",
            subCategories = listOf(
                ServiceSubCategoryModel("today_market", "मंडी भाव Mandi", "mandi", order = 1, routeKey = "today_market", collectionName = "mandi", subtitle = "Live Daily Crop Prices"),
                ServiceSubCategoryModel("plant_nursery", "पौध नर्सरी Nursery", "crops", order = 2, collectionName = "mandi", subtitle = "Plants & Saplings"),
                ServiceSubCategoryModel("kisan_bazaar", "खाद-बीज Kisan", "mandi", order = 3, collectionName = "mandi", subtitle = "Seeds & Fertilizers"),
                ServiceSubCategoryModel("agri_machines", "खेती मशीन Agri", "transport", order = 4, collectionName = "mandi", subtitle = "Farm Equipment"),
                ServiceSubCategoryModel("local_buyers", "गल्ला व्यापारी Buyer", "local_buyer", order = 5, routeKey = "local_buyers", collectionName = "mandi", subtitle = "Direct Crop Buyers"),
                ServiceSubCategoryModel("agri_advisor", "खेती सलाह Advisor", "doctor", order = 6, collectionName = "mandi", subtitle = "Crop & Soil Guidance"),
                ServiceSubCategoryModel("fruit_veg_shop", "फल-सब्ज़ी Fruit", "crops", order = 7, collectionName = "mandi", subtitle = "Fresh Farm Sabzi & Fruits")
            )
        ),
        ServiceCategoryModel(
            id = "transport",
            title = "वाहन भाड़ा Transport",
            iconKey = "transport",
            order = 4,
            layoutType = "staggered",
            routeKey = "transport",
            subCategories = listOf(
                ServiceSubCategoryModel("two_wheeler", "Bike बाइक भाड़ा", "transport", order = 1, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("three_wheeler", "Auto ई-रिक्शा", "pickup", order = 2, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("car", "Car बोलेरो-कार", "iv_car", order = 3, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("loader", "Pickup माल ढुलाई", "ic_loader", order = 4, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("tractor", "Tractor ट्रैक्टर", "ic_loader", order = 5, collectionName = "transport", subtitle = "Trolley, Thresher & Farm Rental"),
                ServiceSubCategoryModel("daily_service", "सवारी गाड़ी Daily", "pickup", order = 6, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("jcb", "JCB जेसीबी", "ic_jcb", order = 7, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("dumper_truck", "Dumper डंपर-ट्रक", "ic_loader", order = 8, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("new_vehicle", "New Vehicle शोरूम", "iv_car", order = 9, collectionName = "transport", subtitle = "Rentals & Transport"),
                ServiceSubCategoryModel("vehicle_repair", "Repair रिपेयरिंग", "construction", order = 10, collectionName = "transport", subtitle = "Bike & Car Mechanic"),
                ServiceSubCategoryModel("drivers", "Driver ड्राइवर", "person", order = 11, collectionName = "transport", subtitle = "Rentals & Transport")
            )
        ),
        ServiceCategoryModel(
            id = "news",
            title = "गाँव खबरें News",
            iconKey = "news",
            order = 5,
            layoutType = "staggered",
            routeKey = "news"
        ),
        ServiceCategoryModel(
            id = "health",
            title = "डॉक्टर अस्पताल Health",
            iconKey = "health",
            order = 6,
            layoutType = "staggered",
            routeKey = "health",
            subCategories = listOf(
                ServiceSubCategoryModel("pharmacy", "Medical दवाई दुकान", "medical_store", order = 1, routeKey = "pharmacy", collectionName = "health", subtitle = "Medical & Pharmacy Stores"),
                ServiceSubCategoryModel("general_physician", "सामान्य डॉक्टर General", "doctor", order = 2, collectionName = "health", subtitle = "General Doctors & Clinics"),
                ServiceSubCategoryModel("eye_specialist", "आँख डॉक्टर Eye", "doctor", order = 3, collectionName = "health", subtitle = "Eye Checkup & Optical"),
                ServiceSubCategoryModel("dentist", "दाँत डॉक्टर Dentist", "doctor", order = 4, collectionName = "health", subtitle = "Dental Care & Clinics"),
                ServiceSubCategoryModel("gynecologist", "महिला डॉक्टर Lady", "doctor", order = 5, collectionName = "health", subtitle = "Women & Maternity Care"),
                ServiceSubCategoryModel("child_specialist", "बच्चों के डॉक्टर Child", "doctor", order = 6, collectionName = "health", subtitle = "Pediatricians & Child Care"),
                ServiceSubCategoryModel("animal_doctor", "पशु डॉक्टर Vet", "doctor", order = 7, collectionName = "health", subtitle = "Veterinary & Livestock Care"),
                ServiceSubCategoryModel("lab_xray", "Lab खून जाँच", "hospital_bed", order = 8, collectionName = "health", subtitle = "Blood Test, X-Ray & Diagnostics"),
                ServiceSubCategoryModel("desi_treatment", "देसी इलाज Desi", "ic_organic_remedy", order = 9, collectionName = "health", subtitle = "Ayurvedic & Desi Remedies"),
                ServiceSubCategoryModel("doctor", "Doctors डॉक्टर", "doctor", order = 10, routeKey = "doctor", collectionName = "health", subtitle = "All Local Doctors"),
                ServiceSubCategoryModel("hospital", "Hospital अस्पताल", "hospital", order = 11, routeKey = "hospital", collectionName = "health", subtitle = "Hospitals & Nursing Homes")
            )
        ),
        ServiceCategoryModel(
            id = "family_function",
            title = "शादी-ब्याह Wedding",
            iconKey = "family_function",
            order = 7,
            layoutType = "staggered",
            routeKey = "family_function",
            subCategories = listOf(
                ServiceSubCategoryModel("pandit_ji", "पंडित जी Pandit", "person", order = 1, collectionName = "family_functions", subtitle = "Vedic Rituals & Pooja"),
                ServiceSubCategoryModel("wedding_card", "शादी कार्ड Card", "receipt", order = 2, collectionName = "family_functions", subtitle = "Invitation Cards & Printing"),
                ServiceSubCategoryModel("pooja_samagri", "पूजा सामान Pooja", "ic_decor", order = 3, collectionName = "family_functions", subtitle = "Pooja Items & Samagri"),
                ServiceSubCategoryModel("marriage_halls", "बारात घर Hall", "ic_marriage_hall", order = 4, collectionName = "family_functions", subtitle = "Banquet Halls & Lawns"),
                ServiceSubCategoryModel("tent", "Tent टेंट हाउस", "ic_tent", order = 5, collectionName = "family_functions", subtitle = "Tent House & Lighting"),
                ServiceSubCategoryModel("catering", "Halwai / बावर्ची", "ic_catering", order = 6, collectionName = "family_functions", subtitle = "Wedding Catering & Cook"),
                ServiceSubCategoryModel("dj", "DJ बाजा", "ic_music", order = 7, collectionName = "family_functions", subtitle = "DJ, Sound & Band"),
                ServiceSubCategoryModel("photo", "Photo वीडियो", "ic_camera", order = 8, collectionName = "family_functions", subtitle = "Wedding Photography & Video"),
                ServiceSubCategoryModel("jewellery", "Jewellery सोना-चाँदी", "ic_family_function", order = 9, collectionName = "family_functions", subtitle = "Bridal & Festive Jewellery"),
                ServiceSubCategoryModel("salon_parlor", "Salon पार्लर-नाई", "person", order = 10, collectionName = "family_functions", subtitle = "Bridal Makeup & Grooming"),
                ServiceSubCategoryModel("mehndi", "Mehndi मेहंदी", "ic_decor", order = 11, collectionName = "family_functions", subtitle = "Bridal Mehndi Artists"),
                ServiceSubCategoryModel("wedding_clothes", "शादी कपड़े Rent", "tailor", order = 12, collectionName = "family_functions", subtitle = "Sherwani & Lehenga Rental"),
                ServiceSubCategoryModel("pagdi_talwar", "पगड़ी-तलवार Pagdi", "person", order = 13, collectionName = "family_functions", subtitle = "Safa, Pagdi & Talwar"),
                ServiceSubCategoryModel("ghodi_baggi", "घोड़ी-बग्गी Baggi", "iv_car", order = 14, collectionName = "family_functions", subtitle = "Baraat Ghodi & Baggi"),
                ServiceSubCategoryModel("flower_car_decor", "फूल सजावट Decor", "ic_decor", order = 15, collectionName = "family_functions", subtitle = "Car & Mandap Flower Decor"),
                ServiceSubCategoryModel("utensils_furniture", "बर्तन-कुर्सी Tent", "ic_catering", order = 16, collectionName = "family_functions", subtitle = "Bartan, Chairs & Tables"),
                ServiceSubCategoryModel("disposable_water_ice", "पत्तल-पानी-बर्फ", "ic_catering", order = 17, collectionName = "family_functions", subtitle = "Water, Ice & Disposables")
            )
        ),
        ServiceCategoryModel(
            id = "education",
            title = "शिक्षा Education",
            iconKey = "education",
            order = 8,
            layoutType = "staggered",
            routeKey = "education",
            subCategories = listOf(
                ServiceSubCategoryModel("coaching_centers", "Coaching कोचिंग", "ic_coaching", order = 1, collectionName = "education", subtitle = "Exam Prep & Tuitions"),
                ServiceSubCategoryModel("college_university", "College कॉलेज", "ic_school", order = 2, collectionName = "education", subtitle = "Higher Education & Degrees"),
                ServiceSubCategoryModel("private_schools", "School स्कूल", "ic_school", order = 3, collectionName = "education", subtitle = "Schools & Convents"),
                ServiceSubCategoryModel("home_tutors", "Home Tutor टीचर", "ic_teacher", order = 4, collectionName = "education", subtitle = "1-on-1 Home Tuition"),
                ServiceSubCategoryModel("skill_centers", "Computer कंप्यूटर", "ic_computer_skill", order = 5, collectionName = "education", subtitle = "Computer & Vocational Skills"),
                ServiceSubCategoryModel("beauty_parlour_classes", "Parlour पार्लर क्लास", "ic_education", order = 6, collectionName = "education", subtitle = "Salon & Makeup Training"),
                ServiceSubCategoryModel("dance_music_classes", "Dance & Music", "ic_music", order = 7, collectionName = "education", subtitle = "Music, Singing & Dance"),
                ServiceSubCategoryModel("drawing_art_classes", "Drawing चित्रकला", "ic_decor", order = 8, collectionName = "education", subtitle = "Art & Painting"),
                ServiceSubCategoryModel("hostel_facility", "Hostel हॉस्टल", "ic_marriage_hall", order = 9, collectionName = "education", subtitle = "Student Lodging & PG"),
                ServiceSubCategoryModel("yoga_gym_classes", "Yoga & Gym जिम", "ic_education", order = 10, collectionName = "education", subtitle = "Fitness & Yoga"),
                ServiceSubCategoryModel("sports_games_classes", "Sports खेलकूद", "ic_education", order = 11, collectionName = "education", subtitle = "Sports & Academy"),
                ServiceSubCategoryModel("driving_classes", "Driving गाड़ी सीखें", "iv_car", order = 12, collectionName = "education", subtitle = "Car & Bike Driving School"),
                ServiceSubCategoryModel("stationery_shop", "Books किताब-कॉपी", "receipt", order = 13, collectionName = "education", subtitle = "Books & School Supplies")
            )
        ),
        ServiceCategoryModel(
            id = "legal_panchayat",
            title = "प्रॉपर्टी-वकील Legal",
            iconKey = "legal_panchayat",
            order = 9,
            layoutType = "staggered",
            routeKey = "legal_panchayat",
            subCategories = listOf(
                ServiceSubCategoryModel("property_dealer", "Property प्रॉपर्टी डीलर", "ic_lawyer_leader", order = 1, collectionName = "legal_panchayat", subtitle = "Plots, Land & Real Estate"),
                ServiceSubCategoryModel("senior_citizens", "चुनाव व जनप्रतिनिधि Leaders", "ic_elders_respected", order = 2, collectionName = "legal_panchayat", subtitle = "Pradhan, BDC, Zila Panchayat & MLA"),
                ServiceSubCategoryModel("ca_audit_itr_gst", "CA टैक्स-GST", "ic_document_munshi", order = 3, collectionName = "legal_panchayat", subtitle = "Tax, ITR & GST Filing"),
                ServiceSubCategoryModel("insurance_advisor", "Insurance बीमा", "ic_shield_alert", order = 4, collectionName = "legal_panchayat", subtitle = "Life, Health & Vehicle Insurance"),
                ServiceSubCategoryModel("court_lawyers", "Lawyer वकील", "ic_lawyer", order = 5, collectionName = "legal_panchayat", subtitle = "Advocates & Legal Counsel"),
                ServiceSubCategoryModel("loan_advisor", "Loan लोन", "wallet", order = 6, collectionName = "legal_panchayat", subtitle = "Bank & Kisan Loans")
            )
        ),
        ServiceCategoryModel(
            id = "daily_food",
            title = "राशन-खाना Food",
            iconKey = "daily_food",
            order = 10,
            layoutType = "staggered",
            routeKey = "dynamic_hub",
            subCategories = listOf(
                ServiceSubCategoryModel("cake_bakery", "Cake & Bakery", "ic_catering", order = 1, collectionName = "daily_food"),
                ServiceSubCategoryModel("restaurants", "Hotel / ढाबा / टिफिन", "ic_cooking_pot", order = 2, collectionName = "daily_food"),
                ServiceSubCategoryModel("kirana_store", "Kirana किराना", "market", order = 3, collectionName = "daily_food"),
                ServiceSubCategoryModel("milkman", "Milkman दूध", "person", order = 4, collectionName = "daily_food"),
                ServiceSubCategoryModel("sweets_namkeen", "मिठाई-समोसा Sweets", "ic_catering", order = 5, collectionName = "daily_food"),
                ServiceSubCategoryModel("pani_puri_tikki", "चाट-टिक्की Pani Puri", "ic_cooking_pot", order = 6, collectionName = "daily_food"),
                ServiceSubCategoryModel("ice_cream_juice", "Juice आइसक्रीम", "ic_catering", order = 7, collectionName = "daily_food"),
                ServiceSubCategoryModel("paan_gutkha", "Paan पान दुकान", "market", order = 8, collectionName = "daily_food")
            )
        ),
        ServiceCategoryModel(
            id = "electronic",
            title = "इलेक्ट्रॉनिक Electronic",
            iconKey = "electronic",
            order = 11,
            layoutType = "staggered",
            routeKey = "dynamic_hub",
            subCategories = listOf(
                ServiceSubCategoryModel("mobile_accessories", "Mobile मोबाइल", "ic_lightbulb", order = 1, collectionName = "electronic"),
                ServiceSubCategoryModel("home_appliances_seller", "TV-Fridge दुकान", "electrician", order = 2, collectionName = "electronic"),
                ServiceSubCategoryModel("home_appliances_repair", "AC-Fridge रिपेयर", "construction", order = 3, collectionName = "electronic")
            )
        ),
        ServiceCategoryModel(
            id = "fashion",
            title = "कपड़े-जूते Fashion",
            iconKey = "fashion",
            order = 12,
            layoutType = "staggered",
            routeKey = "dynamic_hub",
            subCategories = listOf(
                ServiceSubCategoryModel("kids_gents_fashion", "Gents & Kids कपड़े", "tailor", order = 1, collectionName = "fashion"),
                ServiceSubCategoryModel("ladies_fashion", "Ladies साड़ी-सूट", "tailor", order = 2, collectionName = "fashion"),
                ServiceSubCategoryModel("footwear_shop", "Footwear जूता-चप्पल", "market", order = 3, collectionName = "fashion"),
                ServiceSubCategoryModel("cosmetic_accessories", "Cosmetic श्रृंगार", "ic_decor", order = 4, collectionName = "fashion"),
                ServiceSubCategoryModel("ironing_press", "Iron कपड़ा प्रेस", "ic_shopping_checklist", order = 5, collectionName = "fashion"),
                ServiceSubCategoryModel("tailor_gents_ladies", "Tailor दर्जी", "tailor", order = 6, collectionName = "fashion")
            )
        ),
        ServiceCategoryModel(
            id = "other_daily_needs",
            title = "अन्य सेवाएं Daily",
            iconKey = "other_daily_needs",
            order = 13,
            layoutType = "staggered",
            routeKey = "dynamic_hub",
            subCategories = listOf(
                ServiceSubCategoryModel("online_printing_csc", "CSC फोटोकॉपी", "ic_document_munshi", order = 1, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("gift_shop", "Gift गिफ्ट शॉप", "ic_decor", order = 2, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("creative_people", "Artists कलाकार", "ic_decor", order = 3, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("sports_shop", "Sports खेल सामान", "market", order = 4, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("scrapper", "Kabadi कबाड़ी", "labour", order = 5, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("atta_chakki", "Atta Chakki चक्की", "mandi", order = 6, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("guest_house", "Guest House", "ic_marriage_hall", order = 7, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("banner_hoardings", "Banner पोस्टर", "receipt", order = 8, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("news_agency", "News अख़बार", "local_news", order = 9, collectionName = "other_daily_needs"),
                ServiceSubCategoryModel("mattress_quilt", "गद्दा-रजाई Rajai", "ic_shopping_checklist", order = 10, collectionName = "other_daily_needs")
            )
        )
    )
}
