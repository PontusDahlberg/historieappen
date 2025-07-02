package se.dethandeharda

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import se.dethandeharda.OpenAIService
import se.dethandeharda.ChatRequest
import se.dethandeharda.ChatMessage
import se.dethandeharda.ChatResponse
import se.dethandeharda.OpenAIApi
import se.dethandeharda.BuildConfig
import java.time.LocalDate
import java.util.Locale

class StoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: StoryRepository
    val stories: StateFlow<List<Story>>
    var currentStory by mutableStateOf("")
        private set
        
    var detailedStory by mutableStateOf("")
        private set
        
    var isShowingDetails by mutableStateOf(false)
        private set
        
    var isLoading by mutableStateOf(false)
        private set
        
    var isLoadingDetails by mutableStateOf(false)
        private set
        
    var chatQuestion by mutableStateOf("")
        private set
        
    var chatAnswer by mutableStateOf("")
        private set
        
    var isLoadingChat by mutableStateOf(false)
        private set
        
    var isSpeaking by mutableStateOf(false)
        private set
        
    var isFromSavedStories by mutableStateOf(false)
        private set
        
    private var textToSpeech: TextToSpeech? = null
    private var isTTSInitialized = false

    private val openAIApi: OpenAIApi = OpenAIService.create(BuildConfig.OPENAI_API_KEY)

    init {
        val db = StoryDatabase.getDatabase(application)
        repository = StoryRepository(db.storyDao())
        stories = repository.getAllStories()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
            
        // Initialisera Text-to-Speech
        textToSpeech = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech?.setLanguage(Locale("sv", "SE"))
                isTTSInitialized = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
                
                // Fallback till engelska om svenska inte finns
                if (!isTTSInitialized) {
                    val englishResult = textToSpeech?.setLanguage(Locale.US)
                    isTTSInitialized = englishResult != TextToSpeech.LANG_MISSING_DATA && englishResult != TextToSpeech.LANG_NOT_SUPPORTED
                }
            }
        }
    }

    fun addStory(story: Story) = viewModelScope.launch {
        repository.insertStory(story)
    }

    fun deleteStory(story: Story) = viewModelScope.launch {
        repository.deleteStory(story)
    }

    fun fetchStoryFromOpenAI(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            isLoading = true
            val today = java.time.LocalDate.now()
            val prompt = """
                Du är en svensk historieexpert. Baserat på koordinaterna $latitude, $longitude i Sverige, identifiera först vilken stad/ort/region detta är närmast. 
                
                Ge sedan 5 intressanta och faktabaserade händelser från denna plats. Fokusera på välkända historiska händelser, lokala milstolpar och kulturella händelser som du känner till från din träningsdata.
                
                Presentera som en numrerad lista:
                
                1. **[Rubrik]** - [Kort beskrivning]
                2. **[Rubrik]** - [Kort beskrivning]
                osv...
                
                Exempel på händelser som kan inkluderas:
                - Viktiga historiska händelser (medeltid, 1600-1900-tal)
                - Kungliga besök eller viktiga politiska händelser
                - Kulturella milstolpar (teatrar, konstmuseer grundade)
                - Industriell utveckling (fabriker, järnvägar)
                - Lokala traditioner eller festivaler
                - Arkitektoniska landmärken som byggts
                
                Skriv bara om händelser du är säker på. Om platsen är mindre känd, fokusera på regionen eller närmaste större stad.
                
                Svara på svenska, max 200 ord totalt.
            """.trimIndent()
            val request = ChatRequest(
                model = "gpt-4",
                messages = listOf(ChatMessage(content = prompt)),
                max_tokens = 400,
                temperature = 0.1  // Mycket lägre temperatur för mer faktabaserade, mindre kreativa svar
            )
            try {
                val response = openAIApi.chatCompletion(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    val text = body?.choices?.firstOrNull()?.message?.content ?: "Ingen berättelse hittades."
                    currentStory = text
                } else {
                    currentStory = "Fel vid hämtning av berättelse: ${response.code()}"
                }
            } catch (e: Exception) {
                currentStory = "Nätverksfel: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }
    
    fun fetchDetailedStoryFromOpenAI(latitude: Double, longitude: Double, selectedEvent: String? = null) {
        viewModelScope.launch {
            isLoadingDetails = true
            val today = LocalDate.now()
            val prompt = if (selectedEvent != null) {
                """
                Skriv en detaljerad artikel om denna specifika händelse: "$selectedEvent"
                
                Använd din kunskap från träningsdata för att ge faktabaserad information om:
                - Exakt datum och år
                - Historisk bakgrund och kontext
                - Viktiga personer som var inblandade
                - Orsaker och konsekvenser
                - Hur händelsen påverkade samhället/regionen
                - Intressanta detaljer och fakta
                - Betydelsen för dagens Sverige
                
                Skriv som en engagerande men faktabaserad historisk artikel. 
                Använd bara information du är säker på från din träningsdata.
                
                Svara på svenska, 300-500 ord.
                """.trimIndent()
            } else {
                """
                Baserat på denna lista av händelser: "$currentStory"
                
                Välj den mest historiskt intressanta händelsen från listan och skriv en detaljerad artikel om den. 
                
                Använd din kunskap från träningsdata för att ge faktabaserad information om:
                - Exakt datum och år
                - Historisk bakgrund och kontext
                - Viktiga personer som var inblandade
                - Orsaker och konsekvenser
                - Hur händelsen påverkade samhället/regionen
                - Intressanta detaljer och fakta
                - Betydelsen för dagens Sverige
                
                Skriv som en engagerande men faktabaserad historisk artikel. 
                Använd bara information du är säker på från din träningsdata.
                
                Svara på svenska, 300-500 ord.
                """.trimIndent()
            }
            
            val request = ChatRequest(
                model = "gpt-4",
                messages = listOf(ChatMessage(content = prompt)),
                max_tokens = 800,
                temperature = 0.1  // Mycket lägre temperatur för faktabaserade svar
            )
            
            try {
                val response = openAIApi.chatCompletion(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    val text = body?.choices?.firstOrNull()?.message?.content ?: "Ingen detaljerad information hittades."
                    detailedStory = text
                    isShowingDetails = true
                } else {
                    detailedStory = "Fel vid hämtning av detaljerad berättelse: ${response.code()}"
                    isShowingDetails = true
                }
            } catch (e: Exception) {
                detailedStory = "Nätverksfel: ${e.localizedMessage}"
                isShowingDetails = true
            } finally {
                isLoadingDetails = false
            }
        }
    }
    
    fun hideDetails() {
        isShowingDetails = false
        isFromSavedStories = false
        detailedStory = ""
    }
    
    fun backToMain() {
        isShowingDetails = false
        isFromSavedStories = false
        detailedStory = ""
        currentStory = ""
        chatQuestion = ""
        chatAnswer = ""
    }
    
    fun updateChatQuestion(question: String) {
        chatQuestion = question
    }
    
    fun askFollowUpQuestion(question: String) {
        viewModelScope.launch {
            isLoadingChat = true
            chatQuestion = question
            
            val context = if (isShowingDetails) detailedStory else currentStory
            val prompt = """
                Baserat på denna information: "$context"
                
                Användaren frågar: "$question"
                
                Svara kortfattat och naturligt på användarens fråga baserat på den historiska informationen som redan nämnts. 
                Om frågan inte kan besvaras utifrån den givna informationen, säg det tydligt.
                Använd bara fakta du är säker på från din träningsdata.
                
                Om frågan är lite uppenbar (som "hur gammal var någon när hen föddes"), svara kort och naturligt utan att vara nedlåtande.
                
                Svara på svenska, max 150 ord.
            """.trimIndent()
            
            val request = ChatRequest(
                model = "gpt-4",
                messages = listOf(ChatMessage(content = prompt)),
                max_tokens = 250,
                temperature = 0.4  // Balanserad temperatur - inte för stelt, inte för kreativt
            )
            
            try {
                val response = openAIApi.chatCompletion(request)
                if (response.isSuccessful) {
                    val body = response.body()
                    val text = body?.choices?.firstOrNull()?.message?.content ?: "Kunde inte svara på frågan."
                    chatAnswer = text
                } else {
                    chatAnswer = "Fel vid hämtning av svar: ${response.code()}"
                }
            } catch (e: Exception) {
                chatAnswer = "Nätverksfel: ${e.localizedMessage}"
            } finally {
                isLoadingChat = false
            }
        }
    }
    
    fun clearChat() {
        chatQuestion = ""
        chatAnswer = ""
    }
    
    fun showSavedStoryAsDetails(story: Story) {
        detailedStory = story.text
        isShowingDetails = true
        isFromSavedStories = true
        currentStory = "" // Rensa aktuell berättelse så vi vet att vi visar en sparad
    }
    
    fun saveCurrentStory(location: String, latitude: Double = 59.3793, longitude: Double = 13.5045) {
        viewModelScope.launch {
            val textToSave = if (isShowingDetails) detailedStory else currentStory
            if (textToSave.isNotEmpty() && !textToSave.startsWith("Fel") && !textToSave.startsWith("Nätverksfel")) {
                val story = Story(
                    locationName = location,
                    latitude = latitude,
                    longitude = longitude,
                    text = textToSave,
                    date = java.time.LocalDate.now().toString()
                )
                repository.insertStory(story)
            }
        }
    }
    
    fun playCurrentText() {
        if (!isTTSInitialized) return
        
        val textToRead = if (isShowingDetails) {
            detailedStory
        } else {
            currentStory
        }
        
        if (textToRead.isNotEmpty() && !textToRead.startsWith("Fel") && !textToRead.startsWith("Nätverksfel")) {
            isSpeaking = true
            
            // Rensa markdown-formatering för bättre uppläsning
            val cleanText = cleanTextForSpeech(textToRead)
            
            textToSpeech?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isSpeaking = true
                }
                
                override fun onDone(utteranceId: String?) {
                    isSpeaking = false
                }
                
                override fun onError(utteranceId: String?) {
                    isSpeaking = false
                }
            })
            
            textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "story_speech")
        }
    }
    
    fun stopSpeaking() {
        textToSpeech?.stop()
        isSpeaking = false
    }
    
    fun playSavedStory(story: Story) {
        if (!isTTSInitialized) return
        
        if (story.text.isNotEmpty()) {
            isSpeaking = true
            
            // Rensa markdown-formatering för bättre uppläsning
            val cleanText = cleanTextForSpeech(story.text)
            
            textToSpeech?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isSpeaking = true
                }
                
                override fun onDone(utteranceId: String?) {
                    isSpeaking = false
                }
                
                override fun onError(utteranceId: String?) {
                    isSpeaking = false
                }
            })
            
            textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "saved_story_speech")
        }
    }
    
    private fun cleanTextForSpeech(text: String): String {
        return text
            .replace("**", "") // Ta bort markdown bold
            .replace("*", "")   // Ta bort markdown italic
            .replace("#", "")   // Ta bort markdown headers
            .replace("\n\n", ". ") // Ersätt dubbla radbrytningar med paus
            .replace("\n", " ")    // Ersätt enkla radbrytningar med mellanslag
            .replace(Regex("\\d+\\. "), "") // Ta bort numrering "1. ", "2. " etc
            .trim()
    }
    
    override fun onCleared() {
        super.onCleared()
        textToSpeech?.shutdown()
    }
}

class StoryViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StoryViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}