package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Room Database class named [AppDatabase] that includes the [WatchPartySession] entity
 * and provides access to the [WatchPartySessionDao].
 *
 * Persists and coordinates real-time synchronization state between users in a Watch Party session,
 * including room identification, current movie timestamp, playback state (playing/paused),
 * and participant IDs.
 */
@Database(
  entities = [
    WatchPartySession::class,
    WatchPartySyncStateEntity::class
  ],
  version = 1,
  exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

  /**
   * Provides access to the [WatchPartySessionDao] for managing WatchPartySession entities.
   */
  abstract fun watchPartySessionDao(): WatchPartySessionDao

  /**
   * Provides access to the [WatchPartySyncDao] for peer synchronization state.
   */
  abstract fun watchPartySyncDao(): WatchPartySyncDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    /**
     * Returns the singleton instance of [AppDatabase].
     */
    fun getDatabase(context: Context): AppDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          AppDatabase::class.java,
          "cinetogether_database"
        )
          .fallbackToDestructiveMigration()
          .build()
        INSTANCE = instance
        instance
      }
    }

    /**
     * Alias for [getDatabase] to support standard getInstance convention.
     */
    fun getInstance(context: Context): AppDatabase = getDatabase(context)
  }
}
