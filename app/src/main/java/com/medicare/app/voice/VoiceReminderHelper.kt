package com.medicare.app.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import com.medicare.app.model.BoxCompartment
import com.medicare.app.model.FoodInstruction
import com.medicare.app.model.MedicationSchedule
import com.medicare.app.model.VoiceLanguage
import java.util.Locale

enum class VoiceGuidanceTopic {
    HOME,
    SCHEDULE,
    BOX,
    HISTORY,
    TAKEN,
    REMIND_LATER,
    HELP
}

object VoiceReminderScripts {

    fun buildSpokenMessage(
        schedule: MedicationSchedule,
        language: VoiceLanguage
    ): String {
        val box = schedule.compartment
        val med = schedule.medicineName
        val dosage = schedule.dosage
        return when (language) {
            VoiceLanguage.ENGLISH -> {
                val foodText = when (schedule.foodInstruction) {
                    FoodInstruction.BEFORE_FOOD -> "before eating"
                    FoodInstruction.AFTER_FOOD -> "after eating"
                    FoodInstruction.WITH_FOOD -> "with food"
                    FoodInstruction.EMPTY_STOMACH -> "on an empty stomach"
                    FoodInstruction.NO_RESTRICTION -> "any time"
                }
                "It is ${box.timeOfDay} time. Take $med, $dosage, from the ${box.colorLabel} ${box.timeOfDay} box, section ${box.code}, $foodText. Never double a missed dose."
            }
            VoiceLanguage.TELUGU -> {
                val boxWord = when (box) {
                    BoxCompartment.A -> "ఉదయం పసుపు పెట్టె"
                    BoxCompartment.B -> "మధ్యాహ్నం గులాబీ పెట్టె"
                    BoxCompartment.C -> "సాయంత్రం నీలం పెట్టె"
                    BoxCompartment.D -> "రాత్రి ఊదా పెట్టె"
                }
                val foodText = when (schedule.foodInstruction) {
                    FoodInstruction.BEFORE_FOOD -> "భోజనానికి ముందు తీసుకోండి"
                    FoodInstruction.AFTER_FOOD -> "భోజనం తర్వాత తీసుకోండి"
                    FoodInstruction.WITH_FOOD -> "భోజనంతో పాటు తీసుకోండి"
                    FoodInstruction.EMPTY_STOMACH -> "ఖాళీ కడుపుతో తీసుకోండి"
                    FoodInstruction.NO_RESTRICTION -> "ఎప్పుడైనా తీసుకోవచ్చు"
                }
                "నమస్కారం. ఇది $boxWord సమయం. మీ మందుల పెట్టెలోని ${box.code} విభాగం నుండి $med, $dosage తీసుకోండి. $foodText. రెండు మోతాదులు కలిపి తీసుకోవద్దు."
            }
            VoiceLanguage.TAMIL -> {
                val boxWord = when (box) {
                    BoxCompartment.A -> "காலை மஞ்சள் பெட்டி"
                    BoxCompartment.B -> "மதியம் இளஞ்சிவப்பு பெட்டி"
                    BoxCompartment.C -> "மாலை நீலப் பெட்டி"
                    BoxCompartment.D -> "இரவு ஊதா பெட்டி"
                }
                val foodText = when (schedule.foodInstruction) {
                    FoodInstruction.BEFORE_FOOD -> "உணவுக்கு முன் எடுக்கவும்"
                    FoodInstruction.AFTER_FOOD -> "உணவுக்குப் பின் எடுக்கவும்"
                    FoodInstruction.WITH_FOOD -> "உணவுடன் எடுக்கவும்"
                    FoodInstruction.EMPTY_STOMACH -> "வெறும் வயிற்றில் எடுக்கவும்"
                    FoodInstruction.NO_RESTRICTION -> "எப்போது வேண்டுமானாலும் எடுக்கலாம்"
                }
                "வணக்கம். இது $boxWord நேரம். உங்கள் மருந்துப் பெட்டியில் உள்ள ${box.code} பிரிவிலிருந்து $med, $dosage எடுத்துக் கொள்ளுங்கள். $foodText. இரண்டு மாத்திரைகள் சேர்த்து எடுக்க வேண்டாம்."
            }
            VoiceLanguage.KANNADA -> {
                val boxWord = when (box) {
                    BoxCompartment.A -> "ಬೆಳಿಗ್ಗೆ ಹಳದಿ ಬಾಕ್ಸ್"
                    BoxCompartment.B -> "ಮಧ್ಯಾಹ್ನ ಗುಲಾಬಿ ಬಾಕ್ಸ್"
                    BoxCompartment.C -> "ಸಂಜೆ ನೀಲಿ ಬಾಕ್ಸ್"
                    BoxCompartment.D -> "ರಾತ್ರಿ ನೇರಳೆ ಬಾಕ್ಸ್"
                }
                val foodText = when (schedule.foodInstruction) {
                    FoodInstruction.BEFORE_FOOD -> "ಊಟದ ಮೊದಲು ತೆಗೆದುಕೊಳ್ಳಿ"
                    FoodInstruction.AFTER_FOOD -> "ಊಟದ ನಂತರ ತೆಗೆದುಕೊಳ್ಳಿ"
                    FoodInstruction.WITH_FOOD -> "ಊಟದ ಜೊತೆಗೆ ತೆಗೆದುಕೊಳ್ಳಿ"
                    FoodInstruction.EMPTY_STOMACH -> "ಖಾಲಿ ಹೊಟ್ಟೆಯಲ್ಲಿ ತೆಗೆದುಕೊಳ್ಳಿ"
                    FoodInstruction.NO_RESTRICTION -> "ಯಾವಾಗ ಬೇಕಾದರೂ ತೆಗೆದುಕೊಳ್ಳಿ"
                }
                "ನಮಸ್ಕಾರ. ಇದು $boxWord ಸಮಯ. ನಿಮ್ಮ ಔಷಧಿ ಬಾಕ್ಸ್‌ನ ${box.code} ಭಾಗದಿಂದ $med, $dosage ತೆಗೆದುಕೊಳ್ಳಿ. $foodText. ಎರಡು ಡೋಸ್ ಒಟ್ಟಿಗೆ ತೆಗೆದುಕೊಳ್ಳಬೇಡಿ."
            }
        }
    }

