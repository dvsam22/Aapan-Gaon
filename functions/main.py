"""
Apna Gaon - 2nd Gen Firebase Cloud Functions (Mumbai Region: asia-south1)
Automated Daily Mandi & Market Prices Sync + Local News Sync.
"""

import os
import sys
import json
import hashlib
import ssl
import urllib.request
import urllib.parse
from datetime import datetime, timezone, timedelta

from firebase_functions import scheduler_fn, https_fn
from firebase_admin import initialize_app, firestore, messaging

# Initialize Firebase Admin using default in-cloud credentials
initialize_app()

DATA_GOV_API_URL = "https://api.data.gov.in/resource/9ef84268-d588-465a-a308-a864a43d0070"
DEFAULT_DATA_GOV_KEY = "579b464db66ec23bdd000001d53e0115502e4a9f65f1012b123ada90"
TARGET_DISTRICTS = ["Sant Kabir Nagar", "Siddharth Nagar"]
MANDI_RETENTION_DAYS = 7
BLOCK_ID = "block_paniyara"

GNEWS_API_URL = "https://gnews.io/api/v4/search"
DEFAULT_GNEWS_KEY = "7f3a60695976d579cb056394df4743fb"
NEWS_RETENTION_DAYS = 7
IST_TZ = timezone(timedelta(hours=5, minutes=30))


def get_rolling_day_cutoff_ms(retention_days: int = NEWS_RETENTION_DAYS) -> int:
    """
    Returns epoch ms for 00:00 IST of the earliest calendar day kept in a rolling N-day window.
    With retention_days=7, DB retains Today + last 6 calendar days (7 days total);
    the moment a new day begins in IST (00:00 IST), the oldest 1 day is pruned cleanly.
    """
    now_ist = datetime.now(IST_TZ)
    today_midnight_ist = now_ist.replace(hour=0, minute=0, second=0, microsecond=0)
    earliest_kept_ist = today_midnight_ist - timedelta(days=max(retention_days - 1, 0))
    return int(earliest_kept_ist.timestamp() * 1000)

# Commodity Hindi Translation Mapping
COMMODITY_TRANSLATIONS = {
    "potato": {"hi": "आलू (Potato)", "en": "Potato"},
    "onion": {"hi": "प्याज (Onion)", "en": "Onion"},
    "tomato": {"hi": "टमाटर (Tomato)", "en": "Tomato"},
    "brinjal": {"hi": "बैंगन (Brinjal)", "en": "Brinjal"},
    "bottle gourd": {"hi": "लौकी (Bottle Gourd)", "en": "Bottle Gourd"},
    "bitter gourd": {"hi": "करेला (Bitter Gourd)", "en": "Bitter Gourd"},
    "pumpkin": {"hi": "कद्दू / कोहड़ा (Pumpkin)", "en": "Pumpkin"},
    "cauliflower": {"hi": "फूलगोभी (Cauliflower)", "en": "Cauliflower"},
    "cabbage": {"hi": "पत्तागोभी (Cabbage)", "en": "Cabbage"},
    "bhindi(ladies finger)": {"hi": "भिंडी (Bhindi)", "en": "Lady Finger"},
    "pointed gourd(parval)": {"hi": "परवल (Parval)", "en": "Pointed Gourd (Parval)"},
    "apple": {"hi": "सेब (Apple)", "en": "Apple"},
    "banana": {"hi": "केला (Banana)", "en": "Banana"},
    "banana - green": {"hi": "कच्चा केला (Green Banana)", "en": "Green Banana"},
    "pomegranate": {"hi": "अनार (Pomegranate)", "en": "Pomegranate"},
    "mousambi(sweet lime)": {"hi": "मौसमी (Sweet Lime)", "en": "Sweet Lime"},
    "capsicum": {"hi": "शिमला मिर्च (Capsicum)", "en": "Capsicum"},
    "carrot": {"hi": "गाजर (Carrot)", "en": "Carrot"},
    "cucumbar(kheera)": {"hi": "खीरा (Cucumber)", "en": "Cucumber"},
    "green chilli": {"hi": "हरी मिर्च (Green Chilli)", "en": "Green Chilli"},
    "garlic": {"hi": "लहसुन (Garlic)", "en": "Garlic"},
    "ginger(green)": {"hi": "अदरक (Ginger)", "en": "Ginger"},
    "lemon": {"hi": "नींबू (Lemon)", "en": "Lemon"},
    "papaya": {"hi": "पपीता (Papaya)", "en": "Papaya"},
    "radish": {"hi": "मूली (Radish)", "en": "Radish"},
    "raddish": {"hi": "मूली (Radish)", "en": "Radish"},
    "sponge gourd": {"hi": "नेनुआ / तोरई (Sponge Gourd)", "en": "Sponge Gourd"},
    "ridgeguard(tori)": {"hi": "तोरई (Ridge Gourd)", "en": "Ridge Gourd"},
    "sweet potato": {"hi": "शकरकंद (Sweet Potato)", "en": "Sweet Potato"},
    "wheat": {"hi": "गेहूं (Wheat)", "en": "Wheat"},
    "paddy(common)": {"hi": "धान साधारण (Paddy)", "en": "Paddy (Common)"},
    "paddy(basmati)": {"hi": "धान बासमती (Paddy)", "en": "Paddy (Basmati)"},
    "paddy(dhan)(common)": {"hi": "धान (Paddy/Dhan)", "en": "Paddy (Common)"},
    "bajra(pearl millet/cumbu)": {"hi": "बाजरा (Bajra)", "en": "Bajra"},
    "maize": {"hi": "मक्का (Maize)", "en": "Maize"},
    "mustard": {"hi": "सरसों (Mustard)", "en": "Mustard"},
    "gram raw(chholia)": {"hi": "हरा चना (Chana)", "en": "Gram"},
    "bengal gram(gram)(whole)": {"hi": "चना (Bengal Gram)", "en": "Bengal Gram"},
    "arhar (tur/red gram)(whole)": {"hi": "अरहर / तुअर (Arhar)", "en": "Arhar/Tur"},
    "masur(whole)": {"hi": "मसूर (Masur)", "en": "Masur"},
    "moong(whole)": {"hi": "मूंग (Moong)", "en": "Moong"},
    "urad(whole)": {"hi": "उड़द (Urad)", "en": "Urad"},
    "peas(dry)": {"hi": "सूखा मटर (Dry Peas)", "en": "Dry Peas"},
    "peas wet": {"hi": "हरी मटर (Green Peas)", "en": "Green Peas"},
    "sugarcane": {"hi": "गन्ना (Sugarcane)", "en": "Sugarcane"},
}

