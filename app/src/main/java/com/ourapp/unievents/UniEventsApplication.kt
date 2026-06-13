package com.ourapp.unievents

import android.app.Application
import com.ourapp.unievents.data.database.EventDatabase
import com.ourapp.unievents.data.repository.EventRepository

class UniEventsApplication : Application() {
    lateinit var repository: EventRepository

    override fun onCreate() {
        super.onCreate()
        val database = EventDatabase.getDatabase(this)
        repository = EventRepository(database.eventDao(), database.reviewDao(), database.categoryDao())
    }
}
