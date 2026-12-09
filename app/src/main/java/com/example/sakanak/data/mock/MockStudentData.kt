package com.example.sakanak.data.mock

import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.LandlordInfo
import com.example.sakanak.domain.model.NotificationGroupHeader
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile

object MockStudentData {

    val sampleLandlord = LandlordInfo(
        id = "landlord_1",
        name = "Tarek Mansour",
        isVerified = true,
        responseRate = "98% response rate",
        responseTime = "Replies within 1 hr",
        phone = "01012345678"
    )

    val sampleProperties = listOf(
        Property(
            id = "p1",
            title = "Sunny 2BR near Cairo University",
            description = "Spacious and fully furnished 2-bedroom student apartment in Dokki. Features high-speed fiber Wi-Fi, air conditioning, study desks, and full kitchen amenities. Located just a 6-minute walk from Cairo University metro station.",
            priceEgp = 3850,
            pricePeriod = "month",
            isVerified = true,
            rating = 4.9,
            badgeText = "2 Beds Open",
            propertyType = "Entire Apt",
            area = "Dokki",
            city = "Giza",
            governorate = "Giza",
            university = "Cairo University",
            distanceText = "Dokki, Giza • 6 min walk to Metro",
            bedroomsCount = 2,
            bedsCount = 4,
            bathroomsCount = 1,
            capacity = 4,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "AC", "Washing Machine", "Desk"),
            houseRules = listOf(
                "No smoking inside the apartment",
                "Quiet hours after 11:00 PM for study focus",
                "Valid university ID required at check-in",
                "No pets allowed"
            ),
            availableBeds = listOf(
                AvailableBed("b1", "Bed A • Room 1", "Room 1", 1800, isOccupied = false),
                AvailableBed("b2", "Bed B • Room 1", "Room 1", 1800, isOccupied = true),
                AvailableBed("b3", "Bed C • Room 2", "Room 2", 1800, isOccupied = false)
            ),
            landlord = sampleLandlord,
            isFavorite = true
        ),
        Property(
            id = "p2",
            title = "Private Room in Abbas El-Akkad",
            description = "Cozy private room in a modern apartment on Abbas El-Akkad street. Perfect for Al-Azhar or Ain Shams students seeking a quiet environment.",
            priceEgp = 2400,
            pricePeriod = "month",
            isVerified = true,
            rating = 4.7,
            badgeText = "Single Bed",
            propertyType = "Single Bed",
            area = "Nasr City",
            city = "Cairo",
            governorate = "Cairo",
            university = "Al-Azhar University",
            distanceText = "Nasr City, Cairo • Near Al-Azhar Univ",
            bedroomsCount = 1,
            bedsCount = 2,
            bathroomsCount = 1,
            capacity = 1,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "AC", "Desk"),
            houseRules = listOf(
                "No smoking inside",
                "Quiet hours after 10:00 PM"
            ),
            landlord = sampleLandlord,
            isFavorite = false
        ),
        Property(
            id = "p3",
            title = "Quiet Degla Studio Share",
            priceEgp = 3200,
            pricePeriod = "month",
            isVerified = true,
            rating = 4.8,
            badgeText = "1 Spot Left",
            propertyType = "Single Bed",
            area = "Maadi",
            city = "Cairo",
            governorate = "Cairo",
            university = "Cairo University",
            distanceText = "Maadi, Cairo • 4 min to Maadi Metro",
            bedroomsCount = 3,
            bedsCount = 3,
            bathroomsCount = 2,
            capacity = 3,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "AC"),
            houseRules = listOf(
                "Quiet study focus",
                "No pets"
            ),
            landlord = sampleLandlord,
            isFavorite = true
        ),
        Property(
            id = "p4",
            title = "Mohandessin Student Flat",
            priceEgp = 2400,
            pricePeriod = "mo",
            isVerified = true,
            rating = 4.6,
            badgeText = "Available",
            propertyType = "Shared Bed",
            area = "Mohandessin",
            city = "Giza",
            governorate = "Giza",
            university = "Cairo University",
            distanceText = "Mohandessin, Giza • 15 min to Campus",
            bedroomsCount = 1,
            bedsCount = 2,
            bathroomsCount = 1,
            capacity = 2,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "Balcony"),
            landlord = sampleLandlord,
            isFavorite = false
        ),
        Property(
            id = "p5",
            title = "El Manial Riverside Apartment",
            priceEgp = 2800,
            pricePeriod = "mo",
            isVerified = true,
            rating = 4.9,
            badgeText = "Available",
            propertyType = "Shared Bed",
            area = "El Manial",
            city = "Cairo",
            governorate = "Cairo",
            university = "Cairo University",
            distanceText = "El Manial, Cairo • Near Medical Campus",
            bedroomsCount = 1,
            bedsCount = 2,
            bathroomsCount = 1,
            capacity = 2,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "AC"),
            landlord = sampleLandlord,
            isFavorite = false
        ),
        Property(
            id = "p6",
            title = "Giza Square Cozy Flat",
            priceEgp = 1950,
            pricePeriod = "mo",
            isVerified = true,
            rating = 4.5,
            badgeText = "Available",
            propertyType = "Shared Bed",
            area = "Giza Square",
            city = "Giza",
            governorate = "Giza",
            university = "Cairo University",
            distanceText = "Giza Square, Giza • 10 min to Campus",
            bedroomsCount = 3,
            bedsCount = 6,
            bathroomsCount = 2,
            capacity = 6,
            isFurnished = true,
            hasAc = false,
            hasWifi = true,
            amenities = listOf("Wi-Fi"),
            landlord = sampleLandlord,
            isFavorite = false
        )
    )

    val sampleBookings = listOf(
        Booking(
            id = "SK-8492",
            propertyId = "p1",
            propertyTitle = "Al-Jubeiha Residence",
            roomTypeDescription = "Single Bed · Shared 2BR",
            status = BookingStatus.APPROVED,
            moveInDate = "Sep 15, 2025",
            durationMonths = 9,
            canCallOrChat = true
        ),
        Booking(
            id = "SK-8510",
            propertyId = "p2",
            propertyTitle = "University Street Suites",
            roomTypeDescription = "Private Studio · Floor 3",
            status = BookingStatus.PENDING,
            moveInDate = "Oct 01, 2025",
            durationMonths = 6,
            canCallOrChat = false
        ),
        Booking(
            id = "SK-8304",
            propertyId = "p3",
            propertyTitle = "Khalda Garden Flats",
            roomTypeDescription = "Shared Bed · 3BR Apartment",
            status = BookingStatus.REJECTED,
            moveInDate = "Sep 01, 2025",
            durationMonths = 12,
            canCallOrChat = false
        )
    )

    val sampleRoommateGroups = listOf(
        RoommateGroup(
            id = "g1",
            title = "Dokki Engineering Students",
            priceEgp = 2200,
            university = "Cairo University",
            area = "Dokki",
            description = "Two 3rd-year Civil Eng students looking for two tidy roommates. 10-min walk to campus, quiet study focus.",
            currentMembers = 2,
            maxMembers = 4,
            badgeText = "Quiet Study",
            memberInitials = listOf("AK", "YM"),
            extraMembersCount = 2
        ),
        RoommateGroup(
            id = "g2",
            title = "Abbassia Med & Pharmacy Cr",
            priceEgp = 1950,
            university = "Ain Shams",
            area = "Abbassia",
            description = "Friendly medical & pharmacy students seeking 1 more female roommate. High-speed fiber Wi-Fi, near hospital.",
            currentMembers = 3,
            maxMembers = 4,
            badgeText = "1 Spot Left",
            memberInitials = listOf("NS", "LA", "MH"),
            extraMembersCount = 1
        ),
        RoommateGroup(
            id = "g3",
            title = "Mohandessin Grad Researche",
            priceEgp = 2800,
            university = "Cairo University",
            area = "Mohandessin",
            description = "Master's student looking for 2 calm, respectful roommates for a spacious 3-bedroom flat near campus.",
            currentMembers = 1,
            maxMembers = 3,
            badgeText = "Quiet Study",
            memberInitials = listOf("OK"),
            extraMembersCount = 2
        )
    )

    val sampleChats = listOf(
        ChatItem(
            id = "c1",
            name = "Ahmed El-Sayed • Own",
            lastMessage = "The lease agreement is ready for you to review.",
            timestamp = "10:42 AM",
            unreadCount = 2,
            isVerified = true,
            isOwner = true
        ),
        ChatItem(
            id = "c2",
            name = "Dokki Roommate Group",
            lastMessage = "Sara: I'm bringing a Nespresso machine!",
            timestamp = "9:15 AM",
            unreadCount = 5,
            isGroup = true
        ),
        ChatItem(
            id = "c3",
            name = "Nourhan Mahmoud • O",
            lastMessage = "You: Thank you! Can I visit the Maadi apartment on Thursday?",
            timestamp = "Yesterday",
            unreadCount = 0,
            isVerified = true,
            isOwner = true
        ),
        ChatItem(
            id = "c4",
            name = "Karim Hassan • Roommat",
            lastMessage = "Hey! Saw your profile, are you still looking for a room?",
            timestamp = "Yesterday",
            unreadCount = 1,
            isOnline = true
        ),
        ChatItem(
            id = "c5",
            name = "SAKANAK Support",
            lastMessage = "Welcome to SAKANAK! Let us know if you need help finding housing.",
            timestamp = "Tue",
            unreadCount = 0,
            isVerified = false
        )
    )

    val sampleChatMessages = mapOf(
        "c1" to listOf(
            ChatMessage("m1", "Ahmed El-Sayed", "Hello Omar, how are you?", "10:30 AM", isFromMe = false),
            ChatMessage("m2", "Me", "Hello Mr. Ahmed, doing great thanks!", "10:35 AM", isFromMe = true),
            ChatMessage("m3", "Ahmed El-Sayed", "The lease agreement is ready for you to review.", "10:42 AM", isFromMe = false)
        )
    )

    val sampleNotifications = listOf(
        NotificationItem(
            id = "n1",
            title = "Booking Request Approved",
            description = "Great news! Your request for Nile View Studio is approved. Owner contact unlocked.",
            timestamp = "2m ago",
            isRead = false,
            groupHeader = NotificationGroupHeader.TODAY,
            iconType = "booking_approved",
            actionText = "Contact Unlocked"
        ),
        NotificationItem(
            id = "n2",
            title = "New Roommate Group Invite",
            description = "Omar Khaled & 2 others invited you to join Cairo Univ. Engineering Flat.",
            timestamp = "1h ago",
            isRead = false,
            groupHeader = NotificationGroupHeader.TODAY,
            iconType = "group_invite",
            actionText = "View Invite"
        ),
        NotificationItem(
            id = "n3",
            title = "Price Drop in Dokki",
            description = "A saved 2-bedroom apartment near Dokki Metro dropped by 500 EGP/mo.",
            timestamp = "3h ago",
            isRead = true,
            groupHeader = NotificationGroupHeader.TODAY,
            iconType = "price_drop"
        ),
        NotificationItem(
            id = "n4",
            title = "Owner Replied to Your Message",
            description = "Ahmed Hassan: \"Yes, the sunny single room is available starting September...\"",
            timestamp = "5h ago",
            isRead = true,
            groupHeader = NotificationGroupHeader.TODAY,
            iconType = "message"
        )
    )

    val sampleProfile = StudentProfile()
}