CROP_KEYWORDS = [
    "wheat", "paddy", "dhan", "rice", "maize", "mustard", "bajra", 
    "gram", "arhar", "tur", "masur", "moong", "urad", "barley", 
    "jowar", "sugarcane", "cotton", "soyabean", "sesamum", "linseed"
]

BULK_STAPLE_KEYWORDS = ["potato", "pumpkin", "bottle gourd", "cauliflower", "onion"]


def get_localized_commodity(commodity_raw: str):
    clean = commodity_raw.strip().lower()
    if clean in COMMODITY_TRANSLATIONS:
        return COMMODITY_TRANSLATIONS[clean]
    title = commodity_raw.strip()
    return {"hi": title, "en": title}


def parse_arrival_date(arrival_date_str: str) -> int:
    try:
        cleaned = arrival_date_str.strip().replace("\\", "")
        dt = datetime.strptime(cleaned, "%d/%m/%Y").replace(tzinfo=timezone.utc)
        return int(dt.timestamp() * 1000)
    except Exception:
        return int(datetime.now(timezone.utc).timestamp() * 1000)


def calculate_trend(min_p, max_p, modal_p) -> str:
    try:
        min_p = float(min_p)
        max_p = float(max_p)
        modal_p = float(modal_p)
        if max_p > min_p:
            mid = (min_p + max_p) / 2.0
            if modal_p > mid:
                return "up"
            elif modal_p < mid:
                return "down"
    except Exception:
        pass
    return "stable"


DEFAULT_SCRAPINGANT_KEY = "2cb696ad7ca040be83bdec1966d7ed5e"


def _fetch_via_proxy_gateway(target_url: str):
    """Fallback to Indian proxy gateway when direct cloud connection is blocked by NIC firewall."""
    raw_key = os.getenv("SCRAPINGANT_API_KEY", "").strip()
    scrapingant_key = raw_key if raw_key and raw_key.lower() not in ("none", "null", "false") else DEFAULT_SCRAPINGANT_KEY
    scraperapi_key = os.getenv("SCRAPERAPI_KEY", "").strip()

    if scrapingant_key:
        proxy_url = f"https://api.scrapingant.com/v2/general?url={urllib.parse.quote(target_url)}&x-api-key={scrapingant_key}&proxy_country=IN&browser=false"
        try:
            req = urllib.request.Request(proxy_url, headers={"User-Agent": "Mozilla/5.0"})
            with urllib.request.urlopen(req, timeout=35) as r:
                return json.loads(r.read().decode("utf-8")), None
        except Exception as e:
            print(f"[WARNING] ScrapingAnt gateway error: {e}", file=sys.stderr)

    if scraperapi_key and scraperapi_key.lower() not in ("none", "null", "false"):
        proxy_url = f"https://api.scraperapi.com?api_key={scraperapi_key}&url={urllib.parse.quote(target_url)}&country_code=in"
        try:
            req = urllib.request.Request(proxy_url, headers={"User-Agent": "Mozilla/5.0"})
            with urllib.request.urlopen(req, timeout=35) as r:
                return json.loads(r.read().decode("utf-8")), None
        except Exception as e:
            print(f"[WARNING] ScraperAPI gateway error: {e}", file=sys.stderr)

    return None, "No proxy configured"


def _query_data_gov_api(api_key: str, district: str):
    encoded_district = urllib.parse.quote(district)
    url = f"{DATA_GOV_API_URL}?api-key={api_key}&format=json&limit=100&filters%5Bstate.keyword%5D=Uttar%20Pradesh&filters%5Bdistrict%5D={encoded_district}"
    print(f"[INFO] Fetching Mandi data for district: '{district}'...")

    headers = {
        "User-Agent": "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Safari/537.36",
        "Accept": "application/json, text/plain, */*",
        "Accept-Language": "en-IN,en-GB;q=0.9,en-US;q=0.8,en;q=0.7,hi;q=0.6",
        "Connection": "keep-alive"
    }
    req = urllib.request.Request(url, headers=headers)

    ctx = ssl.create_default_context()
    try:
        with urllib.request.urlopen(req, timeout=10, context=ctx) as r:
            payload = json.loads(r.read().decode("utf-8"))
            if "error" in payload:
                err = f"API error for {district}: {payload.get('error')}"
                print(f"[ERROR] {err}", file=sys.stderr)
                return [], err
            records = payload.get("records", [])
            print(f"[INFO] Fetched {len(records)} records for {district}.")
            return records, None
    except urllib.error.HTTPError as e:
        gateway_data, _ = _fetch_via_proxy_gateway(url)
        if gateway_data and "records" in gateway_data:
            recs = gateway_data.get("records", [])
            print(f"[INFO] Fetched {len(recs)} records for {district} via Indian proxy gateway.")
            return recs, None
        body = e.read().decode("utf-8", errors="ignore") if hasattr(e, "read") else ""
        err = f"HTTP {e.code} for {district}: {body[:200]}"
        print(f"[ERROR] {err}", file=sys.stderr)
        return [], err
    except urllib.error.URLError as e:
        gateway_data, _ = _fetch_via_proxy_gateway(url)
        if gateway_data and "records" in gateway_data:
            recs = gateway_data.get("records", [])
            print(f"[INFO] Fetched {len(recs)} records for {district} via Indian proxy gateway.")
            return recs, None
        if "CERTIFICATE_VERIFY_FAILED" in str(e):
            unverified_ctx = ssl._create_unverified_context()
            try:
                with urllib.request.urlopen(req, timeout=10, context=unverified_ctx) as r:
                    payload = json.loads(r.read().decode("utf-8"))
                    if "error" in payload:
                        err = f"API error for {district} (unverified SSL): {payload.get('error')}"
                        return [], err
                    records = payload.get("records", [])
                    return records, None
            except Exception as e2:
                err = f"Failed for {district} (unverified SSL): {e2}"
                return [], err
        err = f"Failed for {district}: {e}"
        print(f"[ERROR] {err}", file=sys.stderr)
        return [], err
    except Exception as e:
        gateway_data, _ = _fetch_via_proxy_gateway(url)
        if gateway_data and "records" in gateway_data:
            recs = gateway_data.get("records", [])
            print(f"[INFO] Fetched {len(recs)} records for {district} via Indian proxy gateway.")
            return recs, None
        err = f"Failed for {district}: {e}"
        print(f"[ERROR] {err}", file=sys.stderr)
        return [], err


