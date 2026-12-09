package com.example.sakanak.data.mock

import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.NotificationGroupHeader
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

object MockOwnerData {

    val mockTenants = listOf(
        TenantInfo(
            id = "t1",
            name = "Omar Hassan",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
            university = "Cairo Univ",
            major = "Engineering",
            propertyId = "p1",
            propertyTitle = "Dokki 2-Bedroom Apartment",
            roomBedName = "Room 1 • Bed A",
            moveInDate = "Sep 1, 2025",
            durationMonths = 9,
            monthlyRentEgp = 4500,
            phone = "01098765432",
            status = TenantStatus.ACTIVE
        ),
        TenantInfo(
            id = "t2",
            name = "Karim Mahmoud",
            avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
            university = "Cairo Univ",
            major = "Computer Science",
            propertyId = "p2",
            propertyTitle = "Maadi Garden Studio",
            roomBedName = "Room 1 • Bed A",
            moveInDate = "Aug 15, 2025",
            durationMonths = 12,
            monthlyRentEgp = 6200,
            phone = "01112223344",
            status = TenantStatus.ACTIVE
        ),
        TenantInfo(
            id = "t3",
            name = "Nour El-Din",
            avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e",
            university = "Ain Shams",
            major = "Medicine",
            propertyId = "p3",
            propertyTitle = "Nasr City Twin Suite",
            roomBedName = "Room 1 • Bed A",
            moveInDate = "Jul 1, 2025",
            durationMonths = 10,
            monthlyRentEgp = 5800,
            phone = "01223334455",
            status = TenantStatus.ACTIVE
        )
    )

