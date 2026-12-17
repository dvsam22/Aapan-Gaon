#!/usr/bin/env python3
"""
Seeds all Apna Gaon services and sub-categories into Firestore `/blocks/{blockId}/service_categories/{categoryId}`.

Usage:
  python3 scripts/seed_service_categories.py --key ~/Downloads/apna-gaon-f57f6-firebase-adminsdk-fbsvc-500a24dfe7.json --write
"""

import argparse
import os
import firebase_admin
from firebase_admin import credentials, firestore

DEFAULT_KEY_PATH = os.path.expanduser(
    "~/Downloads/apna-gaon-f57f6-firebase-adminsdk-fbsvc-500a24dfe7.json"
)

SERVICE_CATEGORIES = [
    {
        "id": "construction",
        "title": "मकान निर्माण Construction",
        "iconKey": "construction",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction.webp?alt=media&token=ed53fdb8-b504-482d-80b9-918147db6f97",
        "order": 1,
        "layoutType": "staggered",
        "routeKey": "construction",
        "isActive": True,
        "subCategories": [
            {"id": "construction_engineer", "title": "Engineer नक्शा", "iconKey": "construction", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_engineer.webp?alt=media&token=1a910c4b-026d-46a1-bb23-fd5c63eb6823", "order": 1, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_contractor", "title": "Rajmistri राजमिस्त्री", "iconKey": "rajmistri", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_contractor.webp?alt=media&token=ce05b9a1-89b4-4bb6-bc9f-875adfa8e5a7", "order": 2, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "bricks", "title": "Bricks ईंट-ब्लॉक", "iconKey": "bricks", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fbricks.webp?alt=media&token=e66daf70-4c87-4921-8d34-709a30995960", "order": 3, "routeKey": "bricks", "collectionName": "construction", "isActive": True},
            {"id": "materials", "title": "Cement बालू-सरिया", "iconKey": "sand", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fmaterials.webp?alt=media&token=76489af7-2d93-40a6-872e-d365a71834eb", "order": 4, "routeKey": "materials", "collectionName": "construction", "isActive": True},
            {"id": "hardware", "title": "Hardware हार्डवेयर-पेंट", "iconKey": "hardware", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fhardware.webp?alt=media&token=b8023dd9-4e3a-4be0-90bd-981db0200dd6", "order": 5, "routeKey": "hardware", "collectionName": "construction", "isActive": True},
            {"id": "construction_tiles_sanitary", "title": "Tiles मिस्त्री", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_tiles_sanitary.webp?alt=media&token=f51a14b5-fb02-4932-88ed-b2fba1f77afd", "order": 6, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_water_tanker", "title": "Water Tanker टैंकर", "iconKey": "transport", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_water_tanker.webp?alt=media&token=1afd9874-a09e-4001-88fc-1615e1dba74f", "order": 7, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "linter_machine", "title": "Linter लिन्टर मशीन", "iconKey": "ic_linter_machine", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Flinter_machine.webp?alt=media&token=820c36a6-4fb4-4412-8e13-603c721f35a0", "order": 8, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "shuttering", "title": "Shuttering शटरिंग", "iconKey": "ic_shuttering", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fshuttering.webp?alt=media&token=00687e66-a3ba-4525-aed1-582937fac9c5", "order": 9, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_electrician", "title": "Electrician बिजली", "iconKey": "electrician", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_electrician.webp?alt=media&token=5bc11b2d-2ee0-4c26-a108-7a4421f7c795", "order": 10, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_plumber", "title": "Plumber नल मिस्त्री", "iconKey": "plumber", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_plumber.webp?alt=media&token=53a3dc00-dd07-496d-ab0c-0763f59c5183", "order": 11, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_painter", "title": "Painter पेंटर", "iconKey": "painter", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_painter.webp?alt=media&token=645d48db-6c05-452d-838c-a5dfee872362", "order": 12, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_carpenter_furniture", "title": "Carpenter बढ़ई", "iconKey": "carpenter", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_carpenter_furniture.webp?alt=media&token=18058107-4069-44bb-a290-585d809df7fe", "order": 13, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "labour", "title": "Labour मजदूर", "iconKey": "labour", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Flabour.webp?alt=media&token=1ac21553-a99e-4828-a2f8-72d37329a466", "order": 14, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_glass_aluminium", "title": "Glass & Aluminium", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_glass_aluminium.webp?alt=media&token=fd4130a5-91bb-4791-a06d-097c4cf74852", "order": 15, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_pop_pvc", "title": "POP & PVC सीलिंग", "iconKey": "construction", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_pop_pvc.webp?alt=media&token=0a6b0264-f319-48a5-a72f-6eafc5c15400", "order": 16, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_welding", "title": "Welding वेल्डिंग", "iconKey": "construction", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_welding.webp?alt=media&token=6a2ee5ba-3a22-4781-bd26-fb75227b5df2", "order": 17, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_rcc_tank", "title": "RCC Tank पानी टंकी", "iconKey": "construction", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_rcc_tank.webp?alt=media&token=017bf092-e57d-45df-8a04-f8afe999bdd6", "order": 18, "routeKey": None, "collectionName": "construction", "isActive": True},
            {"id": "construction_tin_shed", "title": "Tin Shed टीन शेड", "iconKey": "construction", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fconstruction%2Fconstruction_tin_shed.webp?alt=media&token=b249cacb-0967-4308-91d1-d42a4da91ee3", "order": 19, "routeKey": None, "collectionName": "construction", "isActive": True},
        ],
    },
    {
        "id": "mandi",
        "title": "किसान मंडी Mandi",
        "iconKey": "mandi",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fmandi.webp?alt=media&token=ec60f9e4-d148-4ce7-b46e-53bc4cb5262e",
        "order": 3,
        "layoutType": "staggered",
        "routeKey": "mandi",
        "isActive": True,
        "subCategories": [
            {"id": "today_market", "title": "मंडी भाव Mandi", "subtitle": "Live Daily Crop Prices", "iconKey": "mandi", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fmandi%2Ftoday_market.webp?alt=media&token=4d573bce-0496-42fd-b5e8-6cba0eb45d6f", "order": 1, "routeKey": "today_market", "collectionName": "mandi", "isActive": True},
            {"id": "plant_nursery", "title": "पौध नर्सरी Nursery", "subtitle": "Plants & Saplings", "iconKey": "crops", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fmandi%2Fplant_nursery.webp?alt=media&token=b3b9d564-fdd8-40ee-8a4c-d0d821085cab", "order": 2, "routeKey": None, "collectionName": "mandi", "isActive": True},
            {"id": "kisan_bazaar", "title": "खाद-बीज Kisan", "subtitle": "Seeds & Fertilizers", "iconKey": "mandi", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fmandi%2Fkisan_bazaar.webp?alt=media&token=76c39b51-36f0-489e-a071-1bc8f8edbbbf", "order": 3, "routeKey": None, "collectionName": "mandi", "isActive": True},
            {"id": "agri_machines", "title": "खेती मशीन Agri", "subtitle": "Farm Equipment", "iconKey": "transport", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fmandi%2Fagri_machines.webp?alt=media&token=fc763f42-77e9-4052-a4d6-c2f9e0461117", "order": 4, "routeKey": None, "collectionName": "mandi", "isActive": True},
            {"id": "local_buyers", "title": "गल्ला व्यापारी Buyer", "subtitle": "Direct Crop Buyers", "iconKey": "local_buyer", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fmandi%2Flocal_buyers.webp?alt=media&token=63601399-a3c7-47b6-ab45-45706cfb65d9", "order": 5, "routeKey": "local_buyers", "collectionName": "mandi", "isActive": True},
            {"id": "agri_advisor", "title": "खेती सलाह Advisor", "subtitle": "Crop & Soil Guidance", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fmandi%2Fagri_advisor.webp?alt=media&token=53330562-7b0e-41a0-baa5-27afcef62cbe", "order": 6, "routeKey": None, "collectionName": "mandi", "isActive": True},
            {"id": "fruit_veg_shop", "title": "फल-सब्ज़ी Fruit", "subtitle": "Fresh Farm Sabzi & Fruits", "iconKey": "crops", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Ffruit_veg_shop.webp?alt=media&token=d8cac601-f670-43d5-8547-cb82281bd7a3", "order": 7, "routeKey": None, "collectionName": "mandi", "isActive": True},
        ],
    },
    {
        "id": "transport",
        "title": "वाहन भाड़ा Transport",
        "iconKey": "transport",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport.webp?alt=media&token=3adbf4f8-c405-46ac-a15d-dc2681c777bf",
        "order": 4,
        "layoutType": "staggered",
        "routeKey": "transport",
        "isActive": True,
        "subCategories": [
            {"id": "two_wheeler", "title": "Bike बाइक भाड़ा", "subtitle": "Rentals & Transport", "iconKey": "transport", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Ftwo_wheeler.webp?alt=media&token=9fe31261-90a7-4d98-b9e4-d304cfefdfe5", "order": 1, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "three_wheeler", "title": "Auto ई-रिक्शा", "subtitle": "Rentals & Transport", "iconKey": "pickup", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fthree_wheeler.webp?alt=media&token=20363e3a-26b2-4a7f-8c62-746396724503", "order": 2, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "car", "title": "Car बोलेरो-कार", "subtitle": "Rentals & Transport", "iconKey": "iv_car", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fcar.webp?alt=media&token=ecca1a24-26c3-4db9-affe-ffb9ac10f2ef", "order": 3, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "loader", "title": "Pickup माल ढुलाई", "subtitle": "Rentals & Transport", "iconKey": "ic_loader", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Floader.webp?alt=media&token=a736c3a3-7373-423d-a801-bd34908fd61c", "order": 4, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "tractor", "title": "Tractor ट्रैक्टर", "subtitle": "Trolley, Thresher & Farm Rental", "iconKey": "ic_loader", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Ftractor.webp?alt=media&token=0db7a670-a615-477a-8a04-de475d72c8ed", "order": 5, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "daily_service", "title": "सवारी गाड़ी Daily", "subtitle": "Rentals & Transport", "iconKey": "pickup", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fdaily_service.webp?alt=media&token=305c35d4-b998-40b0-8119-6289cec1b5cf", "order": 6, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "jcb", "title": "JCB जेसीबी", "subtitle": "Rentals & Transport", "iconKey": "ic_jcb", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fjcb.webp?alt=media&token=26c53776-bd68-4b2a-ab6d-fbc06b6d3b21", "order": 7, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "dumper_truck", "title": "Dumper डंपर-ट्रक", "subtitle": "Rentals & Transport", "iconKey": "ic_loader", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fdumper_truck.webp?alt=media&token=aeff7d45-155c-445e-adf0-59ed7ca7a0a6", "order": 8, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "new_vehicle", "title": "New Vehicle शोरूम", "subtitle": "Rentals & Transport", "iconKey": "iv_car", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fnew_vehicle.webp?alt=media&token=ff2f8ce0-ece0-4db9-9e52-4a4752b2d8c0", "order": 9, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "vehicle_repair", "title": "Repair रिपेयरिंग", "subtitle": "Bike & Car Mechanic", "iconKey": "construction", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fvehicle_repair.webp?alt=media&token=f1505ba2-8424-477d-91ab-09ed8f803786", "order": 10, "routeKey": None, "collectionName": "transport", "isActive": True},
            {"id": "drivers", "title": "Driver ड्राइवर", "subtitle": "Rentals & Transport", "iconKey": "person", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ftransport%2Fdrivers.webp?alt=media&token=d37a8223-d18e-478c-955a-4cb1304a45fd", "order": 11, "routeKey": None, "collectionName": "transport", "isActive": True},
        ],
    },
    {
        "id": "news",
        "title": "गाँव खबरें News",
        "iconKey": "news",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fnews.webp?alt=media&token=c3a46a23-de0d-42e5-95c3-c0ec941550b3",
        "order": 5,
        "layoutType": "staggered",
        "routeKey": "news",
        "isActive": True,
        "subCategories": [],
    },
    {
        "id": "health",
        "title": "डॉक्टर अस्पताल Health",
        "iconKey": "health",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth.webp?alt=media&token=ca8c5b0d-92c2-44a6-889f-d8d971a5a4aa",
        "order": 6,
        "layoutType": "staggered",
        "routeKey": "health",
        "isActive": True,
        "subCategories": [
            {"id": "pharmacy", "title": "Medical दवाई दुकान", "subtitle": "Medical & Pharmacy Stores", "iconKey": "medical_store", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fpharmacy.webp?alt=media&token=b28097a8-d3e6-4457-8383-e1a95faf4426", "order": 1, "routeKey": "pharmacy", "collectionName": "health", "isActive": True},
            {"id": "general_physician", "title": "सामान्य डॉक्टर General", "subtitle": "General Doctors & Clinics", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fgeneral_physician.webp?alt=media&token=ca115fd3-18af-4aca-a7fa-5720b7b00efc", "order": 2, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "eye_specialist", "title": "आँख डॉक्टर Eye", "subtitle": "Eye Checkup & Optical", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Feye_specialist.webp?alt=media&token=5816797f-dc12-40a1-ba76-0988e2232f9b", "order": 3, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "dentist", "title": "दाँत डॉक्टर Dentist", "subtitle": "Dental Care & Clinics", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fdentist.webp?alt=media&token=107326a8-1022-488e-aa79-e1f71096d874", "order": 4, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "gynecologist", "title": "महिला डॉक्टर Lady", "subtitle": "Women & Maternity Care", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fgynecologist.webp?alt=media&token=73dad3b4-7c3f-4a6f-9b60-ea8e67f526ef", "order": 5, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "child_specialist", "title": "बच्चों के डॉक्टर Child", "subtitle": "Pediatricians & Child Care", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fchild_specialist.webp?alt=media&token=b552ffd5-e3cb-40e5-a93b-b580cdc9e31f", "order": 6, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "animal_doctor", "title": "पशु डॉक्टर Vet", "subtitle": "Veterinary & Livestock Care", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fanimal_doctor.webp?alt=media&token=233d45d3-162a-4a38-8247-d62ab5568d96", "order": 7, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "lab_xray", "title": "Lab खून जाँच", "subtitle": "Blood Test, X-Ray & Diagnostics", "iconKey": "hospital_bed", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Flab_xray.webp?alt=media&token=6aa46677-35c1-4ee6-ad5d-4ce96f97aefc", "order": 8, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "desi_treatment", "title": "देसी इलाज Desi", "subtitle": "Ayurvedic & Desi Remedies", "iconKey": "ic_organic_remedy", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fdesi_treatment.webp?alt=media&token=c298269a-e676-47a1-9bf3-0258aa414aee", "order": 9, "routeKey": None, "collectionName": "health", "isActive": True},
            {"id": "doctor", "title": "Specialist डॉक्टर", "subtitle": "MD, MS & Specialist Doctors", "iconKey": "doctor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fdoctor.webp?alt=media&token=9360082c-8404-4c47-bf83-8f5219efa9ef", "order": 10, "routeKey": "doctor", "collectionName": "health", "isActive": True},
            {"id": "hospital", "title": "Hospital अस्पताल", "subtitle": "Hospitals & Nursing Homes", "iconKey": "hospital", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fhealth%2Fhospital.webp?alt=media&token=056211bb-25a6-47cd-8b20-7b90e60eae74", "order": 11, "routeKey": "hospital", "collectionName": "health", "isActive": True},
        ],
    },
    {
        "id": "family_function",
        "title": "शादी-ब्याह Wedding",
        "iconKey": "family_function",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function.webp?alt=media&token=fe0df266-6195-4bce-9a95-d6f82c3d5406",
        "order": 7,
        "layoutType": "staggered",
        "routeKey": "family_function",
        "isActive": True,
        "subCategories": [
            {"id": "pandit_ji", "title": "पंडित जी Pandit", "subtitle": "Vedic Rituals & Pooja", "iconKey": "person", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fpandit_ji.webp?alt=media&token=77b84951-7d5b-406a-aa08-639770ce485e", "order": 1, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "wedding_card", "title": "शादी कार्ड Card", "subtitle": "Invitation Cards & Printing", "iconKey": "receipt", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fwedding_card.webp?alt=media&token=6148371a-d553-42b9-9c06-efe9c4b6538b", "order": 2, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "pooja_samagri", "title": "पूजा सामान Pooja", "subtitle": "Pooja Items & Samagri", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fpooja_samagri.webp?alt=media&token=460e01d4-f274-4c22-a32d-9fadf78ba956", "order": 3, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "marriage_halls", "title": "बारात घर Hall", "subtitle": "Banquet Halls & Lawns", "iconKey": "ic_marriage_hall", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fmarriage_halls.webp?alt=media&token=5be036ae-a2c3-45dd-9a42-56b366030449", "order": 4, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "tent", "title": "Tent टेंट हाउस", "subtitle": "Tent House & Lighting", "iconKey": "ic_tent", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Ftent.webp?alt=media&token=ea5090f6-0947-4971-917e-73b605eb097b", "order": 5, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "catering", "title": "Halwai / बावर्ची", "subtitle": "Wedding Catering & Cook", "iconKey": "ic_catering", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fcatering.webp?alt=media&token=e1525951-4a04-41d5-8a11-04426ab0c5e5", "order": 6, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "dj", "title": "DJ बाजा", "subtitle": "DJ, Sound & Band", "iconKey": "ic_music", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fdj.webp?alt=media&token=c3d2104e-a9bf-4e33-a870-d8acc4a314f5", "order": 7, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "photo", "title": "Photo वीडियो", "subtitle": "Wedding Photography & Video", "iconKey": "ic_camera", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fphoto.webp?alt=media&token=28d1ec2f-9e9b-46ca-a140-88c31da49031", "order": 8, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "jewellery", "title": "Jewellery सोना-चाँदी", "subtitle": "Bridal & Festive Jewellery", "iconKey": "ic_family_function", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fjewellery.webp?alt=media&token=10ab400f-90e5-479e-af07-bfc46e99f485", "order": 9, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "salon_parlor", "title": "Salon पार्लर-नाई", "subtitle": "Bridal Makeup & Grooming", "iconKey": "person", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fsalon_parlor.webp?alt=media&token=d47cd2fa-0ce5-4adb-b8e4-a742db5456f9", "order": 10, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "mehndi", "title": "Mehndi मेहंदी", "subtitle": "Bridal Mehndi Artists", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fmehndi.webp?alt=media&token=b586a87d-26b1-40cb-aca1-1b86a4f7cad7", "order": 11, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "wedding_clothes", "title": "शादी कपड़े Rent", "subtitle": "Sherwani & Lehenga Rental", "iconKey": "tailor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fwedding_clothes.webp?alt=media&token=4e21cc34-e8e6-4433-b273-5b9cc53c261a", "order": 12, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "pagdi_talwar", "title": "पगड़ी-तलवार Pagdi", "subtitle": "Safa, Pagdi & Talwar", "iconKey": "person", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fpagdi_talwar.webp?alt=media&token=958e0da3-1711-46a2-bdcf-120676273e33", "order": 13, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "ghodi_baggi", "title": "घोड़ी-बग्गी Baggi", "subtitle": "Baraat Ghodi & Baggi", "iconKey": "iv_car", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fghodi_baggi.webp?alt=media&token=c551ed04-35ab-4547-9ad6-00cc119d1e64", "order": 14, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "flower_car_decor", "title": "फूल सजावट Decor", "subtitle": "Car & Mandap Flower Decor", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fflower_car_decor.webp?alt=media&token=75c79cdc-3452-469e-a3e1-c831fe1510aa", "order": 15, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "utensils_furniture", "title": "बर्तन-कुर्सी Tent", "subtitle": "Bartan, Chairs & Tables", "iconKey": "ic_catering", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Futensils_furniture.webp?alt=media&token=bf614abf-cffb-40fa-a685-ce739aec6d66", "order": 16, "routeKey": None, "collectionName": "family_functions", "isActive": True},
            {"id": "disposable_water_ice", "title": "पत्तल-पानी-बर्फ", "subtitle": "Water, Ice & Disposables", "iconKey": "ic_catering", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffamily_function%2Fdisposable_water_ice.webp?alt=media&token=13d1be80-ffc0-46cb-bcff-2a75984d2f58", "order": 17, "routeKey": None, "collectionName": "family_functions", "isActive": True},
        ],
    },
    {
        "id": "education",
        "title": "शिक्षा Education",
        "iconKey": "education",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation.webp?alt=media&token=195e9fe9-e2e6-4d04-a2ba-63cd9fc602e7",
        "order": 8,
        "layoutType": "staggered",
        "routeKey": "education",
        "isActive": True,
        "subCategories": [
            {"id": "coaching_centers", "title": "Coaching कोचिंग", "subtitle": "Exam Prep & Tuitions", "iconKey": "ic_coaching", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fcoaching_centers.webp?alt=media&token=21e83969-2757-461e-8114-fd4c7c0d0898", "order": 1, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "college_university", "title": "College कॉलेज", "subtitle": "Higher Education & Degrees", "iconKey": "ic_school", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fcollege_university.webp?alt=media&token=b4a0a1cc-9df1-42f5-9ce4-08dc33d5901f", "order": 2, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "private_schools", "title": "School स्कूल", "subtitle": "Schools & Convents", "iconKey": "ic_school", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fprivate_schools.webp?alt=media&token=4cea2369-6141-4e8d-bfa0-ad1b2df54b79", "order": 3, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "home_tutors", "title": "Home Tutor टीचर", "subtitle": "1-on-1 Home Tuition", "iconKey": "ic_teacher", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fhome_tutors.webp?alt=media&token=8f957e78-8e11-4ecb-8279-faeeb3da355e", "order": 4, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "skill_centers", "title": "Computer कंप्यूटर", "subtitle": "Computer & Vocational Skills", "iconKey": "ic_computer_skill", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fskill_centers.webp?alt=media&token=f8a40dbb-8221-41a1-831c-dda0f5e2bc20", "order": 5, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "beauty_parlour_classes", "title": "Parlour पार्लर क्लास", "subtitle": "Salon & Makeup Training", "iconKey": "ic_education", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fbeauty_parlour_classes.webp?alt=media&token=fd2ffc30-c612-4e15-8806-840d797a488b", "order": 6, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "dance_music_classes", "title": "Dance & Music", "subtitle": "Music, Singing & Dance", "iconKey": "ic_music", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fdance_music_classes.webp?alt=media&token=d74a4f75-ac8d-461d-b551-8641036c0380", "order": 7, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "drawing_art_classes", "title": "Drawing चित्रकला", "subtitle": "Art & Painting", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fdrawing_art_classes.webp?alt=media&token=a33dd7cd-ab10-4b4e-b8d7-7bbbce415abc", "order": 8, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "hostel_facility", "title": "Hostel हॉस्टल", "subtitle": "Student Lodging & PG", "iconKey": "ic_marriage_hall", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fhostel_facility.webp?alt=media&token=48a9c70b-5823-4894-9557-84b49b3194ea", "order": 9, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "yoga_gym_classes", "title": "Yoga & Gym जिम", "subtitle": "Fitness & Yoga", "iconKey": "ic_education", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fyoga_gym_classes.webp?alt=media&token=c68c1dc0-8a53-43b3-9c27-f6b0c773abb2", "order": 10, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "sports_games_classes", "title": "Sports खेलकूद", "subtitle": "Sports & Academy", "iconKey": "ic_education", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fsports_games_classes.webp?alt=media&token=f6fad319-cc78-4a37-80c1-2abfa7d96125", "order": 11, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "driving_classes", "title": "Driving गाड़ी सीखें", "subtitle": "Car & Bike Driving School", "iconKey": "iv_car", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fdriving_classes.webp?alt=media&token=3c17a8e3-d1c6-452a-865e-41f6d8f4c3ea", "order": 12, "routeKey": None, "collectionName": "education", "isActive": True},
            {"id": "stationery_shop", "title": "Books किताब-कॉपी", "subtitle": "Books & School Supplies", "iconKey": "receipt", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Feducation%2Fstationery_shop.webp?alt=media&token=6cb6400f-e32b-421e-9065-18bee689eb2e", "order": 13, "routeKey": None, "collectionName": "education", "isActive": True},
        ],
    },
    {
        "id": "legal_panchayat",
        "title": "प्रॉपर्टी-वकील Legal",
        "iconKey": "legal_panchayat",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Flegal_panchayat.webp?alt=media&token=9a4300af-fa7d-4c58-9f9a-9951db6f05b0",
        "order": 9,
        "layoutType": "staggered",
        "routeKey": "legal_panchayat",
        "isActive": True,
        "subCategories": [
            {"id": "property_dealer", "title": "Property प्रॉपर्टी डीलर", "subtitle": "Plots, Land & Real Estate", "iconKey": "ic_lawyer_leader", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Flegal_panchayat%2Fproperty_dealer.webp?alt=media&token=2bb2d055-de5f-419b-bf30-bc23371b035c", "order": 1, "routeKey": None, "collectionName": "legal_panchayat", "isActive": True},
            {"id": "senior_citizens", "title": "चुनाव व जनप्रतिनिधि Leaders", "subtitle": "Pradhan, BDC, Zila Panchayat & MLA", "iconKey": "ic_elders_respected", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Flegal_panchayat%2Fsenior_citizens.webp?alt=media&token=6b1cf360-2be9-4550-bd5d-48f4e5749774", "order": 2, "routeKey": None, "collectionName": "legal_panchayat", "isActive": True},
            {"id": "ca_audit_itr_gst", "title": "CA टैक्स-GST", "subtitle": "Tax, ITR & GST Filing", "iconKey": "ic_document_munshi", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Flegal_panchayat%2Fca_audit_itr_gst.webp?alt=media&token=a57b10c5-389c-4c36-8977-8068a7036136", "order": 3, "routeKey": None, "collectionName": "legal_panchayat", "isActive": True},
            {"id": "insurance_advisor", "title": "Insurance बीमा", "subtitle": "Life, Health & Vehicle Insurance", "iconKey": "ic_shield_alert", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Flegal_panchayat%2Finsurance_advisor.webp?alt=media&token=b0d0da73-1597-486f-9dbe-304ac912bd1f", "order": 4, "routeKey": None, "collectionName": "legal_panchayat", "isActive": True},
            {"id": "court_lawyers", "title": "Lawyer वकील", "subtitle": "Advocates & Legal Counsel", "iconKey": "ic_lawyer", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Flegal_panchayat%2Fcourt_lawyers.webp?alt=media&token=21a20a7e-dc8c-44a3-aeec-750a841de8d5", "order": 5, "routeKey": None, "collectionName": "legal_panchayat", "isActive": True},
            {"id": "loan_advisor", "title": "Loan लोन", "subtitle": "Bank & Kisan Loans", "iconKey": "wallet", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Flegal_panchayat%2Floan_advisor.webp?alt=media&token=f4ebcd0a-0956-4596-a507-77d295a44772", "order": 6, "routeKey": None, "collectionName": "legal_panchayat", "isActive": True},
        ],
    },
    {
        "id": "daily_food",
        "title": "राशन-खाना Food",
        "iconKey": "daily_food",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food.webp?alt=media&token=a05c338c-c807-42d7-a691-48ebdb8255de",
        "order": 10,
        "layoutType": "staggered",
        "routeKey": "dynamic_hub",
        "isActive": True,
        "subCategories": [
            {"id": "cake_bakery", "title": "Cake & Bakery", "iconKey": "ic_catering", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Fcake_bakery.webp?alt=media&token=2dfd2430-f53f-49a7-bbe9-79a86973b318", "order": 1, "routeKey": None, "collectionName": "daily_food", "isActive": True},
            {"id": "restaurants", "title": "Hotel / ढाबा / टिफिन", "iconKey": "ic_cooking_pot", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Frestaurants.webp?alt=media&token=f87647b1-78f5-4d64-932a-97f9ab079dc5", "order": 2, "routeKey": None, "collectionName": "daily_food", "isActive": True},
            {"id": "kirana_store", "title": "Kirana किराना", "iconKey": "market", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Fkirana_store.webp?alt=media&token=e46fb893-6a8c-4d8a-9def-8a3f5f48d4a2", "order": 3, "routeKey": None, "collectionName": "daily_food", "isActive": True},
            {"id": "milkman", "title": "Milkman दूध", "iconKey": "person", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Fmilkman.webp?alt=media&token=c5682743-d075-4c77-92f3-2f38d48bd48a", "order": 4, "routeKey": None, "collectionName": "daily_food", "isActive": True},
            {"id": "sweets_namkeen", "title": "मिठाई-समोसा Sweets", "iconKey": "ic_catering", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Fsweets_namkeen.webp?alt=media&token=5dfe4f9e-fa9c-414a-be7b-b28585242ae5", "order": 5, "routeKey": None, "collectionName": "daily_food", "isActive": True},
            {"id": "pani_puri_tikki", "title": "चाट-टिक्की Pani Puri", "iconKey": "ic_cooking_pot", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Fpani_puri_tikki.webp?alt=media&token=2b340fc6-b4e7-4683-b9e1-ab675c61220c", "order": 6, "routeKey": None, "collectionName": "daily_food", "isActive": True},
            {"id": "ice_cream_juice", "title": "Juice आइसक्रीम", "iconKey": "ic_catering", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Fice_cream_juice.webp?alt=media&token=13e0f4df-e497-498b-8f6d-fc50867d84a5", "order": 7, "routeKey": None, "collectionName": "daily_food", "isActive": True},
            {"id": "paan_gutkha", "title": "Paan पान दुकान", "iconKey": "market", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fdaily_food%2Fpaan_gutkha.webp?alt=media&token=347d68a5-437d-46aa-8441-cdfb70a418f4", "order": 8, "routeKey": None, "collectionName": "daily_food", "isActive": True},
        ],
    },
    {
        "id": "electronic",
        "title": "इलेक्ट्रॉनिक Electronic",
        "iconKey": "electronic",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Felectronic.webp?alt=media&token=e4ad7d39-0a0e-4396-b9c6-e48ef46181a0",
        "order": 11,
        "layoutType": "staggered",
        "routeKey": "dynamic_hub",
        "isActive": True,
        "subCategories": [
            {"id": "mobile_accessories", "title": "Mobile मोबाइल", "iconKey": "ic_lightbulb", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Felectronic%2Fmobile_accessories.webp?alt=media&token=cbbf1167-2210-47b3-b33b-ee3a732b343d", "order": 1, "routeKey": None, "collectionName": "electronic", "isActive": True},
            {"id": "home_appliances_seller", "title": "TV-Fridge दुकान", "iconKey": "electrician", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Felectronic%2Fhome_appliances_seller.webp?alt=media&token=3b1111f6-fb5e-4512-90c2-e99b677b5ca6", "order": 2, "routeKey": None, "collectionName": "electronic", "isActive": True},
            {"id": "home_appliances_repair", "title": "AC-Fridge रिपेयर", "iconKey": "construction", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Felectronic%2Fhome_appliances_repair.webp?alt=media&token=8382938e-3105-4748-a57e-875ab7cffe07", "order": 3, "routeKey": None, "collectionName": "electronic", "isActive": True},
        ],
    },
    {
        "id": "fashion",
        "title": "कपड़े-जूते Fashion",
        "iconKey": "fashion",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffashion.webp?alt=media&token=fc145d0b-1c6d-45ce-9f53-933e453f8928",
        "order": 12,
        "layoutType": "staggered",
        "routeKey": "dynamic_hub",
        "isActive": True,
        "subCategories": [
            {"id": "kids_gents_fashion", "title": "Gents & Kids कपड़े", "iconKey": "tailor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffashion%2Fkids_gents_fashion.webp?alt=media&token=ae63370b-b704-44ac-ad56-038c4f30c5c8", "order": 1, "routeKey": None, "collectionName": "fashion", "isActive": True},
            {"id": "ladies_fashion", "title": "Ladies साड़ी-सूट", "iconKey": "tailor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffashion%2Fladies_fashion.webp?alt=media&token=ae087629-f481-4b01-ae05-656ac5237fe8", "order": 2, "routeKey": None, "collectionName": "fashion", "isActive": True},
            {"id": "footwear_shop", "title": "Footwear जूता-चप्पल", "iconKey": "market", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffashion%2Ffootwear_shop.webp?alt=media&token=2bb7c94c-bcff-4512-b47b-b8d5cc00d941", "order": 3, "routeKey": None, "collectionName": "fashion", "isActive": True},
            {"id": "cosmetic_accessories", "title": "Cosmetic श्रृंगार", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffashion%2Fcosmetic_accessories.webp?alt=media&token=6d71d573-e7ca-4207-afbd-1395495f2606", "order": 4, "routeKey": None, "collectionName": "fashion", "isActive": True},
            {"id": "ironing_press", "title": "Iron कपड़ा प्रेस", "iconKey": "ic_shopping_checklist", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffashion%2Fironing_press.webp?alt=media&token=d5e4d008-bb16-43fe-a61a-0b642e016cea", "order": 5, "routeKey": None, "collectionName": "fashion", "isActive": True},
            {"id": "tailor_gents_ladies", "title": "Tailor दर्जी", "iconKey": "tailor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Ffashion%2Ftailor_gents_ladies.webp?alt=media&token=7cdba716-bd27-47e1-b2e6-e982f28c0f96", "order": 6, "routeKey": None, "collectionName": "fashion", "isActive": True},
        ],
    },
    {
        "id": "other_daily_needs",
        "title": "अन्य सेवाएं Daily",
        "iconKey": "other_daily_needs",
        "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs.webp?alt=media&token=626f2c4a-0745-418f-9082-58380b89c414",
        "order": 13,
        "layoutType": "staggered",
        "routeKey": "dynamic_hub",
        "isActive": True,
        "subCategories": [
            {"id": "online_printing_csc", "title": "CSC फोटोकॉपी", "iconKey": "ic_document_munshi", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fonline_printing_csc.webp?alt=media&token=aa336fcf-dc9b-48b2-9806-ec37a9f37052", "order": 1, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "gift_shop", "title": "Gift गिफ्ट शॉप", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fgift_shop.webp?alt=media&token=505c6092-8dc2-4766-94b9-f1d226214d61", "order": 2, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "creative_people", "title": "Artists कलाकार", "iconKey": "ic_decor", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fcreative_people.webp?alt=media&token=d81abc20-1690-49ed-b57c-e5de826fb4cb", "order": 3, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "sports_shop", "title": "Sports खेल सामान", "iconKey": "market", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fsports_shop.webp?alt=media&token=b874af36-c6d3-482f-bbfb-6b2ee6f55caf", "order": 4, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "scrapper", "title": "Kabadi कबाड़ी", "iconKey": "labour", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fscrapper.webp?alt=media&token=edf924ed-8f59-4962-ae48-4bc078d3c46f", "order": 5, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "atta_chakki", "title": "Atta Chakki चक्की", "iconKey": "mandi", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fatta_chakki.webp?alt=media&token=2c43173b-eeea-4707-ac53-707e0509bf40", "order": 6, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "guest_house", "title": "Guest House", "iconKey": "ic_marriage_hall", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fguest_house.webp?alt=media&token=ae755ba4-0119-4f5f-8139-a3e74051c82f", "order": 7, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "banner_hoardings", "title": "Banner पोस्टर", "iconKey": "receipt", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fbanner_hoardings.webp?alt=media&token=0050705f-ffea-4759-bae3-1d4479583929", "order": 8, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "news_agency", "title": "News अख़बार", "iconKey": "local_news", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fnews_agency.webp?alt=media&token=0742adf7-b088-4d3c-8555-b1f492b95d73", "order": 9, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
            {"id": "mattress_quilt", "title": "गद्दा-रजाई Rajai", "iconKey": "ic_shopping_checklist", "iconUrl": "https://firebasestorage.googleapis.com/v0/b/apna-gaon-f57f6.firebasestorage.app/o/service_photos%2Fother_daily_needs%2Fmattress_quilt.webp?alt=media&token=bc55cc19-2c7b-41d2-84f1-17aad72496af", "order": 10, "routeKey": None, "collectionName": "other_daily_needs", "isActive": True},
        ],
    },
]


def main():
    parser = argparse.ArgumentParser(description="Seed service_categories under /blocks/{blockId}/service_categories")
    parser.add_argument("--key", default=DEFAULT_KEY_PATH, help="Path to Firebase service account JSON")
    parser.add_argument("--block", default=None, help="Optional single blockId (defaults to all blocks in /blocks)")
    parser.add_argument("--write", action="store_true", help="Actually write to Firestore and remove legacy root collection")
    args = parser.parse_args()

    if not args.write:
        total_subs = sum(len(c["subCategories"]) for c in SERVICE_CATEGORIES)
        print(f"DRY RUN: {len(SERVICE_CATEGORIES)} categories, {total_subs} sub-categories ready for /blocks/*/service_categories. Pass --write to upload.")
        return

    cred = credentials.Certificate(args.key)
    firebase_admin.initialize_app(cred)
    db = firestore.client()

    if args.block:
        target_blocks = [args.block]
    else:
        target_blocks = [b.id for b in db.collection("blocks").stream()] or ["block_paniyara"]

    batch = db.batch()
    for block_id in target_blocks:
        col_ref = db.collection("blocks").document(block_id).collection("service_categories")
        for category in SERVICE_CATEGORIES:
            doc_ref = col_ref.document(category["id"])
            batch.set(doc_ref, category, merge=True)

    # Remove any legacy root /service_categories documents so DB stays clean
    legacy_docs = list(db.collection("service_categories").stream())
    for legacy_doc in legacy_docs:
        batch.delete(legacy_doc.reference)

    batch.commit()
    total_subs = sum(len(c["subCategories"]) for c in SERVICE_CATEGORIES)
    print(
        f"SUCCESS: Uploaded {len(SERVICE_CATEGORIES)} categories and {total_subs} sub-categories "
        f"into /blocks/{target_blocks}/service_categories; deleted {len(legacy_docs)} legacy root docs."
    )


if __name__ == "__main__":
    main()
