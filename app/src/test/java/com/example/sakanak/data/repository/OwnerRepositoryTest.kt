package com.example.sakanak.data.repository

import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.TenantStatus
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OwnerRepositoryTest {

    private lateinit var repository: OwnerRepositoryImpl

    @Before
    fun setUp() {
        repository = OwnerRepositoryImpl()
    }

    @Test
    fun getOwnerProperties_returnsDefaultMockProperties() = runTest {
        val properties = repository.getOwnerProperties().first()
        assertTrue(properties.isNotEmpty())
        assertEquals(3, properties.size)
    }

    @Test
    fun getDashboardStats_calculatesStatsCorrectly() = runTest {
        val stats = repository.getDashboardStats().first()
        assertEquals(3, stats.totalListings)
        assertTrue(stats.totalBeds > 0)
    }

    @Test
    fun approveBookingRequest_updatesStatusAndBedPendingState() = runTest {
        val requestsBefore = repository.getBookingRequests().first()
        val pendingReq = requestsBefore.first { it.status == BookingRequestStatus.PENDING }

        val result = repository.approveBookingRequest(pendingReq.id)
        assertTrue(result.isSuccess)

        val requestsAfter = repository.getBookingRequests().first()
        val updatedReq = requestsAfter.find { it.id == pendingReq.id }
        assertEquals(BookingRequestStatus.APPROVED, updatedReq?.status)

        val prop = repository.getPropertyDetails(pendingReq.propertyId).first()
        assertNotNull(prop)
        val bed = prop?.rooms?.flatMap { it.beds }?.find { it.id == pendingReq.bedId }
        assertEquals(BedStatus.PENDING, bed?.status)
    }

    @Test
    fun rejectBookingRequest_updatesStatusToRejected() = runTest {
        val requestsBefore = repository.getBookingRequests().first()
        val pendingReq = requestsBefore.first { it.status == BookingRequestStatus.PENDING }

        val result = repository.rejectBookingRequest(pendingReq.id)
        assertTrue(result.isSuccess)

        val requestsAfter = repository.getBookingRequests().first()
        val updatedReq = requestsAfter.find { it.id == pendingReq.id }
        assertEquals(BookingRequestStatus.REJECTED, updatedReq?.status)
    }

    @Test
    fun confirmRentalAgreementAndMoveIn_assignsTenantAndUpdatesOccupancy() = runTest {
        val prop = repository.getPropertyDetails("p1").first()
        val pendingBed = prop?.rooms?.flatMap { it.beds }?.first { it.status == BedStatus.PENDING }
        assertNotNull(pendingBed)

        val result = repository.confirmRentalAgreementAndMoveIn("p1", "Room 2", pendingBed!!.id)
        assertTrue(result.isSuccess)

        val updatedProp = repository.getPropertyDetails("p1").first()
        val updatedBed = updatedProp?.rooms?.flatMap { it.beds }?.find { it.id == pendingBed.id }
        assertEquals(BedStatus.OCCUPIED, updatedBed?.status)
        assertNotNull(updatedBed?.tenant)
    }

    @Test
    fun confirmRentalAgreementAndMoveIn_preventsDoubleBedAssignment() = runTest {
        val prop = repository.getPropertyDetails("p1").first()
        val occupiedBed = prop?.rooms?.flatMap { it.beds }?.first { it.status == BedStatus.OCCUPIED }
        assertNotNull(occupiedBed)

        val result = repository.confirmRentalAgreementAndMoveIn("p1", "Room 1", occupiedBed!!.id)
        assertTrue(result.isFailure)
    }

    @Test
    fun confirmMoveOut_freesOccupiedBedToAvailable() = runTest {
        val prop = repository.getPropertyDetails("p1").first()
        val occupiedBed = prop?.rooms?.flatMap { it.beds }?.first { it.status == BedStatus.OCCUPIED }
        assertNotNull(occupiedBed)

        val result = repository.confirmMoveOut("p1", "Room 1", occupiedBed!!.id)
        assertTrue(result.isSuccess)

        val updatedProp = repository.getPropertyDetails("p1").first()
        val updatedBed = updatedProp?.rooms?.flatMap { it.beds }?.find { it.id == occupiedBed.id }
        assertEquals(BedStatus.AVAILABLE, updatedBed?.status)
    }

    @Test
    fun addProperty_createsNewPropertyAndUpdatesList() = runTest {
        val formState = AddPropertyFormState(
            title = "New Sunset Apartment",
            propertyType = "Apartment",
            monthlyPriceEgp = "5200",
            universityProximity = "Cairo University",
            areaDistrict = "Dokki, Giza"
        )

        val result = repository.addProperty(formState)
        assertTrue(result.isSuccess)

        val newId = result.getOrNull()
        assertNotNull(newId)

        val properties = repository.getOwnerProperties().first()
        assertEquals(4, properties.size)
        val addedProp = properties.find { it.id == newId }
        assertNotNull(addedProp)
        assertEquals("New Sunset Apartment", addedProp?.title)
    }

    @Test
    fun approveBookingRequest_failsWhenTargetBedIsAlreadyPendingOrOccupied() = runTest {
        // Approve req_1 for p1 / bed_b -> bed_b becomes PENDING
        val firstResult = repository.approveBookingRequest("req_1")
        assertTrue(firstResult.isSuccess)

        // Confirm move-in -> bed_b becomes OCCUPIED
        val moveInResult = repository.confirmRentalAgreementAndMoveIn("p1", "r1", "bed_b")
        assertTrue(moveInResult.isSuccess)

        // Attempt to approve an already-approved or occupied bed request fails
        val secondResult = repository.approveBookingRequest("req_1")
        assertTrue(secondResult.isFailure)
    }

    @Test
    fun confirmRentalAgreementAndMoveIn_failsOnAvailableBed() = runTest {
        val prop = repository.getPropertyDetails("p1").first()
        val availableBed = prop?.rooms?.flatMap { it.beds }?.first { it.status == BedStatus.AVAILABLE }
        assertNotNull(availableBed)

        val result = repository.confirmRentalAgreementAndMoveIn("p1", "r1", availableBed!!.id)
        assertTrue(result.isFailure)
    }

    @Test
    fun confirmRentalAgreementAndMoveIn_failsOnInvalidRoomIdWithoutFallback() = runTest {
        // bed_c is PENDING in r2, but passing wrong roomId "r1" must fail strictly
        val result = repository.confirmRentalAgreementAndMoveIn("p1", "r1", "bed_c")
        assertTrue(result.isFailure)
    }

    @Test
    fun confirmMoveOut_updatesTenantStatusToMovedOut() = runTest {
        val prop = repository.getPropertyDetails("p1").first()
        val occupiedBed = prop?.rooms?.flatMap { it.beds }?.first { it.status == BedStatus.OCCUPIED }
        assertNotNull(occupiedBed)
        val tenantId = occupiedBed?.tenant?.id
        assertNotNull(tenantId)

        val result = repository.confirmMoveOut("p1", "r1", occupiedBed!!.id)
        assertTrue(result.isSuccess)

        val tenants = repository.getTenants().first()
        val updatedTenant = tenants.find { it.id == tenantId }
        assertEquals(TenantStatus.MOVED_OUT, updatedTenant?.status)
    }

    @Test
    fun rejectBookingRequest_synchronizesDashboardPendingRequestsCount() = runTest {
        val statsBefore = repository.getDashboardStats().first()
        val pendingReq = repository.getBookingRequests().first().first { it.status == BookingRequestStatus.PENDING }

        val result = repository.rejectBookingRequest(pendingReq.id)
        assertTrue(result.isSuccess)

        val statsAfter = repository.getDashboardStats().first()
        assertEquals(statsBefore.pendingRequestsCount - 1, statsAfter.pendingRequestsCount)
    }

    @Test
    fun concurrentApproveBookingRequest_preventsDuplicateBedAssignment() = runTest {
        val results = listOf(
            async { repository.approveBookingRequest("req_1") },
            async { repository.approveBookingRequest("req_1") }
        ).awaitAll()

        assertEquals(1, results.count { it.isSuccess })
        assertEquals(1, results.count { it.isFailure })
    }

    @Test
    fun addProperty_generatesDynamicRoomsAndBedsFromInput() = runTest {
        val formState = AddPropertyFormState(
            title = "3BR Zamalek Flat",
            monthlyPriceEgp = "6000",
            universityProximity = "Cairo University",
            areaDistrict = "Zamalek, Cairo",
            address = "10 Brazil St",
            bedroomsCount = 3,
            totalBedsCount = 5,
            bathroomsCount = 2
        )

        val result = repository.addProperty(formState)
        assertTrue(result.isSuccess)

        val addedProp = repository.getPropertyDetails(result.getOrThrow()).first()
        assertNotNull(addedProp)
        assertEquals(3, addedProp?.rooms?.size)
        assertEquals(5, addedProp?.totalBedsCount)
        assertEquals(5, addedProp?.availableBedsCount)
    }

    @Test
    fun addProperty_rejectsIncompleteProperty() = runTest {
        val invalidForm = AddPropertyFormState(title = "", monthlyPriceEgp = "0")
        val result = repository.addProperty(invalidForm)
        assertTrue(result.isFailure)
    }

    @Test
    fun deleteAndRestoreOwnerNotification_removesAndRestoresNotification() = runTest {
        val initialList = repository.getOwnerNotifications().first()
        val targetItem = initialList.first()

        repository.deleteNotification(targetItem.id)
        val afterDelete = repository.getOwnerNotifications().first()
        assertTrue(afterDelete.none { it.id == targetItem.id })

        repository.restoreNotification(targetItem, 0)
        val afterRestore = repository.getOwnerNotifications().first()
        assertTrue(afterRestore.any { it.id == targetItem.id })
    }
}
