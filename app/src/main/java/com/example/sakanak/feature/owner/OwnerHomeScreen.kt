package com.example.sakanak.feature.owner

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sakanak.core.di.OwnerViewModelFactory
import com.example.sakanak.domain.repository.OwnerRepository
import com.example.sakanak.feature.owner.addproperty.AddPropertyScreen
import com.example.sakanak.feature.owner.addproperty.AddPropertyViewModel
import com.example.sakanak.feature.owner.bookingrequests.OwnerRequestsScreen
import com.example.sakanak.feature.owner.bookingrequests.OwnerRequestsViewModel
import com.example.sakanak.feature.owner.chats.OwnerChatDetailScreen
import com.example.sakanak.feature.owner.chats.OwnerChatsScreen
import com.example.sakanak.feature.owner.chats.OwnerChatsViewModel
import com.example.sakanak.feature.owner.dashboard.OwnerDashboardScreen
import com.example.sakanak.feature.owner.dashboard.OwnerDashboardViewModel
import com.example.sakanak.feature.owner.editproperty.EditPropertyScreen
import com.example.sakanak.feature.owner.editproperty.EditPropertyViewModel
import com.example.sakanak.feature.owner.notifications.OwnerNotificationsScreen
import com.example.sakanak.feature.owner.notifications.OwnerNotificationsViewModel
import com.example.sakanak.feature.owner.profile.OwnerProfileScreen
import com.example.sakanak.feature.owner.profile.OwnerProfileViewModel
import com.example.sakanak.feature.owner.properties.OwnerPropertiesScreen
import com.example.sakanak.feature.owner.properties.OwnerPropertiesViewModel
import com.example.sakanak.feature.owner.propertydetails.OwnerPropertyDetailsScreen
import com.example.sakanak.feature.owner.propertydetails.OwnerPropertyDetailsViewModel
import com.example.sakanak.feature.owner.tenants.OwnerTenantsScreen
import com.example.sakanak.feature.owner.tenants.OwnerTenantsViewModel
import com.example.sakanak.ui.components.OwnerTab

sealed interface OwnerSubDestination {
    data object TabView : OwnerSubDestination
    data class PropertyDetails(val propertyId: String) : OwnerSubDestination
    data class EditProperty(val propertyId: String) : OwnerSubDestination
    data object AddProperty : OwnerSubDestination
    data object Tenants : OwnerSubDestination
    data object Notifications : OwnerSubDestination
    data class ChatDetail(val chatId: String) : OwnerSubDestination
}

