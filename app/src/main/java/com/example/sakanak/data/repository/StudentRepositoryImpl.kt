package com.example.sakanak.data.repository

import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.network.Outcome
import com.example.sakanak.data.mapper.BackendMappers.toDomainBooking
import com.example.sakanak.data.mapper.BackendMappers.toDomainGroup
import com.example.sakanak.data.mapper.BackendMappers.toDomainNotification
import com.example.sakanak.data.mapper.BackendMappers.toDomainProperty
import com.example.sakanak.data.mapper.BackendMappers.toStudentProfile
import com.example.sakanak.data.mapper.BackendMappers.toBackendGenderOrNull
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.remote.dto.AmenityDto
import com.example.sakanak.data.remote.dto.AssistantSearchDto
import com.example.sakanak.data.remote.dto.AssistantSearchRequest
import com.example.sakanak.data.remote.dto.CreateBookingRequest
import com.example.sakanak.data.remote.dto.CreateGroupRequest
import com.example.sakanak.data.remote.dto.UpdateProfileRequest
import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class StudentRepositoryImpl(
    private val remoteDataSource: RemoteDataSource? = NetworkModule.remoteDataSource
) : StudentRepository {

    private val favoritesRefreshTrigger = MutableStateFlow(0)
    private val favoriteIdsSet = mutableSetOf<String>()

    // Local in-memory state for testing & local items
    private val _testProperties = MutableStateFlow<List<Property>>(emptyList())
    private val _testGroups = MutableStateFlow<List<RoommateGroup>>(emptyList())
    private val _testNotifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    private val _testBookings = MutableStateFlow<List<Booking>>(emptyList())

    // Local in-memory storage for chats & messages
    private val _chats = MutableStateFlow<List<ChatItem>>(emptyList())
    private val _chatMessagesMap = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())

    override fun getProperties(): Flow<List<Property>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testProperties.value)
            return@flow
        }
        val outcome = remote.exploreProperties(page = 1, limit = 20)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.data.map { it.toDomainProperty() })
        } else {
            emit(emptyList())
        }
    }

    override fun getPropertyById(id: String): Flow<Property?> = flow {
        val remote = remoteDataSource ?: run {
            _testProperties.collect { list -> emit(list.find { it.id == id }) }
            return@flow
        }
        val outcome = remote.getPropertyDetails(id)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.toDomainProperty())
        } else {
            emit(null)
        }
    }

    override fun getRecommendedProperties(): Flow<List<Property>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testProperties.value.take(3))
            return@flow
        }
        val outcome = remote.getRecommendedProperties(limit = 6)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.map { it.toDomainProperty() })
        } else {
            emit(emptyList())
        }
    }

    override fun getRecentlyAddedProperties(): Flow<List<Property>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testProperties.value.takeLast(3))
            return@flow
        }
        val outcome = remote.getRecentProperties(limit = 6)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.map { it.toDomainProperty() })
        } else {
            emit(emptyList())
        }
    }

    override fun getSavedFavorites(): Flow<List<Property>> {
        return favoritesRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(_testProperties.value.filter { it.isFavorite })
                    return@flow
                }
                val outcome = remote.getFavorites(page = 1, limit = 50)
                if (outcome is Outcome.Ok) {
                    val list = outcome.value.data.map { it.toDomainProperty() }
                    favoriteIdsSet.clear()
                    favoriteIdsSet.addAll(list.map { it.id })
                    emit(list)
                } else {
                    emit(emptyList())
                }
            }
        }
    }

    override suspend fun toggleFavorite(propertyId: String) {
        val remote = remoteDataSource
        if (remote == null) {
            _testProperties.update { list ->
                list.map { if (it.id == propertyId) it.copy(isFavorite = !it.isFavorite) else it }
            }
            favoritesRefreshTrigger.update { it + 1 }
            return
        }

        if (favoriteIdsSet.contains(propertyId)) {
            val outcome = remote.removeFavorite(propertyId)
            if (outcome is Outcome.Ok) {
                favoriteIdsSet.remove(propertyId)
            }
        } else {
            val outcome = remote.addFavorite(propertyId)
            if (outcome is Outcome.Ok) {
                favoriteIdsSet.add(propertyId)
            }
        }
        favoritesRefreshTrigger.update { it + 1 }
    }

    override fun searchAndFilterProperties(query: String, filter: FilterOptions): Flow<List<Property>> = flow {
        val remote = remoteDataSource ?: run {
            val filtered = _testProperties.value.filter { p ->
                (query.isBlank() || p.title.contains(query, ignoreCase = true) || p.area.contains(query, ignoreCase = true)) &&
                        (filter.area.isNullOrBlank() || p.area.contains(filter.area, ignoreCase = true)) &&
                        (filter.maxPriceEgp == null || p.priceEgp <= filter.maxPriceEgp) &&
                        (!filter.requiresAc || p.hasAc) &&
                        (!filter.requiresWifi || p.hasWifi) &&
                        (filter.selectedAmenities.isEmpty() || p.amenities.containsAll(filter.selectedAmenities))
            }
            emit(filtered)
            return@flow
        }

        val amenityWires = filter.selectedAmenities.mapNotNull { name ->
            when {
                name.contains("wifi", ignoreCase = true) -> AmenityDto.WIFI.wire
                name.contains("ac", ignoreCase = true) -> AmenityDto.AC.wire
                name.contains("wash", ignoreCase = true) -> AmenityDto.WASHING_MACHINE.wire
                name.contains("desk", ignoreCase = true) -> AmenityDto.DESK.wire
                name.contains("kitchen", ignoreCase = true) -> AmenityDto.KITCHEN.wire
                name.contains("heater", ignoreCase = true) -> AmenityDto.HEATER.wire
                else -> null
            }
        }.joinToString(",").ifEmpty { null }

        val typeWire = filter.roomType?.let {
            if (it.contains("shared", ignoreCase = true)) "sharedRoom" else "apartment"
        }

        val outcome = remote.exploreProperties(
            search = query.trim().ifEmpty { null },
            areas = filter.area?.trim()?.ifEmpty { null },
            university = mapUniversityToWire(filter.university),
            minPrice = null,
            maxPrice = filter.maxPriceEgp,
            bedrooms = filter.bedroomsCount,
            capacity = filter.capacity,
            type = typeWire,
            amenities = amenityWires,
            page = 1,
            limit = 20
        )
        if (outcome is Outcome.Ok) {
            emit(outcome.value.data.map { it.toDomainProperty() })
        } else {
            emit(emptyList())
        }
    }

    override fun getBookings(): Flow<List<Booking>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testBookings.value)
            return@flow
        }
        val outcome = remote.getMyBookings(page = 1, limit = 50)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.data.map { it.toDomainBooking() })
        } else {
            emit(emptyList())
        }
    }

    override suspend fun submitBookingRequest(
        propertyId: String,
        bedId: String,
        moveInDate: String,
        durationMonths: Int
    ): Result<String> {
        val remote = remoteDataSource ?: return Result.failure(
            IllegalStateException("Booking requires a network connection")
        )

        val validDuration = if (durationMonths in listOf(3, 6, 9, 12)) durationMonths else 6
        val outcome = remote.createBooking(
            CreateBookingRequest(
                bedId = bedId,
                moveInDate = moveInDate,
                durationMonths = validDuration
            )
        )
        return when (outcome) {
            is Outcome.Ok -> Result.success(outcome.value.code)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override fun getRoommateGroups(): Flow<List<RoommateGroup>> = flow {
        val remote = remoteDataSource ?: run {
            _testGroups.collect { emit(it) }
            return@flow
        }
        val outcome = remote.getGroups(page = 1, limit = 50)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.data.map { it.toDomainGroup() })
        } else {
            emit(emptyList())
        }
    }

    override suspend fun createRoommateGroup(
        title: String,
        area: String,
        university: String,
        priceEgp: Int,
        description: String,
        maxMembers: Int
    ): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val group = RoommateGroup(
                id = "g_${System.currentTimeMillis()}",
                title = title,
                priceEgp = priceEgp,
                university = university,
                area = area,
                description = description,
                currentMembers = 1,
                maxMembers = maxMembers,
                badgeText = "New",
                memberInitials = listOf("ME"),
                extraMembersCount = maxMembers - 1
            )
            _testGroups.update { listOf(group) + it }
            return Result.success(Unit)
        }

        val mappedUniv = mapUniversityToWire(university) ?: "other"
        val outcome = remote.createGroup(
            CreateGroupRequest(
                name = title.trim(),
                university = mappedUniv,
                area = area.trim(),
                description = description.trim().ifEmpty { null },
                rentPerPerson = priceEgp,
                maxMembers = maxMembers
            )
        )
        return when (outcome) {
            is Outcome.Ok -> Result.success(Unit)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun joinRoommateGroup(groupId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testGroups.update { list ->
                list.map { g ->
                    if (g.id == groupId) g.copy(currentMembers = g.currentMembers + 1) else g
                }
            }
            return Result.success(Unit)
        }

        val outcome = remote.joinGroup(groupId)
        return when (outcome) {
            is Outcome.Ok -> Result.success(Unit)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override fun getChats(): Flow<List<ChatItem>> = _chats.asStateFlow()

    override fun getChatMessages(chatId: String): Flow<List<ChatMessage>> = flow {
        emit(_chatMessagesMap.value[chatId] ?: emptyList())
    }

    override suspend fun sendMessage(chatId: String, text: String): Result<Unit> {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        val currentMsgs = _chatMessagesMap.value[chatId] ?: emptyList()
        val newMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = "Me",
            text = trimmed,
            timestamp = "Just now",
            isFromMe = true
        )
        _chatMessagesMap.update { it + (chatId to (currentMsgs + newMsg)) }
        return Result.success(Unit)
    }

    suspend fun searchWithAssistant(request: AssistantSearchRequest): Outcome<AssistantSearchDto> {
        val remote = remoteDataSource ?: return Outcome.Fail(com.example.sakanak.core.network.AppError.Unavailable("AI assistant requires live backend"))
        return remote.assistantSearch(request)
    }

    override fun getNotifications(): Flow<List<NotificationItem>> = flow {
        val remote = remoteDataSource ?: run {
            _testNotifications.collect { emit(it) }
            return@flow
        }
        val outcome = remote.getNotifications(filter = "all", page = 1, limit = 50)
        if (outcome is Outcome.Ok) {
            val fetched = outcome.value.data.map { it.toDomainNotification() }
            _testNotifications.value = fetched
            emit(fetched)
        } else {
            emit(_testNotifications.value)
        }
    }

    override suspend fun markAllNotificationsAsRead() {
        remoteDataSource?.markAllNotificationsRead()
        _testNotifications.update { list -> list.map { it.copy(isRead = true) } }
    }

    override suspend fun markNotificationAsRead(id: String) {
        remoteDataSource?.markNotificationRead(id)
        _testNotifications.update { list ->
            list.map { if (it.id == id) it.copy(isRead = true) else it }
        }
    }

    override suspend fun deleteNotification(id: String) {
        _testNotifications.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun restoreNotification(notification: NotificationItem, index: Int) {
        _testNotifications.update { list ->
            val newList = list.toMutableList()
            if (index in 0..newList.size) newList.add(index, notification) else newList.add(notification)
            newList
        }
    }

    override fun getStudentProfile(): Flow<StudentProfile> = flow {
        val remote = remoteDataSource ?: run {
            emit(StudentProfile())
            return@flow
        }
        val outcome = remote.getProfile()
        if (outcome is Outcome.Ok) {
            emit(outcome.value.toStudentProfile())
        } else {
            emit(StudentProfile(name = "", email = "", phone = "", city = "", university = "", faculty = ""))
        }
    }

    override suspend fun updateStudentProfile(profile: StudentProfile) {
        val remote = remoteDataSource ?: return
        val mappedUniv = mapUniversityToWire(profile.university)
        remote.updateProfile(
            UpdateProfileRequest(
                fullName = profile.name.takeIf { it.isNotBlank() },
                phone = profile.phone.takeIf { it.isNotBlank() },
                gender = profile.gender.toBackendGenderOrNull(),
                university = mappedUniv,
                faculty = profile.faculty.takeIf { it.isNotBlank() }
            )
        )
    }

    override suspend fun uploadProfileImage(attachment: okhttp3.MultipartBody.Part): Result<String> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.uploadProfileImage(attachment)) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    private fun mapUniversityToWire(universityName: String?): String? {
        if (universityName.isNullOrBlank()) return null
        val lower = universityName.lowercase()
        return when {
            lower.contains("cairo") -> "cairo_univ"
            lower.contains("alex") -> "alex_univ"
            lower.contains("ain") || lower.contains("shams") -> "ain_shams"
            lower.contains("mansoura") -> "mansoura_univ"
            lower.contains("tanta") -> "tanta_univ"
            lower.contains("zagazig") -> "zagazig_univ"
            lower.contains("assiut") -> "assiut_univ"
            lower.contains("helwan") -> "helwan_univ"
            lower.contains("nuba") -> "du_nuba"
            lower.contains("benha") -> "benha_univ"
            lower.contains("fayoum") -> "fayoum_univ"
            lower.contains("minia") -> "minia_univ"
            lower.contains("sohag") -> "sohag_univ"
            lower.contains("aswan") -> "aswan_univ"
            lower.contains("suez") -> "suez_univ"
            else -> "other"
        }
    }
}
