package com.example.itu_gpa_app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.itu_gpa_app.data.AppRepository
import com.example.itu_gpa_app.data.model.Plan
import com.example.itu_gpa_app.data.model.PlanCourse
import com.example.itu_gpa_app.data.model.Program
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen { Loading, Auth, PlanSelection, Home }
enum class SelectionStep { Faculty, Program, Plan }

data class AppUiState(
    val screen: AppScreen = AppScreen.Loading,
    val loading: Boolean = false,
    val registerMode: Boolean = false,
    val email: String = "",
    val programs: List<Program> = emptyList(),
    val selectionStep: SelectionStep = SelectionStep.Faculty,
    val selectedFaculty: String? = null,
    val selectedProgram: Program? = null,
    val plans: List<Plan> = emptyList(),
    val courses: List<PlanCourse> = emptyList(),
    val grades: Map<Long, String> = emptyMap(),
    val selectedSemester: Int = 1,
    val error: String? = null,
    val message: String? = null
)

class AppViewModel(private val repository: AppRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    init {
        bootstrap()
    }

    fun setRegisterMode(register: Boolean) = _uiState.update {
        it.copy(registerMode = register, error = null)
    }

    fun authenticate(email: String, password: String) = launchLoading {
        val session = if (_uiState.value.registerMode) {
            repository.signUp(email, password)
        } else {
            repository.signIn(email, password)
        }
        _uiState.update { it.copy(email = session.email) }
        openUserContent()
    }

    fun selectFaculty(faculty: String) {
        _uiState.update {
            it.copy(
                selectionStep = SelectionStep.Program,
                selectedFaculty = faculty,
                selectedProgram = null,
                plans = emptyList(),
                error = null
            )
        }
    }

    fun selectProgram(program: Program) = launchLoading {
        _uiState.update {
            it.copy(selectionStep = SelectionStep.Plan, selectedProgram = program, plans = emptyList())
        }
        val plans = repository.plans(program.id)
        _uiState.update { it.copy(selectedProgram = program, plans = plans, loading = false) }
    }

    fun previousSelectionStep() {
        _uiState.update { state ->
            when (state.selectionStep) {
                SelectionStep.Faculty -> state
                SelectionStep.Program -> state.copy(
                    selectionStep = SelectionStep.Faculty,
                    selectedFaculty = null,
                    selectedProgram = null,
                    plans = emptyList(),
                    error = null
                )
                SelectionStep.Plan -> state.copy(
                    selectionStep = SelectionStep.Program,
                    selectedProgram = null,
                    plans = emptyList(),
                    error = null
                )
            }
        }
    }

    fun choosePlan(plan: Plan) = launchLoading {
        repository.selectPlan(plan.id)
        loadHome(plan.id)
    }

    fun changePlan() {
        _uiState.update {
            it.copy(
                screen = AppScreen.PlanSelection,
                selectionStep = SelectionStep.Faculty,
                selectedFaculty = null,
                selectedProgram = null,
                plans = emptyList(),
                error = null
            )
        }
        if (_uiState.value.programs.isEmpty()) loadPrograms()
    }

    fun selectSemester(semester: Int) = _uiState.update { it.copy(selectedSemester = semester) }

    fun setGrade(courseId: Long, grade: String?) {
        val previous = _uiState.value.grades
        val updated = previous.toMutableMap().apply {
            if (grade == null) remove(courseId) else put(courseId, grade)
        }
        _uiState.update { it.copy(grades = updated, error = null) }
        viewModelScope.launch {
            runCatching {
                if (grade == null) repository.removeGrade(courseId)
                else repository.saveGrade(courseId, grade)
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(grades = previous, message = throwable.userMessage())
                }
            }
        }
    }

    fun signOut() = launchLoading {
        repository.signOut()
        _uiState.value = AppUiState(screen = AppScreen.Auth)
    }

    fun clearMessage() = _uiState.update { it.copy(message = null) }

    fun retry() {
        _uiState.update { it.copy(error = null) }
        when (_uiState.value.screen) {
            AppScreen.Auth -> Unit
            AppScreen.PlanSelection -> {
                val current = _uiState.value
                if (current.selectionStep == SelectionStep.Plan && current.selectedProgram != null) {
                    selectProgram(current.selectedProgram)
                } else {
                    loadPrograms()
                }
            }
            else -> bootstrap()
        }
    }

    private fun bootstrap() {
        if (repository.session == null) {
            _uiState.update { it.copy(screen = AppScreen.Auth) }
            return
        }
        _uiState.update { it.copy(email = repository.session?.email.orEmpty()) }
        viewModelScope.launch {
            runCatching { openUserContent() }
                .onFailure { throwable ->
                    _uiState.update { it.copy(screen = AppScreen.Loading, error = throwable.userMessage()) }
                }
        }
    }

    private suspend fun openUserContent() {
        _uiState.update { it.copy(screen = AppScreen.Loading, loading = true, error = null) }
        val profile = repository.profile()
        if (profile == null) {
            _uiState.update { it.copy(screen = AppScreen.PlanSelection, loading = false) }
            loadProgramsSuspend()
        } else {
            loadHome(profile.selectedPlanId)
        }
    }

    private fun loadPrograms() = launchLoading { loadProgramsSuspend() }

    private suspend fun loadProgramsSuspend() {
        val programs = repository.programs()
        _uiState.update {
            it.copy(
                screen = AppScreen.PlanSelection,
                selectionStep = SelectionStep.Faculty,
                selectedFaculty = null,
                selectedProgram = null,
                programs = programs,
                loading = false
            )
        }
    }

    private suspend fun loadHome(planId: Long) {
        val courses = repository.courses(planId)
        val grades = repository.grades().associate { it.planCourseId to it.grade }
        val firstSemester = courses.minOfOrNull { it.semester } ?: 1
        _uiState.update {
            it.copy(
                screen = AppScreen.Home,
                loading = false,
                courses = courses,
                grades = grades,
                selectedSemester = firstSemester,
                selectionStep = SelectionStep.Faculty,
                selectedFaculty = null,
                selectedProgram = null,
                plans = emptyList(),
                error = null
            )
        }
    }

    private fun launchLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching { block() }
                .onFailure { throwable ->
                    _uiState.update { it.copy(loading = false, error = throwable.userMessage()) }
                }
        }
    }
}

private fun Throwable.userMessage(): String = message ?: "Beklenmeyen bir hata oluştu"

class AppViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = AppViewModel(repository) as T
}