def fetch_district_mandi(api_key: str, district: str):
    clean_key = api_key.strip() if api_key and api_key.strip().lower() not in ("", "true", "none", "null") else DEFAULT_DATA_GOV_KEY
    records, err = _query_data_gov_api(clean_key, district)
    if not records and clean_key != DEFAULT_DATA_GOV_KEY:
        print(f"[WARNING] Key '{clean_key[:8]}...' returned 0 records. Retrying with default...")
        records, err = _query_data_gov_api(DEFAULT_DATA_GOV_KEY, district)
    return records, err


def process_mandi_records(all_records):
    seen_keys = set()
    processed_items = []

    for rec in all_records:
        district = rec.get("district", "").strip()
        market = rec.get("market", "").strip()
        commodity_raw = rec.get("commodity", "").strip()
        variety = rec.get("variety", "").strip()
        arrival_date = rec.get("arrival_date", "").strip()
        modal_price = float(rec.get("modal_price", 0))
        min_price = float(rec.get("min_price", modal_price))
        max_price = float(rec.get("max_price", modal_price))

        if modal_price <= 0:
            continue

        dedup_key = f"{district}_{market}_{commodity_raw}_{arrival_date}".lower()
        if dedup_key in seen_keys:
            continue
        seen_keys.add(dedup_key)

        date_ms = parse_arrival_date(arrival_date)
        trend = calculate_trend(min_price, max_price, modal_price)
        crop_name = get_localized_commodity(commodity_raw)
        unit = {"hi": "1 क्विंटल", "en": "1 Quintal"}
        market_localized = {"hi": market, "en": market}

        is_crop = any(kw in commodity_raw.lower() for kw in CROP_KEYWORDS)
        is_bulk_staple = any(kw in commodity_raw.lower() for kw in BULK_STAPLE_KEYWORDS)

        # 1. Market (Vegetables & Fruits)
        if not is_crop:
            doc_id_market = hashlib.md5(f"market_{dedup_key}".encode("utf-8")).hexdigest()
            processed_items.append({
                "id": doc_id_market,
                "categoryId": "market",
                "cropName": crop_name,
                "price": modal_price,
                "unit": unit,
                "trend": trend,
                "date": date_ms,
                "market": market_localized,
                "district": district,
                "variety": variety
            })

        # 2. Prices (Crops & Bulk Produce)
        if is_crop or is_bulk_staple:
            doc_id_price = hashlib.md5(f"prices_{dedup_key}".encode("utf-8")).hexdigest()
            processed_items.append({
                "id": doc_id_price,
                "categoryId": "prices",
                "cropName": crop_name,
                "price": modal_price,
                "unit": unit,
                "trend": trend,
                "date": date_ms,
                "market": market_localized,
                "district": district,
                "variety": variety
            })

    return processed_items


def save_push_notification_record(
    db,
    notif_id: str,
    title_hi: str,
    title_en: str,
    body_hi: str,
    body_en: str,
    notif_type: str,
    target_id: str,
):
    """Persists sent push alerts in /blocks/{BLOCK_ID}/notifications so users see them in-app."""
    try:
        now_ms = int(datetime.now(timezone.utc).timestamp() * 1000)
        notif_col = db.collection("blocks").document(BLOCK_ID).collection("notifications")
        notif_col.document(notif_id).set({
            "id": notif_id,
            "title": {"hi": title_hi, "en": title_en},
            "message": {"hi": body_hi, "en": body_en},
            "date": now_ms,
            "type": notif_type,
            "targetId": target_id,
            "blockId": BLOCK_ID,
            "autoGenerated": True,
            "createdAt": firestore.SERVER_TIMESTAMP,
        })

        # Keep auto-generated push logs for rolling NEWS_RETENTION_DAYS; never delete manual notifications
        cutoff_ms = get_rolling_day_cutoff_ms(NEWS_RETENTION_DAYS)
        for doc in notif_col.where("date", "<", cutoff_ms).stream():
            if (doc.to_dict() or {}).get("autoGenerated") is True:
                doc.reference.delete()
    except Exception as e:
        print(f"[WARNING] Failed to persist push notification record: {e}")


def send_mandi_fcm_notification(db, arrival_date_str: str, force: bool = False):
    meta_ref = db.collection("settings").document("mandi_sync_meta")
    if not force:
        try:
            meta_doc = meta_ref.get()
            if meta_doc.exists and meta_doc.to_dict().get("last_notified_date") == arrival_date_str:
                print(f"[INFO] FCM notification already sent today for '{arrival_date_str}'.")
                return
        except Exception as e:
            print(f"[WARNING] Could not check meta: {e}")

    try:
        title_hi = "🌾 आज का ताज़ा मंडी भाव अपडेट हो गया है!"
        body_hi = "आज के आलू, टमाटर, बैंगन, गोभी व फसलों के नए ताज़ा मंडी रेट देखने के लिए टैप करें।"
        msg = messaging.Message(
            notification=messaging.Notification(
                title=title_hi,
                body=body_hi
            ),
            data={"id": "mandi", "type": "mandi"},
            topic="mandi"
        )
        resp = messaging.send(msg)
        print(f"[INFO] FCM Notification sent: {resp}")
        date_slug = arrival_date_str.replace("/", "-")
        save_push_notification_record(
            db=db,
            notif_id=f"mandi_{date_slug}",
            title_hi=title_hi,
            title_en=f"Today's Mandi Rates Updated ({arrival_date_str})",
            body_hi=f"दिनांक {arrival_date_str} के आलू, टमाटर, बैंगन, गोभी व फसलों के नए ताज़ा मंडी रेट अब ऐप में उपलब्ध हैं।",
            body_en=f"Fresh Mandi prices for {arrival_date_str} are now updated in the app.",
            notif_type="mandi",
            target_id="mandi",
        )
        meta_ref.set({
            "last_notified_date": arrival_date_str,
            "last_notification_sent_at": firestore.SERVER_TIMESTAMP
        }, merge=True)
    except Exception as e:
        print(f"[ERROR] Failed to send FCM: {e}", file=sys.stderr)


