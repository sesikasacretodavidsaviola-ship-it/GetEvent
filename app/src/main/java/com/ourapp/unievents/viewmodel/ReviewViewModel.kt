package com.ourapp.unievents.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ourapp.unievents.data.model.Review
import com.ourapp.unievents.data.repository.EventRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ReviewViewModel(private val repository: EventRepository) : ViewModel() {
    fun getReviewsForEvent(eventId: Int): StateFlow<List<Review>> = repository.getReviewsForEvent(eventId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addReview(review: Review, onComplete: () -> Unit) = viewModelScope.launch {
        repository.addReview(review)
        onComplete()
    }
}

class ReviewViewModelFactory(private val repository: EventRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReviewViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return ReviewViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}