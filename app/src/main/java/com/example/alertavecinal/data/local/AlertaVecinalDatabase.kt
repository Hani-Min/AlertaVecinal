package com.example.alertavecinal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Paso 3) Base de datos local; una sola instancia en toda la app
@Database(entities = [IncidentEntity::class], version = 1, exportSchema = false)
abstract class AlertaVecinalDatabase : RoomDatabase() {

    abstract fun incidentDao(): IncidentDao

    companion object {
        @Volatile
        private var instance: AlertaVecinalDatabase? = null

        fun getDatabase(context: Context): AlertaVecinalDatabase {
            val current = instance
            if (current != null) return current
            synchronized(this) {
                val created = Room.databaseBuilder(
                    context.applicationContext,
                    AlertaVecinalDatabase::class.java,
                    "alertavecinal_db"
                ).build()
                instance = created
                return created
            }
        }
    }
}