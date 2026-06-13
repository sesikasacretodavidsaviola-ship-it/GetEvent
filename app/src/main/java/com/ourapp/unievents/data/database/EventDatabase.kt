package com.ourapp.unievents.data.database


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ourapp.unievents.data.model.Category
import com.ourapp.unievents.data.model.Event
import com.ourapp.unievents.data.model.Review
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

// FIX 4: version passée de 1 à 2 (ajout de la colonne imageUrl dans Event)
@Database(entities = [Event::class, Review::class, Category::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class EventDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun reviewDao(): ReviewDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: EventDatabase? = null

        // FIX 4: Migration 1→2 : ajout de la colonne imageUrl TEXT NOT NULL DEFAULT ''
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE events ADD COLUMN imageUrl TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): EventDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    EventDatabase::class.java,
                    "unievents_database"
                )
                    .addMigrations(MIGRATION_1_2) // FIX 4: migration enregistrée
                    .addCallback(DatabasePrepopulateCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabasePrepopulateCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                // Catégories
                db.execSQL("INSERT INTO categories (name, count) VALUES ('Competition', 0)")
                db.execSQL("INSERT INTO categories (name, count) VALUES ('Culture', 0)")
                db.execSQL("INSERT INTO categories (name, count) VALUES ('Sport', 0)")
                db.execSQL("INSERT INTO categories (name, count) VALUES ('Formation', 0)")
                db.execSQL("INSERT INTO categories (name, count) VALUES ('Reunion', 0)")
                db.execSQL("INSERT INTO categories (name, count) VALUES ('Semaine Telecom', 0)")

                // Événements — FIX 4: imageUrl inclus explicitement (chaîne vide)
                val cal = Calendar.getInstance()
                cal.set(2026, Calendar.JUNE, 15)
                val ts1 = cal.timeInMillis
                cal.set(2026, Calendar.JUNE, 18)
                val ts2 = cal.timeInMillis
                cal.set(2026, Calendar.JUNE, 20)
                val ts3 = cal.timeInMillis

                db.execSQL(
                    "INSERT INTO events (title, description, date, time, location, categoryName, speaker, imageUrl) VALUES " +
                            "('Mini Projet', 'Compétition de mini-projets innovants réunissant les meilleurs étudiants. Présentez vos idées et solutions créatives devant un jury professionnel.', $ts1, '09:00', 'Amphithéâtre Principal', 'Competition', 'Jury Professionnel', '')"
                )
                db.execSQL(
                    "INSERT INTO events (title, description, date, time, location, categoryName, speaker, imageUrl) VALUES " +
                            "('Seef for The Future', 'Événement technologique innovant pour préparer le futur.', $ts2, '14:00', 'Salle des Conférences', 'Competition', 'Innovateurs Tech', '')"
                )
                db.execSQL(
                    "INSERT INTO events (title, description, date, time, location, categoryName, speaker, imageUrl) VALUES " +
                            "('Basket', 'Match de basket inter-promotions.', $ts3, '16:00', 'Gymnase Central', 'Sport', 'Comité des Sports', '')"
                )
            }
        }
    }
}