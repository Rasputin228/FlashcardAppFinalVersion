package com.example.flashcardapp.data
import android.content.Context
import androidx.room.*

@Database(entities = [Card::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flashcard_database"
                )
                    .fallbackToDestructiveMigration() // Уничтожает старую БД при обновлении версии
                    .allowMainThreadQueries() // Разрешает запросы в главном потоке (для отладки)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}