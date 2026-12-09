package com.example.sakanak.data.repository

import com.example.sakanak.data.mock.SharedMockDataSource
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.OwnerActivityItem
import com.example.sakanak.domain.model.OwnerBookingRequest
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.withLock

class StudentRepositoryImpl(
    private val sharedDataSource: SharedMockDataSource = SharedMockDataSource()
) : StudentRepository {

    private val propertiesFlow = sharedDataSource.studentProperties
    private val bookingsFlow = sharedDataSource.studentBookings
    private val groupsFlow = sharedDataSource.roommateGroups
    private val chatsFlow = sharedDataSource.chats
    private val notificationsFlow = sharedDataSource.studentNotifications
    private val profileFlow = sharedDataSource.studentProfile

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
        sharedDataSource.favoritePropertyIds.update { currentIds ->
            if (currentIds.contains(propertyId)) currentIds - propertyId else currentIds + propertyId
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

                // Housing policies filter (e.g. house rules keywords)
                val matchesPolicies = filter.housingPolicies.isEmpty() ||
                        filter.housingPolicies.all { policy ->
                            property.houseRules.any { rule -> rule.contains(policy, ignoreCase = true) }
                        }

                matchesQuery && matchesUniv && matchesGov && matchesCity && matchesArea &&
                        matchesPrice && matchesBedrooms && matchesCapacity && matchesRoomType &&
                        matchesAc && matchesWifi && matchesFurnished && matchesAmenities && matchesPolicies
            }
        }

    override fun getBookings(): Flow<List<Booking>> = bookingsFlow

    override suspend fun submitBookingRequest(
        propertyId: String,
        bedId: String,
        moveInDate: String,
        durationMonths: Int
    ): Result<String> = sharedDataSource.stateMutex.withLock {
        val targetProp = sharedDataSource.ownerProperties.value.find { it.id == propertyId }
            ?: return@withLock Result.failure(IllegalArgumentException("Property not found"))
        val targetRoom = targetProp.rooms.find { room -> room.beds.any { it.id == bedId } }
            ?: return@withLock Result.failure(IllegalArgumentException("Room not found for selected bed"))
        val targetBed = targetRoom.beds.find { it.id == bedId }
            ?: return@withLock Result.failure(IllegalArgumentException("Bed not found"))

        if (targetBed.status != BedStatus.AVAILABLE) {
            return@withLock Result.failure(IllegalStateException("Selected bed is no longer available"))
        }

        val hasDuplicatePending = sharedDataSource.bookingRequests.value.any {
            it.propertyId == propertyId && it.bedId == bedId && it.status == BookingRequestStatus.PENDING
        }
        if (hasDuplicatePending) {
            return@withLock Result.failure(IllegalStateException("A pending booking request already exists for this bed"))
        }

        val profile = sharedDataSource.studentProfile.value
        val requestId = "SK-${(1000..9999).random()}"
        val newRequest = OwnerBookingRequest(
            id = requestId,
            studentId = "student_1",
            studentName = profile.name,
            studentAvatarUrl = profile.avatarUrl,
            university = profile.university,
            major = profile.faculty,
            propertyId = targetProp.id,
            propertyTitle = targetProp.title,
            roomName = targetRoom.roomName,
            bedId = targetBed.id,
            bedName = targetBed.bedName,
            priceEgp = targetBed.priceEgp,
            moveInDate = moveInDate,
            durationMonths = durationMonths,
            timeAgo = "Just now",
            status = BookingRequestStatus.PENDING,
            studentPhone = profile.phone
        )

        sharedDataSource.bookingRequests.update { listOf(newRequest) + it }
        sharedDataSource.activities.update {
            listOf(
                OwnerActivityItem(
                    id = "act_${System.currentTimeMillis()}",
                    title = "New Booking Request",
                    description = "${profile.name} requested ${targetBed.bedName} in ${targetProp.title}",
                    timestamp = "Just now",
                    type = "booking"
                )
            ) + it
        }
        Result.success(requestId)
    }

    override fun getRoommateGroups(): Flow<List<RoommateGroup>> = groupsFlow

    override suspend fun createRoommateGroup(
        title: String,
        area: String,
        university: String,
        priceEgp: Int,
        description: String,
        maxMembers: Int
    ): Result<Unit> {
        if (title.isBlank() || area.isBlank() || university.isBlank() || priceEgp <= 0 || maxMembers < 2) {
            return Result.failure(IllegalArgumentException("Please fill all group fields with valid values"))
        }
        val newGroup = RoommateGroup(
            id = "g_${System.currentTimeMillis()}",
            title = title.trim(),
            priceEgp = priceEgp,
            university = university.trim(),
            area = area.trim(),
            description = description.ifBlank { "Looking for compatible roommates near $university." },
            currentMembers = 1,
            maxMembers = maxMembers,
            badgeText = "New Group",
            memberInitials = listOf("ME"),
            extraMembersCount = (maxMembers - 1).coerceAtLeast(0)
        )
        groupsFlow.update { listOf(newGroup) + it }
        return Result.success(Unit)
    }

    override suspend fun joinRoommateGroup(groupId: String): Result<Unit> {
        val group = groupsFlow.value.find { it.id == groupId }
            ?: return Result.failure(IllegalArgumentException("Group not found"))
        if (group.currentMembers >= group.maxMembers) {
            return Result.failure(IllegalStateException("This group is already full"))
        }
        groupsFlow.update { list ->
            list.map { item ->
                if (item.id == groupId) {
                    val updatedMembers = item.currentMembers + 1
                    item.copy(
                        currentMembers = updatedMembers,
                        extraMembersCount = (item.maxMembers - updatedMembers).coerceAtLeast(0),
                        badgeText = if (item.maxMembers - updatedMembers == 1) "1 Spot Left" else item.badgeText
                    )
                } else item
            }
        }
        return Result.success(Unit)
    }

    override fun getChats(): Flow<List<ChatItem>> = chatsFlow

    override fun getChatMessages(chatId: String): Flow<List<ChatMessage>> =
        sharedDataSource.getMessagesForChat(chatId)

    override suspend fun sendMessage(chatId: String, text: String): Result<Unit> {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        sharedDataSource.appendMessage(
            chatId = chatId,
            senderName = sharedDataSource.studentProfile.value.name,
            text = trimmed,
            isFromMe = true
        )
        return Result.success(Unit)
    }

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

    override suspend fun deleteNotification(id: String) {
        notificationsFlow.update { currentList ->
            currentList.filterNot { it.id == id }
        }
    }

    override suspend fun restoreNotification(notification: NotificationItem, index: Int) {
        notificationsFlow.update { currentList ->
            val newList = currentList.toMutableList()
            if (index in 0..newList.size) {
                newList.add(index, notification)
            } else {
                newList.add(notification)
            }
            newList
        }
    }

    override fun getStudentProfile(): Flow<StudentProfile> = profileFlow

    override suspend fun updateStudentProfile(profile: StudentProfile) {
        profileFlow.update { profile }
    }
}