def replace_mandi_rates(db, items):
    """Replaces old daily Mandi rate docs with fresh items while preserving 'buyers' entries."""
    if not items:
        return 0, 0

    mandi_col = db.collection("blocks").document(BLOCK_ID).collection("mandi")
    new_ids = {it["id"] for it in items}
    saved_count = 0

    # Upsert fresh items in 400-op batches first so the app never sees an empty collection mid-sync
    batch = db.batch()
    ops_in_batch = 0
    for it in items:
        doc_ref = mandi_col.document(it["id"])
        data = dict(it)
        data["blockId"] = BLOCK_ID
        data["updatedAt"] = firestore.SERVER_TIMESTAMP
        batch.set(doc_ref, data)
        ops_in_batch += 1
        saved_count += 1
        if ops_in_batch >= 400:
            batch.commit()
            batch = db.batch()
            ops_in_batch = 0
    if ops_in_batch > 0:
        batch.commit()

    # Delete ALL old rate docs (preserve 'buyers' entries)
    deleted_count = 0
    try:
        del_batch = db.batch()
        del_ops = 0
        for doc in mandi_col.stream():
            if (doc.to_dict() or {}).get("categoryId") not in ("prices", "market") or doc.id in new_ids:
                continue
            del_batch.delete(doc.reference)
            del_ops += 1
            deleted_count += 1
            if del_ops >= 400:
                del_batch.commit()
                del_batch = db.batch()
                del_ops = 0
        if del_ops > 0:
            del_batch.commit()
    except Exception as e:
        print(f"[WARNING] Cleanup error: {e}")

    return saved_count, deleted_count


def execute_mandi_sync(force_notify=False):
    db = firestore.client()
    all_records = []
    errors = []
    for dist in TARGET_DISTRICTS:
        recs, err = fetch_district_mandi(DEFAULT_DATA_GOV_KEY, dist)
        if err:
            errors.append(err)
        all_records.extend(recs)

    if not all_records:
        err_summary = "; ".join(errors) if errors else "No records returned from data.gov.in"
        return 0, 0, err_summary

    items = process_mandi_records(all_records)
    saved_count, deleted_count = replace_mandi_rates(db, items)

    arrival_dates = [r.get("arrival_date", "").replace("\\", "").strip() for r in all_records if r.get("arrival_date")]
    latest_date = arrival_dates[0] if arrival_dates else datetime.now(timezone.utc).strftime("%d/%m/%Y")

    if saved_count > 0 or force_notify:
        send_mandi_fcm_notification(db, latest_date, force=force_notify)

    return saved_count, deleted_count, latest_date


# ==============================================================================
# Cloud Functions 2nd Gen - Deployed in Mumbai (asia-south1)
# ==============================================================================

@scheduler_fn.on_schedule(
    schedule="0,30 7-13 * * *",
    region="asia-south1",
    timezone="Asia/Kolkata"
)
def sync_mandi_scheduled(event: scheduler_fn.ScheduledEvent) -> None:
    """Runs every 30 minutes from 07:00 AM to 01:00 PM IST."""
    now_ist = datetime.now(IST_TZ)
    if now_ist.hour == 13 and now_ist.minute >= 15:
        return
    saved, deleted, arrival_date = execute_mandi_sync()
    print(f"[SCHEDULED SUCCESS] Saved: {saved}, Deleted: {deleted}, Date: {arrival_date}")


HTML_SYNC_PAGE = """<!DOCTYPE html>
<html lang="hi">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>🌾 आपन गांव - मंडी सिंक</title>
  <style>
    * { box-sizing: border-box; }
    body {
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      background: #f0f4f0;
      color: #1b381e;
      margin: 0;
      padding: 20px;
      display: flex;
      justify-content: center;
      align-items: center;
      min-height: 100vh;
    }
    .card {
      background: #ffffff;
      border-radius: 20px;
      padding: 28px 24px;
      max-width: 440px;
      width: 100%;
      box-shadow: 0 10px 30px rgba(0,0,0,0.08);
      text-align: center;
    }
    .badge {
      display: inline-block;
      background: #e8f5e9;
      color: #2e7d32;
      font-weight: 600;
      font-size: 13px;
      padding: 6px 14px;
      border-radius: 20px;
      margin-bottom: 12px;
    }
    h1 {
      font-size: 22px;
      margin: 8px 0 16px;
      color: #1b5e20;
    }
    p {
      font-size: 14px;
      color: #555;
      line-height: 1.5;
      margin: 0 0 20px;
    }
    .status-box {
      background: #f9fbf9;
      border: 1px solid #e0e0e0;
      border-radius: 12px;
      padding: 16px;
      margin-bottom: 20px;
      min-height: 70px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 14px;
      line-height: 1.4;
      text-align: center;
    }
    .btn {
      background: #2e7d32;
      color: white;
      border: none;
      border-radius: 12px;
      padding: 14px;
      font-size: 16px;
      font-weight: 600;
      width: 100%;
      cursor: pointer;
      box-shadow: 0 4px 12px rgba(46,125,50,0.25);
      transition: all 0.2s ease;
    }
    .btn:active { transform: scale(0.98); }
    .btn:disabled { background: #a5d6a7; cursor: not-allowed; }
    .footer {
      margin-top: 18px;
      font-size: 12px;
      color: #888;
    }
  </style>
</head>
<body>
  <div class="card">
    <div class="badge">📡 मोबाइल सिंक नेटवर्क</div>
    <h1>🌾 आपन गांव - मंडी भाव सिंक</h1>
    <p>यह पेज आपके फोन के नेटवर्क (Jio/Airtel/Wi-Fi) से सरकारी पोर्टल से आज का ताज़ा भाव लेकर Google Cloud पर अपडेट करता है।</p>
    
    <div id="statusBox" class="status-box">
      <span>⏳ शुरू हो रहा है...</span>
    </div>

    <button id="syncBtn" class="btn" onclick="startSync()">🔄 अभी सिंक करें (Sync Now)</button>
    <div class="footer">संत कबीर नगर (खलीलाबाद) व सिद्धार्थ नगर (नौगढ़)</div>
  </div>

  <script>
    const API_KEY = "579b464db66ec23bdd000001d53e0115502e4a9f65f1012b123ada90";
    const RESOURCE_ID = "9ef84268-d588-465a-a308-a864a43d0070";
    const DISTRICTS = ["Sant Kabir Nagar", "Siddharth Nagar"];

    async function startSync() {
      const btn = document.getElementById("syncBtn");
      const box = document.getElementById("statusBox");
      btn.disabled = true;
      box.style.borderColor = "#81c784";
      box.innerHTML = "<span>⏳ सरकारी पोर्टल (data.gov.in) से भाव प्राप्त किया जा रहा है...</span>";

      let allRecords = [];
      let errors = [];

      for (const dist of DISTRICTS) {
        try {
          const url = `https://api.data.gov.in/resource/${RESOURCE_ID}?api-key=${API_KEY}&format=json&limit=100&filters[state]=Uttar%20Pradesh&filters[district]=${encodeURIComponent(dist)}`;
          const resp = await fetch(url);
          if (!resp.ok) {
            errors.push(`${dist}: HTTP ${resp.status}`);
            continue;
          }
          const json = await resp.json();
          if (json.records && json.records.length > 0) {
            allRecords.push(...json.records);
          }
        } catch (e) {
          errors.push(`${dist}: ${e.message}`);
        }
      }

      if (allRecords.length === 0) {
        box.style.borderColor = "#ffb74d";
        box.innerHTML = `<span style="color:#e65100;">⚠️ आज का कोई नया डेटा नहीं मिला।<br><small>${errors.join("; ") || "0 records"}</small></span>`;
        btn.disabled = false;
        return;
      }

      box.innerHTML = `<span>📥 ${allRecords.length} रिकॉर्ड मिले!<br>Google Cloud पर सुरक्षित सेव किया जा रहा है...</span>`;

      try {
        const postResp = await fetch(window.location.origin + window.location.pathname, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ records: allRecords })
        });
        const result = await postResp.json();
        box.style.borderColor = "#4caf50";
        box.innerHTML = `<span style="color:#2e7d32; font-weight:600;">🎉 सफलतापूर्वक सिंक हुआ!<br>✅ ${result.saved} मंडी भाव सेव हुए (${result.arrival_date})<br>🔔 सभी ग्रामीणों को नोटिफिकेशन भेज दिया गया।</span>`;
      } catch (err) {
        box.style.borderColor = "#ef5350";
        box.innerHTML = `<span style="color:#c62828;">❌ Cloud Save त्रुटि: ${err.message}</span>`;
      } finally {
        btn.disabled = false;
      }
    }

    // Auto-run on page load
    window.addEventListener("DOMContentLoaded", () => {
      startSync();
    });
  </script>
</body>
</html>
"""


