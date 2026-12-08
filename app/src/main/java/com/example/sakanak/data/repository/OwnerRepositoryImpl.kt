package com.example.sakanak.data.repository

import com.example.sakanak.data.mock.MockOwnerData
import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.ChatItem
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
import kotlinx.coroutines.flow.map

class OwnerRepositoryImpl : OwnerRepository {

    private val _properties = MutableStateFlow(MockOwnerData.mockProperties)
    private val _bookingRequests = MutableStateFlow(MockOwnerData.mockBookingRequests)
    private val _tenants = MutableStateFlow(MockOwnerData.mockTenants)
    private val _activities = MutableStateFlow(MockOwnerData.mockActivities)
    private val _notifications = MutableStateFlow(MockOwnerData.mockOwnerNotifications)
    private val _chats = MutableStateFlow(MockOwnerData.mockOwnerChats)

    override fun getDashboardStats(): Flow<OwnerDashboardStats> {
        return _properties.map { properties ->
            val totalListings = properties.size
            val allBeds = properties.flatMap { it.rooms.flatMap { room -> room.beds } }
            val totalBedsCount = properties.sumOf { it.totalBedsCount }
            val occupiedCount = allBeds.count { it.status == BedStatus.OCCUPIED }
            val pendingCount = allBeds.count { it.status == BedStatus.PENDING }
            val openCount = allBeds.count { it.status == BedStatus.AVAILABLE }
            val revenue = allBeds.filter { it.status == BedStatus.OCCUPIED }.sumOf { it.priceEgp }
            val occupancyPct = if (totalBedsCount > 0) ((occupiedCount.toFloat() / totalBedsCount) * 100).toInt() else 0
            val pendingReqs = _bookingRequests.value.count { it.status == BookingRequestStatus.PENDING }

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

    override fun getOwnerNotifications(): Flow<List<NotificationItem>> = _notifications.asStateFlow()

    override suspend fun approveBookingRequest(requestId: String): Result<Unit> {
        val requests = _bookingRequests.value.toMutableList()
        val index = requests.indexOfFirst { it.id == requestId }
        if (index == -1) return Result.failure(IllegalArgumentException("Request not found"))

        val req = requests[index]
        val updatedReq = req.copy(status = BookingRequestStatus.APPROVED)
        requests[index] = updatedReq
        _bookingRequests.value = requests

        // Update bed status to PENDING (Awaiting Agreement & Move-In confirmation)
        val props = _properties.value.map { prop ->
            if (prop.id == req.propertyId) {
                val updatedRooms = prop.rooms.map { room ->
                    val updatedBeds = room.beds.map { bed ->
                        if (bed.id == req.bedId || (bed.bedName == req.bedName && room.roomName == req.roomName)) {
                            bed.copy(
                                status = BedStatus.PENDING,
                                pendingStudentName = req.studentName,
                                pendingStudentAvatarUrl = req.studentAvatarUrl,
                                pendingStudentNote = "Awaiting Signature",
                                moveInDate = req.moveInDate
                            )
                        } else bed
                    }
                    room.copy(beds = updatedBeds)
                }
                prop.copy(rooms = updatedRooms)
            } else prop
        }
        _properties.value = props

        val newActivity = OwnerActivityItem(
            id = "act_${System.currentTimeMillis()}",
            title = "Request Approved",
            description = "Approved request for ${req.studentName} (${req.propertyTitle} • ${req.bedName})",
            timestamp = "Just now",
            type = "approved"
        )
        _activities.value = listOf(newActivity) + _activities.value

        return Result.success(Unit)
    }

    override suspend fun rejectBookingRequest(requestId: String): Result<Unit> {
        val requests = _bookingRequests.value.toMutableList()
        val index = requests.indexOfFirst { it.id == requestId }
        if (index == -1) return Result.failure(IllegalArgumentException("Request not found"))

        val req = requests[index]
        requests[index] = req.copy(status = BookingRequestStatus.REJECTED)
        _bookingRequests.value = requests

        return Result.success(Unit)
    }

    override suspend fun confirmRentalAgreementAndMoveIn(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> {
        val currentProps = _properties.value
        val targetProp = currentProps.find { it.id == propertyId }
            ?: return Result.failure(IllegalArgumentException("Property not found"))

        val targetRoom = targetProp.rooms.find { it.id == roomId || it.roomName == roomId }
            ?: targetProp.rooms.flatMap { listOf(it) }.firstOrNull()
            ?: return Result.failure(IllegalArgumentException("Room not found"))

        val targetBed = targetRoom.beds.find { it.id == bedId || it.bedName == bedId }
            ?: return Result.failure(IllegalArgumentException("Bed not found"))

        if (targetBed.status == BedStatus.OCCUPIED) {
            return Result.failure(IllegalStateException("Bed is already occupied by another tenant!"))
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

        val updatedProps = currentProps.map { prop ->
            if (prop.id == propertyId) {
                val updatedRooms = prop.rooms.map { r ->
                    if (r.id == targetRoom.id) {
                        val updatedBeds = r.beds.map { b ->
                            if (b.id == targetBed.id) {
                                b.copy(
                                    status = BedStatus.OCCUPIED,
                                    tenant = newTenant,
                                    pendingStudentName = null,
                                    pendingStudentNote = null
                                )
                            } else b
                        }
                        r.copy(beds = updatedBeds)
                    } else r
                }
                prop.copy(rooms = updatedRooms)
            } else prop
        }

        _properties.value = updatedProps
        _tenants.value = listOf(newTenant) + _tenants.value

        val newActivity = OwnerActivityItem(
            id = "act_${System.currentTimeMillis()}",
            title = "Rental Agreement Confirmed",
            description = "Move-in confirmed for $tenantName at ${targetProp.title} • ${targetBed.bedName}",
            timestamp = "Just now",
            type = "move_in"
        )
        _activities.value = listOf(newActivity) + _activities.value

        return Result.success(Unit)
    }

    override suspend fun confirmMoveOut(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> {
        val updatedProps = _properties.value.map { prop ->
            if (prop.id == propertyId) {
                val updatedRooms = prop.rooms.map { room ->
                    if (room.id == roomId || room.roomName == roomId) {
                        val updatedBeds = room.beds.map { bed ->
                            if (bed.id == bedId || bed.bedName == bedId) {
                                bed.copy(
                                    status = BedStatus.AVAILABLE,
                                    tenant = null,
                                    pendingStudentName = null,
                                    pendingStudentNote = null
                                )
                            } else bed
                        }
                        room.copy(beds = updatedBeds)
                    } else room
                }
                prop.copy(rooms = updatedRooms)
            } else prop
        }

        _properties.value = updatedProps
        return Result.success(Unit)
    }

    override suspend fun addProperty(formState: AddPropertyFormState): Result<String> {
        val newId = "p_${System.currentTimeMillis()}"
        val price = formState.monthlyPriceEgp.toIntOrNull() ?: 4500

        val room1Beds = listOf(
            OwnerBed(id = "${newId}_b1", bedName = "Bed A", roomName = "Room 1", status = BedStatus.AVAILABLE, priceEgp = price),
            OwnerBed(id = "${newId}_b2", bedName = "Bed B", roomName = "Room 1", status = BedStatus.AVAILABLE, priceEgp = price)
        )
        val room2Beds = listOf(
            OwnerBed(id = "${newId}_b3", bedName = "Bed C", roomName = "Room 2", status = BedStatus.AVAILABLE, priceEgp = price),
            OwnerBed(id = "${newId}_b4", bedName = "Bed D", roomName = "Room 2", status = BedStatus.AVAILABLE, priceEgp = price)
        )

        val newProperty = OwnerProperty(
            id = newId,
            title = formState.title.ifBlank { "Sunny Student Flat in ${formState.areaDistrict}" },
            priceEgp = price,
            status = OwnerPropertyStatus.ACTIVE,
            isVerified = true,
            address = formState.address,
            area = formState.areaDistrict.split(",").firstOrNull()?.trim() ?: "Dokki",
            city = formState.city,
            governorate = formState.governorate,
            university = formState.universityProximity,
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
            rooms = listOf(
                OwnerRoom(id = "${newId}_r1", roomName = "Room 1", bedCount = 2, roomType = "Master", beds = room1Beds),
                OwnerRoom(id = "${newId}_r2", roomName = "Room 2", bedCount = 2, roomType = "Standard", beds = room2Beds)
            )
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

        return Result.success(newId)
    }

    override suspend fun updateProperty(property: OwnerProperty): Result<Unit> {
        val current = _properties.value.toMutableList()
        val index = current.indexOfFirst { it.id == property.id }
        if (index != -1) {
            current[index] = property
            _properties.value = current
            return Result.success(Unit)
        }
        return Result.failure(IllegalArgumentException("Property not found"))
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
}
