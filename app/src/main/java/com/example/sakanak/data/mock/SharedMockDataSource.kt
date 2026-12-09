package com.example.sakanak.data.mock

import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.LandlordInfo
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.OwnerActivityItem
import com.example.sakanak.domain.model.OwnerBookingRequest
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile
import com.example.sakanak.domain.model.TenantInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SharedMockDataSource {
    val stateMutex = Mutex()

    val ownerProperties = MutableStateFlow(MockOwnerData.mockProperties)
    val favoritePropertyIds = MutableStateFlow(setOf("p1", "p3"))
    val bookingRequests = MutableStateFlow(MockOwnerData.mockBookingRequests)
    val tenants = MutableStateFlow(MockOwnerData.mockTenants)
    val activities = MutableStateFlow(MockOwnerData.mockActivities)

    val roommateGroups = MutableStateFlow(MockStudentData.sampleRoommateGroups)
    val studentProfile = MutableStateFlow(MockStudentData.sampleProfile)

    val studentNotifications = MutableStateFlow(MockStudentData.sampleNotifications)
    val ownerNotifications = MutableStateFlow(MockOwnerData.mockOwnerNotifications)

    val chats = MutableStateFlow(MockOwnerData.mockOwnerChats)
    val chatMessages = MutableStateFlow(MockOwnerData.mockOwnerChatMessages.toMutableMap())

    val studentProperties: Flow<List<Property>> = combine(
        ownerProperties,
        favoritePropertyIds
    ) { ownerProps, favIds ->
        ownerProps.map { op -> op.toStudentProperty(isFavorite = favIds.contains(op.id)) }
    }

    val studentBookings: Flow<List<Booking>> = combine(
        bookingRequests,
        ownerProperties
    ) { requests, props ->
        requests.map { req ->
            val prop = props.find { it.id == req.propertyId }
            val mappedStatus = when (req.status) {
                BookingRequestStatus.PENDING -> BookingStatus.PENDING
                BookingRequestStatus.APPROVED -> BookingStatus.APPROVED
                BookingRequestStatus.REJECTED -> BookingStatus.REJECTED
            }
            Booking(
                id = req.id,
                propertyId = req.propertyId,
                propertyTitle = req.propertyTitle,
                roomTypeDescription = "${req.bedName} · ${req.roomName}",
                status = mappedStatus,
                moveInDate = req.moveInDate,
                durationMonths = req.durationMonths,
                imageUrl = prop?.images?.firstOrNull(),
                ownerPhone = if (mappedStatus == BookingStatus.APPROVED) MockStudentData.sampleLandlord.phone else null,
                canCallOrChat = mappedStatus == BookingStatus.APPROVED,
                bedId = req.bedId,
                roomId = req.roomName,
                chatId = "c_own_1"
            )
        }
    }

    fun getMessagesForChat(chatId: String): Flow<List<ChatMessage>> {
        return chatMessages.map { map -> map[chatId] ?: emptyList() }
    }

    fun appendMessage(chatId: String, senderName: String, text: String, isFromMe: Boolean): ChatMessage {
        val timestamp = try {
            SimpleDateFormat("hh:mm a", Locale.ENGLISH).format(Date())
        } catch (e: Exception) {
            "Just now"
        }
        val msg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = senderName,
            text = text,
            timestamp = timestamp,
            isFromMe = isFromMe
        )
        chatMessages.update { currentMap ->
            val updated = currentMap.toMutableMap()
            val existing = updated[chatId] ?: emptyList()
            updated[chatId] = existing + msg
            updated
        }
        chats.update { currentChats ->
            currentChats.map { chat ->
                if (chat.id == chatId) {
                    chat.copy(lastMessage = text, timestamp = timestamp)
                } else chat
            }
        }
        return msg
    }

    private fun OwnerProperty.toStudentProperty(isFavorite: Boolean): Property {
        val openCount = availableBedsCount
        val badge = when {
            openCount == 0 -> "Full"
            openCount == 1 -> "1 Spot Left"
            else -> "$openCount Beds Open"
        }
        return Property(
            id = id,
            title = title,
            description = description,
            priceEgp = priceEgp,
            pricePeriod = "month",
            isVerified = isVerified,
            rating = 4.8,
            badgeText = badge,
            propertyType = if (bedroomsCount > 1) "Entire Apt" else "Single Bed",
            area = area,
            city = city,
            governorate = governorate,
            university = university,
            distanceText = distanceText,
            bedroomsCount = bedroomsCount,
            bedsCount = totalBedsCount,
            bathroomsCount = bathroomsCount,
            capacity = capacity,
            isFurnished = isFurnished,
            hasAc = hasAc,
            hasWifi = hasWifi,
            amenities = amenities,
            houseRules = houseRules,
            images = images,
            availableBeds = rooms.flatMap { room ->
                room.beds.map { bed ->
                    AvailableBed(
                        id = bed.id,
                        name = "${bed.bedName} • ${room.roomName}",
                        roomName = room.roomName,
                        priceEgp = bed.priceEgp,
                        isOccupied = bed.status != BedStatus.AVAILABLE
                    )
                }
            },
            landlord = LandlordInfo(
                id = "landlord_1",
                name = "Tarek Mansour",
                isVerified = true,
                responseRate = "98% response rate",
                responseTime = "Replies within 1 hr",
                phone = "01012345678"
            ),
            isFavorite = isFavorite,
            latitude = latitude,
            longitude = longitude,
            liveLocationAddress = liveLocationAddress
        )
    }
}