@https_fn.on_request(region="asia-south1")
def sync_mandi_http(req: https_fn.Request) -> https_fn.Response:
    """Handles browser visits with auto-client sync UI, or direct POST records, or server GET."""
    cors_headers = {
        "Access-Control-Allow-Origin": "*",
        "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
        "Access-Control-Allow-Headers": "Content-Type, Authorization",
    }

    # Handle CORS preflight
    if req.method == "OPTIONS":
        return https_fn.Response("", status=204, headers=cors_headers)

    # 1. POST from phone browser / Android app / script with pre-fetched records
    if req.method == "POST":
        body = req.get_json(silent=True) or {}
        records = body.get("records", [])
        if records:
            db = firestore.client()
            items = process_mandi_records(records)
            saved_count, deleted_count = replace_mandi_rates(db, items)

            arrival_dates = [r.get("arrival_date", "").replace("\\", "").strip() for r in records if r.get("arrival_date")]
            latest_date = arrival_dates[0] if arrival_dates else datetime.now(timezone.utc).strftime("%d/%m/%Y")
            send_mandi_fcm_notification(db, latest_date, force=True)
            return https_fn.Response(
                json.dumps({
                    "status": "success",
                    "saved": saved_count,
                    "deleted": deleted_count,
                    "source": "device_direct",
                    "arrival_date": latest_date,
                    "timestamp": datetime.now(timezone.utc).isoformat()
                }, indent=2),
                status=200,
                mimetype="application/json",
                headers=cors_headers
            )

    # 2. Browser GET request -> serve interactive 1-click Auto-Sync Web UI
    accept_header = req.headers.get("Accept", "")
    is_browser = "text/html" in accept_header and not req.args.get("raw")
    if is_browser and req.method == "GET":
        return https_fn.Response(
            HTML_SYNC_PAGE,
            status=200,
            mimetype="text/html; charset=utf-8",
            headers=cors_headers
        )

    # 3. Server-side fetch fallback (for curl / automated triggers)
    force = req.args.get("force", "false").lower() == "true"
    saved, deleted, arrival_date = execute_mandi_sync(force_notify=force)
    return https_fn.Response(
        json.dumps({
            "status": "success" if saved > 0 else "warning",
            "saved": saved,
            "deleted": deleted,
            "arrival_date": arrival_date,
            "timestamp": datetime.now(timezone.utc).isoformat()
        }, indent=2),
        status=200,
        mimetype="application/json",
        headers=cors_headers
    )


# ==============================================================================
# Local News Sync (GNews API -> Firestore `news` + FCM topic `news`)
# ==============================================================================

DEFAULT_NEWS_QUERY = "Maharajganj"
DEFAULT_NEWS_LANG = "hi"
DEFAULT_NEWS_COUNTRY = "in"
DEFAULT_NEWS_MAX = 15
DEFAULT_NEWS_IMAGE = "https://staticimg.amarujala.com/assets/images/2021/12/02/maharajganj_1638433771.jpeg?w=1200&dpr=1.0"


def parse_iso_to_epoch_ms(iso_str: str) -> int:
    if not iso_str:
        return int(datetime.now(timezone.utc).timestamp() * 1000)
    try:
        cleaned = iso_str.replace("Z", "+00:00")
        dt = datetime.fromisoformat(cleaned)
        return int(dt.timestamp() * 1000)
    except Exception:
        return int(datetime.now(timezone.utc).timestamp() * 1000)


