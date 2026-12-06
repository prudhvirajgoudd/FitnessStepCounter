package s3645164.fitnessstepcounter.prudhvi.data.local


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StepDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(
        session: StepSessionEntity
    )

    @Query("SELECT * FROM step_sessions WHERE date = :date LIMIT 1")
    suspend fun getSessionByDate(date: String): StepSessionEntity?

    @Update
    suspend fun updateSession(session: StepSessionEntity)

    @Query("SELECT * FROM step_sessions ORDER BY id DESC")
    fun getAllSessions(): Flow<List<StepSessionEntity>>

    @Query("SELECT * FROM step_sessions ORDER BY id DESC LIMIT 1")
    fun getLatestSession(): Flow<StepSessionEntity?>

    @Query("DELETE FROM step_sessions")
    suspend fun deleteAll()


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGoal(goal: GoalEntity)

    @Query("SELECT * FROM goal_settings WHERE id = 1")
    fun getGoal(): Flow<GoalEntity?>


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWater(
        water: WaterEntity
    )

    @Query("SELECT * FROM water_intake WHERE date = :date LIMIT 1")
    fun getWaterByDate(
        date: String
    ): Flow<WaterEntity?>
}