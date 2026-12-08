#!/usr/bin/env python3
"""
Converts ~45% of English-only provider names in Firestore `/blocks/{blockId}/{collection}`
to accurate Devanagari Hindi using a verified word dictionary (leaving the rest in English),
so the directory looks naturally user-submitted.

Usage:
  python3 scripts/humanize_hindi_names.py          # dry-run
  python3 scripts/humanize_hindi_names.py --write  # apply to Firestore
"""

import argparse
import hashlib
import os
import re
import firebase_admin
from firebase_admin import credentials, firestore

DEFAULT_KEY_PATH = os.path.expanduser(
    "~/Downloads/apna-gaon-f57f6-firebase-adminsdk-fbsvc-500a24dfe7.json"
)

COLS = [
    "construction",
    "mandi",
    "transport",
    "health",
    "family_functions",
    "education",
    "legal_panchayat",
    "daily_food",
    "electronic",
    "fashion",
    "other_daily_needs",
]

WORD_MAP = {
    # Surnames & common suffixes
    "verma": "वर्मा",
    "gond": "गोंड",
    "gupta": "गुप्ता",
    "sahani": "सहनी",
    "yadav": "यादव",
    "singh": "सिंह",
    "prajapati": "प्रजापति",
    "sharma": "शर्मा",
    "kumar": "कुमार",
    "paswan": "पासवान",
    "maurya": "मौर्य",
    "bharti": "भारती",
    "kannojiya": "कन्नौजिया",
    "nishad": "निषाद",
    "chauhan": "चौहान",
    "chaurasiya": "चौरसिया",
    "ansari": "अंसारी",
    "tiwari": "तिवारी",
    "mishra": "मिश्रा",
    "pandey": "पांडेय",
    "dubey": "दुबे",
    "shukla": "शुक्ला",
    "tripathi": "त्रिपाठी",
    "patel": "पटेल",
    "vishwakarma": "विश्वकर्मा",
    "choudhary": "चौधरी",
    "chaudhary": "चौधरी",
    "lal": "लाल",

    # Service & shop words
    "driver": "ड्राइवर",
    "tractor": "ट्रैक्टर",
    "mistri": "मिस्त्री",
    "shuttering": "शटरिंग",
    "plumber": "प्लंबर",
    "bolero": "बोलेरो",
    "halwai": "हलवाई",
    "house": "हाउस",
    "hair": "हेयर",
    "salon": "सैलून",
    "building": "बिल्डिंग",
    "catering": "कैटरिंग",
    "tent": "टेंट",
    "service": "सर्विस",
    "truck": "ट्रक",
    "auto": "ऑटो",
    "pickup": "पिकअप",
    "dj": "डीजे",
    "materials": "मटेरियल",
    "metrial": "मटेरियल",
    "traders": "ट्रेडर्स",
    "treaders": "ट्रेडर्स",
    "tailor": "टेलर",
    "tailors": "टेलर्स",
    "painter": "पेंटर",
    "carpenter": "बढ़ई",
    "electrician": "इलेक्ट्रीशियन",
    "rajmistri": "राजमिस्त्री",
    "dr": "डॉ.",

    # First names
    "sonu": "सोनू",
    "rahul": "राहुल",
    "ajay": "अजय",
    "sunil": "सुनील",
    "sandip": "संदीप",
    "sandeep": "संदीप",
    "manish": "मनीष",
    "suraj": "सूरज",
    "akash": "आकाश",
    "anil": "अनिल",
    "akhilesh": "अखिलेश",
    "vishal": "विशाल",
    "angad": "अंगद",
    "amit": "अमित",
    "dinesh": "दिनेश",
    "abhishek": "अभिषेक",
    "kamlesh": "कमलेश",
    "sanjay": "संजय",
    "ram": "राम",
    "umesh": "उमेश",
    "parveen": "प्रवीण",
    "ramkesh": "रामकेश",
    "pintu": "पिंटू",
    "monu": "मोनू",
    "rajkumar": "राजकुमार",
    "ravindra": "रवींद्र",
    "raju": "राजू",
    "neeraj": "नीरज",
    "santosh": "संतोष",
    "ravi": "रवि",
    "kailash": "कैलाश",
    "deepak": "दीपक",
    "prince": "प्रिंस",
    "amarjeet": "अमरजीत",
    "rajendra": "राजेंद्र",
    "nilesh": "नीलेश",
    "arvind": "अरविंद",
    "vikas": "विकास",
    "nikhil": "निखिल",
    "chandan": "चंदन",
    "ranjeet": "रंजीत",
    "rajan": "राजन",
    "raj": "राज",
    "vinod": "विनोद",
    "mohan": "मोहन",
    "abhimanyu": "अभिमन्यु",
    "rakesh": "राकेश",
    "bablu": "बबलू",
    "arun": "अरुण",
    "pankaj": "पंकज",
    "vijay": "विजय",
    "jayhind": "जयहिंद",
    "surendra": "सुरेंद्र",
    "dharmendra": "धर्मेंद्र",
    "aditya": "आदित्य",
    "janardan": "जनार्दन",
    "shravan": "श्रवण",
    "kanhiya": "कन्हैया",
    "guddu": "गुड्डू",
    "sugreev": "सुग्रीव",
    "ramesh": "रमेश",
    "bipin": "बिपिन",
    "raghu": "रघु",
    "ankit": "अंकित",
    "avdesh": "अवधेश",
    "shailendra": "शैलेंद्र",
    "shambhu": "शंभू",
    "ashok": "अशोक",
    "lorik": "लोरिक",
    "dharmraj": "धर्मराज",
    "munna": "मुन्ना",
    "rampravesh": "रामप्रवेश",
    "pardeep": "प्रदीप",
    "pradeep": "प्रदीप",
    "dharmveer": "धर्मवीर",
    "pavan": "पवन",
    "sharvan": "श्रवण",
    "dheeraj": "धीरज",
    "preet": "प्रीत",
    "akshay": "अक्षय",
    "kishan": "किशन",
    "sohan": "सोहन",
    "govind": "गोविंद",
    "sachin": "सचिन",
    "dhananjay": "धनंजय",
    "omprakash": "ओमप्रकाश",
    "madan": "मदन",
    "amarnath": "अमरनाथ",
    "mukesh": "मुकेश",
    "lalman": "लालमन",
    "shivprakash": "शिवप्रकाश",
    "nitesh": "नितेश",
    "sukhdev": "सुखदेव",
    "tuntun": "टुनटुन",
    "manoj": "मनोज",
    "mahesh": "महेश",
    "suresh": "सुरेश",
    "naresh": "नरेश",
    "rajesh": "राजेश",
    "ganesh": "गणेश",
    "yogesh": "योगेश",
    "brijesh": "बृजेश",
    "upendra": "उपेंद्र",
    "narendra": "नरेंद्र",
    "devendra": "देवेंद्र",
    "satish": "सतीश",
    "harish": "हरीश",
    "jitendra": "जितेंद्र",
    "kuldeep": "कुलदीप",
    "sandeep": "संदीप",
    "subhash": "सुभाष",
    "prakash": "प्रकाश",
    "gopal": "गोपाल",
    "shyam": "श्याम",
    "prem": "प्रेम",
    "aman": "अमन",
    "rohit": "रोहित",
    "sumit": "सुमित",
    "vivek": "विवेक",
    "vicky": "विक्की",
    "boby": "बॉबी",
    "bobby": "बॉबी",
    "harsh": "हर्ष",
    "shiv": "शिव",
    "shivshankar": "शिवशंकर",
    "ramu": "रामू",
    "shyamu": "श्यामू",
    "dipchand": "दीपचंद",
    "deepchand": "दीपचंद",
}


