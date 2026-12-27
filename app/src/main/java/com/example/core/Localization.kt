package com.example.core

data class BondStrings(
    val navChats: String,
    val navMatch: String,
    val navStatus: String,
    val navRent: String,
    val navProfile: String,
    val chatsTitle: String,
    val searchChatsHint: String,
    val matchTitle: String,
    val matchSubtitle: String,
    val statusTitle: String,
    val rentTitle: String,
    val rentSubtitle: String,
    val profileTitle: String,
    val settingsTitle: String,
    val askForDate: String,
    val liveVoiceAi: String,
    val findSpotsMaps: String,
    val exploreEventsSearch: String,
    val chatLockedBanner: String,
    val verifyPinPrompt: String,
    val unlockChat: String,
    val bookCompanion: String,
    val payWithUpi: String,
    val termsSafetyTitle: String,
    val signOut: String
)

fun stringsFor(lang: String): BondStrings {
    return if (lang == "hi") {
        BondStrings(
            navChats = "चैट्स",
            navMatch = "मैच ज़ोन",
            navStatus = "स्टेटस",
            navRent = "कंपैनियन",
            navProfile = "प्रोफ़ाइल",
            chatsTitle = "निजी चैट्स",
            searchChatsHint = "चैट या संदेश खोजें...",
            matchTitle = "मैच ज़ोन",
            matchSubtitle = "सिंगल सदस्यों से जुड़ें और डेट के लिए पूछें",
            statusTitle = "24 घंटे स्टेटस",
            rentTitle = "कंपैनियन रेंट",
            rentSubtitle = "सुरक्षित और वेरिफाइड कंपैनियन बुकिंग (₹)",
            profileTitle = "मेरी प्रोफ़ाइल",
            settingsTitle = "सेटिंग्स और सुरक्षा",
            askForDate = "डेट के लिए पूछें",
            liveVoiceAi = "लाइव वॉइस AI",
            findSpotsMaps = "पास की डेट जगहें (Maps)",
            exploreEventsSearch = "ताज़ा इवेंट्स खोजें (Search)",
            chatLockedBanner = "चैट पिन से लॉक है",
            verifyPinPrompt = "इस निजी चैट को खोलने के लिए 4-अंकों का पिन डालें",
            unlockChat = "चैट खोलें",
            bookCompanion = "अभी बुक करें (₹)",
            payWithUpi = "UPI / Razorpay से भुगतान करें",
            termsSafetyTitle = "नियम, शर्तें और सुरक्षा",
            signOut = "साइन आउट"
        )
    } else {
        BondStrings(
            navChats = "Chats",
            navMatch = "Match Zone",
            navStatus = "Status",
            navRent = "Rent",
            navProfile = "Profile",
            chatsTitle = "BondChat",
            searchChatsHint = "Search chats or messages...",
            matchTitle = "Match Zone",
            matchSubtitle = "Auto-curated Single profiles • Swipe or Ask for Date",
            statusTitle = "24h Status",
            rentTitle = "Companion Rent",
            rentSubtitle = "Verified emotional & event companionship (₹)",
            profileTitle = "Profile",
            settingsTitle = "Settings & Safety",
            askForDate = "Ask for Date",
            liveVoiceAi = "Live Voice AI",
            findSpotsMaps = "Date Spots (Maps)",
            exploreEventsSearch = "Live Events (Search)",
            chatLockedBanner = "Chat locked with PIN",
            verifyPinPrompt = "Enter your 4-digit Chat Lock PIN to open",
            unlockChat = "Unlock Chat",
            bookCompanion = "Book Session (₹)",
            payWithUpi = "Pay Advance via UPI / Razorpay",
            termsSafetyTitle = "Terms, Safety & Privacy",
            signOut = "Sign Out"
        )
    }
}
