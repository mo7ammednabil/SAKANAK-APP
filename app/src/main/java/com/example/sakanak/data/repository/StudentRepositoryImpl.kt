package com.example.sakanak.data.repository

import com.example.sakanak.data.mock.MockStudentData
import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class StudentRepositoryImpl : StudentRepository {

    private val propertiesFlow = MutableStateFlow(MockStudentData.sampleProperties)
    private val bookingsFlow = MutableStateFlow(MockStudentData.sampleBookings)
    private val groupsFlow = MutableStateFlow(MockStudentData.sampleRoommateGroups)
    private val chatsFlow = MutableStateFlow(MockStudentData.sampleChats)
    private val notificationsFlow = MutableStateFlow(MockStudentData.sampleNotifications)
    private val profileFlow = MutableStateFlow(MockStudentData.sampleProfile)

    override fun getProperties(): Flow<List<Property>> = propertiesFlow

    override fun getPropertyById(id: String): Flow<Property?> = propertiesFlow.map { list ->
        list.find { it.id == id }
    }

    override fun getRecommendedProperties(): Flow<List<Property>> = propertiesFlow.map { list ->
        list.take(3)
    }

    override fun getRecentlyAddedProperties(): Flow<List<Property>> = propertiesFlow.map { list ->
        list.drop(3).take(3)
    }

    override fun getSavedFavorites(): Flow<List<Property>> = propertiesFlow.map { list ->
        list.filter { it.isFavorite }
    }

    override suspend fun toggleFavorite(propertyId: String) {
        propertiesFlow.update { currentList ->
            currentList.map { property ->
                if (property.id == propertyId) {
                    property.copy(isFavorite = !property.isFavorite)
                } else {
                    property
                }
            }
        }
    }

    override fun searchAndFilterProperties(query: String, filter: FilterOptions): Flow<List<Property>> =
        propertiesFlow.map { list ->
            list.filter { property ->
                // Search query match
                val matchesQuery = query.isBlank() ||
                        property.title.contains(query, ignoreCase = true) ||
                        property.area.contains(query, ignoreCase = true) ||
                        property.city.contains(query, ignoreCase = true) ||
                        property.university.contains(query, ignoreCase = true)

                // University filter
                val matchesUniv = filter.university.isNullOrBlank() ||
                        property.university.equals(filter.university, ignoreCase = true)

                // Governorate filter
                val matchesGov = filter.governorate.isNullOrBlank() ||
                        property.governorate.equals(filter.governorate, ignoreCase = true)

                // City filter
                val matchesCity = filter.city.isNullOrBlank() ||
                        property.city.equals(filter.city, ignoreCase = true)

                // Area filter
                val matchesArea = filter.area.isNullOrBlank() ||
                        property.area.equals(filter.area, ignoreCase = true)

                // Price filter
                val matchesPrice = filter.maxPriceEgp == null || property.priceEgp <= filter.maxPriceEgp

                // Bedrooms count filter
                val matchesBedrooms = filter.bedroomsCount == null || property.bedroomsCount >= filter.bedroomsCount

                // Capacity filter
                val matchesCapacity = filter.capacity == null || property.capacity >= filter.capacity

                // Room type filter
                val matchesRoomType = filter.roomType.isNullOrBlank() ||
                        property.propertyType.contains(filter.roomType, ignoreCase = true)

                // AC filter
                val matchesAc = !filter.requiresAc || property.hasAc

                // Wi-Fi filter
                val matchesWifi = !filter.requiresWifi || property.hasWifi

                // Furnished filter
                val matchesFurnished = !filter.requiresFurnished || property.isFurnished

                // AND-logic for selected amenities
                val matchesAmenities = filter.selectedAmenities.isEmpty() ||
                        property.amenities.containsAll(filter.selectedAmenities)

                matchesQuery && matchesUniv && matchesGov && matchesCity && matchesArea &&
                        matchesPrice && matchesBedrooms && matchesCapacity && matchesRoomType &&
                        matchesAc && matchesWifi && matchesFurnished && matchesAmenities
            }
        }

    override fun getBookings(): Flow<List<Booking>> = bookingsFlow

    override fun getRoommateGroups(): Flow<List<RoommateGroup>> = groupsFlow

    override fun getChats(): Flow<List<ChatItem>> = chatsFlow

    override fun getChatMessages(chatId: String): Flow<List<ChatMessage>> =
        MutableStateFlow(MockStudentData.sampleChatMessages[chatId] ?: emptyList())

    override fun getNotifications(): Flow<List<NotificationItem>> = notificationsFlow

    override suspend fun markAllNotificationsAsRead() {
        notificationsFlow.update { currentList ->
            currentList.map { it.copy(isRead = true) }
        }
    }

    override suspend fun markNotificationAsRead(id: String) {
        notificationsFlow.update { currentList ->
            currentList.map {
                if (it.id == id) it.copy(isRead = true) else it
            }
        }
    }

    override fun getStudentProfile(): Flow<StudentProfile> = profileFlow
}
