package com.example.sakanak.data.repository

import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.network.Outcome
import com.example.sakanak.data.mapper.BackendMappers.toDomainActivity
import com.example.sakanak.data.mapper.BackendMappers.toDomainNotification
import com.example.sakanak.data.mapper.BackendMappers.toDomainOwnerRequest
import com.example.sakanak.data.mapper.BackendMappers.toDomainStats
import com.example.sakanak.data.mapper.BackendMappers.toImageUrlOrNull
import com.example.sakanak.data.mapper.BackendMappers.toOwnerProperty
import com.example.sakanak.data.mapper.BackendMappers.toOwnerRooms
import okhttp3.MultipartBody
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.remote.dto.AddRoomRequest
import com.example.sakanak.data.remote.dto.AmenityDto
import com.example.sakanak.data.remote.dto.BedInput
import com.example.sakanak.data.remote.dto.BedStatusDto
import com.example.sakanak.data.remote.dto.CreatePropertyRequest
import com.example.sakanak.data.remote.dto.DeletePhotosRequest
import com.example.sakanak.data.remote.dto.HouseRuleDto
import com.example.sakanak.data.remote.dto.LatLngDto
import com.example.sakanak.data.remote.dto.PropertyTypeDto
import com.example.sakanak.data.remote.dto.UpdatePropertyRequest
import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.OwnerActivityItem
import com.example.sakanak.domain.model.OwnerBed
import com.example.sakanak.domain.model.OwnerBookingRequest
import com.example.sakanak.domain.model.OwnerDashboardStats
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.OwnerPropertyStatus
import com.example.sakanak.domain.model.OwnerRoom
import com.example.sakanak.domain.model.TenantInfo
import com.example.sakanak.domain.model.TenantStatus
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class OwnerRepositoryImpl(
    private val remoteDataSource: RemoteDataSource? = NetworkModule.remoteDataSource
) : OwnerRepository {

    private val propertiesRefreshTrigger = MutableStateFlow(0)

    // Local in-memory state for unit testing & local updates
    private val _testProperties = MutableStateFlow<List<OwnerProperty>>(emptyList())
    private val _testRequests = MutableStateFlow<List<OwnerBookingRequest>>(emptyList())
    private val _testTenants = MutableStateFlow<List<TenantInfo>>(emptyList())
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())

    // Local in-memory chats
    private val _chats = MutableStateFlow<List<ChatItem>>(emptyList())
    private val _chatMessagesMap = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())

    override fun getDashboardStats(): Flow<OwnerDashboardStats> = flow {
        val remote = remoteDataSource ?: run {
            val props = _testProperties.value
            val reqs = _testRequests.value
            val allBeds = props.flatMap { p -> p.rooms.flatMap { r -> r.beds } }
            val totalBeds = props.sumOf { it.totalBedsCount }
            val occupied = allBeds.count { it.status == BedStatus.OCCUPIED }
            val pending = allBeds.count { it.status == BedStatus.PENDING }
            val open = allBeds.count { it.status == BedStatus.AVAILABLE }
            val revenue = allBeds.filter { it.status == BedStatus.OCCUPIED }.sumOf { it.priceEgp }
            val pct = if (totalBeds > 0) ((occupied.toFloat() / totalBeds) * 100).toInt() else 0
            val pendingReqs = reqs.count { it.status == BookingRequestStatus.PENDING }

            emit(
                OwnerDashboardStats(
                    totalListings = props.size,
                    totalBeds = totalBeds,
                    bedsOpen = open,
                    occupiedBeds = occupied,
                    pendingBeds = pending,
                    monthlyRevenueEgp = revenue,
                    occupancyPercentage = pct,
                    pendingRequestsCount = pendingReqs
                )
            )
            return@flow
        }
        val outcome = remote.getOwnerDashboard()
        if (outcome is Outcome.Ok) {
            emit(outcome.value.toDomainStats())
        } else {
            emit(
                OwnerDashboardStats(
                    totalListings = 0,
                    totalBeds = 0,
                    bedsOpen = 0,
                    occupiedBeds = 0,
                    pendingBeds = 0,
                    monthlyRevenueEgp = 0,
                    occupancyPercentage = 0,
                    pendingRequestsCount = 0
                )
            )
        }
    }

    override fun getRecentActivities(): Flow<List<OwnerActivityItem>> = flow {
        val remote = remoteDataSource ?: run {
            emit(emptyList())
            return@flow
        }
        val outcome = remote.getOwnerDashboard()
        if (outcome is Outcome.Ok) {
            emit(outcome.value.recentActivity.map { it.toDomainActivity() })
        } else {
            emit(emptyList())
        }
    }

    override fun getOwnerProperties(): Flow<List<OwnerProperty>> {
        return propertiesRefreshTrigger.map {
            val remote = remoteDataSource ?: return@map _testProperties.value
            val outcome = remote.getMyProperties(page = 1, limit = 50)
            if (outcome is Outcome.Ok) {
                outcome.value.data.map { it.toOwnerProperty() }
            } else {
                emptyList()
            }
        }
    }

    override fun getPropertyDetails(propertyId: String): Flow<OwnerProperty?> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testProperties.value.find { it.id == propertyId })
            return@flow
        }
        val detailsOutcome = remote.getPropertyDetails(propertyId)
        if (detailsOutcome is Outcome.Ok) {
            val boardOutcome = remote.getOccupancyBoard(propertyId)
            val d = detailsOutcome.value
            val rooms = if (boardOutcome is Outcome.Ok) boardOutcome.value.toOwnerRooms() else emptyList()
            emit(
                OwnerProperty(
                    id = d.id,
                    title = d.title,
                    description = d.description.orEmpty(),
                    priceEgp = d.price,
                    status = when (d.status.wire) {
                        "active" -> OwnerPropertyStatus.ACTIVE
                        "underReview" -> OwnerPropertyStatus.UNDER_REVIEW
                        else -> OwnerPropertyStatus.INACTIVE
                    },
                    isVerified = d.isVerified,
                    address = d.address.orEmpty(),
                    area = d.area.orEmpty(),
                    city = d.city.orEmpty(),
                    governorate = d.city.orEmpty(),
                    university = d.university.orEmpty(),
                    distanceText = d.distanceMinutes?.let { "$it min to campus" }.orEmpty(),
                    bedroomsCount = d.bedrooms,
                    totalBeds = d.bedsTotal,
                    bathroomsCount = d.bathrooms,
                    capacity = d.bedsTotal,
                    hasAc = d.amenities.contains(AmenityDto.AC),
                    hasWifi = d.amenities.contains(AmenityDto.WIFI),
                    rooms = rooms,
                    latitude = d.location?.lat,
                    longitude = d.location?.lng
                )
            )
        } else {
            emit(null)
        }
    }

    override fun getBookingRequests(): Flow<List<OwnerBookingRequest>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testRequests.value)
            return@flow
        }
        val outcome = remote.getBookingRequests(page = 1, limit = 50)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.data.map { it.toDomainOwnerRequest() })
        } else {
            emit(emptyList())
        }
    }

    override fun getTenants(): Flow<List<TenantInfo>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testTenants.value)
            return@flow
        }
        val myPropsOutcome = remote.getMyProperties(page = 1, limit = 50)
        if (myPropsOutcome is Outcome.Ok) {
            val tenantsList = mutableListOf<TenantInfo>()
            for (prop in myPropsOutcome.value.data) {
                val boardOutcome = remote.getOccupancyBoard(prop.id)
                if (boardOutcome is Outcome.Ok) {
                    val board = boardOutcome.value
                    for (room in board.rooms) {
                        for (bed in room.beds) {
                            if (bed.status == BedStatusDto.OCCUPIED && bed.tenant != null) {
                                tenantsList.add(
                                    TenantInfo(
                                        id = bed.tenant.id,
                                        name = bed.tenant.fullName,
                                        avatarUrl = bed.tenant.image.toImageUrlOrNull(),
                                        university = "",
                                        major = "",
                                        propertyId = prop.id,
                                        propertyTitle = prop.title,
                                        roomBedName = "${room.name} • Bed ${bed.label}",
                                        moveInDate = bed.booking?.moveInDate.orEmpty(),
                                        durationMonths = bed.booking?.durationMonths ?: 0,
                                        monthlyRentEgp = bed.price,
                                        phone = "",
                                        status = TenantStatus.ACTIVE
                                    )
                                )
                            }
                        }
                    }
                }
            }
            emit(tenantsList)
        } else {
            emit(emptyList())
        }
    }

    override fun getOwnerChats(): Flow<List<ChatItem>> = _chats.asStateFlow()

    override fun getOwnerChatMessages(chatId: String): Flow<List<ChatMessage>> = flow {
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

    override fun getOwnerNotifications(): Flow<List<NotificationItem>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_notifications.value)
            return@flow
        }
        val outcome = remote.getNotifications(filter = "all", page = 1, limit = 50)
        if (outcome is Outcome.Ok) {
            val list = outcome.value.data.map { it.toDomainNotification() }
            _notifications.value = list
            emit(list)
        } else {
            emit(_notifications.value)
        }
    }

    override suspend fun approveBookingRequest(requestId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val reqs = _testRequests.value.toMutableList()
            val index = reqs.indexOfFirst { it.id == requestId }
            if (index == -1) return Result.failure(IllegalArgumentException("Request not found"))
            val req = reqs[index]
            if (req.status != BookingRequestStatus.PENDING) {
                return Result.failure(IllegalStateException("Already handled"))
            }

            val prop = _testProperties.value.find { it.id == req.propertyId }
            val bed = prop?.rooms?.flatMap { it.beds }?.find { it.id == req.bedId }
            if (bed?.status != BedStatus.AVAILABLE) {
                return Result.failure(IllegalStateException("Bed not available"))
            }

            reqs[index] = req.copy(status = BookingRequestStatus.APPROVED)
            _testRequests.value = reqs

            // Update bed status to PENDING
            _testProperties.update { list ->
                list.map { p ->
                    if (p.id == req.propertyId) {
                        p.copy(
                            rooms = p.rooms.map { r ->
                                r.copy(
                                    beds = r.beds.map { b ->
                                        if (b.id == req.bedId) b.copy(status = BedStatus.PENDING) else b
                                    }
                                )
                            }
                        )
                    } else p
                }
            }
            return Result.success(Unit)
        }

        val outcome = remote.approveBooking(requestId)
        return when (outcome) {
            is Outcome.Ok -> Result.success(Unit)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun rejectBookingRequest(requestId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            if (_testRequests.value.none { it.id == requestId }) {
                return Result.failure(IllegalArgumentException("Request not found"))
            }
            _testRequests.update { list ->
                list.map { if (it.id == requestId) it.copy(status = BookingRequestStatus.REJECTED) else it }
            }
            return Result.success(Unit)
        }

        val outcome = remote.rejectBooking(requestId)
        return when (outcome) {
            is Outcome.Ok -> Result.success(Unit)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun confirmRentalAgreementAndMoveIn(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val prop = _testProperties.value.find { it.id == propertyId }
                ?: return Result.failure(IllegalArgumentException("Property not found"))
            val room = prop.rooms.find { it.id == roomId || it.roomName == roomId }
                ?: return Result.failure(IllegalArgumentException("Room not found"))
            val bed = room.beds.find { it.id == bedId || it.bedName == bedId }
                ?: return Result.failure(IllegalArgumentException("Bed not found"))

            if (bed.status == BedStatus.OCCUPIED) {
                return Result.failure(IllegalStateException("Bed already occupied"))
            }
            if (bed.status != BedStatus.PENDING) {
                return Result.failure(IllegalStateException("Bed must be pending"))
            }

            val approvedRequest = _testRequests.value.find {
                it.bedId == bed.id && it.status == BookingRequestStatus.APPROVED
            } ?: return Result.failure(IllegalStateException("No approved request for this bed"))

            _testProperties.update { list ->
                list.map { p ->
                    if (p.id == propertyId) {
                        p.copy(
                            rooms = p.rooms.map { r ->
                                if (r.id == room.id) {
                                    r.copy(
                                        beds = r.beds.map { b ->
                                            if (b.id == bed.id) {
                                                b.copy(
                                                    status = BedStatus.OCCUPIED,
                                                    tenant = TenantInfo(
                                                        id = approvedRequest.studentId,
                                                        name = approvedRequest.studentName,
                                                        avatarUrl = approvedRequest.studentAvatarUrl,
                                                        university = approvedRequest.university,
                                                        major = approvedRequest.major,
                                                        propertyId = propertyId,
                                                        propertyTitle = prop.title,
                                                        roomBedName = "${r.roomName} • ${b.bedName}",
                                                        moveInDate = approvedRequest.moveInDate,
                                                        durationMonths = approvedRequest.durationMonths,
                                                        monthlyRentEgp = approvedRequest.priceEgp,
                                                        phone = approvedRequest.studentPhone.orEmpty(),
                                                        status = TenantStatus.ACTIVE
                                                    )
                                                )
                                            } else b
                                        }
                                    )
                                } else r
                            }
                        )
                    } else p
                }
            }
            return Result.success(Unit)
        }

        val outcome = remote.confirmMoveIn(bedId)
        return when (outcome) {
            is Outcome.Ok -> Result.success(Unit)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun confirmMoveOut(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val prop = _testProperties.value.find { it.id == propertyId }
                ?: return Result.failure(IllegalArgumentException("Property not found"))
            val room = prop.rooms.find { it.id == roomId || it.roomName == roomId }
                ?: return Result.failure(IllegalArgumentException("Room not found"))
            val bed = room.beds.find { it.id == bedId || it.bedName == bedId }
                ?: return Result.failure(IllegalArgumentException("Bed not found"))

            if (bed.status != BedStatus.OCCUPIED) {
                return Result.failure(IllegalStateException("Only occupied bed can move out"))
            }

            _testProperties.update { list ->
                list.map { p ->
                    if (p.id == propertyId) {
                        p.copy(
                            rooms = p.rooms.map { r ->
                                if (r.id == room.id) {
                                    r.copy(
                                        beds = r.beds.map { b ->
                                            if (b.id == bed.id) b.copy(status = BedStatus.AVAILABLE, tenant = null) else b
                                        }
                                    )
                                } else r
                            }
                        )
                    } else p
                }
            }
            val tenantId = bed.tenant?.id
            _testTenants.update { list ->
                list.map { if (it.id == tenantId) it.copy(status = TenantStatus.MOVED_OUT) else it }
            }
            return Result.success(Unit)
        }

        val outcome = remote.confirmMoveOut(bedId)
        return when (outcome) {
            is Outcome.Ok -> Result.success(Unit)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun addProperty(
        formState: AddPropertyFormState,
        photoParts: List<MultipartBody.Part>
    ): Result<String> {
        val price = formState.monthlyPriceEgp.toIntOrNull()
        if (price == null || price <= 0 || formState.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title and valid monthly price are required"))
        }

        val remote = remoteDataSource ?: run {
            val newId = "p_${System.currentTimeMillis()}"
            val roomCount = formState.bedroomsCount.coerceAtLeast(1)
            val totalBeds = formState.totalBedsCount.coerceAtLeast(roomCount)
            val baseBedsPerRoom = totalBeds / roomCount
            val remainder = totalBeds % roomCount
            val generatedRooms = (1..roomCount).map { r ->
                val bedsInRoom = baseBedsPerRoom + if (r <= remainder) 1 else 0
                val beds = (1..bedsInRoom).map { b ->
                    OwnerBed("b_${r}_$b", "Bed $b", "Room $r", BedStatus.AVAILABLE, price)
                }
                OwnerRoom("r_$r", "Room $r", bedsInRoom, "Standard", beds)
            }
            val newProp = OwnerProperty(
                id = newId,
                title = formState.title,
                priceEgp = price,
                address = formState.address,
                area = formState.areaDistrict,
                city = formState.city,
                bedroomsCount = roomCount,
                totalBeds = totalBeds,
                bathroomsCount = formState.bathroomsCount,
                rooms = generatedRooms
            )
            _testProperties.update { listOf(newProp) + it }
            propertiesRefreshTrigger.update { it + 1 }
            return Result.success(newId)
        }

        val propType = if (formState.propertyType.contains("shared", ignoreCase = true)) {
            PropertyTypeDto.SHARED_ROOM
        } else {
            PropertyTypeDto.APARTMENT
        }

        // Step 1: Create property draft
        val createOutcome = remote.createProperty(
            CreatePropertyRequest(
                title = formState.title.trim(),
                type = propType,
                price = price
            )
        )
        val createdProp = when (createOutcome) {
            is Outcome.Ok -> createOutcome.value
            is Outcome.Fail -> return Result.failure(Exception(createOutcome.error.errorMessage))
        }
        val propertyId = createdProp.id

        // Step 2: Update property details
        val location = if (formState.latitude != null && formState.longitude != null) {
            LatLngDto(formState.latitude, formState.longitude)
        } else null

        val amenitiesList = formState.amenities.mapNotNull { mapAmenityToDto(it) }.ifEmpty { null }
        val houseRulesList = formState.houseRules.mapNotNull { mapHouseRuleToDto(it) }.ifEmpty { null }
        val mappedUniv = mapUniversityToWire(formState.universityProximity)

        remote.updateProperty(
            propertyId,
            UpdatePropertyRequest(
                description = formState.description.trim().ifEmpty { null },
                university = mappedUniv,
                area = formState.areaDistrict.trim().ifEmpty { null },
                city = formState.city.trim().ifEmpty { null },
                address = formState.address.trim().ifEmpty { null },
                location = location,
                bathrooms = formState.bathroomsCount,
                amenities = amenitiesList,
                houseRules = houseRulesList
            )
        )

        // Step 3: Add rooms and beds
        val roomCount = formState.bedroomsCount.coerceAtLeast(1)
        val totalBeds = formState.totalBedsCount.coerceAtLeast(roomCount)
        val baseBedsPerRoom = totalBeds / roomCount
        val remainder = totalBeds % roomCount

        var globalBedIndex = 0
        for (r in 1..roomCount) {
            val bedsInRoomCount = baseBedsPerRoom + if (r <= remainder) 1 else 0
            val bedInputs = (0 until bedsInRoomCount).map {
                val label = if (globalBedIndex < 26) ('A' + globalBedIndex).toString() else (globalBedIndex + 1).toString()
                globalBedIndex++
                BedInput(price = price, label = label)
            }
            remote.addRoom(
                propertyId,
                AddRoomRequest(
                    name = "Room $r",
                    beds = bedInputs
                )
            )
        }

        // Step 4: Upload photos if any provided
        if (photoParts.isNotEmpty()) {
            remote.uploadPropertyPhotos(propertyId, photoParts)
        }

        // Step 5: Submit property for admin review
        remote.submitProperty(propertyId)

        propertiesRefreshTrigger.update { it + 1 }
        return Result.success(propertyId)
    }

    override suspend fun uploadProfileImage(attachment: MultipartBody.Part): Result<String> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.uploadProfileImage(attachment)) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun uploadPropertyPhotos(
        propertyId: String,
        photos: List<MultipartBody.Part>
    ): Result<List<String>> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.uploadPropertyPhotos(propertyId, photos)) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun deletePropertyPhotos(
        propertyId: String,
        keys: List<String>
    ): Result<List<String>> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.deletePropertyPhotos(propertyId, DeletePhotosRequest(keys))) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun updateProperty(property: OwnerProperty): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testProperties.update { list ->
                list.map { if (it.id == property.id) property else it }
            }
            propertiesRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }

        val outcome = remote.updateProperty(
            property.id,
            UpdatePropertyRequest(
                title = property.title.trim().ifEmpty { null },
                price = property.priceEgp.takeIf { it > 0 },
                description = property.description.trim().ifEmpty { null },
                area = property.area.trim().ifEmpty { null },
                city = property.city.trim().ifEmpty { null },
                address = property.address.trim().ifEmpty { null },
                bathrooms = property.bathroomsCount
            )
        )
        return when (outcome) {
            is Outcome.Ok -> {
                propertiesRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun markNotificationAsRead(notificationId: String): Result<Unit> {
        remoteDataSource?.markNotificationRead(notificationId)
        _notifications.update { list -> list.map { if (it.id == notificationId) it.copy(isRead = true) else it } }
        return Result.success(Unit)
    }

    override suspend fun markAllNotificationsAsRead(): Result<Unit> {
        remoteDataSource?.markAllNotificationsRead()
        _notifications.update { list -> list.map { it.copy(isRead = true) } }
        return Result.success(Unit)
    }

    override suspend fun deleteNotification(notificationId: String): Result<Unit> {
        _notifications.update { list -> list.filterNot { it.id == notificationId } }
        return Result.success(Unit)
    }

    override suspend fun restoreNotification(notification: NotificationItem, index: Int): Result<Unit> {
        _notifications.update { list ->
            val mutable = list.toMutableList()
            if (index in 0..mutable.size) mutable.add(index, notification) else mutable.add(notification)
            mutable
        }
        return Result.success(Unit)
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

    private fun mapAmenityToDto(amenity: String): AmenityDto? {
        val lower = amenity.lowercase()
        return when {
            lower.contains("wifi") || lower.contains("wi-fi") -> AmenityDto.WIFI
            lower.contains("ac") || lower.contains("air") -> AmenityDto.AC
            lower.contains("wash") -> AmenityDto.WASHING_MACHINE
            lower.contains("desk") -> AmenityDto.DESK
            lower.contains("kitchen") -> AmenityDto.KITCHEN
            lower.contains("heat") -> AmenityDto.HEATER
            else -> null
        }
    }

    private fun mapHouseRuleToDto(rule: String): HouseRuleDto? {
        val lower = rule.lowercase()
        return when {
            lower.contains("smoke") || lower.contains("smoking") -> HouseRuleDto.NO_SMOKING
            lower.contains("quiet") -> HouseRuleDto.QUIET_HOURS
            lower.contains("id") || lower.contains("university") -> HouseRuleDto.UNIVERSITY_ID
            lower.contains("pet") || lower.contains("pets") -> HouseRuleDto.NO_PETS
            else -> null
        }
    }
}
