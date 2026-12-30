package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonNumber: Int,
    val bestScore: Int,
    val hasDiamond: Boolean,
    val attempts: Int,
    val lastPlayedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "owned_shop_items")
data class OwnedShopItemEntity(
    @PrimaryKey val itemId: String,
    val quantity: Int,
)

@Entity(tableName = "game_settings")
data class GameSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)

@Dao
interface GameDao {
    @Query("SELECT * FROM lesson_progress ORDER BY lessonNumber ASC")
    fun observeAllProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonNumber = :lessonNumber LIMIT 1")
    suspend fun getProgress(lessonNumber: Int): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM owned_shop_items")
    fun observeOwnedItems(): Flow<List<OwnedShopItemEntity>>

    @Query("SELECT * FROM owned_shop_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getOwnedItem(itemId: String): OwnedShopItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOwnedItem(item: OwnedShopItemEntity)

    @Query("SELECT * FROM game_settings")
    fun observeSettings(): Flow<List<GameSettingEntity>>

    @Query("SELECT value FROM game_settings WHERE key = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetting(setting: GameSettingEntity)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearProgress()

    @Query("DELETE FROM owned_shop_items")
    suspend fun clearOwnedItems()

    @Query("DELETE FROM game_settings WHERE key = 'spent_xu' OR key = 'bonus_xu'")
    suspend fun clearWalletSettings()
}

@Database(
    entities = [LessonProgressEntity::class, OwnedShopItemEntity::class, GameSettingEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "toan1_sieuthi.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class GameRepository(private val dao: GameDao) {
    val allProgress: Flow<List<LessonProgressEntity>> = dao.observeAllProgress()
    val ownedItems: Flow<List<OwnedShopItemEntity>> = dao.observeOwnedItems()
    val settings: Flow<List<GameSettingEntity>> = dao.observeSettings()

    suspend fun recordLessonResult(lessonNumber: Int, score: Int, total: Int): Pair<Boolean, Int> {
        val passed = score * 100 >= total * 80
        val existing = dao.getProgress(lessonNumber)
        val earnedNewDiamond = passed && (existing?.hasDiamond != true)
        val best = maxOf(existing?.bestScore ?: 0, score)
        val attempts = (existing?.attempts ?: 0) + 1
        dao.upsertProgress(
            LessonProgressEntity(
                lessonNumber = lessonNumber,
                bestScore = best,
                hasDiamond = (existing?.hasDiamond == true) || passed,
                attempts = attempts,
                lastPlayedAt = System.currentTimeMillis(),
            )
        )
        // Earn 1 xu per right answer + 15 bonus xu when unlocking a new diamond!
        // Super Star review stages (42..51) reward double xu (2x)!
        val baseXu = score + if (earnedNewDiamond) 15 else 0
        val earnedXu = if (lessonNumber >= 42) baseXu * 2 else baseXu
        val currentBonus = dao.getSetting("bonus_xu")?.toIntOrNull() ?: 0
        dao.upsertSetting(GameSettingEntity("bonus_xu", (currentBonus + earnedXu).toString()))
        return earnedNewDiamond to earnedXu
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dao.upsertSetting(GameSettingEntity("sound_enabled", enabled.toString()))
    }

    suspend fun checkoutCart(cart: Map<String, Int>, totalCostXu: Int): Boolean {
        val bonusXu = dao.getSetting("bonus_xu")?.toIntOrNull() ?: 0
        val spentXu = dao.getSetting("spent_xu")?.toIntOrNull() ?: 0
        val balance = bonusXu - spentXu
        if (totalCostXu <= 0 || totalCostXu > balance) return false
        dao.upsertSetting(GameSettingEntity("spent_xu", (spentXu + totalCostXu).toString()))
        cart.forEach { (itemId, qty) ->
            if (qty > 0) {
                val existing = dao.getOwnedItem(itemId)
                dao.upsertOwnedItem(OwnedShopItemEntity(itemId, (existing?.quantity ?: 0) + qty))
            }
        }
        return true
    }

    suspend fun resetAll() {
        dao.clearProgress()
        dao.clearOwnedItems()
        dao.clearWalletSettings()
    }
}
