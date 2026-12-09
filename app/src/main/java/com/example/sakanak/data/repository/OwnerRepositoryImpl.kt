package com.example.sakanak.data.repository

import com.example.sakanak.data.mock.SharedMockDataSource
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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.withLock

class OwnerRepositoryImpl(
    private val sharedDataSource: SharedMockDataSource = SharedMockDataSource()
) : OwnerRepository {

    private val stateMutex = sharedDataSource.stateMutex
    private val _properties = sharedDataSource.ownerProperties
    private val _bookingRequests = sharedDataSource.bookingRequests
    private val _tenants = sharedDataSource.tenants
    private val _activities = sharedDataSource.activities
    private val _notifications = sharedDataSource.ownerNotifications
    private val _chats = sharedDataSource.chats

    override fun getDashboardStats(): Flow<OwnerDashboardStats> {
        return combine(_properties, _bookingRequests) { properties, bookingRequests ->
            val totalListings = properties.size
            val allBeds = properties.flatMap { it.rooms.flatMap { room -> room.beds } }
            val totalBedsCount = properties.sumOf { it.totalBedsCount }
            val occupiedCount = allBeds.count { it.status == BedStatus.OCCUPIED }
            val pendingCount = allBeds.count { it.status == BedStatus.PENDING }
            val openCount = allBeds.count { it.status == BedStatus.AVAILABLE }
            val revenue = allBeds.filter { it.status == BedStatus.OCCUPIED }.sumOf { it.priceEgp }
            val occupancyPct = if (totalBedsCount > 0) ((occupiedCount.toFloat() / totalBedsCount) * 100).toInt() else 0
            val pendingReqs = bookingRequests.count { it.status == BookingRequestStatus.PENDING }

            OwnerDashboardStats(
                totalListings = totalListings,
                totalBeds = totalBedsCount,
                bedsOpen = openCount,
                occupiedBeds = occupiedCount,
                pendingBeds = pendingCount,
                monthlyRevenueEgp = revenue,
                occupancyPercentage = occupancyPct,
                pendingRequestsCount = pendingReqs
            )
        }
    }

    override fun getRecentActivities(): Flow<List<OwnerActivityItem>> = _activities.asStateFlow()

    override fun getOwnerProperties(): Flow<List<OwnerProperty>> = _properties.asStateFlow()

    override fun getPropertyDetails(propertyId: String): Flow<OwnerProperty?> {
        return _properties.map { list -> list.find { it.id == propertyId } }
    }

    override fun getBookingRequests(): Flow<List<OwnerBookingRequest>> = _bookingRequests.asStateFlow()

    override fun getTenants(): Flow<List<TenantInfo>> = _tenants.asStateFlow()

    override fun getOwnerChats(): Flow<List<ChatItem>> = _chats.asStateFlow()

    override fun getOwnerChatMessages(chatId: String): Flow<List<ChatMessage>> =
        sharedDataSource.getMessagesForChat(chatId)

    override suspend fun sendMessage(chatId: String, text: String): Result<Unit> {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        sharedDataSource.appendMessage(
            chatId = chatId,
            senderName = "Tarek Mansour",
            text = trimmed,
            isFromMe = true
        )
        return Result.success(Unit)
    }

    override fun getOwnerNotifications(): Flow<List<NotificationItem>> = _notifications.asStateFlow()

    override suspend fun approveBookingRequest(requestId: String): Result<Unit> = stateMutex.withLock {
        val requests = _bookingRequests.value.toMutableList()
        val index = requests.indexOfFirst { it.id == requestId }
        if (index == -1) return@withLock Result.failure(IllegalArgumentException("Request not found"))

        val req = requests[index]
        if (req.status != BookingRequestStatus.PENDING) {
            return@withLock Result.failure(IllegalStateException("Only pending requests can be approved"))
        }

        val targetProp = _properties.value.find { it.id == req.propertyId }
            ?: return@withLock Result.failure(IllegalArgumentException("Property not found"))
        val targetRoom = targetProp.rooms.find { it.roomName == req.roomName || it.id == req.roomName }
            ?: return@withLock Result.failure(IllegalArgumentException("Room not found"))
        val targetBed = targetRoom.beds.find { it.id == req.bedId || it.bedName == req.bedName }
            ?: return@withLock Result.failure(IllegalArgumentException("Bed not found"))

        if (targetBed.status != BedStatus.AVAILABLE) {
            return@withLock Result.failure(
                IllegalStateException("Bed is already ${targetBed.status.name.lowercase()} and cannot be assigned")
            )
        }

        requests[index] = req.copy(status = BookingRequestStatus.APPROVED)
        _bookingRequests.value = requests

        // Update bed status to PENDING (Awaiting Agreement & Move-In confirmation), keeping occupancy separate
        _properties.value = _properties.value.map { prop ->
            if (prop.id == targetProp.id) {
                prop.copy(
                    rooms = prop.rooms.map { room ->
                        if (room.id == targetRoom.id) {
                            room.copy(
                                beds = room.beds.map { bed ->
                                    if (bed.id == targetBed.id) {
                                        bed.copy(
                                            status = BedStatus.PENDING,
                                            pendingStudentName = req.studentName,
                                            pendingStudentAvatarUrl = req.studentAvatarUrl,
                                            pendingStudentNote = "Awaiting Signature",
                                            moveInDate = req.moveInDate
                                        )
                                    } else bed
                                }
                            )
                        } else room
                    }
                )
            } else prop
        }

        val newActivity = OwnerActivityItem(
            id = "act_${System.currentTimeMillis()}",
            title = "Request Approved",
            description = "Approved request for ${req.studentName} (${req.propertyTitle} • ${req.bedName})",
            timestamp = "Just now",
            type = "approved"
        )
        _activities.value = listOf(newActivity) + _activities.value

        Result.success(Unit)
    }

    override suspend fun rejectBookingRequest(requestId: String): Result<Unit> = stateMutex.withLock {
        val requests = _bookingRequests.value.toMutableList()
        val index = requests.indexOfFirst { it.id == requestId }
        if (index == -1) return@withLock Result.failure(IllegalArgumentException("Request not found"))

        val req = requests[index]
        requests[index] = req.copy(status = BookingRequestStatus.REJECTED)
        _bookingRequests.value = requests

        Result.success(Unit)
    }

    override suspend fun confirmRentalAgreementAndMoveIn(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> = stateMutex.withLock {
        val currentProps = _properties.value
        val targetProp = currentProps.find { it.id == propertyId }
            ?: return@withLock Result.failure(IllegalArgumentException("Property not found"))

        val targetRoom = targetProp.rooms.find { it.id == roomId || it.roomName == roomId }
            ?: return@withLock Result.failure(IllegalArgumentException("Room not found"))

        val targetBed = targetRoom.beds.find { it.id == bedId || it.bedName == bedId }
            ?: return@withLock Result.failure(IllegalArgumentException("Bed not found"))

        if (targetBed.status == BedStatus.OCCUPIED) {
            return@withLock Result.failure(IllegalStateException("Bed is already occupied by another tenant!"))
        }
        if (targetBed.status != BedStatus.PENDING) {
            return@withLock Result.failure(IllegalStateException("Cannot confirm move-in on an available bed without an approved booking"))
        }

        val tenantName = targetBed.pendingStudentName ?: "New Tenant"
        val newTenant = TenantInfo(
            id = "t_${System.currentTimeMillis()}",
            name = tenantName,
            avatarUrl = targetBed.pendingStudentAvatarUrl,
            university = "Cairo Univ",
            major = "Student",
            propertyId = propertyId,
            propertyTitle = targetProp.title,
            roomBedName = "${targetRoom.roomName} • ${targetBed.bedName}",
            moveInDate = targetBed.moveInDate ?: "Today",
            durationMonths = 9,
            monthlyRentEgp = targetBed.priceEgp,
            phone = "010" + (10000000..99999999).random(),
            status = TenantStatus.ACTIVE
        )

        _properties.value = currentProps.map { prop ->
            if (prop.id == propertyId) {
                prop.copy(
                    rooms = prop.rooms.map { r ->
                        if (r.id == targetRoom.id) {
                            r.copy(
                                beds = r.beds.map { b ->
                                    if (b.id == targetBed.id) {
                                        b.copy(
                                            status = BedStatus.OCCUPIED,
                                            tenant = newTenant,
                                            pendingStudentName = null,
                                            pendingStudentNote = null
                                        )
                                    } else b
                                }
                            )
                        } else r
                    }
                )
            } else prop
        }

        _tenants.value = listOf(newTenant) + _tenants.value

        val newActivity = OwnerActivityItem(
            id = "act_${System.currentTimeMillis()}",
            title = "Rental Agreement Confirmed",
            description = "Move-in confirmed for $tenantName at ${targetProp.title} • ${targetBed.bedName}",
            timestamp = "Just now",
            type = "move_in"
        )
        _activities.value = listOf(newActivity) + _activities.value

        Result.success(Unit)
    }

    override suspend fun confirmMoveOut(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> = stateMutex.withLock {
        val currentProps = _properties.value
        val targetProp = currentProps.find { it.id == propertyId }
            ?: return@withLock Result.failure(IllegalArgumentException("Property not found"))
        val targetRoom = targetProp.rooms.find { it.id == roomId || it.roomName == roomId }
            ?: return@withLock Result.failure(IllegalArgumentException("Room not found"))
        val targetBed = targetRoom.beds.find { it.id == bedId || it.bedName == bedId }
            ?: return@withLock Result.failure(IllegalArgumentException("Bed not found"))

        if (targetBed.status != BedStatus.OCCUPIED) {
            return@withLock Result.failure(IllegalStateException("Only an occupied bed can be checked out"))
        }

        val departingTenant = targetBed.tenant

        _properties.value = currentProps.map { prop ->
            if (prop.id == propertyId) {
                prop.copy(
                    rooms = prop.rooms.map { room ->
                        if (room.id == targetRoom.id) {
                            room.copy(
                                beds = room.beds.map { bed ->
                                    if (bed.id == targetBed.id) {
                                        bed.copy(
                                            status = BedStatus.AVAILABLE,
                                            tenant = null,
                                            pendingStudentName = null,
                                            pendingStudentNote = null,
                                            moveInDate = null
                                        )
                                    } else bed
                                }
                            )
                        } else room
                    }
                )
            } else prop
        }

        if (departingTenant != null) {
            _tenants.value = _tenants.value.map { tenant ->
                if (tenant.id == departingTenant.id) tenant.copy(status = TenantStatus.MOVED_OUT) else tenant
            }
        }

        val newActivity = OwnerActivityItem(
            id = "act_${System.currentTimeMillis()}",
            title = "Tenant Moved Out",
            description = "${departingTenant?.name ?: "Tenant"} moved out from ${targetProp.title} • ${targetBed.bedName}",
            timestamp = "Just now",
            type = "move_out"
        )
        _activities.value = listOf(newActivity) + _activities.value

        Result.success(Unit)
    }

    override suspend fun addProperty(formState: AddPropertyFormState): Result<String> = stateMutex.withLock {
        if (formState.title.isBlank()) {
            return@withLock Result.failure(IllegalArgumentException("Property title is required"))
        }
        val price = formState.monthlyPriceEgp.toIntOrNull()
        if (price == null || price <= 0) {
            return@withLock Result.failure(IllegalArgumentException("Monthly price must be greater than zero"))
        }
        if (formState.areaDistrict.isBlank() || formState.address.isBlank()) {
            return@withLock Result.failure(IllegalArgumentException("Area and address are required"))
        }
        if (formState.bedroomsCount < 1 || formState.totalBedsCount < 1 || formState.bathroomsCount < 1) {
            return@withLock Result.failure(IllegalArgumentException("Bedrooms, beds, and bathrooms must be at least 1"))
        }

        val newId = "p_${System.currentTimeMillis()}"
        val roomCount = formState.bedroomsCount
        val totalBeds = formState.totalBedsCount
        val baseBedsPerRoom = totalBeds / roomCount
        val remainder = totalBeds % roomCount

        var bedIndex = 0
        val generatedRooms = (1..roomCount).map { roomNumber ->
            val bedsInThisRoom = baseBedsPerRoom + if (roomNumber <= remainder) 1 else 0
            val roomName = "Room $roomNumber"
            val roomBeds = (0 until bedsInThisRoom).map {
                val label = if (bedIndex < 26) ('A' + bedIndex).toString() else (bedIndex + 1).toString()
                bedIndex++
                OwnerBed(
                    id = "${newId}_b$bedIndex",
                    bedName = "Bed $label",
                    roomName = roomName,
                    status = BedStatus.AVAILABLE,
                    priceEgp = price
                )
            }
            OwnerRoom(
                id = "${newId}_r$roomNumber",
                roomName = roomName,
                bedCount = bedsInThisRoom,
                roomType = if (roomNumber == 1) "Master" else "Standard",
                beds = roomBeds
            )
        }

        val newProperty = OwnerProperty(
            id = newId,
            title = formState.title.trim(),
            description = formState.description.trim().ifBlank { "Cozy student apartment near ${formState.universityProximity}." },
            priceEgp = price,
            status = OwnerPropertyStatus.ACTIVE,
            isVerified = true,
            address = formState.address.trim(),
            area = formState.areaDistrict.split(",").firstOrNull()?.trim().orEmpty().ifBlank { formState.areaDistrict },
            city = formState.city,
            governorate = formState.governorate,
            university = formState.universityProximity.trim(),
            distanceText = "5 min walk",
            bedroomsCount = formState.bedroomsCount,
            totalBeds = formState.totalBedsCount,
            bathroomsCount = formState.bathroomsCount,
            capacity = formState.totalBedsCount,
            isFurnished = formState.isFurnished,
            hasAc = formState.hasAc,
            hasWifi = formState.hasWifi,
            amenities = formState.amenities,
            houseRules = formState.houseRules,
            images = formState.imageUrls.ifEmpty {
                listOf(
                    "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267",
                    "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688"
                )
            },
            rooms = generatedRooms,
            latitude = formState.latitude ?: 30.0444,
            longitude = formState.longitude ?: 31.2357,
            liveLocationAddress = formState.liveLocationAddress ?: "30.0444° N, 31.2357° E • ${formState.areaDistrict}"
        )

        _properties.value = listOf(newProperty) + _properties.value

        val newActivity = OwnerActivityItem(
            id = "act_${System.currentTimeMillis()}",
            title = "New Property Added",
            description = "Listed ${newProperty.title} in ${newProperty.area}",
            timestamp = "Just now",
            type = "property"
        )
        _activities.value = listOf(newActivity) + _activities.value

        Result.success(newId)
    }

    override suspend fun updateProperty(property: OwnerProperty): Result<Unit> = stateMutex.withLock {
        val current = _properties.value.toMutableList()
        val index = current.indexOfFirst { it.id == property.id }
        if (index != -1) {
            current[index] = property
            _properties.value = current
            return@withLock Result.success(Unit)
        }
        Result.failure(IllegalArgumentException("Property not found"))
    }

    override suspend fun markNotificationAsRead(notificationId: String): Result<Unit> {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
        return Result.success(Unit)
    }

    override suspend fun markAllNotificationsAsRead(): Result<Unit> {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        return Result.success(Unit)
    }

    override suspend fun deleteNotification(notificationId: String): Result<Unit> {
        _notifications.value = _notifications.value.filterNot { it.id == notificationId }
        return Result.success(Unit)
    }

    override suspend fun restoreNotification(notification: NotificationItem, index: Int): Result<Unit> {
        val current = _notifications.value.toMutableList()
        if (index in 0..current.size) {
            current.add(index, notification)
        } else {
            current.add(notification)
        }
        _notifications.value = current
        return Result.success(Unit)
    }
}