    fun buildGuidanceMessage(
        topic: VoiceGuidanceTopic,
        patientFirstName: String,
        language: VoiceLanguage
    ): String = when (language) {
        VoiceLanguage.ENGLISH -> when (topic) {
            VoiceGuidanceTopic.HOME -> "Hello $patientFirstName. Tap the big medicine picture, or tap Sunrise Morning, Sun Afternoon, Sunset Evening, or Moon Night."
            VoiceGuidanceTopic.SCHEDULE -> "Here are today's medicines. Tap any medicine photo to hear and confirm."
            VoiceGuidanceTopic.BOX -> "Your four colour medicine box. Yellow for Morning, Pink for Afternoon, Blue for Evening, and Purple for Night."
            VoiceGuidanceTopic.HISTORY -> "Your past medicines are shown here. If you miss a dose, do not double it."
            VoiceGuidanceTopic.TAKEN -> "Recorded that you took your medicine. Do not take an extra dose."
            VoiceGuidanceTopic.REMIND_LATER -> "Okay. We will remind you again in 15 minutes."
            VoiceGuidanceTopic.HELP -> "Help alert sent to your family caregiver. Stay calm and wait for help."
        }
        VoiceLanguage.TELUGU -> when (topic) {
            VoiceGuidanceTopic.HOME -> "నమస్కారం $patientFirstName. పెద్ద మందు ఫోటో నొక్కండి, లేదా ఉదయం, మధ్యాహ్నం, సాయంత్రం, రాత్రి చిత్రాలను నొక్కండి."
            VoiceGuidanceTopic.SCHEDULE -> "ఈ రోజు మీ మందుల జాబితా. ఫోటోపై నొక్కి వినండి."
            VoiceGuidanceTopic.BOX -> "నాలుగు రంగుల మందుల పెట్టె. పసుపు ఉదయం, గులాబీ మధ్యాహ్నం, నీలం సాయంత్రం, ఊదా రాత్రి."
            VoiceGuidanceTopic.HISTORY -> "మీరు తీసుకున్న మందుల వివరాలు ఇక్కడ ఉన్నాయి. మందు మర్చిపోతే రెండు మోతాదులు తీసుకోవద్దు."
            VoiceGuidanceTopic.TAKEN -> "ధన్యవాదాలు. మీరు మందు తీసుకున్నట్లు నమోదు చేయబడింది."
            VoiceGuidanceTopic.REMIND_LATER -> "సరే. కొద్దిసేపటి తర్వాత మళ్ళీ గుర్తు చేస్తాము."
            VoiceGuidanceTopic.HELP -> "మీ కుటుంబ సంరక్షకులకు సహాయం సందేశం పంపబడింది."
        }
        VoiceLanguage.TAMIL -> when (topic) {
            VoiceGuidanceTopic.HOME -> "வணக்கம் $patientFirstName. பெரிய மருந்து படத்தைத் தொடவும், அல்லது காலை, மதியம், மாலை, இரவு படங்களைத் தொடவும்."
            VoiceGuidanceTopic.SCHEDULE -> "இன்றைய மருந்துகள் இங்கே உள்ளன. மருந்து படத்தைத் தொட்டு கேட்கவும்."
            VoiceGuidanceTopic.BOX -> "நான்கு நிற மருந்துப் பெட்டி. மஞ்சள் காலை, இளஞ்சிவப்பு மதியம், நீலம் மாலை, ஊதா இரவு."
            VoiceGuidanceTopic.HISTORY -> "நீங்கள் எடுத்த மருந்துகளின் பதிவு இங்கே உள்ளது. தவறவிட்டால் இரண்டு முறை எடுக்க வேண்டாம்."
            VoiceGuidanceTopic.TAKEN -> "நன்றி. மருந்து எடுத்ததாகப் பதிவு செய்யப்பட்டது."
            VoiceGuidanceTopic.REMIND_LATER -> "சரி. சிறிது நேரத்தில் மீண்டும் நினைவூட்டுவோம்."
            VoiceGuidanceTopic.HELP -> "உங்கள் குடும்ப உதவியாளருக்கு தகவல் அனுப்பப்பட்டது."
        }
        VoiceLanguage.KANNADA -> when (topic) {
            VoiceGuidanceTopic.HOME -> "ನಮಸ್ಕಾರ $patientFirstName. ದೊಡ್ಡ ಔಷಧಿ ಚಿತ್ರವನ್ನು ಒತ್ತಿರಿ, ಅಥವಾ ಬೆಳಿಗ್ಗೆ, ಮಧ್ಯಾಹ್ನ, ಸಂಜೆ, ರಾತ್ರಿ ಚಿತ್ರಗಳನ್ನು ಒತ್ತಿರಿ."
            VoiceGuidanceTopic.SCHEDULE -> "ಇಂದಿನ ಔಷಧಿಗಳು ಇಲ್ಲಿವೆ. ಕೇಳಲು ಚಿತ್ರವನ್ನು ಒತ್ತಿರಿ."
            VoiceGuidanceTopic.BOX -> "ನಿಮ್ಮ ನಾಲ್ಕು ಬಣ್ಣದ ಔಷಧಿ ಬಾಕ್ಸ್. ಹಳದಿ ಬೆಳಿಗ್ಗೆ, ಗುಲಾಬಿ ಮಧ್ಯಾಹ್ನ, ನೀಲಿ ಸಂಜೆ, ನೇರಳೆ ರಾತ್ರಿ."
            VoiceGuidanceTopic.HISTORY -> "ನೀವು ತೆಗೆದುಕೊಂಡ ಔಷಧಿಗಳ ಪಟ್ಟಿ ಇಲ್ಲಿದೆ. ತಪ್ಪಿದರೆ ಎರಡು ಡೋಸ್ ತೆಗೆದುಕೊಳ್ಳಬೇಡಿ."
            VoiceGuidanceTopic.TAKEN -> "ಧನ್ಯವಾದಗಳು. ಔಷಧಿ ತೆಗೆದುಕೊಂಡಿರುವುದು ದಾಖಲಾಗಿದೆ."
            VoiceGuidanceTopic.REMIND_LATER -> "ಸರಿ. ಸ್ವಲ್ಪ ಸಮಯದ ನಂತರ ಮತ್ತೆ ನೆನಪಿಸುತ್ತೇವೆ."
            VoiceGuidanceTopic.HELP -> "ನಿಮ್ಮ ಕುಟುಂಬದವರಿಗೆ ಸಹಾಯ ಸಂದೇಶ ಕಳುಹಿಸಲಾಗಿದೆ."
        }
    }
}

class VoiceReminderPlayer(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingMessage: Pair<String, VoiceLanguage>? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = status == TextToSpeech.SUCCESS
            if (isReady) {
                pendingMessage?.let { (msg, lang) ->
                    pendingMessage = null
                    speak(msg, lang)
                }
            }
        }
    }

    fun speak(message: String, language: VoiceLanguage) {
        val engine = tts ?: return
        if (!isReady) {
            pendingMessage = message to language
            return
        }
        val targetLocale = Locale.forLanguageTag(language.localeTag)
        val availability = engine.isLanguageAvailable(targetLocale)
        if (availability >= TextToSpeech.LANG_AVAILABLE) {
            engine.language = targetLocale
        } else {
            engine.language = Locale.US
        }
        engine.setSpeechRate(0.86f)
        engine.speak(message, TextToSpeech.QUEUE_FLUSH, null, "medicare_voice_reminder")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