@Composable
fun OwnerHomeScreen(
    ownerRepository: OwnerRepository,
    onNavigateToStudentHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(OwnerTab.DASHBOARD) }
    var currentSubDestination by remember { mutableStateOf<OwnerSubDestination>(OwnerSubDestination.TabView) }

    val factory = remember(ownerRepository) { OwnerViewModelFactory(ownerRepository) }

    BackHandler(enabled = currentSubDestination != OwnerSubDestination.TabView) {
        currentSubDestination = OwnerSubDestination.TabView
    }

    when (val sub = currentSubDestination) {
        OwnerSubDestination.TabView -> {
            when (selectedTab) {
                OwnerTab.DASHBOARD -> {
                    val dashboardVm: OwnerDashboardViewModel = viewModel(factory = factory)
                    OwnerDashboardScreen(
                        viewModel = dashboardVm,
                        onNavigateToTab = { selectedTab = it },
                        onNavigateToAddProperty = { currentSubDestination = OwnerSubDestination.AddProperty },
                        onNavigateToPropertyDetails = { id -> currentSubDestination = OwnerSubDestination.PropertyDetails(id) },
                        onNavigateToNotifications = { currentSubDestination = OwnerSubDestination.Notifications },
                        onNavigateToProfile = { selectedTab = OwnerTab.PROFILE },
                        modifier = modifier
                    )
                }

                OwnerTab.PROPERTIES -> {
                    val propertiesVm: OwnerPropertiesViewModel = viewModel(factory = factory)
                    OwnerPropertiesScreen(
                        viewModel = propertiesVm,
                        onNavigateToTab = { selectedTab = it },
                        onNavigateToAddProperty = { currentSubDestination = OwnerSubDestination.AddProperty },
                        onNavigateToOccupancy = { id -> currentSubDestination = OwnerSubDestination.PropertyDetails(id) },
                        onNavigateToEdit = { id -> currentSubDestination = OwnerSubDestination.EditProperty(id) },
                        onNavigateToNotifications = { currentSubDestination = OwnerSubDestination.Notifications },
                        onNavigateToProfile = { selectedTab = OwnerTab.PROFILE },
                        modifier = modifier
                    )
                }

                OwnerTab.REQUESTS -> {
                    val requestsVm: OwnerRequestsViewModel = viewModel(factory = factory)
                    OwnerRequestsScreen(
                        viewModel = requestsVm,
                        onNavigateToTab = { selectedTab = it },
                        onNavigateToNotifications = { currentSubDestination = OwnerSubDestination.Notifications },
                        onNavigateToProfile = { selectedTab = OwnerTab.PROFILE },
                        modifier = modifier
                    )
                }

                OwnerTab.CHATS -> {
                    val chatsVm: OwnerChatsViewModel = viewModel(factory = factory)
                    OwnerChatsScreen(
                        viewModel = chatsVm,
                        onNavigateToTab = { selectedTab = it },
                        onNavigateToChatDetail = { id -> currentSubDestination = OwnerSubDestination.ChatDetail(id) },
                        onNavigateToNotifications = { currentSubDestination = OwnerSubDestination.Notifications },
                        onNavigateToProfile = { selectedTab = OwnerTab.PROFILE },
                        modifier = modifier
                    )
                }

                OwnerTab.PROFILE -> {
                    val profileVm: OwnerProfileViewModel = viewModel(factory = factory)
                    OwnerProfileScreen(
                        viewModel = profileVm,
                        onNavigateToTab = { selectedTab = it },
                        onNavigateToNotifications = { currentSubDestination = OwnerSubDestination.Notifications },
                        onNavigateToTenants = { currentSubDestination = OwnerSubDestination.Tenants },
                        onSwitchToStudentView = onNavigateToStudentHome,
                        onLogout = onNavigateToLogin,
                        modifier = modifier
                    )
                }
            }
        }

        is OwnerSubDestination.PropertyDetails -> {
            val detailsFactory = remember(ownerRepository, sub.propertyId) {
                OwnerViewModelFactory(ownerRepository, propertyId = sub.propertyId)
            }
            val detailsVm: OwnerPropertyDetailsViewModel = viewModel(
                key = "owner_property_details_${sub.propertyId}",
                factory = detailsFactory
            )
            OwnerPropertyDetailsScreen(
                viewModel = detailsVm,
                onNavigateBack = { currentSubDestination = OwnerSubDestination.TabView },
                onNavigateToProfile = { selectedTab = OwnerTab.PROFILE; currentSubDestination = OwnerSubDestination.TabView },
                modifier = modifier
            )
        }

        is OwnerSubDestination.EditProperty -> {
            val editFactory = remember(ownerRepository, sub.propertyId) {
                OwnerViewModelFactory(ownerRepository, propertyId = sub.propertyId)
            }
            val editVm: EditPropertyViewModel = viewModel(
                key = "owner_edit_property_${sub.propertyId}",
                factory = editFactory
            )
            EditPropertyScreen(
                viewModel = editVm,
                onNavigateBack = { currentSubDestination = OwnerSubDestination.TabView },
                onNavigateToProfile = { selectedTab = OwnerTab.PROFILE; currentSubDestination = OwnerSubDestination.TabView },
                onSuccess = { currentSubDestination = OwnerSubDestination.TabView },
                modifier = modifier
            )
        }

        OwnerSubDestination.AddProperty -> {
            val addVm: AddPropertyViewModel = viewModel(factory = factory)
            AddPropertyScreen(
                viewModel = addVm,
                onNavigateBack = { currentSubDestination = OwnerSubDestination.TabView },
                onNavigateToProfile = { selectedTab = OwnerTab.PROFILE; currentSubDestination = OwnerSubDestination.TabView },
                onSuccess = { createdId ->
                    currentSubDestination = OwnerSubDestination.PropertyDetails(createdId)
                },
                modifier = modifier
            )
        }

        OwnerSubDestination.Tenants -> {
            val tenantsVm: OwnerTenantsViewModel = viewModel(factory = factory)
            OwnerTenantsScreen(
                viewModel = tenantsVm,
                onNavigateBack = { currentSubDestination = OwnerSubDestination.TabView },
                onNavigateToProfile = { selectedTab = OwnerTab.PROFILE; currentSubDestination = OwnerSubDestination.TabView },
                modifier = modifier
            )
        }

        OwnerSubDestination.Notifications -> {
            val notificationsVm: OwnerNotificationsViewModel = viewModel(factory = factory)
            OwnerNotificationsScreen(
                viewModel = notificationsVm,
                onNavigateBack = { currentSubDestination = OwnerSubDestination.TabView },
                onNavigateToProfile = { selectedTab = OwnerTab.PROFILE; currentSubDestination = OwnerSubDestination.TabView },
                modifier = modifier
            )
        }

        is OwnerSubDestination.ChatDetail -> {
            val chatsVm: OwnerChatsViewModel = viewModel(factory = factory)
            OwnerChatDetailScreen(
                chatId = sub.chatId,
                viewModel = chatsVm,
                onNavigateBack = { currentSubDestination = OwnerSubDestination.TabView },
                modifier = modifier
            )
        }
    }
}
