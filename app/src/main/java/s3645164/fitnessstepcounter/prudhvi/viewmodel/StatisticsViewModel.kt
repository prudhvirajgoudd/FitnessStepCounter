package s3645164.fitnessstepcounter.prudhvi.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import s3645164.fitnessstepcounter.prudhvi.model.StatisticsUiState
import s3645164.fitnessstepcounter.prudhvi.data.local.DatabaseProvider
import s3645164.fitnessstepcounter.prudhvi.data.local.StepSessionEntity
import s3645164.fitnessstepcounter.prudhvi.data.repository.StepRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random




class StatisticsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = StepRepository(
        DatabaseProvider
            .getDatabase(application)
            .stepDao()
    )

    private val _uiState =
        MutableStateFlow(StatisticsUiState())

    val uiState: StateFlow<StatisticsUiState> =
        _uiState.asStateFlow()

    private var statisticsMode =
        StatisticsMode.WEEK

    private var isWeeklySelected = true

    private var allSessions =
        emptyList<StepSessionEntity>()


    private var selectedWeekOffset = 0


    private var selectedMonthOffset = 0

    private val dateFormatter =
        SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

    private val dayFormatter =
        SimpleDateFormat(
            "EEE",
            Locale.getDefault()
        )

    private val weekTitleFormatter =
        SimpleDateFormat(
            "dd MMM",
            Locale.getDefault()
        )

    private val monthTitleFormatter =
        SimpleDateFormat(
            "MMMM yyyy",
            Locale.getDefault()
        )

    private val chartDateFormatter =
        SimpleDateFormat(
            "dd MMM",
            Locale.getDefault()
        )

    init {

        observeDatabase()

    }


    fun showWeekly() {

        statisticsMode =
            StatisticsMode.WEEK

        updateStatistics()

    }

    fun showMonthly() {

        statisticsMode =
            StatisticsMode.MONTH

        updateStatistics()

    }


    private fun observeDatabase() {

        viewModelScope.launch {

            repository.getAllSessions().collect { sessions ->

                allSessions = sessions

                updateStatistics()

            }

        }

    }


    fun previousWeek() {

        selectedWeekOffset++

        updateStatistics()

    }


    fun nextWeek() {

        if (selectedWeekOffset > 0) {

            selectedWeekOffset--

            updateStatistics()

        }

    }


    fun previousMonth() {

        selectedMonthOffset++

        updateStatistics()

    }


    fun nextMonth() {

        if (selectedMonthOffset > 0) {

            selectedMonthOffset--

            updateStatistics()

        }

    }

    fun changeMode(

        isWeekly: Boolean

    ) {

        isWeeklySelected = isWeekly

        updateStatistics()

    }


    private fun updateStatistics() {

        if (allSessions.isEmpty()) {

            _uiState.value = StatisticsUiState()

            return

        }

        val sessionMap =
            allSessions.associateBy { it.date }


        val weekCalendar = Calendar.getInstance()

        weekCalendar.add(
            Calendar.WEEK_OF_YEAR,
            -selectedWeekOffset
        )

        weekCalendar.set(
            Calendar.DAY_OF_WEEK,
            weekCalendar.firstDayOfWeek
        )

        val weekStart =
            weekCalendar.time

        val weeklyLabels =
            mutableListOf<String>()

        val weeklySteps =
            mutableListOf<Int>()

        var weekSteps = 0
        var weekDistance = 0f
        var weekCalories = 0f

        var highestSteps = 0
        var highestDay = ""

        repeat(7) {

            val dateString =
                dateFormatter.format(
                    weekCalendar.time
                )

            val session =
                sessionMap[dateString]

            val steps =
                session?.steps ?: 0

            weeklySteps.add(steps)

            weeklyLabels.add(
                chartDateFormatter.format(
                    weekCalendar.time
                )
            )

            weekSteps += steps

            weekDistance +=
                session?.distance ?: 0f

            weekCalories +=
                session?.calories ?: 0f

            if (steps > highestSteps) {

                highestSteps = steps

                highestDay = dateString

            }

            weekCalendar.add(
                Calendar.DAY_OF_YEAR,
                1
            )

        }

        val weekEndCalendar =
            Calendar.getInstance()

        weekEndCalendar.time = weekStart

        weekEndCalendar.add(
            Calendar.DAY_OF_YEAR,
            6
        )

        val weekTitle =

            "${weekTitleFormatter.format(weekStart)} - " +
                    weekTitleFormatter.format(
                        weekEndCalendar.time
                    )


        val monthCalendar =
            Calendar.getInstance()

        monthCalendar.add(
            Calendar.MONTH,
            -selectedMonthOffset
        )

        val monthTitle =
            monthTitleFormatter.format(
                monthCalendar.time
            )

        val targetMonth =
            monthCalendar.get(Calendar.MONTH)

        val targetYear =
            monthCalendar.get(Calendar.YEAR)

        val monthlyLabels =
            mutableListOf<String>()

        val monthlySteps =
            mutableListOf<Int>()

        val daysInMonth =
            monthCalendar.getActualMaximum(
                Calendar.DAY_OF_MONTH
            )

        var monthSteps = 0

        var monthDistance = 0f

        var monthCalories = 0f

        var monthHighestSteps = 0

        var monthHighestDay = ""

        repeat(daysInMonth) { index ->

            val day = index + 1

            monthCalendar.set(
                Calendar.DAY_OF_MONTH,
                day
            )

            val dateString =
                dateFormatter.format(
                    monthCalendar.time
                )

            val session =
                sessionMap[dateString]

            monthlyLabels.add(day.toString())

            monthlySteps.add(
                session?.steps ?: 0
            )

            monthSteps +=
                session?.steps ?: 0

            monthDistance += session?.distance ?: 0f

            monthCalories += session?.calories ?: 0f

            if ((session?.steps ?: 0) > monthHighestSteps) {

                monthHighestSteps = session!!.steps

                monthHighestDay = dateString

            }

        }

        val averageSteps =

            if (weekSteps == 0)
                0
            else
                weekSteps / 7


        _uiState.value = StatisticsUiState(

            // -------- Chart Data --------

            weeklyLabels = weeklyLabels,

            weeklySteps = weeklySteps,

            monthlyLabels = monthlyLabels,

            monthlySteps = monthlySteps,

            // -------- Summary --------

            totalSteps =
                if (isWeeklySelected)
                    weekSteps
                else
                    monthSteps,

            totalDistance =
                if (isWeeklySelected)
                    weekDistance
                else
                    monthDistance,

            totalCalories =
                if (isWeeklySelected)
                    weekCalories
                else
                    monthCalories,

            averageSteps =
                if (isWeeklySelected)
                    if (weekSteps == 0) 0 else weekSteps / 7
                else
                    if (monthSteps == 0) 0 else monthSteps / daysInMonth,

            highestDay =
                if (isWeeklySelected)
                    highestDay
                else
                    monthHighestDay,

            highestSteps =
                if (isWeeklySelected)
                    highestSteps
                else
                    monthHighestSteps,

            // -------- Navigation --------

            currentWeekTitle = weekTitle,

            currentMonthTitle = monthTitle,

            canGoNextWeek = selectedWeekOffset > 0,

            canGoNextMonth = selectedMonthOffset > 0

        )

    }


    fun insertDummyData() {

        viewModelScope.launch {

            val formatter = SimpleDateFormat(

                "dd/MM/yyyy",

                Locale.getDefault()

            )

            val calendar = Calendar.getInstance()

            calendar.add(Calendar.DAY_OF_YEAR, -59)

            val sessions = mutableListOf<StepSessionEntity>()

            repeat(60) {

                val day = calendar.get(Calendar.DAY_OF_WEEK)

                val isWeekend =

                    day == Calendar.SATURDAY ||

                            day == Calendar.SUNDAY

                val steps = when {

                    isWeekend ->

                        Random.nextInt(

                            9000,

                            16000

                        )

                    Random.nextInt(100) < 15 ->

                        Random.nextInt(

                            1500,

                            4500

                        )

                    else ->

                        Random.nextInt(

                            5000,

                            10000

                        )

                }

                val distance =

                    steps * 0.0008f

                val calories =

                    steps * 0.04f

                val duration =

                    steps / 2L

                sessions.add(

                    StepSessionEntity(

                        date = formatter.format(

                            calendar.time

                        ),

                        steps = steps,

                        distance = distance,

                        calories = calories,

                        duration = duration

                    )

                )

                calendar.add(

                    Calendar.DAY_OF_YEAR,

                    1

                )

            }

            repository.insertSessions(

                sessions

            )

        }

    }
}


enum class StatisticsMode {
    WEEK,
    MONTH
}

