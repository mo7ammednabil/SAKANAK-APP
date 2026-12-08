package com.example.sakanak.domain.repository

import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile
import kotlinx.coroutines.flow.Flow

interface StudentRepository {
    fun getProperties(): Flow<List<Property>>
    fun getPropertyById(id: String): Flow<Property?>
    fun getRecommendedProperties(): Flow<List<Property>>
    fun getRecentlyAddedProperties(): Flow<List<Property>>
    fun getSavedFavorites(): Flow<List<Property>>
    suspend fun toggleFavorite(propertyId: String)

    fun searchAndFilterProperties(query: String, filter: FilterOptions): Flow<List<Property>>

    fun getBookings(): Flow<List<Booking>>
    fun getRoommateGroups(): Flow<List<RoommateGroup>>
    fun getChats(): Flow<List<ChatItem>>
    fun getChatMessages(chatId: String): Flow<List<ChatMessage>>
    fun getNotifications(): Flow<List<NotificationItem>>
    suspend fun markAllNotificationsAsRead()
    suspend fun markNotificationAsRead(id: String)
    fun getStudentProfile(): Flow<StudentProfile>
}
