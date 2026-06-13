package com.ourapp.unievents.data.repository


import com.ourapp.unievents.data.database.CategoryDao
import com.ourapp.unievents.data.database.EventDao
import com.ourapp.unievents.data.database.ReviewDao
import com.ourapp.unievents.data.model.Category
import com.ourapp.unievents.data.model.Event
import com.ourapp.unievents.data.model.Review
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class EventRepository(
    private val eventDao: EventDao,
    private val reviewDao: ReviewDao,
    private val categoryDao: CategoryDao
) {
    fun getAllEvents(): Flow<List<Event>> = eventDao.getAllEvents()
    fun getEventById(id: Int): Flow<Event?> = eventDao.getEventById(id)
    suspend fun insertEvent(event: Event) = eventDao.insertEvent(event)
    suspend fun updateEvent(event: Event) = eventDao.updateEvent(event)
    suspend fun deleteEvent(event: Event) = eventDao.deleteEvent(event)

    fun getReviewsForEvent(eventId: Int): Flow<List<Review>> = reviewDao.getReviewsForEvent(eventId)
    fun getAllReviews(): Flow<List<Review>> = reviewDao.getAllReviews()
    suspend fun addReview(review: Review) = reviewDao.insertReview(review)

    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()
    suspend fun insertCategory(category: Category) = categoryDao.insertCategory(category)
    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)

    suspend fun getAllEventsList(): List<Event> = eventDao.getAllEvents().first()
    suspend fun getAllReviewsList(): List<Review> = reviewDao.getAllReviewsList()
    suspend fun getAllCategoriesList(): List<Category> = categoryDao.getAllCategories().first()

    suspend fun deleteAllEvents() = eventDao.deleteAllEvents()
    suspend fun deleteAllReviews() = reviewDao.deleteAllReviews()
    suspend fun deleteAllCategories() = categoryDao.deleteAllCategories()
}