def fetch_google_news_rss_articles(query: str = DEFAULT_NEWS_QUERY, max_results: int = DEFAULT_NEWS_MAX):
    """Fetches fresh local Hindi news from Google News RSS as primary/fallback alongside GNews."""
    import xml.etree.ElementTree as ET
    from email.utils import parsedate_to_datetime
    import html as html_lib

    rss_query = f"{query} OR Paniyara" if query.lower() == "maharajganj" else query
    encoded_query = urllib.parse.quote(rss_query)
    url = f"https://news.google.com/rss/search?q={encoded_query}&hl=hi&gl=IN&ceid=IN:hi"
    print(f"[INFO] Requesting Google News RSS for query: '{rss_query}'...")
    req = urllib.request.Request(
        url,
        headers={
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36",
            "Accept": "application/rss+xml, application/xml, text/xml, */*",
        }
    )
    ctx = ssl.create_default_context()
    try:
        with urllib.request.urlopen(req, timeout=25, context=ctx) as response:
            xml_bytes = response.read()
        root = ET.fromstring(xml_bytes)
        items = root.findall("./channel/item")
        results = []
        for item in items:
            raw_title = html_lib.unescape(item.findtext("title", "")).strip()
            link = item.findtext("link", "").strip()
            pub_date = item.findtext("pubDate", "").strip()
            source_name = html_lib.unescape(item.findtext("source", "Local News")).strip()

            if not raw_title or not link:
                continue

            # Strip trailing " - Source Name" added by Google News RSS
            if source_name and raw_title.endswith(f" - {source_name}"):
                raw_title = raw_title[: -len(f" - {source_name}")].strip()

            try:
                dt = parsedate_to_datetime(pub_date)
                published_iso = dt.astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
            except Exception:
                published_iso = datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")

            results.append({
                "id": hashlib.md5(link.encode("utf-8")).hexdigest(),
                "title": raw_title,
                "description": raw_title,
                "content": raw_title,
                "image": DEFAULT_NEWS_IMAGE,
                "url": link,
                "publishedAt": published_iso,
                "source": {"name": source_name or "Local News"},
            })
            if len(results) >= max_results:
                break
        print(f"[INFO] Fetched {len(results)} articles from Google News RSS.")
        return results, None
    except Exception as e:
        print(f"[WARNING] Failed to fetch Google News RSS: {e}", file=sys.stderr)
        return [], str(e)


def fetch_gnews_articles(api_key: str = DEFAULT_GNEWS_KEY, query: str = DEFAULT_NEWS_QUERY, max_results: int = DEFAULT_NEWS_MAX):
    encoded_query = urllib.parse.quote(query)
    url = f"{GNEWS_API_URL}?q={encoded_query}&lang={DEFAULT_NEWS_LANG}&country={DEFAULT_NEWS_COUNTRY}&max={max_results}&apikey={api_key}"
    print(f"[INFO] Requesting GNews API for query: '{query}'...")
    req = urllib.request.Request(url, headers={"User-Agent": "ApnaGaon-NewsSync/1.0"})
    ctx = ssl.create_default_context()
    try:
        with urllib.request.urlopen(req, timeout=25, context=ctx) as response:
            payload = json.loads(response.read().decode("utf-8"))
            articles = payload.get("articles", [])
            print(f"[INFO] Fetched {len(articles)} articles from GNews API.")
            return articles
    except Exception as e:
        print(f"[ERROR] Failed to fetch news from GNews: {e}", file=sys.stderr)
        return []


def clean_news_text(text: str) -> str:
    if not text:
        return ""
    import re
    # 1. Remove English SEO boilerplate like 'Read Latest Maharajganj News Today in Hindi - '
    text = re.sub(r'(?i)read\s+(latest\s+)?(maharajganj\s+)?news\s+(today\s+)?in\s+hindi\s*[-—–:]?\s*', '', text)
    text = re.sub(r'(?i)read\s+latest\s+news\s+in\s+hindi\s*[-—–:]?\s*', '', text)
    # 2. Remove 'Maharajganj News' or 'Maharajganj' prefix / tag (with or without colon/hyphen)
    text = re.sub(r'(?i)\bmaharajganj\s*news\b\s*[:\-\|]?\s*', '', text)
    text = re.sub(r'(?i)^maharajganj\s*[:\-\|]?\s*', '', text)
    # 3. Remove Hindi publisher / district prefix like 'महराजगंज न्यूज़:', 'महराजगंज।', 'महाराजगंज:'
    text = re.sub(r'^(महराजगंज|महाराजगंज)\s*(न्यूज़|समाचार)?\s*[।|:\-—–]\s*', '', text)
    text = re.sub(r'^(महराजगंज|महाराजगंज)\s*(न्यूज़|समाचार)\s*', '', text)
    # Clean any leftover leading punctuation or whitespace
    text = re.sub(r'^[:\-\|।—–\s]+', '', text)
    return text.strip()


def send_news_fcm_notification(top_article):
    try:
        article_id = str(top_article.get("id"))
        raw_title = top_article.get("title", "ताज़ा खबर")
        clean_title = clean_news_text(raw_title)
        notif_title = clean_title[:57] + "..." if len(clean_title) > 60 else clean_title

        full_desc = clean_news_text(
            top_article.get("description") or top_article.get("content") or "खबर विस्तार से पढ़ने के लिए टैप करें"
        )
        clean_body = full_desc[:117] + "..." if len(full_desc) > 120 else full_desc

        image_url = top_article.get("image") or None

        msg = messaging.Message(
            notification=messaging.Notification(
                title=f"ताज़ा खबर: {notif_title}",
                body=clean_body,
                image=image_url
            ),
            data={
                "id": article_id,
                "type": "news"
            },
            topic="news"
        )
        resp = messaging.send(msg)
        print(f"[INFO] FCM notification sent for news: {resp}")
    except Exception as e:
        print(f"[ERROR] Failed to send news FCM: {e}", file=sys.stderr)


