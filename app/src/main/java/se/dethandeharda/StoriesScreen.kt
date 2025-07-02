package se.dethandeharda

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun StoriesScreen(
    stories: List<Story>, 
    onStoryClick: (Story) -> Unit,
    onPlayStory: (Story) -> Unit = {},
    isSpeaking: Boolean = false,
    onStopSpeaking: () -> Unit = {},
    onBackToMain: () -> Unit = {},
    onDeleteStory: (Story) -> Unit = {}
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📚 Mina berättelser", style = MaterialTheme.typography.h5)
            Button(onClick = onBackToMain) {
                Text("🏠 Förstasida")
            }
        }
        Spacer(Modifier.height(16.dp))
        
        if (stories.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = MaterialTheme.colors.surface.copy(alpha = 0.7f)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Inga sparade berättelser än",
                        style = MaterialTheme.typography.h6,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        "Gå till en plats, läs en fördjupad berättelse och tryck '💾 Spara' för att spara den här!",
                        style = MaterialTheme.typography.body2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        for (story in stories) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onStoryClick(story) }
                    ) {
                        Text("${story.locationName} – ${story.date}", style = MaterialTheme.typography.subtitle1)
                        Text(story.text.take(60) + if (story.text.length > 60) "..." else "")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Lyssna/Stoppa-knapp
                    if (isSpeaking) {
                        Button(
                            onClick = onStopSpeaking,
                            modifier = Modifier.size(48.dp),
                            colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.error)
                        ) {
                            Text("⏹️", style = MaterialTheme.typography.body1)
                        }
                    } else {
                        Button(
                            onClick = { onPlayStory(story) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Text("▶️", style = MaterialTheme.typography.body1)
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    // Ta bort-knapp
                    Button(
                        onClick = { onDeleteStory(story) },
                        modifier = Modifier.size(48.dp),
                        colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.error.copy(alpha = 0.8f))
                    ) {
                        Text("🗑️", style = MaterialTheme.typography.body1)
                    }
                }
            }
        }
    }
} 