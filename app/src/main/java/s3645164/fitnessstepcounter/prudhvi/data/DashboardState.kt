package s3645164.fitnessstepcounter.prudhvi.data

data class DashboardState(

    val steps: Int = 0,

    val distance: Float = 0f,

    val calories: Int = 0,

    val duration: Long = 0,

    val goal: Int = 10000,

    val progress: Float = 0f,

    val isTracking: Boolean = false

)