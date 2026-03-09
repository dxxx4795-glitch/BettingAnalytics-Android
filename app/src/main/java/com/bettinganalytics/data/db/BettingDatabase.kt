package com.bettinganalytics.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import com.bettinganalytics.data.models.TipEntity

@Dao
interface TipDao {
    @Insert
    suspend fun insertTips(tips: List<TipEntity>)

    @Update
    suspend fun updateTip(tip: TipEntity)

    @Delete
    suspend fun deleteTip(tip: TipEntity)

    @Query("SELECT * FROM tips WHERE status = 'pending' ORDER BY expectedValue DESC LIMIT 10")
    suspend fun getTodaysTips(): List<TipEntity>

    @Query("SELECT * FROM tips WHERE predictedProb > 0.8 AND status = 'pending' ORDER BY expectedValue DESC LIMIT 15")
    suspend fun getHighConfidenceTips(): List<TipEntity>

    @Query("SELECT * FROM tips WHERE status IN ('won', 'lost') ORDER BY matchDate DESC LIMIT 50")
    suspend fun getPreviousTips(): List<TipEntity>

    @Query("SELECT * FROM tips WHERE tipType = :tipType ORDER BY matchDate DESC LIMIT 50")
    suspend fun getTipsByType(tipType: String): List<TipEntity>

    @Query("SELECT * FROM tips WHERE status = :status ORDER BY matchDate DESC LIMIT 50")
    suspend fun getTipsByStatus(status: String): List<TipEntity>

    @Query("DELETE FROM tips WHERE syncedAt < :timestamp")
    suspend fun deleteOldTips(timestamp: Long)

    @Query("SELECT COUNT(*) FROM tips")
    suspend fun getTipsCount(): Int
}

@Database(entities = [TipEntity::class], version = 1, exportSchema = false)
abstract class BettingDatabase : RoomDatabase() {
    abstract fun tipDao(): TipDao

    companion object {
        @Volatile
        private var instance: BettingDatabase? = null

        fun getInstance(context: Context): BettingDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BettingDatabase::class.java,
                    "betting_database"
                ).build().also { instance = it }
            }
        }
    }
}
