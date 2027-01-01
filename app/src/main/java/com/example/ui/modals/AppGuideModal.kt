package com.example.ui.modals

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.primaryBrandButtonColors
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.BrandOrange
import com.example.ui.theme.BrandOrangeDim
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Surface800
import com.example.ui.theme.Surface850
import com.example.ui.theme.Surface900
import com.example.ui.theme.Zinc200
import com.example.ui.theme.Zinc300
import com.example.ui.theme.Zinc400
import com.example.ui.theme.Zinc700
import com.example.ui.theme.Zinc800

enum class GuideLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिंदी"),
    MARATHI("mr", "मराठी"),
    KANNADA("kn", "ಕನ್ನಡ"),
    TELUGU("te", "తెలుగు"),
    TAMIL("ta", "தமிழ்")
}

private data class GuideContent(
    val headerTitle: String,
    val headerSubtitle: String,
    val aboutTitle: String,
    val aboutBody: String,
    val howToTitle: String,
    val howToSteps: List<String>,
    val benefitsTitle: String,
    val benefitsList: List<String>,
    val rulesTitle: String,
    val rulesList: List<String>,
    val closeButtonText: String
)

private fun guideContentFor(lang: GuideLanguage): GuideContent = when (lang) {
    GuideLanguage.ENGLISH -> GuideContent(
        headerTitle = "Player Guide & Benefits",
        headerSubtitle = "Choose your preferred language below",
        aboutTitle = "1. What is ClutchZone?",
        aboutBody = "ClutchZone is a free BGMI community esports & custom room platform. All matches run using 100% free virtual coins with zero real-money deposits.",
        howToTitle = "2. How to Use (4 Easy Steps)",
        howToSteps = listOf(
            "Step 1: Go to Profile and save your BGMI IGN and valid 8–12 digit Player ID.",
            "Step 2: Collect free virtual coins from Daily Check-In, Rewarded Ads, and Squad Referrals.",
            "Step 3: Join Classic or TDM matches on Home. Check My Matches 15 mins before match time for the Room ID & Password.",
            "Step 4: After the match, upload your own unedited result screenshot to earn wins and redeem UC Packs in Rewards."
        ),
        benefitsTitle = "3. Player Benefits",
        benefitsList = listOf(
            "Free daily custom rooms & UC giveaways with zero entry deposit.",
            "Free Pro Sensitivity codes, Claw HUD layouts & VIP Clan Name generator.",
            "Fair-play protected lobbies (anti-teaming, duplicate proof & hacker ID bans).",
            "Optional ClutchZone PRO Pass unlocks 4F/5F Pro Layouts, 20 Pro Sensi setups & Ad-Free mode."
        ),
        rulesTitle = "4. Fair Play Guidelines",
        rulesList = listOf(
            "Use only 1 genuine BGMI Player ID. Hacks, config files, or emulators in mobile lobbies cause permanent bans.",
            "Teaming or sharing enemy locations with another squad is strictly blocked (same-network & collusion checks active).",
            "Always upload your own real match result screenshot. Fake/reused screenshots are rejected automatically."
        ),
        closeButtonText = "GOT IT"
    )

    GuideLanguage.HINDI -> GuideContent(
        headerTitle = "नए खिलाड़ियों की गाइड और फायदे",
        headerSubtitle = "अपनी भाषा चुनें और पूरी जानकारी पढ़ें",
        aboutTitle = "1. ClutchZone ऐप क्या है?",
        aboutBody = "ClutchZone एक फ्री BGMI कम्युनिटी ईस्पोर्ट्स और कस्टम रूम ऐप है। इसमें सभी मैच 100% फ्री वर्चुअल कॉइन्स से चलते हैं — असली पैसे जमा करने की कोई ज़रूरत नहीं है।",
        howToTitle = "2. ऐप कैसे इस्तेमाल करें (4 आसान स्टेप्स)",
        howToSteps = listOf(
            "स्टेप 1: Profile में जाकर अपना सही BGMI नाम (IGN) और 8–12 अंकों की Player ID सेव करें।",
            "स्टेप 2: Daily Check-In, Rewarded Ads और दोस्तों को Invite करके रोज़ फ्री कॉइन्स कमाएं।",
            "स्टेप 3: Home से Classic या TDM मैच जॉइन करें। मैच से 15 मिनट पहले My Matches में Room ID और Password देखें।",
            "स्टेप 4: मैच खत्म होने के बाद अपना असली रिजल्ट स्क्रीनशॉट अपलोड करें और Rewards से UC Packs रिडीम करें।"
        ),
        benefitsTitle = "3. खिलाड़ियों को क्या-क्या फायदे हैं?",
        benefitsList = listOf(
            "बिना किसी पैसे के रोज़ फ्री कस्टम रूम और UC गिवअवे में खेलने का मौका।",
            "फ्री Pro Sensitivity कोड्स, Claw HUD लेआउट्स और VIP क्लैन नेम टूल्स।",
            "पूरी तरह से फेयर-प्ले लॉबी (एंटी-टीमिंग, डुप्लीकेट स्क्रीनशॉट और हैकर ID बैन सुरक्षा)।",
            "ClutchZone PRO से Ad-Free अनुभव, 4F/5F Pro Layouts और 20 ईस्पोर्ट्स प्रो सेंसिटिविटी मिलती है।"
        ),
        rulesTitle = "4. जरूरी नियम (Fair Play Guidelines)",
        rulesList = listOf(
            "सिर्फ अपनी 1 सही BGMI ID इस्तेमाल करें। हैक्स, कॉन्फिग फाइल या एमुलेटर पकड़े जाने पर परमानेंट बैन होगा।",
            "दो अलग स्क्वाड मिलकर टीमिंग या लोकेशन शेयर नहीं कर सकते (सेम नेटवर्क और एंटी-कोलूजन लॉक चालू है)।",
            "हमेशा खुद का असली और बिना एडिट किया हुआ रिजल्ट स्क्रीनशॉट अपलोड करें।"
        ),
        closeButtonText = "समझ गया"
    )

    GuideLanguage.MARATHI -> GuideContent(
        headerTitle = "नवीन खेळाडूंसाठी गाईड व फायदे",
        headerSubtitle = "तुमची आवडती भाषा निवडा",
        aboutTitle = "1. ClutchZone अ‍ॅप काय आहे?",
        aboutBody = "ClutchZone हे एक मोफत BGMI कम्युनिटी ईस्पोर्ट्स व कस्टम रूम अ‍ॅप आहे. सर्व सामने 100% मोफत व्हर्च्युअल कॉइन्सवर चालतात — कोणतेही खरे पैसे भरावे लागत नाहीत.",
        howToTitle = "2. अ‍ॅप कसे वापरावे (4 सोप्या पायऱ्या)",
        howToSteps = listOf(
            "पायरी 1: Profile मध्ये जाऊन तुमचे BGMI नाव (IGN) आणि 8–12 अंकी Player ID सेव्ह करा.",
            "पायरी 2: Daily Check-In, Rewarded Ads आणि मित्रांना Invite करून मोफत कॉइन्स मिळवा.",
            "पायरी 3: Home वरून Classic किंवा TDM मॅच जॉइन करा. मॅचच्या 15 मिनिटे आधी My Matches मध्ये Room ID व Password पहा.",
            "पायरी 4: मॅच झाल्यावर तुमचा खरा रिझल्ट स्क्रीनशॉट अपलोड करा आणि Rewards मधून UC Packs रिडीम करा."
        ),
        benefitsTitle = "3. खेळाडूंना होणारे फायदे",
        benefitsList = listOf(
            "कोणतीही एन्ट्री फी न देता दररोज मोफत कस्टम रूम्स आणि UC गिव्हअवे.",
            "मोफत Pro Sensitivity कोड्स, Claw HUD लेआउट्स आणि VIP क्लॅन नेम टूल्स.",
            "सुरक्षित फेअर-प्ले लॉबी (अँटी-टीमिंग, डुप्लिकेट स्क्रीनशॉट आणि हॅकर ID बॅन संरक्षण).",
            "ClutchZone PRO मध्ये Ad-Free अनुभव, 4F/5F Pro Layouts आणि 20 प्रो सेटअप्स मिळतात."
        ),
        rulesTitle = "4. महत्त्वाचे नियम (Fair Play Guidelines)",
        rulesList = listOf(
            "फक्त तुमचा 1 खरा BGMI Player ID वापरा. हॅक्स, कॉन्फिग किंवा एमुलेटर वापरल्यास कायमस्वरूपी बॅन केले जाईल.",
            "दोन स्क्वाड्सनी मिळून टीमिंग किंवा लोकेशन शेअर करू नये (सेम नेटवर्क आणि कोल्युजन लॉक सक्रिय आहे).",
            "नेहमी स्वतःचा एडिट न केलेला खरा मॅच रिझल्ट स्क्रीनशॉट अपलोड करा."
        ),
        closeButtonText = "समजले"
    )

    GuideLanguage.KANNADA -> GuideContent(
        headerTitle = "ಹೊಸ ಆಟಗಾರರ ಮಾರ್ಗದರ್ಶಿ ಮತ್ತು ಲಾಭಗಳು",
        headerSubtitle = "ನಿಮ್ಮ ಭಾಷೆಯನ್ನು ಆಯ್ಕೆಮಾಡಿ",
        aboutTitle = "1. ClutchZone ಆಪ್ ಎಂದರೇನು?",
        aboutBody = "ClutchZone ಒಂದು ಉಚಿತ BGMI ಕಮ್ಯುನಿಟಿ ಇ-ಸ್ಪೋರ್ಟ್ಸ್ ಮತ್ತು ಕಸ್ಟಮ್ ರೂಮ್ ಆಪ್ ಆಗಿದೆ. ಎಲ್ಲಾ ಪಂದ್ಯಗಳು 100% ಉಚಿತ ವರ್ಚುವಲ್ ನಾಣ್ಯಗಳಿಂದ ನಡೆಯುತ್ತವೆ — ನಿಜವಾದ ಹಣ ಪಾವತಿ ಇಲ್ಲ.",
        howToTitle = "2. ಆಪ್ ಬಳಸುವುದು ಹೇಗೆ (4 ಸುಲಭ ಹಂತಗಳು)",
        howToSteps = listOf(
            "ಹಂತ 1: Profile ಗೆ ಹೋಗಿ ನಿಮ್ಮ BGMI ಹೆಸರು (IGN) ಮತ್ತು 8–12 ಅಂಕಿಯ Player ID ಉಳಿಸಿ.",
            "ಹಂತ 2: Daily Check-In, Rewarded Ads ಮತ್ತು ಸ್ನೇಹಿತರನ್ನು Invite ಮಾಡಿ ಉಚಿತ ನಾಣ್ಯಗಳನ್ನು ಗಳಿಸಿ.",
            "ಹಂತ 3: Home ನಿಂದ Classic ಅಥವಾ TDM ಪಂದ್ಯಕ್ಕೆ ಸೇರಿ. ಪಂದ್ಯದ 15 ನಿಮಿಷಗಳ ಮೊದಲು My Matches ನಲ್ಲಿ Room ID & Password ನೋಡಿ.",
            "ಹಂತ 4: ಪಂದ್ಯದ ನಂತರ ನಿಮ್ಮ ನೈಜ ಫಲಿತಾಂಶದ ಸ್ಕ್ರೀನ್‌ಶಾಟ್ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ Rewards ನಲ್ಲಿ UC ಪ್ಯಾಕ್‌ಗಳನ್ನು ಪಡೆಯಿರಿ."
        ),
        benefitsTitle = "3. ಆಟಗಾರರಿಗೆ ಸಿಗುವ ಲಾಭಗಳು",
        benefitsList = listOf(
            "ಯಾವುದೇ ಪ್ರವೇಶ ಶುಲ್ಕವಿಲ್ಲದೆ ಪ್ರತಿದಿನ ಉಚಿತ ಕಸ್ಟಮ್ ರೂಮ್‌ಗಳು ಮತ್ತು UC ಗಿವ್‌ಅವೇ.",
            "ಉಚಿತ Pro Sensitivity ಕೋಡ್‌ಗಳು, Claw HUD ಲೇಔಟ್‌ಗಳು ಮತ್ತು VIP ಕ್ಲಾನ್ ಹೆಸರುಗಳು.",
            "ಸುರಕ್ಷಿತ ಫೇರ್-ಪ್ಲೇ ಲಾಬಿಗಳು (ಆಂಟಿ-ಟೀಮಿಂಗ್, ನಕಲಿ ಸ್ಕ್ರೀನ್‌ಶಾಟ್ ಮತ್ತು ಹ್ಯಾಕರ್ ID ನಿಷೇಧ).",
            "ClutchZone PRO ಮೂಲಕ ಜಾಹೀರಾತು-ರಹಿತ ಅನುಭವ, 4F/5F ಲೇಔಟ್‌ಗಳು ಮತ್ತು 20 ಪ್ರೊ ಸೆನ್ಸಿ ಸಿಗುತ್ತದೆ."
        ),
        rulesTitle = "4. ಪ್ರಮುಖ ನಿಯಮಗಳು (Fair Play)",
        rulesList = listOf(
            "ನಿಮ್ಮ 1 ನಿಜವಾದ BGMI Player ID ಮಾತ್ರ ಬಳಸಿ. ಹ್ಯಾಕ್ಸ್ ಅಥವಾ ಕಾನ್ಫಿಗ್ ಬಳಸಿದರೆ ಶಾಶ್ವತ ಬ್ಯಾನ್ ಆಗುತ್ತದೆ.",
            "ಎರಡು ಸ್ಕ್ವಾಡ್‌ಗಳು ಸೇರಿ ಟೀಮಿಂಗ್ ಅಥವಾ ಲೊಕೇಶನ್ ಹಂಚಿಕೊಳ್ಳಬಾರದು.",
            "ಯಾವಾಗಲೂ ನಿಮ್ಮದೇ ಆದ ಎಡಿಟ್ ಮಾಡದ ನೈಜ ರಿಸಲ್ಟ್ ಸ್ಕ್ರೀನ್‌ಶಾಟ್ ಅಪ್‌ಲೋಡ್ ಮಾಡಿ."
        ),
        closeButtonText = "ಅರ್ಥವಾಯಿತು"
    )

    GuideLanguage.TELUGU -> GuideContent(
        headerTitle = "కొత్త ఆటగాళ్ల గైడ్ & ప్రయోజనాలు",
        headerSubtitle = "మీకు నచ్చిన భాషను ఎంచుకోండి",
        aboutTitle = "1. ClutchZone యాప్ అంటే ఏమిటి?",
        aboutBody = "ClutchZone అనేది ఉచిత BGMI కమ్యూనిటీ ఇ-స్పోర్ట్స్ & కస్టమ్ రూమ్ యాప్. అన్ని మ్యాచ్‌లు 100% ఉచిత వర్చువల్ కాయిన్స్‌తో జరుగుతాయి — నిజమైన డబ్బు డిపాజిట్ అవసరం లేదు.",
        howToTitle = "2. యాప్ ఎలా ఉపయోగించాలి (4 సులభ దశలు)",
        howToSteps = listOf(
            "దశ 1: Profile లోకి వెళ్లి మీ BGMI పేరు (IGN) మరియు 8–12 అంకెల Player ID సేవ్ చేయండి.",
            "దశ 2: Daily Check-In, Rewarded Ads మరియు స్నేహితులను Invite చేసి ఉచిత కాయిన్స్ పొందండి.",
            "దశ 3: Home నుండి Classic లేదా TDM మ్యాచ్‌లో చేరండి. మ్యాచ్‌కు 15 నిమిషాల ముందు My Matches లో Room ID & Password చూడండి.",
            "దశ 4: మ్యాచ్ తర్వాత మీ అసలైన రిజల్ట్ స్క్రీన్‌షాట్ అప్‌లోడ్ చేసి Rewards లో UC Packs తీసుకోండి."
        ),
        benefitsTitle = "3. ఆటగాళ్లకు కలిగే లాభాలు",
        benefitsList = listOf(
            "ఎలాంటి డబ్బు ఖర్చు లేకుండా రోజూ ఉచిత కస్టమ్ రూమ్స్ & UC గివ్‌అవేలు.",
            "ఉచిత Pro Sensitivity కోడ్స్, Claw HUD లేఅవుట్స్ మరియు VIP క్లాన్ నేమ్స్.",
            "పూర్తి ఫెయిర్-ప్లే భద్రత (యాంటీ-టీమింగ్, డూప్లికేట్ స్క్రీన్‌షాట్ & హ్యాకర్ ID బ్యాన్).",
            "ClutchZone PRO తో యాడ్స్ లేని అనుభవం, 4F/5F ప్రో లేఅవుట్స్ & 20 ప్రో సెన్సి పొందండి."
        ),
        rulesTitle = "4. ముఖ్య నియమాలు (Fair Play)",
        rulesList = listOf(
            "మీ 1 అసలైన BGMI Player ID మాత్రమే వాడండి. హ్యాక్స్ లేదా కాన్ఫిగ్ వాడితే శాశ్వతంగా బ్యాన్ చేస్తారు.",
            "రెండు స్క్వాడ్స్ కలిసి టీమింగ్ చేయడం లేదా లొకేషన్ షేర్ చేయడం నిషేధం.",
            "ఎల్లప్పుడూ ఎడిట్ చేయని మీ స్వంత మ్యాచ్ రిజల్ట్ స్క్రీన్‌షాట్ మాత్రమే అప్‌లోడ్ చేయండి."
        ),
        closeButtonText = "అర్థమైంది"
    )

    GuideLanguage.TAMIL -> GuideContent(
        headerTitle = "புதிய வீரர்களுக்கான வழிகாட்டி & நன்மைகள்",
        headerSubtitle = "உங்கள் விருப்பமான மொழியைத் தேர்ந்தெடுக்கவும்",
        aboutTitle = "1. ClutchZone ஆப் என்றால் என்ன?",
        aboutBody = "ClutchZone என்பது இலவச BGMI கம்யூனிட்டி இ-ஸ்போர்ட்ஸ் மற்றும் கஸ்டம் ரூம் செயலியாகும். அனைத்து போட்டிகளும் 100% இலவச விர்ச்சுவல் காயின்களால் இயங்குகின்றன — பணம் செலுத்தத் தேவையில்லை.",
        howToTitle = "2. எப்படி பயன்படுத்துவது (4 எளிய படிகள்)",
        howToSteps = listOf(
            "படி 1: Profile-க்கு சென்று உங்கள் BGMI பெயர் (IGN) மற்றும் 8–12 இலக்க Player ID-ஐ சேமிக்கவும்.",
            "படி 2: Daily Check-In, Rewarded Ads மற்றும் நண்பர்களை Invite செய்து இலவச காயின்கள் பெறவும்.",
            "படி 3: Home-லிருந்து Classic அல்லது TDM போட்டியில் இணையுங்கள். போட்டிக்கு 15 நிமிடம் முன் My Matches-ல் Room ID & Password பார்க்கவும்.",
            "படி 4: போட்டி முடிந்ததும் உங்கள் உண்மையான ரிசல்ட் ஸ்கிரீன்ஷாட்டை பதிவேற்றி Rewards-ல் UC Packs பெறவும்."
        ),
        benefitsTitle = "3. வீரர்களுக்கான நன்மைகள்",
        benefitsList = listOf(
            "எந்த நுழைவு கட்டணமும் இல்லாமல் தினசரி இலவச கஸ்டம் ரூம்கள் & UC கிவ்அவே.",
            "இலவச Pro Sensitivity கோடுகள், Claw HUD அமைப்புகள் மற்றும் VIP கிளான் பெயர்கள்.",
            "பாதுகாப்பான ஃபேர்-ப்ளே லாபி (ஆன்டி-டீமிங், போலி ஸ்கிரீன்ஷாட் & ஹேக்கர் ID தடை).",
            "ClutchZone PRO மூலம் விளம்பரமில்லா அனுபவம், 4F/5F லேஅவுட்கள் & 20 ப்ரோ சென்சி கிடைக்கும்."
        ),
        rulesTitle = "4. முக்கிய விதிகள் (Fair Play)",
        rulesList = listOf(
            "உங்கள் 1 உண்மையான BGMI Player ID மட்டும் பயன்படுத்தவும். ஹேக்ஸ் அல்லது கான்ஃபிக் பயன்படுத்தினால் நிரந்தர தடை விதிக்கப்படும்.",
            "இரண்டு அணிகள் சேர்ந்து டீமிங் அல்லது லொகேஷன் பகிரக் கூடாது.",
            "எப்போதும் எடிட் செய்யாத உங்கள் சொந்த ரிசல்ட் ஸ்கிரீன்ஷாட்டை மட்டும் பதிவேற்றவும்."
        ),
        closeButtonText = "புரிந்தது"
    )
}

