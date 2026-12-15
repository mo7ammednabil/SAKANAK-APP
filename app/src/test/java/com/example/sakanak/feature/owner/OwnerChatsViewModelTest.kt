package com.example.sakanak.feature.owner

import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.feature.owner.chats.OwnerChatsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerChatsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OwnerRepositoryImpl
    private lateinit var viewModel: OwnerChatsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = OwnerRepositoryImpl(remoteDataSource = null)
        viewModel = OwnerChatsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadChatDetail_withUnknownChat_leavesNoActiveChat() = runTest {
        viewModel.loadChatDetail("c_own_1")
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.activeChat)
        assertTrue(viewModel.uiState.value.chats.isEmpty())
    }

    @Test
    fun sendMessage_setsBackendNoticeWithoutFakingDelivery() = runTest {
        viewModel.onMessageInputChange("Hello Omar")
        viewModel.sendMessage()

        assertNotNull(viewModel.uiState.value.backendNotice)
    }
}

