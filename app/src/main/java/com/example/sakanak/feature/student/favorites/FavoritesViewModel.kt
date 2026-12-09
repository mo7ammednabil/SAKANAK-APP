package com.example.sakanak.feature.student.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Property>>(emptyList())
    val favorites: StateFlow<List<Property>> = _favorites.asStateFlow()

    init {
        viewModelScope.launch {
            studentRepository.getSavedFavorites().collect { list ->
                _favorites.value = list
            }
        }
    }

    fun toggleFavorite(propertyId: String) {
        viewModelScope.launch {
            studentRepository.toggleFavorite(propertyId)
        }
    }
}

