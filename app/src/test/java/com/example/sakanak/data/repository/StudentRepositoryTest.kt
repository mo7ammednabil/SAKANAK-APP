package com.example.sakanak.data.repository

import com.example.sakanak.domain.model.FilterOptions
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StudentRepositoryTest {

    private lateinit var repository: StudentRepositoryImpl

    @Before
    fun setUp() {
        repository = StudentRepositoryImpl()
    }

    @Test
    fun getProperties_returnsDefaultMockProperties() = runTest {
        val properties = repository.getProperties().first()
        assertTrue(properties.isNotEmpty())
    }

    @Test
    fun getPropertyById_returnsCorrectProperty() = runTest {
        val property = repository.getPropertyById("p1").first()
        assertNotNull(property)
        assertEquals("p1", property?.id)
        assertEquals("Dokki Student Flat", property?.title)
    }

    @Test
    fun searchAndFilterProperties_filtersByAreaQuery() = runTest {
        val filtered = repository.searchAndFilterProperties("Dokki", FilterOptions()).first()
        assertTrue(filtered.all { it.area.contains("Dokki", ignoreCase = true) || it.title.contains("Dokki", ignoreCase = true) })
    }

    @Test
    fun searchAndFilterProperties_appliesMaxPriceFilter() = runTest {
        val maxPrice = 3000
        val filtered = repository.searchAndFilterProperties("", FilterOptions(maxPriceEgp = maxPrice)).first()
        assertTrue(filtered.all { it.priceEgp <= maxPrice })
    }

    @Test
    fun searchAndFilterProperties_appliesAndLogicAmenitiesFilter() = runTest {
        val filter = FilterOptions(selectedAmenities = setOf("Wi-Fi", "AC"))
        val filtered = repository.searchAndFilterProperties("", filter).first()
        assertTrue(filtered.all { it.amenities.containsAll(setOf("Wi-Fi", "AC")) })
    }

    @Test
    fun toggleFavorite_updatesFavoriteState() = runTest {
        val propertyBefore = repository.getPropertyById("p2").first()
        val initialFavoriteState = propertyBefore?.isFavorite ?: false

        repository.toggleFavorite("p2")

        val propertyAfter = repository.getPropertyById("p2").first()
        assertEquals(!initialFavoriteState, propertyAfter?.isFavorite)
    }

    @Test
    fun markAllNotificationsAsRead_setsAllIsReadToTrue() = runTest {
        repository.markAllNotificationsAsRead()
        val notifications = repository.getNotifications().first()
        assertTrue(notifications.all { it.isRead })
    }

    @Test
    fun markNotificationAsRead_updatesSingleNotification() = runTest {
        repository.markNotificationAsRead("n1")
        val notifications = repository.getNotifications().first()
        val n1 = notifications.find { it.id == "n1" }
        assertTrue(n1?.isRead == true)
    }

    @Test
    fun deleteAndRestoreNotification_removesAndRestoresNotification() = runTest {
        val initialList = repository.getNotifications().first()
        val targetItem = initialList.first()

        repository.deleteNotification(targetItem.id)
        val afterDelete = repository.getNotifications().first()
        assertTrue(afterDelete.none { it.id == targetItem.id })

        repository.restoreNotification(targetItem, 0)
        val afterRestore = repository.getNotifications().first()
        assertTrue(afterRestore.any { it.id == targetItem.id })
    }
}
