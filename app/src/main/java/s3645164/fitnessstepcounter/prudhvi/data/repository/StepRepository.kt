package s3645164.fitnessstepcounter.prudhvi.data.repository

import kotlinx.coroutines.flow.Flow
import s3645164.fitnessstepcounter.prudhvi.data.local.GoalEntity
import s3645164.fitnessstepcounter.prudhvi.data.local.StepDao
import s3645164.fitnessstepcounter.prudhvi.data.local.StepSessionEntity
import s3645164.fitnessstepcounter.prudhvi.data.local.WaterEntity

class StepRepository(

    private val dao: StepDao

) {

    suspend fun insertSession(

        session: StepSessionEntity

    ) {

        dao.insertSession(session)

    }

    suspend fun getSessionByDate(date: String): StepSessionEntity? {
        return dao.getSessionByDate(date)
    }

    suspend fun updateSession(session: StepSessionEntity) {
        dao.updateSession(session)
    }

    fun getLatestSession(): Flow<StepSessionEntity?> {
        return dao.getLatestSession()
    }

    fun getAllSessions():

            Flow<List<StepSessionEntity>> {

        return dao.getAllSessions()

    }

    suspend fun saveGoal(goal: GoalEntity) {
        dao.saveGoal(goal)
    }

    fun getGoal(): Flow<GoalEntity?> {
        return dao.getGoal()
    }

    suspend fun insertSessions(

        sessions: List<StepSessionEntity>

    ) {

        sessions.forEach {

            dao.insertSession(it)

        }

    }


    suspend fun saveWater(
        water: WaterEntity
    ) {

        dao.saveWater(water)

    }

    fun getWaterByDate(
        date: String
    ): Flow<WaterEntity?> {

        return dao.getWaterByDate(date)

    }
//    fun getAllSessions() = dao.getAllSessions()

}