def execute_news_sync(query: str = DEFAULT_NEWS_QUERY, force_notify: bool = False):
    db = firestore.client()
    news_col = db.collection("blocks").document(BLOCK_ID).collection("news")
    cutoff_ms = get_rolling_day_cutoff_ms(NEWS_RETENTION_DAYS)

    gnews_articles = fetch_gnews_articles(query=query)
    rss_articles, rss_error = fetch_google_news_rss_articles(query=query)
    seen_titles = set()
    articles = []
    for item in gnews_articles + rss_articles:
        norm_title = clean_news_text(item.get("title", "")).lower()[:60]
        if norm_title and norm_title in seen_titles:
            continue
        if norm_title:
            seen_titles.add(norm_title)
        articles.append(item)
    new_articles = []
    fresh_candidates = []

    for item in articles:
        url = item.get("url", "").strip()
        raw_id = item.get("id") or hashlib.md5(url.encode("utf-8")).hexdigest()
        article_id = str(raw_id)
        title = item.get("title", "").strip()
        description = item.get("description", "").strip()
        content = item.get("content", "").strip()
        image = item.get("image", "").strip()
        source_name = item.get("source", {}).get("name", "Local News").strip()
        date_ms = parse_iso_to_epoch_ms(item.get("publishedAt", ""))

        # Skip already-expired articles (outside rolling 7-day IST window)
        if date_ms < cutoff_ms:
            continue

        clean_title = clean_news_text(title)
        clean_desc = clean_news_text(description or content)
        article_payload = {
            "id": article_id,
            "title": clean_title,
            "description": clean_desc,
            "image": image,
            "source": source_name,
            "url": url,
            "date": date_ms,
            "blockId": BLOCK_ID,
        }
        fresh_candidates.append(article_payload)

        doc_ref = news_col.document(article_id)
        doc_snap = doc_ref.get()
        if not doc_snap.exists:
            doc_ref.set({
                **article_payload,
                "createdAt": firestore.SERVER_TIMESTAMP
            })
            new_articles.append(article_payload)

    # Rolling 7-day retention cleanup (preserve manual official notices)
    deleted_count = 0
    try:
        for doc in news_col.where("date", "<", cutoff_ms).stream():
            if (doc.to_dict() or {}).get("type") == "notice":
                continue
            doc.reference.delete()
            deleted_count += 1
    except Exception as e:
        print(f"[WARNING] News cleanup error: {e}")

    if not articles:
        return 0, deleted_count, f"No articles (gnews={len(gnews_articles)}, rss={len(rss_articles)}, err={rss_error})"

    # Send FCM notification for the newest genuinely added (and retained) article
    if new_articles:
        new_articles.sort(key=lambda a: a.get("date", 0), reverse=True)
        send_news_fcm_notification(new_articles[0])
    elif force_notify and fresh_candidates:
        fresh_candidates.sort(key=lambda a: a.get("date", 0), reverse=True)
        send_news_fcm_notification(fresh_candidates[0])

    return len(new_articles), deleted_count, f"success (gnews={len(gnews_articles)}, rss={len(rss_articles)}, err={rss_error})"


@scheduler_fn.on_schedule(
    schedule="50 7,11,15,19,22 * * *",
    region="asia-south1",
    timezone="Asia/Kolkata"
)
def sync_news_scheduled(event: scheduler_fn.ScheduledEvent) -> None:
    """Runs 5 times daily at 07:50 AM, 11:50 AM, 03:50 PM, 07:50 PM, 10:50 PM IST."""
    added, deleted, status = execute_news_sync()
    print(f"[NEWS SCHEDULED SUCCESS] Added: {added}, Deleted: {deleted}, Status: {status}")


@https_fn.on_request(region="asia-south1")
def sync_news_http(req: https_fn.Request) -> https_fn.Response:
    """On-demand trigger for news sync via GET or POST."""
    cors_headers = {
        "Access-Control-Allow-Origin": "*",
        "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
        "Access-Control-Allow-Headers": "Content-Type",
    }
    if req.method == "OPTIONS":
        return https_fn.Response("", status=204, headers=cors_headers)

    query = req.args.get("q", DEFAULT_NEWS_QUERY)
    force = req.args.get("force", "false").lower() == "true"
    added, deleted, status = execute_news_sync(query=query, force_notify=force)
    return https_fn.Response(
        json.dumps({
            "status": status,
            "added": added,
            "deleted": deleted,
            "query": query,
            "timestamp": datetime.now(timezone.utc).isoformat()
        }, indent=2),
        status=200,
        mimetype="application/json",
        headers=cors_headers
    )


_ADMIN_CORS_HEADERS = {
    "Access-Control-Allow-Origin": "*",
    "Access-Control-Allow-Methods": "POST, OPTIONS",
    "Access-Control-Allow-Headers": "Content-Type, X-Admin-Key, Authorization",
}


def _verify_admin_post(req: https_fn.Request):
    """Shared CORS preflight + POST + X-Admin-Key guard for Admin App endpoints."""
    if req.method == "OPTIONS":
        return https_fn.Response("", status=204, headers=_ADMIN_CORS_HEADERS)

    if req.method != "POST":
        return https_fn.Response(
            json.dumps({"status": "error", "error": "Method not allowed. Use POST."}),
            status=405,
            mimetype="application/json",
            headers=_ADMIN_CORS_HEADERS,
        )

    expected_key = os.getenv("ADMIN_NOTIFY_KEY", "apna-admin-2026").strip()
    provided_key = (req.headers.get("X-Admin-Key") or "").strip()
    if expected_key and provided_key != expected_key:
        return https_fn.Response(
            json.dumps({"status": "error", "error": "Unauthorized admin key."}),
            status=401,
            mimetype="application/json",
            headers=_ADMIN_CORS_HEADERS,
        )
    return None


def _replace_timestamp_sentinels(value):
    if value == "__SERVER_TIMESTAMP__":
        return firestore.SERVER_TIMESTAMP
    if isinstance(value, dict):
        return {k: _replace_timestamp_sentinels(v) for k, v in value.items()}
    if isinstance(value, list):
        return [_replace_timestamp_sentinels(v) for v in value]
    return value


def _delete_valid_block_paths(db, paths):
    for p in paths or []:
        if isinstance(p, str):
            clean_p = p.strip().lstrip("/")
            if clean_p.startswith("blocks/") and clean_p.count("/") >= 3:
                try:
                    db.document(clean_p).delete()
                except Exception as e:
                    print(f"[WARNING] Failed to delete path {clean_p}: {e}")


