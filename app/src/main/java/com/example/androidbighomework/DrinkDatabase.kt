package com.example.androidbighomework

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update

// only drinks added by the user are stored here
@Entity(tableName = "custom_drinks")
data class CustomDrink(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val calories: Double,
    val sugar: Double,
    val caffeine: Double,
    val description: String,
    val steps: String
)

// separate rating table, preset drinks can be rated too
@Entity(tableName = "drink_ratings")
data class DrinkRating(
    @PrimaryKey val drinkKey: String,
    val stars: Int
)

// one row every time a detail page is opened
@Entity(tableName = "browse_history")
data class BrowseHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val drinkId: Int,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface DrinkDao {
    @Query("SELECT * FROM custom_drinks ORDER BY id DESC")
    fun getAllCustomDrinks(): List<CustomDrink>

    @Insert
    fun insertDrink(drink: CustomDrink)

    @Update
    fun updateDrink(drink: CustomDrink)

    @Delete
    fun deleteDrink(drink: CustomDrink)

    @Query("SELECT * FROM drink_ratings WHERE drinkKey = :key LIMIT 1")
    fun getRating(key: String): DrinkRating?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveRating(rating: DrinkRating)

    @Query("DELETE FROM drink_ratings WHERE drinkKey = :key")
    fun deleteRating(key: String)

    @Insert
    fun insertHistory(history: BrowseHistory)

    @Query("SELECT * FROM browse_history ORDER BY id DESC LIMIT 100")
    fun getHistory(): List<BrowseHistory>

    @Query("DELETE FROM browse_history")
    fun clearHistory()
}

@Database(entities = [CustomDrink::class, DrinkRating::class, BrowseHistory::class], version = 2, exportSchema = false)
abstract class DrinkDatabase : RoomDatabase() {
    abstract fun drinkDao(): DrinkDao

    companion object {
        private var instance: DrinkDatabase? = null

        fun getDatabase(context: Context): DrinkDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(
                    context.applicationContext,
                    DrinkDatabase::class.java,
                    "drink_database"
                )
                    // data is tiny here, main thread is fine
                    .allowMainThreadQueries()
                    // version 2 added history, upgrade just rebuilds the tables
                    .fallbackToDestructiveMigration()
                    .build()
            }
            return instance!!
        }
    }
}
