package s3645164.fitnessstepcounter.prudhvi.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import s3645164.fitnessstepcounter.prudhvi.data.local.DatabaseProvider
import s3645164.fitnessstepcounter.prudhvi.data.local.GoalUiState
import s3645164.fitnessstepcounter.prudhvi.data.local.StepSessionEntity
import s3645164.fitnessstepcounter.prudhvi.data.local.WaterEntity
import s3645164.fitnessstepcounter.prudhvi.data.repository.StepRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = StepRepository(
        DatabaseProvider
            .getDatabase(application)
            .stepDao()
    )

    private val _latestSession =
        MutableStateFlow<StepSessionEntity?>(null)

    val latestSession: StateFlow<StepSessionEntity?> =
        _latestSession.asStateFlow()

    private val _goal = MutableStateFlow(GoalUiState())

    val goal: StateFlow<GoalUiState> =
        _goal.asStateFlow()

    private val today = SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).format(Date())


    private val _water =
        MutableStateFlow(0)

    val water: StateFlow<Int> =
        _water.asStateFlow()

    init {

        viewModelScope.launch {

            repository
                .getLatestSession()
                .collect {

                    _latestSession.value = it

                }


            repository.getGoal().collect { goal ->

                if (goal != null) {

                    _goal.value = GoalUiState(

                        stepGoal = goal.dailyGoal,

                        calorieGoal = goal.dailyCalorieGoal

                    )

                }

            }

        }

        observeWater()


    }

    private fun observeWater() {

        viewModelScope.launch {

            repository.getWaterByDate(today).collect { water ->

                _water.value =
                    water?.glasses ?: 0

            }

        }

    }

    fun addWater() {

        if (_water.value >= 8)
            return

        viewModelScope.launch {

            val newCount =
                _water.value + 1

            repository.saveWater(

                WaterEntity(

                    date = today,

                    glasses = newCount

                )

            )

        }

    }

}