@https_fn.on_request(region="asia-south1")
def admin_service_action(req: https_fn.Request) -> https_fn.Response:
    """Executes authenticated Admin CRUD/approve/reject actions via Firebase Admin SDK."""
    guard_resp = _verify_admin_post(req)
    if guard_resp is not None:
        return guard_resp

    body = req.get_json(silent=True) or {}
    action = (body.get("action") or "").strip().lower()
    doc_id = (body.get("docId") or "").strip()
    db = firestore.client()

    try:
        if action in ("approve", "update", "create"):
            if not doc_id:
                return https_fn.Response(
                    json.dumps({"status": "error", "error": "docId is required."}),
                    status=400,
                    mimetype="application/json",
                    headers=_ADMIN_CORS_HEADERS,
                )

            published_path = (body.get("publishedPath") or "").strip().lstrip("/")
            stale_path = (body.get("staleDocPath") or "").strip().lstrip("/")
            publish_live = True if action == "approve" else bool(body.get("publishLive"))

            if publish_live and published_path.startswith("blocks/") and published_path.count("/") >= 3:
                if stale_path and stale_path != published_path:
                    _delete_valid_block_paths(db, [stale_path])
                live_payload = _replace_timestamp_sentinels(body.get("livePayload") or {})
                db.document(published_path).set(live_payload, merge=True)

            reg_payload_raw = body.get("regData") if action == "create" else body.get("regUpdate")
            reg_payload = _replace_timestamp_sentinels(reg_payload_raw or {})
            reg_ref = db.collection("business_registrations").document(doc_id)
            if action == "create":
                reg_ref.set(reg_payload, merge=True)
            else:
                reg_ref.set(reg_payload, merge=True)

        elif action in ("reject", "move_to_pending"):
            if not doc_id:
                return https_fn.Response(
                    json.dumps({"status": "error", "error": "docId is required."}),
                    status=400,
                    mimetype="application/json",
                    headers=_ADMIN_CORS_HEADERS,
                )
            _delete_valid_block_paths(db, body.get("deletePaths"))
            reg_update = _replace_timestamp_sentinels(body.get("regUpdate") or {})
            db.collection("business_registrations").document(doc_id).update(reg_update)

        elif action == "delete_service":
            if not doc_id:
                return https_fn.Response(
                    json.dumps({"status": "error", "error": "docId is required."}),
                    status=400,
                    mimetype="application/json",
                    headers=_ADMIN_CORS_HEADERS,
                )
            _delete_valid_block_paths(db, body.get("deletePaths"))
            db.collection("business_registrations").document(doc_id).delete()

        elif action == "delete_notification":
            block_id = (body.get("blockId") or BLOCK_ID).strip()
            notif_id = (body.get("notifId") or "").strip()
            if not block_id.startswith("block_") or not notif_id:
                return https_fn.Response(
                    json.dumps({"status": "error", "error": "Valid blockId and notifId required."}),
                    status=400,
                    mimetype="application/json",
                    headers=_ADMIN_CORS_HEADERS,
                )
            db.collection("blocks").document(block_id).collection("notifications").document(notif_id).delete()

        else:
            return https_fn.Response(
                json.dumps({"status": "error", "error": f"Unknown action: {action}"}),
                status=400,
                mimetype="application/json",
                headers=_ADMIN_CORS_HEADERS,
            )

        return https_fn.Response(
            json.dumps({
                "status": "success",
                "action": action,
                "docId": doc_id,
                "timestamp": datetime.now(timezone.utc).isoformat(),
            }),
            status=200,
            mimetype="application/json",
            headers=_ADMIN_CORS_HEADERS,
        )
    except Exception as e:
        print(f"[ERROR] admin_service_action ({action}) failed: {e}", file=sys.stderr)
        return https_fn.Response(
            json.dumps({"status": "error", "error": str(e)}),
            status=500,
            mimetype="application/json",
            headers=_ADMIN_CORS_HEADERS,
        )


@https_fn.on_request(region="asia-south1")
def send_admin_notification(req: https_fn.Request) -> https_fn.Response:
    """Sends a push notification (FCM) + saves in-app notification for one or all blocks."""
    cors_headers = _ADMIN_CORS_HEADERS
    guard_resp = _verify_admin_post(req)
    if guard_resp is not None:
        return guard_resp

    body = req.get_json(silent=True) or {}
    raw_title_hi = (body.get("titleHi") or body.get("title") or "").strip()
    raw_title_en = (body.get("titleEn") or "").strip()
    title_hi = raw_title_hi or raw_title_en
    title_en = raw_title_en or raw_title_hi

    raw_msg_hi = (body.get("messageHi") or body.get("message") or "").strip()
    raw_msg_en = (body.get("messageEn") or "").strip()
    msg_hi = raw_msg_hi or raw_msg_en
    msg_en = raw_msg_en or raw_msg_hi

    if not title_hi or not msg_hi:
        return https_fn.Response(
            json.dumps({"status": "error", "error": "Title and message are required."}),
            status=400,
            mimetype="application/json",
            headers=cors_headers,
        )

    block_id = (body.get("blockId") or BLOCK_ID).strip()
    notif_type = (body.get("type") or "general").strip().lower() or "general"
    custom_target_id = (body.get("targetId") or "").strip()

    db = firestore.client()
    if block_id.lower() in ("all", "all_blocks", "*"):
        target_blocks = []
        for doc in db.collection("blocks").stream():
            d = doc.to_dict() or {}
            if d.get("active") is True or d.get("isActive") is True or not d:
                target_blocks.append(doc.id)
        if not target_blocks:
            target_blocks = [BLOCK_ID]
    else:
        target_blocks = [block_id]

    now_ms = int(datetime.now(timezone.utc).timestamp() * 1000)
    notif_id = (body.get("id") or f"admin_{now_ms}").strip()
    effective_target_id = custom_target_id or notif_id
    fcm_body = msg_hi[:137] + "..." if len(msg_hi) > 140 else msg_hi

    fcm_message_ids = {}
    errors = []

    for b_id in target_blocks:
        try:
            db.collection("blocks").document(b_id).collection("notifications").document(notif_id).set({
                "id": notif_id,
                "title": {"hi": title_hi, "en": title_en},
                "message": {"hi": msg_hi, "en": msg_en},
                "date": now_ms,
                "type": notif_type,
                "targetId": effective_target_id,
                "blockId": b_id,
                "autoGenerated": False,
                "sentByAdmin": True,
                "createdAt": firestore.SERVER_TIMESTAMP,
            })

            fcm_msg = messaging.Message(
                notification=messaging.Notification(
                    title=title_hi,
                    body=fcm_body,
                ),
                data={
                    "id": effective_target_id,
                    "notification_id": effective_target_id,
                    "type": notif_type,
                    "notification_type": notif_type,
                    "blockId": b_id,
                },
                topic=b_id,
            )
            fcm_message_ids[b_id] = messaging.send(fcm_msg)
        except Exception as e:
            err_str = f"{b_id}: {e}"
            print(f"[ERROR] send_admin_notification failed for {err_str}", file=sys.stderr)
            errors.append(err_str)

    status_code = 200 if fcm_message_ids else 500
    return https_fn.Response(
        json.dumps({
            "status": "success" if fcm_message_ids else "error",
            "notifId": notif_id,
            "blocks": target_blocks,
            "fcmMessageIds": fcm_message_ids,
            "errors": errors,
            "timestamp": datetime.now(timezone.utc).isoformat(),
        }, indent=2),
        status=status_code,
        mimetype="application/json",
        headers=cors_headers,
    )
