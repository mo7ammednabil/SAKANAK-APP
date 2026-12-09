package com.example.sakanak.domain.model

enum class BedStatus {
    AVAILABLE,
    PENDING,
    OCCUPIED
}

enum class OwnerPropertyStatus {
    ACTIVE,
    UNDER_REVIEW,
    INACTIVE
}

enum class BookingRequestStatus {
    PENDING,
    APPROVED,
    REJECTED
}

enum class TenantStatus {
    ACTIVE,
    PENDING_MOVE_IN,
    MOVED_OUT
}

data class TenantInfo(
    val id: String,
    val name: String,
    val avatarUrl: String? = null,
    val university: String,
    val major: String,
    val propertyId: String,
    val propertyTitle: String,
    val roomBedName: String,
    val moveInDate: String,
    val durationMonths: Int,
    val monthlyRentEgp: Int,
    val phone: String,
    val status: TenantStatus = TenantStatus.ACTIVE
)

data class OwnerBed(
    val id: String,
    val bedName: String,               // e.g. "Bed A", "Bed B", "Bed C", "Bed D"
    val roomName: String,              // e.g. "Room 1", "Room 2"
    val status: BedStatus,
    val priceEgp: Int,
    val tenant: TenantInfo? = null,
    val pendingStudentName: String? = null,
    val pendingStudentAvatarUrl: String? = null,
    val pendingStudentNote: String? = null, // e.g. "Awaiting Signature", "Move-in Sep 1"
    val moveInDate: String? = null
)

data class OwnerRoom(
    val id: String,
    val roomName: String,              // e.g. "Room 1", "Room 2"
    val bedCount: Int = 2,
    val roomType: String = "Master",   // e.g. "Master", "Balcony", "Standard"
    val beds: List<OwnerBed> = emptyList()
)

data class OwnerProperty(
    val id: String,
    val title: String,                 // e.g. "Dokki 2-Bedroom Apartment" / "Dokki Student Flat"
    val description: String = "",       // e.g. "Spacious 2BR apartment for students"
    val priceEgp: Int,                 // e.g. 4500
    val status: OwnerPropertyStatus = OwnerPropertyStatus.ACTIVE,
    val isVerified: Boolean = true,
    val address: String,               // e.g. "12 El-Tahrir St, Dokki"
    val area: String,                  // e.g. "Dokki"
    val city: String,                  // e.g. "Giza"
    val governorate: String = "Giza",
    val university: String = "Cairo University",
    val distanceText: String = "5 min walk",
    val bedroomsCount: Int = 2,
    val totalBeds: Int = 4,
    val bathroomsCount: Int = 1,
    val capacity: Int = 4,
    val isFurnished: Boolean = true,
    val hasAc: Boolean = true,
    val hasWifi: Boolean = true,
    val amenities: List<String> = listOf("Wi-Fi", "AC", "Washing Machine", "Desk", "Kitchen"),
    val houseRules: List<String> = listOf("No smoking inside", "Quiet hours after 11 PM"),
    val images: List<String> = emptyList(),
    val rooms: List<OwnerRoom> = emptyList(),
    val latitude: Double? = 30.0444,
    val longitude: Double? = 31.2357,
    val liveLocationAddress: String? = "30.0444° N, 31.2357° E • Dokki, Giza"
) {
    val occupiedBedsCount: Int
        get() = rooms.flatMap { it.beds }.count { it.status == BedStatus.OCCUPIED }

    val pendingBedsCount: Int
        get() = rooms.flatMap { it.beds }.count { it.status == BedStatus.PENDING }

    val availableBedsCount: Int
        get() = rooms.flatMap { it.beds }.count { it.status == BedStatus.AVAILABLE }

    val totalBedsCount: Int
        get() = rooms.flatMap { it.beds }.size.takeIf { it > 0 } ?: totalBeds
}

data class OwnerBookingRequest(
    val id: String,
    val studentId: String,
    val studentName: String,
    val studentAvatarUrl: String? = null,
    val university: String,            // e.g. "Cairo Univ"
    val major: String,                 // e.g. "Engineering"
    val propertyId: String,
    val propertyTitle: String,         // e.g. "Dokki 2BR"
    val roomName: String = "Room 1",
    val bedId: String = "bed_a",
    val bedName: String = "Bed A",
    val priceEgp: Int = 4500,
    val moveInDate: String = "Sep 1, 2025",
    val durationMonths: Int = 9,
    val timeAgo: String = "2h ago",
    val status: BookingRequestStatus = BookingRequestStatus.PENDING,
    val studentPhone: String? = null
)

data class OwnerDashboardStats(
    val totalListings: Int = 3,
    val totalBeds: Int = 9,
    val bedsOpen: Int = 5,
    val occupiedBeds: Int = 3,
    val pendingBeds: Int = 1,
    val monthlyRevenueEgp: Int = 16500,
    val occupancyPercentage: Int = 25,
    val pendingRequestsCount: Int = 3
)

data class OwnerActivityItem(
    val id: String,
    val title: String,
    val description: String,
    val timestamp: String,
    val type: String = "booking"
)

data class AddPropertyFormState(
    val title: String = "",
    val description: String = "",
    val propertyType: String = "Apartment", // "Apartment" or "Shared Room"
    val monthlyPriceEgp: String = "4500",
    val universityProximity: String = "Cairo University (5 min walk)",
    val areaDistrict: String = "Dokki, Giza",
    val address: String = "12 El-Tahrir St, Dokki",
    val governorate: String = "Giza",
    val city: String = "Giza",
    val bedroomsCount: Int = 2,
    val totalBedsCount: Int = 4,
    val bathroomsCount: Int = 1,
    val isFurnished: Boolean = true,
    val hasAc: Boolean = true,
    val hasWifi: Boolean = true,
    val amenities: List<String> = listOf("Wi-Fi", "AC", "Washing Machine", "Desk"),
    val houseRules: List<String> = listOf("No smoking", "Quiet hours after 11 PM"),
    val imageUrls: List<String> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val liveLocationAddress: String? = null,
    val isLocationServicesEnabled: Boolean = true,
    val currentStep: Int = 1
)
