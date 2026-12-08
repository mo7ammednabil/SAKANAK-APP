package com.example.sakanak.feature.owner

import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.feature.owner.addproperty.AddPropertyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
class AddPropertyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OwnerRepositoryImpl
    private lateinit var viewModel: AddPropertyViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = OwnerRepositoryImpl()
        viewModel = AddPropertyViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun updateTitle_enforcesTitleLengthLimit() {
        val longTitle = "A".repeat(70)
        viewModel.updateTitle(longTitle)
        assertEquals("", viewModel.uiState.value.formState.title)

        val validTitle = "Sunny Dokki Flat"
        viewModel.updateTitle(validTitle)
        assertEquals(validTitle, viewModel.uiState.value.formState.title)
    }

    @Test
    fun updatePropertyType_updatesFormState() {
        viewModel.updatePropertyType("Shared Room")
        assertEquals("Shared Room", viewModel.uiState.value.formState.propertyType)
    }

    @Test
    fun submitProperty_validatesEmptyTitle() = runTest {
        viewModel.submitProperty()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun submitProperty_submitsSuccessfullyWithValidData() = runTest {
        viewModel.updateTitle("New Dokki Flat")
        viewModel.updatePrice("4800")
        viewModel.submitProperty()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertNotNull(viewModel.uiState.value.createdPropertyId)
    }
}
