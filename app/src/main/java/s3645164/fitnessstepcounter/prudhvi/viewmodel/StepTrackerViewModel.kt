package s3645164.fitnessstepcounter.prudhvi.viewmodel


import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import madproject.deepaks3533898.fitnessstepscounter.model.StepTrackerState
import madproject.deepaks3533898.fitnessstepscounter.sensor.StepSensorManager
import s3645164.fitnessstepcounter.prudhvi.data.local.DatabaseProvider
import s3645164.fitnessstepcounter.prudhvi.data.local.StepSessionEntity
import s3645164.fitnessstepcounter.prudhvi.data.repository.StepRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class StepTrackerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val sensorManager = StepSensorManager(application)

    private val _uiState = MutableStateFlow(StepTrackerState())

    val uiState: StateFlow<StepTrackerState> =
        _uiState.asStateFlow()

    private var timerJob: Job? = null

    private var initialSensorValue: Int? = null

    private var pausedSteps = 0

    private val repository = StepRepository(

        DatabaseProvider

            .getDatabase(application)

            .stepDao()

    )

    private fun saveSession(sessionState: StepTrackerState) {

        viewModelScope.launch {

            val formatter = SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            )

            val today = formatter.format(Date())

            val existing =
                repository.getSessionByDate(today)


            Log.e("STEP_DEBUG", "Existing = $existing")

            Log.e(
                "STEP_DEBUG",
                "Old Steps = ${existing?.steps}, New Session = ${sessionState.steps}"
            )

            if (existing == null) {

                repository.insertSession(

                    StepSessionEntity(

                        date = today,

                        steps = sessionState.steps,

                        distance = sessionState.distanceKm,

                        calories = sessionState.calories,

                        duration = sessionState.durationSeconds

                    )

                )

            } else {

                val updated = existing.copy(

                    steps =
                        existing.steps + sessionState.steps,

                    distance =
                        existing.distance + sessionState.distanceKm,

                    calories =
                        existing.calories + sessionState.calories,

                    duration =
                        existing.duration + sessionState.durationSeconds

                )

                repository.updateSession(updated)

                Log.d(
                    "STEP_DEBUG",
                    "Updated Steps = ${updated.steps}"
                )


            }


        }

    }

    fun startTracking() {

        if (_uiState.value.isTracking)
            return

        _uiState.value = _uiState.value.copy(
            isTracking = true
        )



        sensorManager.startTracking { totalSteps ->

            if (initialSensorValue == null) {

                initialSensorValue = totalSteps

            }

            val sessionSteps =
                (totalSteps - initialSensorValue!!) + pausedSteps

            calculateFitness(sessionSteps)

        }

        startTimer()

    }


    fun pauseTracking() {

        sensorManager.stopTracking()

        timerJob?.cancel()

        _uiState.value = _uiState.value.copy(
            isTracking = false
        )

    }

    fun resumeTracking() {

        if (_uiState.value.isTracking)
            return

        pausedSteps = _uiState.value.steps

        initialSensorValue = null

        _uiState.value = _uiState.value.copy(
            isTracking = true
        )

        sensorManager.startTracking { totalSteps ->

            if (initialSensorValue == null) {

                initialSensorValue = totalSteps

            }

            val sessionSteps =
                (totalSteps - initialSensorValue!!) + pausedSteps

            calculateFitness(sessionSteps)

        }

        startTimer()

    }


    private val _events = Channel<UiEvent>()

    val events = _events.receiveAsFlow()


    fun stopTracking() {

        sensorManager.stopTracking()

        timerJob?.cancel()

        pausedSteps = 0

        initialSensorValue = null


        val session = _uiState.value

        if (session.steps > 0) {

            saveSession(session)

        }

        _uiState.value = StepTrackerState()



    }

    private fun calculateFitness(
        steps: Int
    ) {

        val distance = steps * 0.0008f

        val calories = steps * 0.04f

        _uiState.value = _uiState.value.copy(

            steps = steps,

            distanceKm = distance,

            calories = calories

        )

    }


    private fun startTimer() {

        timerJob?.cancel()

        timerJob = viewModelScope.launch {

            while (true) {

                delay(1000)

                val currentDuration =
                    _uiState.value.durationSeconds + 1

                _uiState.value = _uiState.value.copy(
                    durationSeconds = currentDuration
                )

            }

        }

    }

    fun isSensorAvailable(): Boolean {

        return sensorManager.isStepCounterAvailable()

    }

}