package se.dethandeharda

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen(
    location: String,
    coordinates: String,
    story: String,
    detailedStory: String,
    isShowingDetails: Boolean,
    isLoading: Boolean,
    isLoadingDetails: Boolean,
    isSpeaking: Boolean,
    chatQuestion: String,
    chatAnswer: String,
    isLoadingChat: Boolean,
    isFromSavedStories: Boolean,
    onPlay: () -> Unit,
    onStopSpeaking: () -> Unit,
    onSave: () -> Unit,
    onNewLocation: () -> Unit,
    onShowStories: () -> Unit,
    onSelectEvent: (String) -> Unit,
    onHideDetails: () -> Unit,
    onBackToMain: () -> Unit,
    onAskQuestion: (String) -> Unit,
    onUpdateChatQuestion: (String) -> Unit,
    onClearChat: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        when {
            isShowingDetails -> {
                // Detaljvy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📖 Fördjupning", style = MaterialTheme.typography.h5)
                    
                    Row {
                        if (isFromSavedStories) {
                            Button(
                                onClick = onHideDetails,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("⬅️ Tillbaka till Mina berättelser")
                            }
                        } else {
                            Button(
                                onClick = onHideDetails,
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Text("⬅️ Tillbaka till lista")
                            }
                        }
                        
                        Button(
                            onClick = onBackToMain,
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("🏠 Förstasida")
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (isLoadingDetails) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = MaterialTheme.colors.surface
                    ) {
                        SelectionContainer {
                            Text(
                                text = detailedStory,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.body1
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Knappar för detaljvy
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        if (!isFromSavedStories) {
                            Button(
                                onClick = onSave,
                                colors = ButtonDefaults.buttonColors(backgroundColor = Color.Green.copy(alpha = 0.7f))
                            ) {
                                Text("💾 Spara")
                            }
                        }
                        
                        if (isSpeaking) {
                            Button(
                                onClick = onStopSpeaking,
                                colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.error)
                            ) {
                                Text("⏹️ Stoppa")
                            }
                        } else {
                            Button(onClick = onPlay) {
                                Text("🔊 Läs upp")
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Chat-sektion
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = MaterialTheme.colors.surface.copy(alpha = 0.5f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("💬 Ställ en följdfråga", style = MaterialTheme.typography.h6)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            OutlinedTextField(
                                value = chatQuestion,
                                onValueChange = onUpdateChatQuestion,
                                label = { Text("Din fråga...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onAskQuestion(chatQuestion) },
                                    enabled = chatQuestion.isNotBlank() && !isLoadingChat,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (isLoadingChat) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = MaterialTheme.colors.onPrimary
                                        )
                                    } else {
                                        Text("Fråga")
                                    }
                                }
                                
                                Button(
                                    onClick = onClearChat,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.secondary)
                                ) {
                                    Text("Rensa")
                                }
                            }
                            
                            if (chatAnswer.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Card(
                                    backgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.1f)
                                ) {
                                    SelectionContainer {
                                        Text(
                                            text = chatAnswer,
                                            modifier = Modifier.padding(12.dp),
                                            style = MaterialTheme.typography.body2
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            
            story.isNotEmpty() -> {
                // Lista med fem händelser
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📍 $location", style = MaterialTheme.typography.h5)
                    Button(onClick = onBackToMain) {
                        Text("🏠 Förstasida")
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(coordinates, style = MaterialTheme.typography.caption)
                Spacer(modifier = Modifier.height(16.dp))
                
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = MaterialTheme.colors.surface
                    ) {
                        SelectionContainer {
                            Text(
                                text = story,
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.body1
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        "Klicka på en händelse för att läsa mer:",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.onSurface.copy(alpha = 0.7f)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Extrahera och visa klickbara händelser
                    val events = extractEventsFromStory(story)
                    events.forEach { event ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .clickable { onSelectEvent(event) },
                            backgroundColor = MaterialTheme.colors.primary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = event,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.body2
                            )
                        }
                    }
                }
            }
            
            else -> {
                // Förstasida
                Text("🏛️ Historieappen", style = MaterialTheme.typography.h4)
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onNewLocation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.primary)
                ) {
                    Text("📍 Ny plats", style = MaterialTheme.typography.h6)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = onShowStories,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.secondary)
                ) {
                    Text("📚 Mina berättelser", style = MaterialTheme.typography.h6)
                }
            }
        }
    }
}

private fun extractEventsFromStory(story: String): List<String> {
    val lines = story.split("\n")
    return lines.filter { line ->
        line.trim().matches(Regex("^\\d+\\.\\s*\\*\\*.*\\*\\*.*"))
    }.map { line ->
        line.trim()
    }
}
