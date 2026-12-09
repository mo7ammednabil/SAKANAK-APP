package com.example.sakanak.feature.student

import com.example.sakanak.data.repository.StudentRepositoryImpl
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.feature.student.bookings.BookingsViewModel
import com.example.sakanak.feature.student.chats.ChatsViewModel
import com.example.sakanak.feature.student.community.CommunityViewModel
import com.example.sakanak.feature.student.explore.ExploreViewModel
import com.example.sakanak.feature.student.notifications.NotificationsViewModel
import com.example.sakanak.feature.student.propertydetails.PropertyDetailsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudentViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: StudentRepositoryImpl

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = StudentRepositoryImpl()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun communityViewModel_filtersGroupsAndCreatesGroup() = runTest {
        val vm = CommunityViewModel(repository)
        advanceUntilIdle()
        val initialCount = vm.uiState.value.groups.size
        assertTrue(initialCount > 0)

        vm.selectFilter("Ain Shams")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.groups.all { it.university.contains("Ain Shams", ignoreCase = true) })

        vm.selectFilter("All Groups")
        vm.createGroup("New Study Group", "Dokki", "Cairo University", "2500", "Quiet flat")
        advanceUntilIdle()
        assertEquals(initialCount + 1, vm.uiState.value.groups.size)
        assertNotNull(vm.uiState.value.actionMessage)
    }

    @Test
    fun chatsViewModel_handlesAiSupportMessages() = runTest {
        val vm = ChatsViewModel(repository)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.messages.isNotEmpty())

        vm.sendSuggestedQuestion("كيف يمكنني حجز غرفة عبر تطبيق سكنك؟")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.messages.any { it.isFromMe })
        assertTrue(vm.uiState.value.messages.any { !it.isFromMe && it.text.contains("طريقة الحجز") })
    }

    @Test
    fun notificationsViewModel_filtersByUnread() = runTest {
        val vm = NotificationsViewModel(repository)
        advanceUntilIdle()

        vm.selectFilter("Unread")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.notifications.all { !it.isRead })
    }

    @Test
    fun notificationsViewModel_deletesAndUndoesNotification() = runTest {
        val vm = NotificationsViewModel(repository)
        advanceUntilIdle()

        val itemToDelete = vm.uiState.value.notifications.first()
        val initialCount = vm.uiState.value.notifications.size

        vm.deleteNotification(itemToDelete)
        advanceUntilIdle()
        assertEquals(initialCount - 1, vm.uiState.value.notifications.size)
        assertTrue(vm.uiState.value.notifications.none { it.id == itemToDelete.id })

        vm.undoDeleteNotification()
        advanceUntilIdle()
        assertEquals(initialCount, vm.uiState.value.notifications.size)
        assertTrue(vm.uiState.value.notifications.any { it.id == itemToDelete.id })
    }

    @Test
    fun bookingsViewModel_filtersBySelectedTab() = runTest {
        val vm = BookingsViewModel(repository)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.bookings.all { it.status == BookingStatus.PENDING })

        vm.selectTab(1)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.bookings.all { it.status != BookingStatus.PENDING })
    }

    @Test
    fun exploreViewModel_syncsQuickFiltersOnApply() = runTest {
        val vm = ExploreViewModel(repository)
        advanceUntilIdle()

        vm.applyFilters(FilterOptions(area = "Dokki", maxPriceEgp = 4000, requiresAc = true, requiresWifi = true))
        advanceUntilIdle()

        assertEquals("Dokki", vm.uiState.value.selectedAreaFilter)
        assertEquals(4000, vm.uiState.value.selectedMaxPriceFilter)
        assertTrue(vm.uiState.value.requiresAcFilter)
        assertTrue(vm.uiState.value.requiresWifiFilter)
    }

    @Test
    fun propertyDetailsViewModel_preservesSelectedBedOnFavoriteToggle() = runTest {
        val vm = PropertyDetailsViewModel(repository, "p1")
        advanceUntilIdle()

        val secondAvailableBed = vm.uiState.value.property?.availableBeds?.last { !it.isOccupied }
        assertNotNull(secondAvailableBed)
        vm.selectBed(secondAvailableBed!!)

        vm.toggleFavorite()
        advanceUntilIdle()

        assertEquals(secondAvailableBed.id, vm.uiState.value.selectedBed?.id)
    }
}

