package com.ourapp.unievents.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ourapp.unievents.data.model.Category
import com.ourapp.unievents.data.model.Event
import com.ourapp.unievents.data.model.Review
import android.content.Context
import android.net.Uri
import com.ourapp.unievents.data.repository.EventRepository
import com.ourapp.unievents.util.BackupHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class AdminViewModel(private val repository: EventRepository) : ViewModel() {
    val categories: StateFlow<List<Category>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val allReviews: StateFlow<List<Review>> = repository.getAllReviews()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addCategory(name: String) = viewModelScope.launch {
        repository.insertCategory(Category(name = name, count = 0))
    }
    fun deleteCategory(category: Category) = viewModelScope.launch {
        repository.deleteCategory(category)
    }

    fun exportAllData(onResult: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = buildBackupJsonInternal()
                onResult(json)
            } catch (e: Exception) {
                onResult("Erreur : ${e.message}")
            }
        }
    }

    fun downloadBackup(context: Context, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = buildBackupJsonInternal()
                val result = BackupHelper.saveBackupToDownloads(context, json)
                result.fold(
                    onSuccess = { path -> onComplete(true, "Sauvegarde téléchargée :\n$path") },
                    onFailure = { e -> onComplete(false, "Échec : ${e.message}") }
                )
            } catch (e: Exception) {
                onComplete(false, "Erreur : ${e.message}")
            }
        }
    }

    fun restoreBackupFromUri(context: Context, uri: Uri, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val json = BackupHelper.readJsonFromUri(context, uri)
            if (json.isNullOrBlank()) {
                onComplete(false, "Impossible de lire le fichier sélectionné.")
                return@launch
            }
            importData(json, onComplete)
        }
    }

    private suspend fun buildBackupJsonInternal(): String {
        val events = repository.getAllEventsList()
        val reviews = repository.getAllReviewsList()
        val categories = repository.getAllCategoriesList()
        return buildJson(events, reviews, categories)
    }

    private fun buildJson(
        events: List<Event>,
        reviews: List<Review>,
        categories: List<Category>
    ): String {
        return JSONObject().apply {
                    put("events", JSONArray().apply {
                        events.forEach { e ->
                            put(JSONObject().apply {
                                put("id", e.id)
                                put("title", e.title)
                                put("description", e.description)
                                put("date", e.date.time)
                                put("time", e.time)
                                put("location", e.location)
                                put("categoryName", e.categoryName)
                                put("speaker", e.speaker)
                                put("imageUrl", e.imageUrl)
                            })
                        }
                    })
                    put("reviews", JSONArray().apply {
                        reviews.forEach { r ->
                            put(JSONObject().apply {
                                put("id", r.id)
                                put("eventId", r.eventId)
                                put("rating", r.rating)
                                put("comment", r.comment)
                                put("authorName", r.authorName)
                                put("createdAt", r.createdAt.time)
                            })
                        }
                    })
                    put("categories", JSONArray().apply {
                        categories.forEach { c ->
                            put(JSONObject().apply {
                                put("id", c.id)
                                put("name", c.name)
                                put("count", c.count)
                            })
                        }
                    })
                }.toString(2)
    }

    fun importData(json: String, onComplete: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val root = JSONObject(json)
                repository.deleteAllEvents()
                repository.deleteAllReviews()
                repository.deleteAllCategories()

                val catsArray = root.getJSONArray("categories")
                for (i in 0 until catsArray.length()) {
                    val obj = catsArray.getJSONObject(i)
                    repository.insertCategory(Category(
                        id = obj.getInt("id"),
                        name = obj.getString("name"),
                        count = obj.optInt("count", 0)
                    ))
                }
                val eventsArray = root.getJSONArray("events")
                for (i in 0 until eventsArray.length()) {
                    val obj = eventsArray.getJSONObject(i)
                    repository.insertEvent(Event(
                        id = obj.getInt("id"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        date = java.util.Date(obj.getLong("date")),
                        time = obj.getString("time"),
                        location = obj.getString("location"),
                        categoryName = obj.getString("categoryName"),
                        speaker = obj.getString("speaker"),
                        imageUrl = obj.optString("imageUrl", "")
                    ))
                }
                val reviewsArray = root.getJSONArray("reviews")
                for (i in 0 until reviewsArray.length()) {
                    val obj = reviewsArray.getJSONObject(i)
                    repository.addReview(Review(
                        id = obj.getInt("id"),
                        eventId = obj.getInt("eventId"),
                        rating = obj.getInt("rating"),
                        comment = obj.getString("comment"),
                        authorName = obj.getString("authorName"),
                        createdAt = java.util.Date(obj.getLong("createdAt"))
                    ))
                }
                onComplete(true, "Restauration réussie ! Toutes les données ont été remplacées.")
            } catch (e: Exception) {
                onComplete(false, "Erreur : ${e.message}")
            }
        }
    }
}

class AdminViewModelFactory(private val repository: EventRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AdminViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST") return AdminViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}