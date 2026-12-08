import type { Metadata } from "next";
import Link from "next/link";
import { ArrowLeft, Trash2, ShieldAlert, Mail, CheckCircle2 } from "lucide-react";
import { SITE_CONFIG } from "@/lib/seo";

export const metadata: Metadata = {
  title: "खाता हटाएं (Delete Account)",
  description:
    "आपन गांव (Aapan Gaon) ऐप से अपना खाता और व्यक्तिगत डेटा स्थायी रूप से हटाने की प्रक्रिया।",
};

export default function DeleteAccountPage() {
  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 py-12 px-4 sm:px-6 lg:px-8">
      <div className="max-w-3xl mx-auto bg-white rounded-3xl p-6 sm:p-10 border border-slate-200 shadow-sm">
        <Link
          href="/"
          className="inline-flex items-center gap-2 text-xs font-bold text-emerald-700 hover:text-emerald-800 mb-6 transition"
        >
          <ArrowLeft className="w-4 h-4" />
          <span>मुख्य पृष्ठ पर वापस जाएं</span>
        </Link>

        <div className="flex items-center gap-3 mb-6 pb-6 border-b border-slate-100">
          <div className="p-3 rounded-2xl bg-red-50 text-red-600">
            <Trash2 className="w-7 h-7" />
          </div>
          <div>
            <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900">
              खाता हटाएं (Delete Account)
            </h1>
            <p className="text-xs text-slate-500 mt-1">
              आपन गांव (Aapan Gaon) • Account &amp; Data Deletion
            </p>
          </div>
        </div>

        <div className="space-y-6 text-sm text-slate-700 leading-relaxed">
          <section>
            <h2 className="text-lg font-bold text-slate-900 mb-2">
              1. ऐप के अंदर से खाता कैसे हटाएं (In-App Deletion)
            </h2>
            <p className="mb-3">
              आप आपन गांव (Aapan Gaon) ऐप के अंदर से तुरंत अपना खाता और उससे जुड़ा डेटा हटा सकते हैं:
            </p>
            <ol className="list-decimal pl-5 space-y-2 text-slate-600">
              <li>आपन गांव (Aapan Gaon) ऐप खोलें और नीचे दिए गए <strong>Profile (प्रोफ़ाइल)</strong> टैब पर जाएं।</li>
              <li>सूची में नीचे स्क्रॉल करें और <strong>Delete Account</strong> विकल्प पर टैप करें।</li>
              <li>पुष्टि (Confirm) करने पर आपका खाता और व्यक्तिगत डेटा स्थायी रूप से हटा दिया जाएगा।</li>
            </ol>
          </section>

          <section>
            <h2 className="text-lg font-bold text-slate-900 mb-2">
              2. ईमेल द्वारा खाता हटाने का अनुरोध (Without App)
            </h2>
            <p className="mb-3">
              यदि आपने ऐप अनइंस्टॉल कर दिया है या ऐप में लॉगिन नहीं कर पा रहे हैं, तो आप अपने पंजीकृत ईमेल पते से हमें ईमेल भेजकर खाता हटाने का अनुरोध कर सकते हैं:
            </p>
            <div className="rounded-2xl bg-emerald-50/70 border border-emerald-200 p-4 flex items-start gap-3">
              <Mail className="w-5 h-5 text-emerald-700 mt-0.5 shrink-0" />
              <div>
                <p className="font-semibold text-emerald-900">
                  ईमेल:{" "}
                  <a
                    href={`mailto:${SITE_CONFIG.supportEmail}?subject=Delete%20Aapan%20Gaon%20Account`}
                    className="underline"
                  >
                    {SITE_CONFIG.supportEmail}
                  </a>
                </p>
                <p className="text-xs text-emerald-800 mt-1">
                  कृपया ईमेल के विषय (Subject) में &ldquo;Delete Aapan Gaon Account&rdquo; लिखें और अपना पंजीकृत ईमेल या नाम दर्ज करें। हम 7 कार्यदिवसों (7 business days) के भीतर आपका खाता हटा देंगे।
                </p>
              </div>
            </div>
          </section>

          <section>
            <h2 className="text-lg font-bold text-slate-900 mb-2">
              3. कौन-सा डेटा हटाया जाता है?
            </h2>
            <ul className="space-y-2 text-slate-600">
              <li className="flex items-start gap-2">
                <CheckCircle2 className="w-4 h-4 text-emerald-600 mt-0.5 shrink-0" />
                <span><strong>खाता एवं प्रोफ़ाइल जानकारी:</strong> आपका नाम, ईमेल पता, प्रोफ़ाइल फ़ोटो और लॉगिन विवरण।</span>
              </li>
              <li className="flex items-start gap-2">
                <CheckCircle2 className="w-4 h-4 text-emerald-600 mt-0.5 shrink-0" />
                <span><strong>उपयोगकर्ता पोस्ट:</strong> आपके द्वारा साझा की गई सभी सामुदायिक पोस्ट।</span>
              </li>
            </ul>
          </section>

          <section className="rounded-2xl bg-amber-50 border border-amber-200 p-4 flex items-start gap-3">
            <ShieldAlert className="w-5 h-5 text-amber-700 mt-0.5 shrink-0" />
            <p className="text-xs text-amber-900 leading-relaxed">
              <strong>ध्यान दें:</strong> खाता हटाने की प्रक्रिया स्थायी (Permanent) है। एक बार खाता और डेटा हटा दिए जाने के बाद इसे वापस नहीं लाया जा सकता।
            </p>
          </section>
        </div>
      </div>
    </div>
  );
}
