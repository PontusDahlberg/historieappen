package se.dethandeharda

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavGraph(viewModel: StoryViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "main") {
        composable("main") {
            var location by remember { mutableStateOf("Okänd plats") }
            var coordinates by remember { mutableStateOf("") }
            val story = viewModel.currentStory
            val detailedStory = viewModel.detailedStory
            val isShowingDetails = viewModel.isShowingDetails
            val isLoading = viewModel.isLoading
            val isLoadingDetails = viewModel.isLoadingDetails
            val chatQuestion = viewModel.chatQuestion
            val chatAnswer = viewModel.chatAnswer
            val isLoadingChat = viewModel.isLoadingChat
            val isSpeaking = viewModel.isSpeaking
            val isFromSavedStories = viewModel.isFromSavedStories
            MainScreen(
                location = location,
                coordinates = coordinates,
                story = story,
                detailedStory = detailedStory,
                isShowingDetails = isShowingDetails,
                isLoading = isLoading,
                isLoadingDetails = isLoadingDetails,
                isSpeaking = isSpeaking,
                chatQuestion = chatQuestion,
                chatAnswer = chatAnswer,
                isLoadingChat = isLoadingChat,
                isFromSavedStories = isFromSavedStories,
                onPlay = {
                    viewModel.playCurrentText()
                },
                onStopSpeaking = {
                    viewModel.stopSpeaking()
                },
                onSave = {
                    val lat = 59.3793
                    val lon = 13.5045
                    viewModel.saveCurrentStory(location, lat, lon)
                },
                onNewLocation = {
                    // Här skulle du normalt hämta platsen, men vi simulerar med dummydata
                    val lat = 59.3793
                    val lon = 13.5045
                    coordinates = "Lat: $lat, Lon: $lon"
                    location = "Karlstad, Värmland"
                    viewModel.fetchStoryFromOpenAI(lat, lon)
                },
                onShowStories = { navController.navigate("stories") },
                onSelectEvent = { selectedEvent ->
                    val lat = 59.3793
                    val lon = 13.5045
                    viewModel.fetchDetailedStoryFromOpenAI(lat, lon, selectedEvent)
                },
                onHideDetails = {
                    viewModel.hideDetails()
                },
                onBackToMain = {
                    viewModel.backToMain()
                },
                onAskQuestion = { question ->
                    viewModel.askFollowUpQuestion(question)
                },
                onUpdateChatQuestion = { question ->
                    viewModel.updateChatQuestion(question)
                },
                onClearChat = {
                    viewModel.clearChat()
                }
            )
        }
        composable("stories") {
            val stories by viewModel.stories.collectAsState()
            val isSpeaking = viewModel.isSpeaking
            StoriesScreen(
                stories = stories, 
                onStoryClick = { story ->
                    // Visa berättelsen som detalj och navigera tillbaka till main
                    viewModel.showSavedStoryAsDetails(story)
                    navController.navigate("main")
                },
                onPlayStory = { story ->
                    viewModel.playSavedStory(story)
                },
                isSpeaking = isSpeaking,
                onStopSpeaking = {
                    viewModel.stopSpeaking()
                },
                onBackToMain = {
                    navController.navigate("main")
                },
                onDeleteStory = { story ->
                    viewModel.deleteStory(story)
                }
            )
        }
    }
} 