@Composable
fun AppGuideModal(onClose: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("clutch11_guide_prefs", Context.MODE_PRIVATE)
    }
    var selectedLang by remember {
        val savedCode = prefs.getString("guide_lang", GuideLanguage.ENGLISH.code)
        mutableStateOf(
            GuideLanguage.entries.firstOrNull { it.code == savedCode } ?: GuideLanguage.ENGLISH
        )
    }
    val content = remember(selectedLang) { guideContentFor(selectedLang) }

    Dialog(onDismissRequest = onClose) {
        Surface(
            color = Surface850,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BrandOrange.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(BrandOrangeDim, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = BrandOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = content.headerTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = content.headerSubtitle,
                                style = MaterialTheme.typography.bodySmall.copy(color = Zinc400, fontSize = 11.5.sp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("guide_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close guide",
                            tint = Zinc300
                        )
                    }
                }

                // 6-Language Selector Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = "Translate language",
                        tint = Amber300,
                        modifier = Modifier.size(18.dp)
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuideLanguage.entries.forEach { lang ->
                            val isSelected = lang == selectedLang
                            Surface(
                                color = if (isSelected) BrandOrange else Surface800,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BrandOrange else Zinc700
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        selectedLang = lang
                                        prefs.edit().putString("guide_lang", lang.code).apply()
                                    }
                                    .testTag("guide_lang_${lang.code}")
                            ) {
                                Text(
                                    text = lang.nativeLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isSelected) Color.White else Zinc200,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Scrollable Translated Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GuideSectionCard(
                        title = content.aboutTitle,
                        accent = BrandOrange,
                        items = listOf(content.aboutBody)
                    )
                    GuideSectionCard(
                        title = content.howToTitle,
                        accent = Emerald400,
                        items = content.howToSteps
                    )
                    GuideSectionCard(
                        title = content.benefitsTitle,
                        accent = Amber400,
                        items = content.benefitsList
                    )
                    GuideSectionCard(
                        title = content.rulesTitle,
                        accent = Color(0xFFF87171),
                        items = content.rulesList
                    )
                }

                // Footer Action
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Surface900)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onClose,
                        colors = primaryBrandButtonColors(),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guide_understood_button")
                    ) {
                        Text(content.closeButtonText, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideSectionCard(
    title: String,
    accent: Color,
    items: List<String>
) {
    Surface(
        color = Surface800,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Zinc800),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
            )
            items.forEach { line ->
                Text(
                    text = if (items.size > 1) "• $line" else line,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Zinc200,
                        lineHeight = 19.sp
                    )
                )
            }
        }
    }
}
