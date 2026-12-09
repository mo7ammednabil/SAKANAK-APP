package com.example.sakanak.domain.model

data class StudentProfile(
    val name: String = "Omar Hassan",
    val email: String = "omar.hassan@eng.cu.edu.eg",
    val phone: String = "01098765432",
    val city: String = "Cairo",
    val university: String = "Cairo University",
    val faculty: String = "Engineering",
    val avatarUrl: String? = null,
    val activeLeasesCount: Int = 1,
    val activeLeaseLocation: String = "Dokki, Giza",
    val savedCount: Int = 7,
    val tenantScore: Double = 4.9,
    val isLanguageEnglish: Boolean = true
)
