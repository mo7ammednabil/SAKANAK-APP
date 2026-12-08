package com.example.sakanak.data.repository

import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.BookingRequestStatus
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
}
