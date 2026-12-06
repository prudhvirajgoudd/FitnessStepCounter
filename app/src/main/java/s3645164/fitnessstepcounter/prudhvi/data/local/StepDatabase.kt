package s3645164.fitnessstepcounter.prudhvi.data.local


import androidx.room.Database
import androidx.room.RoomDatabase

@Database(

    entities = [

        StepSessionEntity::class,
        GoalEntity::class,
        WaterEntity::class


    ],

    version = 1,
    exportSchema = false
)

abstract class StepDatabase : RoomDatabase() {

    abstract fun stepDao(): StepDao

}