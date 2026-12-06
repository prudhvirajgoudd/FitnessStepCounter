package s3645164.fitnessstepcounter.prudhvi.data.local


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_intake")
data class WaterEntity(

    @PrimaryKey
    val date: String,

    val glasses: Int

)