    val mockProperties = listOf(
        OwnerProperty(
            id = "p1",
            title = "Dokki Student Flat",
            description = "Spacious and fully furnished 2-bedroom student apartment in Dokki. Features high-speed fiber Wi-Fi, air conditioning, study desks, and full kitchen amenities.",
            priceEgp = 4500,
            status = OwnerPropertyStatus.ACTIVE,
            isVerified = true,
            address = "12 El-Tahrir St, Dokki",
            area = "Dokki",
            city = "Giza",
            governorate = "Giza",
            university = "Cairo University",
            distanceText = "5 min walk",
            bedroomsCount = 2,
            totalBeds = 4,
            bathroomsCount = 1,
            capacity = 4,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "AC", "Washing Machine", "Desk", "Kitchen"),
            images = listOf(
                "https://images.unsplash.com/photo-1522708323590-d24dbb6b0267",
                "https://images.unsplash.com/photo-1502672260266-1c1ef2d93688"
            ),
            rooms = listOf(
                OwnerRoom(
                    id = "r1",
                    roomName = "Room 1",
                    bedCount = 2,
                    roomType = "Master",
                    beds = listOf(
                        OwnerBed(
                            id = "bed_a",
                            bedName = "Bed A",
                            roomName = "Room 1",
                            status = BedStatus.OCCUPIED,
                            priceEgp = 4500,
                            tenant = mockTenants[0],
                            moveInDate = "Sep 1"
                        ),
                        OwnerBed(
                            id = "bed_b",
                            bedName = "Bed B",
                            roomName = "Room 1",
                            status = BedStatus.AVAILABLE,
                            priceEgp = 3200
                        )
                    )
                ),
                OwnerRoom(
                    id = "r2",
                    roomName = "Room 2",
                    bedCount = 2,
                    roomType = "Balcony",
                    beds = listOf(
                        OwnerBed(
                            id = "bed_c",
                            bedName = "Bed C",
                            roomName = "Room 2",
                            status = BedStatus.PENDING,
                            priceEgp = 4500,
                            pendingStudentName = "Pending Agreement",
                            pendingStudentNote = "Awaiting Signature"
                        ),
                        OwnerBed(
                            id = "bed_d",
                            bedName = "Bed D",
                            roomName = "Room 2",
                            status = BedStatus.AVAILABLE,
                            priceEgp = 3000
                        )
                    )
                )
            )
        ),
        OwnerProperty(
            id = "p2",
            title = "Maadi Garden Studio",
            priceEgp = 6200,
            status = OwnerPropertyStatus.ACTIVE,
            isVerified = true,
            address = "Road 9, Maadi, Cairo",
            area = "Maadi",
            city = "Cairo",
            governorate = "Cairo",
            university = "AUC / GUC",
            distanceText = "15 min drive",
            bedroomsCount = 1,
            totalBeds = 2,
            bathroomsCount = 1,
            capacity = 2,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "AC", "Balcony", "Garden View", "Elevator"),
            images = listOf(
                "https://images.unsplash.com/photo-1493809842364-78817add7ffb",
                "https://images.unsplash.com/photo-1560448204-e02f11c3d0e2"
            ),
            rooms = listOf(
                OwnerRoom(
                    id = "p2_r1",
                    roomName = "Room 1",
                    bedCount = 2,
                    roomType = "Studio",
                    beds = listOf(
                        OwnerBed(
                            id = "p2_bed_a",
                            bedName = "Bed A",
                            roomName = "Room 1",
                            status = BedStatus.OCCUPIED,
                            priceEgp = 6200,
                            tenant = mockTenants[1],
                            moveInDate = "Aug 15"
                        ),
                        OwnerBed(
                            id = "p2_bed_b",
                            bedName = "Bed B",
                            roomName = "Room 1",
                            status = BedStatus.AVAILABLE,
                            priceEgp = 6200
                        )
                    )
                )
            )
        ),
        OwnerProperty(
            id = "p3",
            title = "Nasr City Twin Suite",
            priceEgp = 5800,
            status = OwnerPropertyStatus.UNDER_REVIEW,
            isVerified = false,
            address = "Abbas El Akkad, Nasr City",
            area = "Nasr City",
            city = "Cairo",
            governorate = "Cairo",
            university = "Ain Shams University",
            distanceText = "10 min walk",
            bedroomsCount = 2,
            totalBeds = 3,
            bathroomsCount = 1,
            capacity = 3,
            isFurnished = true,
            hasAc = true,
            hasWifi = true,
            amenities = listOf("Wi-Fi", "AC", "Washing Machine", "Kitchen"),
            images = listOf(
                "https://images.unsplash.com/photo-1554995207-c18c203602cb",
                "https://images.unsplash.com/photo-1505691938895-1758d7feb511"
            ),
            rooms = listOf(
                OwnerRoom(
                    id = "p3_r1",
                    roomName = "Room 1",
                    bedCount = 3,
                    roomType = "Suite",
                    beds = listOf(
                        OwnerBed(
                            id = "p3_bed_a",
                            bedName = "Bed A",
                            roomName = "Room 1",
                            status = BedStatus.OCCUPIED,
                            priceEgp = 5800,
                            tenant = mockTenants[2],
                            moveInDate = "Jul 1"
                        ),
                        OwnerBed(
                            id = "p3_bed_b",
                            bedName = "Bed B",
                            roomName = "Room 1",
                            status = BedStatus.AVAILABLE,
                            priceEgp = 5800
                        ),
                        OwnerBed(
                            id = "p3_bed_c",
                            bedName = "Bed C",
                            roomName = "Room 1",
                            status = BedStatus.AVAILABLE,
                            priceEgp = 5800
                        )
                    )
                )
            )
        )
    )

    val mockBookingRequests = listOf(
        OwnerBookingRequest(
            id = "req_1",
            studentId = "s_101",
            studentName = "Omar Hassan",
            studentAvatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
            university = "Cairo Univ",
            major = "Engineering",
            propertyId = "p1",
            propertyTitle = "Dokki 2BR",
            roomName = "Room 1",
            bedId = "bed_b",
            bedName = "Bed B",
            priceEgp = 3200,
            moveInDate = "Sep 1, 2025",
            durationMonths = 9,
            timeAgo = "2h ago",
            status = BookingRequestStatus.PENDING,
            studentPhone = "01098765432"
        ),
        OwnerBookingRequest(
            id = "req_2",
            studentId = "s_102",
            studentName = "Salma El-Sayed",
            studentAvatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9",
            university = "AUC",
            major = "Architecture",
            propertyId = "p2",
            propertyTitle = "Maadi Studio",
            roomName = "Room 1",
            bedId = "p2_bed_b",
            bedName = "Bed B",
            priceEgp = 6200,
            moveInDate = "Sep 15, 2025",
            durationMonths = 12,
            timeAgo = "5h ago",
            status = BookingRequestStatus.PENDING,
            studentPhone = "01155443322"
        ),
        OwnerBookingRequest(
            id = "req_3",
            studentId = "s_103",
            studentName = "Youssef Mansour",
            studentAvatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d",
            university = "Ain Shams",
            major = "Medicine",
            propertyId = "p3",
            propertyTitle = "Zamalek 3BR",
            roomName = "Room 1",
            bedId = "p3_bed_b",
            bedName = "Bed B",
            priceEgp = 5000,
            moveInDate = "Oct 1, 2025",
            durationMonths = 6,
            timeAgo = "1d ago",
            status = BookingRequestStatus.PENDING,
            studentPhone = "01277889900"
        ),
        OwnerBookingRequest(
            id = "req_4",
            studentId = "s_104",
            studentName = "Amr Khaled",
            studentAvatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e",
            university = "Cairo Univ",
            major = "Pharmacy",
            propertyId = "p1",
            propertyTitle = "Dokki 2BR",
            roomName = "Room 2",
            bedId = "bed_c",
            bedName = "Bed C",
            priceEgp = 4500,
            moveInDate = "Sep 10, 2025",
            durationMonths = 9,
            timeAgo = "2d ago",
            status = BookingRequestStatus.APPROVED,
            studentPhone = "01011223344"
        )
    )

    val mockActivities = listOf(
        OwnerActivityItem(
            id = "act_1",
            title = "New Booking Request",
            description = "Omar Hassan submitted a request for Dokki 2BR • Bed A",
            timestamp = "2 hours ago",
            type = "request"
        ),
        OwnerActivityItem(
            id = "act_2",
            title = "Request Approved",
            description = "You approved Amr Khaled's request for Dokki 2BR • Bed C",
            timestamp = "1 day ago",
            type = "approved"
        ),
        OwnerActivityItem(
            id = "act_3",
            title = "Tenant Move-In Confirmed",
            description = "Omar Hassan confirmed move-in for Bed A in Dokki Student Flat",
            timestamp = "3 days ago",
            type = "move_in"
        )
    )

    val mockOwnerNotifications = listOf(
        NotificationItem(
            id = "own_n1",
            title = "New Booking Request Received",
            description = "Omar Hassan submitted a booking request for Dokki 2BR (Bed A). Review details to accept or reject.",
            timestamp = "2h ago",
            isRead = false,
            groupHeader = NotificationGroupHeader.TODAY,
            iconType = "booking_approved",
            actionText = "Review Request"
        ),
        NotificationItem(
            id = "own_n2",
            title = "Rental Agreement Pending",
            description = "Bed C in Dokki 2-Bedroom Apartment is awaiting rental agreement confirmation.",
            timestamp = "5h ago",
            isRead = false,
            groupHeader = NotificationGroupHeader.TODAY,
            iconType = "verified",
            actionText = "Confirm Agreement"
        ),
        NotificationItem(
            id = "own_n3",
            title = "Property Listing Under Review",
            description = "Nasr City Twin Suite is currently being verified by SAKANAK team.",
            timestamp = "1d ago",
            isRead = true,
            groupHeader = NotificationGroupHeader.EARLIER,
            iconType = "verified"
        )
    )

    val mockOwnerChats = listOf(
        ChatItem(
            id = "c_own_1",
            name = "Omar Hassan",
            lastMessage = "Hi Tarek, is Bed A in Dokki flat still available for Sep 1?",
            timestamp = "11:20 AM",
            unreadCount = 2,
            isVerified = false,
            isOnline = true,
            isOwner = false,
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb"
        ),
        ChatItem(
            id = "c_own_2",
            name = "Salma El-Sayed",
            lastMessage = "I have submitted a booking request for the Maadi Studio.",
            timestamp = "Yesterday",
            unreadCount = 0,
            isVerified = false,
            isOnline = false,
            avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9"
        )
    )

    val mockOwnerChatMessages = mapOf(
        "c_own_1" to listOf(
            ChatMessage("om1", "Omar Hassan", "Hi Tarek, is Bed A in Dokki flat still available for Sep 1?", "11:15 AM", isFromMe = false),
            ChatMessage("om2", "Me", "Hello Omar! Bed B is currently available in Room 1.", "11:18 AM", isFromMe = true),
            ChatMessage("om3", "Omar Hassan", "Great, I submitted a booking request for it!", "11:20 AM", isFromMe = false)
        ),
        "c_own_2" to listOf(
            ChatMessage("om4", "Salma El-Sayed", "I have submitted a booking request for the Maadi Studio.", "Yesterday", isFromMe = false)
        )
    )

    val mockStats = OwnerDashboardStats(
        totalListings = 3,
        totalBeds = 9,
        bedsOpen = 5,
        occupiedBeds = 3,
        pendingBeds = 1,
        monthlyRevenueEgp = 16500,
        occupancyPercentage = 25,
        pendingRequestsCount = 3
    )
}