def try_convert_name(name: str) -> str | None:
    # Only convert clean alphabetic space-separated names where every word is in WORD_MAP
    if not re.fullmatch(r"[A-Za-z ]+", name.strip()):
        return None
    tokens = name.strip().split()
    if not tokens:
        return None
    converted = []
    for tok in tokens:
        hi = WORD_MAP.get(tok.lower())
        if not hi:
            return None
        converted.append(hi)
    return " ".join(converted)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--key", default=DEFAULT_KEY_PATH)
    parser.add_argument("--write", action="store_true")
    args = parser.parse_args()

    cred = credentials.Certificate(args.key)
    firebase_admin.initialize_app(cred)
    db = firestore.client()

    to_update = []
    kept_english = 0

    for block in db.collection("blocks").stream():
        for col in COLS:
            for doc in block.reference.collection(col).stream():
                data = doc.to_dict()
                if data.get("categoryId") == "prices":
                    continue
                nm = data.get("name")
                if isinstance(nm, dict):
                    nm = nm.get("en") or nm.get("hi") or ""
                nm = str(nm or "").strip()
                if not nm or re.search(r"[\u0900-\u097F]", nm):
                    continue

                # Convert ~45% of convertible names (hash mod 11 < 5)
                h_val = int(hashlib.md5(doc.id.encode("utf-8")).hexdigest()[:4], 16)
                if h_val % 11 >= 5:
                    kept_english += 1
                    continue

                hi_name = try_convert_name(nm)
                if not hi_name:
                    kept_english += 1
                    continue

                to_update.append((doc.reference, nm, hi_name))

    print(f"Will convert to Hindi: {len(to_update)} names | Kept in English: {kept_english}")
    for ref, old, new in to_update[:20]:
        print(f"  {ref.id}: {old} -> {new}")

    if not args.write:
        print("DRY-RUN complete. Re-run with --write to update Firestore.")
        return

    for i in range(0, len(to_update), 400):
        batch = db.batch()
        for ref, _, hi_name in to_update[i : i + 400]:
            batch.update(ref, {"name": hi_name})
        batch.commit()
        print(f"Committed batch {i + 1}..{min(i + 400, len(to_update))}")

    print("DONE! Mixed Hindi + English names updated cleanly.")


if __name__ == "__main__":
    main()
