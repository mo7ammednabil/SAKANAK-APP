package com.example.sakanak.data.repository

import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StudentRepositoryTest {

    private lateinit var repository: StudentRepositoryImpl

    @Before
    fun setUp() {
        repository = StudentRepositoryImpl(remoteDataSource = null)
    }

    @Test
    fun getProperties_withoutBackend_returnsEmptyList() = runTest {
        val properties = repository.getProperties().first()
        assertTrue(properties.isEmpty())
    }

    @Test
    fun getPropertyById_returnsNullWhenPropertyDoesNotExist() = runTest {
        assertNull(repository.getPropertyById("missing").first())
    }

    @Test
    fun searchAndFilterProperties_withoutBackend_returnsEmptyList() = runTest {
        val filtered = repository.searchAndFilterProperties("Dokki", FilterOptions()).first()
        assertTrue(filtered.isEmpty())
    }

    @Test
    fun searchAndFilterProperties_withMaxPrice_returnsEmptyList() = runTest {
        val filtered = repository.searchAndFilterProperties("", FilterOptions(maxPriceEgp = 3000)).first()
        assertTrue(filtered.isEmpty())
    }

    @Test
    fun searchAndFilterProperties_withAmenities_returnsEmptyList() = runTest {
        val filter = FilterOptions(selectedAmenities = setOf("Wi-Fi", "AC"))
        val filtered = repository.searchAndFilterProperties("", filter).first()
        assertTrue(filtered.isEmpty())
    }

    @Test
    fun toggleFavorite_onUnknownProperty_keepsFavoritesEmpty() = runTest {
        repository.toggleFavorite("missing")
        assertTrue(repository.getSavedFavorites().first().isEmpty())
    }

    @Test
    fun markAllNotificationsAsRead_leavesEmptyInboxRead() = runTest {
        repository.markAllNotificationsAsRead()
        val notifications = repository.getNotifications().first()
        assertTrue(notifications.all { it.isRead })
    }

    @Test
    fun markNotificationAsRead_updatesRestoredNotification() = runTest {
        val notification = NotificationItem("n1", "Title", "Body", "now", false)
        repository.restoreNotification(notification, 0)

        repository.markNotificationAsRead("n1")

        val stored = repository.getNotifications().first().single { it.id == "n1" }
        assertTrue(stored.isRead)
    }

    @Test
    fun deleteAndRestoreNotification_removesAndRestoresNotification() = runTest {
        val notification = NotificationItem("n1", "Title", "Body", "now", false)
        repository.restoreNotification(notification, 0)

        repository.deleteNotification(notification.id)
        val afterDelete = repository.getNotifications().first()
        assertTrue(afterDelete.none { it.id == notification.id })

        repository.restoreNotification(notification, 0)
        val afterRestore = repository.getNotifications().first()
        assertTrue(afterRestore.any { it.id == notification.id })
    }
}
