package com.example.sakanak.domain.model

data class AvailableBed(
    val id: String,
    val name: String,             // e.g. "Bed A • Room 1"
    val roomName: String,         // e.g. "Room 1"
    val priceEgp: Int,            // e.g. 1800
    val isOccupied: Boolean = false
)

data class LandlordInfo(
    val id: String,
    val name: String,             // e.g. "Tarek Mansour"
    val isVerified: Boolean = true,
    val responseRate: String = "98% response rate",
    val responseTime: String = "Replies within 1 hr",
    val phone: String = "01012345678",
    val avatarUrl: String? = null
)

data class Property(
    val id: String,
    val title: String,            // e.g. "Sunny 2BR near Cairo University"
    val description: String = "",  // e.g. "Fully furnished student flat near Cairo Univ"
    val priceEgp: Int,            // e.g. 3850
    val pricePeriod: String = "month",
    val isVerified: Boolean = true,
    val rating: Double = 4.8,
    val badgeText: String? = null, // e.g. "Available", "1 Spot Left", "2 Beds Open"
    val propertyType: String = "Entire Apt", // "Entire Apt", "Single Bed", "Private Room", "Shared Bed"
    val area: String,              // e.g. "Dokki"
    val city: String,              // e.g. "Giza"
    val governorate: String = "Giza",
    val university: String = "Cairo University",
    val distanceText: String,      // e.g. "6 min walk to Metro", "10 min from Cairo University"
    val bedroomsCount: Int = 2,
    val bedsCount: Int = 4,
    val bathroomsCount: Int = 1,
    val capacity: Int = 4,
    val isFurnished: Boolean = true,
    val hasAc: Boolean = true,
    val hasWifi: Boolean = true,
    val amenities: List<String> = listOf("Wi-Fi", "AC", "Washing Machine", "Desk"),
    val houseRules: List<String> = listOf(
        "No smoking inside the apartment",
        "Quiet hours after 11:00 PM for study focus",
        "Valid university ID required at check-in",
        "No pets allowed"
    ),
    val images: List<String> = emptyList(),
    val availableBeds: List<AvailableBed> = emptyList(),
    val landlord: LandlordInfo? = null,
    val isFavorite: Boolean = false,
    val latitude: Double? = 30.0378,
    val longitude: Double? = 31.2117,
    val liveLocationAddress: String? = "30.0378° N, 31.2117° E • Dokki, Giza"
)
