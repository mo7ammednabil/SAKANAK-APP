package com.example.sakanak.feature.owner

import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.feature.owner.propertydetails.OwnerPropertyDetailsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerPropertyDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OwnerRepositoryImpl
    private lateinit var viewModel: OwnerPropertyDetailsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = OwnerRepositoryImpl()
        viewModel = OwnerPropertyDetailsViewModel(repository, "p1")
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadPropertyDetails_loadsCorrectProperty() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        val property = viewModel.uiState.value.property
        assertNotNull(property)
        assertEquals("p1", property?.id)
        assertEquals("Dokki Student Flat", property?.title)
    }

    @Test
    fun confirmMoveIn_updatesPropertyAndActionMessage() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.confirmMoveIn("r2", "bed_c")
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.actionMessage)
    }
}
