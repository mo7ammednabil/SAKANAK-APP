package com.example.sakanak.feature.student.community

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CommunityViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow("All Groups")
    private val _uiState = MutableStateFlow(CommunityUiState())
    val uiState: StateFlow<CommunityUiState> = _uiState.asStateFlow()

    init {
        loadGroups()
    }

    private fun loadGroups() {
        viewModelScope.launch {
            combine(
                studentRepository.getRoommateGroups(),
                _searchQuery,
                _selectedFilter
            ) { list, query, filter ->
                list.filter { group ->
                    val matchesFilter = filter == "All Groups" ||
                        group.university.contains(filter, ignoreCase = true)
                    val matchesQuery = query.isBlank() ||
                        group.title.contains(query, ignoreCase = true) ||
                        group.area.contains(query, ignoreCase = true) ||
                        group.university.contains(query, ignoreCase = true) ||
                        group.description.contains(query, ignoreCase = true)
                    matchesFilter && matchesQuery
                }
            }.collect { filtered ->
                _uiState.update {
                    it.copy(
                        groups = filtered,
                        searchQuery = _searchQuery.value,
                        selectedFilter = _selectedFilter.value
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun selectFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun toggleCreateDialog(visible: Boolean) {
        _uiState.update { it.copy(isCreateDialogVisible = visible, errorMessage = null) }
    }

    fun createGroup(title: String, area: String, university: String, priceText: String, description: String) {
        val price = priceText.toIntOrNull() ?: 0
        viewModelScope.launch {
            val result = studentRepository.createRoommateGroup(
                title = title,
                area = area,
                university = university,
                priceEgp = price,
                description = description,
                maxMembers = 4
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isCreateDialogVisible = false,
                        actionMessage = "Group \"$title\" created (local demo)."
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to create group") }
            }
        }
    }

    fun joinGroup(groupId: String, groupTitle: String) {
        viewModelScope.launch {
            val result = studentRepository.joinRoommateGroup(groupId)
            result.onSuccess {
                _uiState.update { it.copy(actionMessage = "Joined \"$groupTitle\" (local demo).") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Unable to join group") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(actionMessage = null, errorMessage = null) }
    }
}
