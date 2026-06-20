package com.example.itu_gpa_app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.itu_gpa_app.data.model.Plan
import com.example.itu_gpa_app.data.model.PlanCourse
import com.example.itu_gpa_app.data.model.Program
import com.example.itu_gpa_app.domain.GpaCalculator
import com.example.itu_gpa_app.domain.CatalogSelection
import java.util.Locale

@Composable
fun AppRoot(viewModel: AppViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AnimatedContent(targetState = state.screen, label = "screen") { screen ->
        when (screen) {
            AppScreen.Loading -> LoadingScreen(state.error, viewModel::retry)
            AppScreen.Auth -> AuthScreen(state, viewModel)
            AppScreen.PlanSelection -> PlanSelectionScreen(state, viewModel)
            AppScreen.Home -> HomeScreen(state, viewModel)
        }
    }
}

@Composable
private fun LoadingScreen(error: String?, retry: () -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(
            modifier = Modifier.align(Alignment.Center).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (error == null) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.dp)
                Spacer(Modifier.height(20.dp))
                Text("Ders planın hazırlanıyor", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text("Bir şeyler yolunda gitmedi", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(error, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(20.dp))
                Button(onClick = retry) { Text("Tekrar dene") }
            }
        }
    }
}

@Composable
private fun AuthScreen(state: AppUiState, viewModel: AppViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val focus = LocalFocusManager.current
    val submit = { focus.clearFocus(); viewModel.authenticate(email, password) }

    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)
            .statusBarsPadding().navigationBarsPadding().padding(24.dp)
    ) {
        Column(Modifier.align(Alignment.Center).fillMaxWidth()) {
            Text("İTÜ", style = MaterialTheme.typography.labelLarge)
            Text("GPA", style = MaterialTheme.typography.displayLarge)
            Text(
                if (state.registerMode) "Hesabını oluştur, ders planını yanında taşı."
                else "Derslerin, notların ve ortalaman tek yerde.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("E-posta") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Şifre") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (email.isNotBlank() && password.length >= 6) submit() }),
                shape = RoundedCornerShape(14.dp)
            )
            state.error?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = submit,
                enabled = !state.loading && email.isNotBlank() && password.length >= 6,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (state.loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (state.registerMode) "Hesap oluştur" else "Giriş yap")
            }
            TextButton(
                onClick = { viewModel.setRegisterMode(!state.registerMode) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (state.registerMode) "Zaten hesabım var" else "Yeni hesap oluştur")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlanSelectionScreen(state: AppUiState, viewModel: AppViewModel) {
    var query by remember { mutableStateOf("") }
    val faculties = remember(state.programs) { CatalogSelection.faculties(state.programs) }
    val facultyPrograms = remember(state.programs, state.selectedFaculty) {
        state.selectedFaculty?.let { CatalogSelection.programsForFaculty(state.programs, it) }.orEmpty()
    }
    val filteredFaculties = remember(query, faculties) {
        if (query.isBlank()) faculties else faculties.filter { it.contains(query, ignoreCase = true) }
    }
    val filteredPrograms = remember(query, facultyPrograms) {
        if (query.isBlank()) facultyPrograms else facultyPrograms.filter {
            it.name.contains(query, true) || it.code.contains(query, true)
        }
    }

    LaunchedEffect(state.selectionStep) { query = "" }

    val title = when (state.selectionStep) {
        SelectionStep.Faculty -> "Fakülteni seç"
        SelectionStep.Program -> "Programını seç"
        SelectionStep.Plan -> "Ders planını seç"
    }
    val description = when (state.selectionStep) {
        SelectionStep.Faculty -> "Öğrenim gördüğün fakülteyle başlayalım."
        SelectionStep.Program -> state.selectedFaculty.orEmpty()
        SelectionStep.Plan -> state.selectedProgram?.name.orEmpty()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (state.selectionStep != SelectionStep.Faculty) {
                        TextButton(onClick = viewModel::previousSelectionStep) { Text("Geri") }
                    }
                },
                actions = { TextButton(onClick = viewModel::signOut) { Text("Çıkış") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(horizontal = 20.dp)) {
            Text(
                description,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(20.dp))

            if (state.selectionStep != SelectionStep.Plan) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(if (state.selectionStep == SelectionStep.Faculty) "Fakülte ara" else "Program ara")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                Spacer(Modifier.height(16.dp))
            }

            when {
                state.loading -> ListSkeleton()
                state.error != null -> EmptyCatalog(
                    title = "Katalog yüklenemedi",
                    detail = state.error,
                    onRetry = viewModel::retry
                )
                state.selectionStep == SelectionStep.Faculty && filteredFaculties.isEmpty() -> EmptyCatalog(
                    title = if (state.programs.isEmpty()) "Katalog verisine erişilemiyor" else "Fakülte bulunamadı",
                    detail = if (state.programs.isEmpty())
                        "Supabase katalog SELECT politikalarını kontrol edip yeniden deneyin."
                    else "Arama kelimesini değiştirin.",
                    onRetry = if (state.programs.isEmpty()) viewModel::retry else null
                )
                state.selectionStep == SelectionStep.Program && filteredPrograms.isEmpty() -> EmptyCatalog(
                    title = "Program bulunamadı",
                    detail = "Bu fakülteye bağlı bir program görünmüyor.",
                    onRetry = null
                )
                state.selectionStep == SelectionStep.Plan && state.plans.isEmpty() -> EmptyCatalog(
                    title = "Ders planı bulunamadı",
                    detail = "Bu program için Supabase'de kayıtlı plan görünmüyor.",
                    onRetry = viewModel::retry
                )
                state.selectionStep == SelectionStep.Faculty -> LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredFaculties, key = { it }) { faculty ->
                        FacultyRow(faculty) { viewModel.selectFaculty(faculty) }
                    }
                }
                state.selectionStep == SelectionStep.Program -> LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredPrograms, key = { it.id }) { program ->
                        ProgramRow(program) { viewModel.selectProgram(program) }
                    }
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.plans, key = { it.id }) { plan ->
                        PlanRow(plan) { viewModel.choosePlan(plan) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FacultyRow(faculty: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("FAKÜLTE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(faculty, style = MaterialTheme.typography.titleMedium)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun ProgramRow(program: Program, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(program.code, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Text(program.name, style = MaterialTheme.typography.titleMedium)
                Text(program.facultyName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun PlanRow(plan: Plan, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(plan.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("Seç", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun ListSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(5) {
            Box(
                Modifier.fillMaxWidth().height(86.dp).clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
    }
}

@Composable
private fun EmptyCatalog(title: String, detail: String, onRetry: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (onRetry != null) {
            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = onRetry) { Text("Tekrar dene") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(state: AppUiState, viewModel: AppViewModel) {
    val snackbar = remember { SnackbarHostState() }
    val semesters = remember(state.courses) { state.courses.map { it.semester }.distinct().sorted() }
    val semesterCourses = state.courses.filter { it.semester == state.selectedSemester }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Column { Text("İTÜ GPA", style = MaterialTheme.typography.titleMedium); Text(state.email, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
                actions = {
                    TextButton(onClick = viewModel::changePlan) { Text("Planı değiştir") }
                    TextButton(onClick = viewModel::signOut) { Text("Çıkış") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                GpaHero(state.courses, state.grades)
                Spacer(Modifier.height(14.dp))
                Text("Yarıyıllar", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(semesters) { semester ->
                        val selected = semester == state.selectedSemester
                        FilterChip(
                            modifier = Modifier.height(40.dp),
                            selected = selected,
                            onClick = { viewModel.selectSemester(semester) },
                            label = { Text("$semester. yarıyıl") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = BorderStroke(
                                .5.dp,
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = .35f)
                                else MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            item {
                SemesterSummary(semesterCourses, state.grades, state.selectedSemester)
            }
            items(semesterCourses, key = { it.id }) { course ->
                CourseRow(course, state.grades[course.id]) { grade -> viewModel.setGrade(course.id, grade) }
            }
        }
    }
}

@Composable
private fun GpaHero(courses: List<PlanCourse>, grades: Map<Long, String>) {
    val gpa = GpaCalculator.calculate(courses, grades)
    val gradedCredits = GpaCalculator.gradedCredits(courses, grades)
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) {
            Text("GENEL ORTALAMA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(gpa?.format() ?: "—", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Text(
                if (gpa == null) "İlk notunu ekleyerek hesaplamaya başla."
                else "${gradedCredits.creditText()} kredi değerlendirildi",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SemesterSummary(courses: List<PlanCourse>, grades: Map<Long, String>, semester: Int) {
    val gpa = GpaCalculator.calculate(courses, grades)
    Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.weight(1f)) {
            Text("$semester. yarıyıl", style = MaterialTheme.typography.headlineMedium)
            Text("${courses.size} ders", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("Dönem GPA", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(gpa?.format() ?: "—", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun CourseRow(course: PlanCourse, grade: String?, onGrade: (String?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(course.code ?: "SEÇMELİ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(3.dp))
                Text(course.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(6.dp))
                Text("${course.credit.creditText()} kredi", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(12.dp))
            Box {
                val gradeShape = RoundedCornerShape(10.dp)
                Box(
                    Modifier.clip(gradeShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = 1.dp,
                            color = if (grade == null) MaterialTheme.colorScheme.outline
                            else MaterialTheme.colorScheme.primary.copy(alpha = .45f),
                            shape = gradeShape
                        )
                        .clickable { expanded = true }
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val point = if (grade != null) GpaCalculator.gradePoints[grade] else null
                    val text = if (grade != null && point != null) String.format(Locale.US, "%s (%.2f)", grade, point) else "Not Seç"
                    Text(
                        text,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (grade == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.heightIn(max = 280.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    DropdownMenuItem(
                        text = { Text("- (Notu Kaldır)") },
                        onClick = { onGrade(null); expanded = false }
                    )
                    GpaCalculator.gradePoints.forEach { (g, p) ->
                        DropdownMenuItem(
                            text = { Text(String.format(Locale.US, "%s (%.2f)", g, p)) },
                            onClick = { onGrade(g); expanded = false }
                        )
                    }
                }
            }
        }
    }
}

private fun Double.format(): String = String.format(Locale.US, "%.2f", this)
private fun Double.creditText(): String = if (this % 1.0 == 0.0) toInt().toString() else String.format(Locale.US, "%.1f", this)
