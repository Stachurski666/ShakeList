package com.example.shake_list.data.db

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Singleton odpowiedzialny za tworzenie i udostępnianie instancji bazy Room w całej aplikacji.
object DatabaseModule {

    private const val DB_NAME = "app_database"

    // Migracja schematu bazy 1 do 2 (dodanie kolumny doneAt do tabeli tasks).
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE tasks ADD COLUMN doneAt INTEGER")
        }
    }

    // Przechowywana instancja bazy (lazy-init, thread-safe).
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DB_NAME
            )
                .addMigrations(MIGRATION_1_2)
                .build()

            INSTANCE = instance
            instance
        }
    }
}