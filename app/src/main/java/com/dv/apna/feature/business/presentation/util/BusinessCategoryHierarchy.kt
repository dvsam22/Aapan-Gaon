package com.dv.apna.feature.business.presentation.util

object BusinessCategoryHierarchy {
    const val OTHER_CATEGORY = "अन्य दुकान / सेवा (Other Shop / Service)"

    val HIERARCHY: Map<String, List<String>> = linkedMapOf(
        "🌾 किसान व मंडी (Farmers & Mandi)" to listOf(
            "पौध नर्सरी (Plant Nursery)",
            "किसान बाजार - कीटनाशक, खाद, बीज व खली (Kisan Bazaar)",
            "सिंचाई साधन - फुवारा, ड्रिप, मोटर व पाइप (Irrigation Tools)",
            "कृषि मशीन - ट्रैक्टर, हार्वेस्टर व बोरवेल (Agri Machines)",
            "मजदूर / हेम्माल (Agri Workers)",
            "बरसाती, तिरपाल व ग्रीन नेट (Tarpaulin & Green Net)",
            "फल-सब्जी कमीशन एजेंट (Commission Agents / Mandi Buyer)",
            "खेती सलाहकार (Agri Advisor / Crop Doctor)",
            "आरा मशीन (Saw Mill / Wood Cutting)",
            "अन्य कृषि सेवाएं (Other Agri Services)"
        ),
        "🩺 स्वास्थ्य व डॉक्टर (Health & Medical)" to listOf(
            "मेडिकल स्टोर्स (Medical Stores)",
            "सामान्य चिकित्सक (General Physician)",
            "आंखों के डॉक्टर (Eye Specialist)",
            "दांत के डॉक्टर (Dentist)",
            "महिला रोग विशेषज्ञ (Gynecologist)",
            "त्वचा रोग विशेषज्ञ (Skin Specialist)",
            "शिशु रोग विशेषज्ञ (Child Specialist)",
            "हड्डी रोग विशेषज्ञ (Bone Specialist)",
            "पशु डॉक्टर (Animal Doctor)",
            "X-Ray, सोनोग्राफी व पैथोलॉजी लैब (Pathology Lab)",
            "देशी ईलाज - मोच, गोला (Desi Treatment)",
            "डॉक्टर - एलोपैथिक व होम्योपैथी (Doctors)",
            "अस्पताल (Hospital)",
            "एम्बुलेंस सेवा (Ambulance)"
        ),
        "🏗️ मकान व निर्माण (Building & Construction)" to listOf(
            "नक्शा व इंजीनियर (Map & Engineer)",
            "ठेकेदार (मिस्त्री) साहब (Contractor & Mason)",
            "ईंट व AAC ब्लॉक (Bricks & AAC Block)",
            "सीमेंट, रेत, गिट्टी व सरिया (Building Material)",
            "हार्डवेयर, पेंट व फिटिंग सामान (Hardware & Fittings)",
            "टाइल्स व सैनेटरी (Tiles & Sanitary)",
            "पानी टैंकर (Water Tanker)",
            "लिन्टर मशीन व छत भराई (Linter Machine / Roof Fillers)",
            "सेंटरिंग व शटरिंग (Centering & Shuttering)",
            "लाईट फिटिंग (Electrician)",
            "नल फिटिंग (Plumber)",
            "पेंटर / कलर पुट्टी (Painter)",
            "फर्नीचर व बढ़ई (Furniture & Carpenters)",
            "कांच व एल्युमिनियम खिड़की (Glass & Aluminium)",
            "POP व PVC कार्य (POP & PVC Work)",
            "चढ़ाव व वेल्डिंग वर्क (Welding Work)",
            "RCC पाईप, पोल व पानी टंकी (RCC Pipe & Water Tank)",
            "चद्दर पतरा व पोल पाईप (Tin Shed & Pipe)",
            "मजदूर / लेबर (Daily Wage Labour)"
        ),
        "🚜 वाहन व ट्रैक्टर किराया (Transport & Rentals)" to listOf(
            "2 पहिया (भाड़ा) वाहन (2 Wheeler Rental)",
            "3 पहिया (भाड़ा/सवारी) वाहन (3 Wheeler / Auto)",
            "4 पहिया (भाड़ा/सवारी) वाहन (4 Wheeler / Car / Pickup)",
            "4+ पहिया वाहन - ट्रैक्टर, लोडर व ट्रक (4+ Wheeler)",
            "डेली सर्विस (Daily Service)",
            "JCB व पोकलेन भाड़ा (JCB & Poclain)",
            "डंपर ट्रक भाड़ा (Dumper Truck)",
            "नए वाहन व एक्सेसरीज़ (New Vehicle & Accessories)",
            "2 पहिया रिपेयरिंग व सजावट (2 Wheeler Repair)",
            "3 व 4 पहिया रिपेयरिंग व सजावट (3 & 4 Wheeler Repair)",
            "ड्राइवर (Drivers)"
        ),
        "🎪 शादी व पारिवारिक कार्यक्रम (Family Function)" to listOf(
            "पंडित जी (Pandit Ji)",
            "शादी कार्ड, पत्रिका व पोस्टर (Wedding Card & Poster)",
            "हवन व पूजन सामान (Pooja Samagri)",
            "मैरिज गार्डन व हॉल (Marriage Garden)",
            "स्टेज, टेंट, लाईट व जनरेटर (Stage, Tent & Light)",
            "हलवाई व कैटरिंग (Halwai & Caterers)",
            "डीजे, सिंगर, बैंड व ढोली (DJ, Band & Dholi)",
            "फोटो व वीडियोग्राफी (Photo & Videography)",
            "सोना-चांदी की दुकान (Gold & Silver Jewellery)",
            "जेंट्स सैलून व ब्यूटी पार्लर (Salon & Beauty Parlor)",
            "मेंहदी बनाने वाले (Mehndi Artist)",
            "किराए पर शादी के कपड़े (Wedding Clothes Rental)",
            "तलवार व पगड़ी बांधने वाले (Pagdi & Talwar)",
            "घोड़ी व बग्गी (Ghodi & Baggi)",
            "फूल माला व कार सजावट (Flower & Car Decor)",
            "बर्तन व रेडीमेड फर्नीचर (Utensils & Furniture)",
            "पत्तल-दोना, RO पानी व बर्फ सिल्ली (Disposable, Water & Ice)",
            "पटाखे व स्प्रे (Fireworks & Spray)"
        ),
        "📚 स्कूल, कोचिंग व शिक्षा (Education & Schools)" to listOf(
            "कोचिंग व ट्यूशन सेंटर (Coaching Center)",
            "कॉलेज / यूनिवर्सिटी (College / University)",
            "प्राइवेट स्कूल व कॉन्वेंट (Private Schools)",
            "शिक्षक व होम ट्यूटर (Home Tutor / Teacher)",
            "कंप्यूटर व स्किल सेंटर (Computer Classes)",
            "ब्यूटी पार्लर क्लासेस (Beauty Parlour Classes)",
            "डांस व म्यूजिक क्लासेस (Dance & Music Classes)",
            "ड्राइंग व आर्ट क्राफ्ट क्लासेस (Drawing & Art Craft)",
            "मेंहदी क्लासेस (Mehandi Classes)",
            "सिलाई क्लासेस (Tailoring Classes)",
            "हॉस्टल सुविधा (Hostel Facility)",
            "योगा व जिम क्लासेस (Yoga & Gym Classes)",
            "एक्स्ट्रा इनकम क्लासेस (Extra Income Classes)",
            "खेल व स्पोर्ट्स क्लासेस (Sports & Games Classes)",
            "ड्राइविंग क्लासेस (Driving Classes)",
            "स्टेशनरी दुकान (Stationery Shop)"
        ),
        "⚖️ वकील व ग्राम पंचायत (Legal & Panchayat)" to listOf(
            "CA, Audit, ITR व GST (CA & Tax Consultant)",
            "बीमा सलाहकार (Insurance Advisor)",
            "वकील साहब - रजिस्ट्री, एग्रीमेंट व सर्च (Registry Lawyer)",
            "वकील साहब - सिविल व अपराधीक (Court Lawyer)",
            "लोन सलाहकार (Loan Advisor)",
            "गुल्लक / डेली डायरी मनी कलेक्शन (Daily Collection)",
            "ग्राम प्रधान व पंचायत प्रतिनिधि (Panchayat Representative)",
            "वरिष्ठ व सम्मानित नागरिक (Respected Senior Citizen)",
            "अन्य सलाहकार (Other Consultants)"
        ),
        "🍔 नाश्ता-खाना व किराना (Daily Food & Grocery)" to listOf(
            "केक, बेकरी व फास्टफूड (Cake, Bakery & Fastfood)",
            "रेस्टोरेंट / भोजनालय (Restaurants)",
            "किराना सामान (Kirana Store)",
            "दूध डेयरी व मावा दुकान (Milk Dairy & Mawa)",
            "दूध वाला - होम डिलीवरी (Milkman)",
            "मिठाई, नमकीन, चाय व समोसा-कचौरी (Sweets & Snacks)",
            "फल और सब्जी दुकान (Fruit & Vegetable Shop)",
            "पानी पूरी व टिक्की (Pani Puri & Tikki)",
            "आइसक्रीम व ज्यूस सेंटर (Ice Cream & Juice Center)",
            "टिफिन सेंटर (Tiffin Center)",
            "पान व गुटखा दुकान (Paan & Gutkha Shop)"
        ),
        "📱 इलेक्ट्रॉनिक व मोबाइल (Electronic Appliances)" to listOf(
            "मोबाइल व एक्सेसरीज़ - बिक्री / रिपेयर (Mobile & Accessories)",
            "होम अप्लायंसेस - बिक्री (Home Appliances Seller)",
            "होम अप्लायंसेस - रिपेयरिंग (Home Appliances Repair)",
            "CCTV व सिक्योरिटी - बिक्री / रिपेयर (CCTV & Security)"
        ),
        "👗 फैशन व लाइफस्टाइल (Fashion & Lifestyle)" to listOf(
            "किड्स व जेंट्स फैशन - कपड़े की दुकान (Kids & Gents Fashion)",
            "लेडीज फैशन - कपड़े की दुकान (Ladies Fashion)",
            "जूता-चप्पल दुकान (Footwear Shop)",
            "कॉस्मेटिक व फैशन एक्सेसरीज़ (Cosmetic & Accessories)",
            "प्रेस की दुकान (Ironing / Press Shop)",
            "दर्जी - जेंट्स व लेडीज टेलर (Tailor)",
            "बैगपैक व एक्सेसरीज़ (Backpack & Accessories)"
        ),
        "🛍️ अन्य दैनिक जरूरतें (Other Daily Needs)" to listOf(
            "ऑनलाइन, CSC, प्रिंटिंग व फोटोकॉपी (Online & Printing)",
            "गिफ्ट शॉप (Gift Shop)",
            "क्रिएटिव आर्ट व हैंडमेड (Creative People)",
            "रिचार्ज व WiFi ब्रॉडबैंड (Recharge & WiFi)",
            "स्पोर्ट्स शॉप (Sports Shop)",
            "रद्दी व भंगार वाला (Scrapper)",
            "आटा चक्की (Atta Chakki)",
            "अनाज व्यापारी (Grain Merchant)",
            "गेस्ट हाउस (Guest House)",
            "बैनर, होर्डिंग्स व पोस्टर (Banner & Poster)",
            "न्यूज़ एजेंसी (News Agency)",
            "पापड़ प्लांट (Papad Plant)",
            "गादी, रजाई व रुई (Mattress & Quilt)"
        ),
        OTHER_CATEGORY to emptyList()
    )

    val mainCategories: List<String> = HIERARCHY.keys.toList()

    fun getSubcategories(mainCategory: String): List<String> {
        return HIERARCHY[mainCategory] ?: emptyList()
    }

    fun hasSubcategories(mainCategory: String): Boolean {
        return (HIERARCHY[mainCategory]?.isNotEmpty() == true)
    }
}
