package se.dethandeharda

import kotlinx.coroutines.flow.Flow

class StoryRepository(private val dao: StoryDao) {
    fun getAllStories(): Flow<List<Story>> = dao.getAllStories()
    suspend fun insertStory(story: Story) = dao.insertStory(story)
    suspend fun deleteStory(story: Story) = dao.deleteStory(story)
} 