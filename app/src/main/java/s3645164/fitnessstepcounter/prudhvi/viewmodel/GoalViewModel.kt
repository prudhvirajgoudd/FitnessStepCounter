package s3645164.fitnessstepcounter.prudhvi.viewmodel




import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import s3645164.fitnessstepcounter.prudhvi.data.local.DatabaseProvider
import s3645164.fitnessstepcounter.prudhvi.data.local.GoalEntity
import s3645164.fitnessstepcounter.prudhvi.data.local.GoalUiState
import s3645164.fitnessstepcounter.prudhvi.data.repository.StepRepository


sealed class UiEvent {

    data class ShowSnackbar(
        val message: String
    ) : UiEvent()

}

class GoalViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = StepRepository(
        DatabaseProvider
            .getDatabase(application)
            .stepDao()
    )

    private val _uiState = MutableStateFlow(
        GoalUiState()
    )

    val uiState: StateFlow<GoalUiState> =
        _uiState.asStateFlow()


    private val _events = Channel<UiEvent>()

    val events = _events.receiveAsFlow()


    init {

        viewModelScope.launch {

            repository.getGoal().collect { goal ->

                if (goal != null) {

                    _uiState.value = GoalUiState(

                        stepGoal = goal.dailyGoal,

                        calorieGoal = goal.dailyCalorieGoal

                    )

                }

            }

        }

    }

    fun saveGoals(

        stepGoal: Int,

        calorieGoal: Int

    ) {

        viewModelScope.launch {

            repository.saveGoal(

                GoalEntity(

                    dailyGoal = stepGoal,

                    dailyCalorieGoal = calorieGoal

                )

            )

            _events.send(

                UiEvent.ShowSnackbar(

                    "Goals updated successfully."

                )

            )

        }

    }

}