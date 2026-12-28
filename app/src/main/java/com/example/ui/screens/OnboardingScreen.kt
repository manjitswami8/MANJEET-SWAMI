package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EducationBoard
import com.example.data.OfficialCurriculumCatalog
import com.example.data.StudentProfile
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    boards: List<EducationBoard>,
    initialProfile: StudentProfile?,
    defaultName: String,
    isEditing: Boolean,
    isBusy: Boolean,
    onBack: (() -> Unit)? = null,
    onSave: (
        displayName: String,
        boardId: String,
        classLevel: Int,
        medium: String,
        dailyGoalMinutes: Int,
        selectedSubjectIds: List<String>,
    ) -> Unit,
) {
    var name by remember(initialProfile, defaultName) {
        mutableStateOf(initialProfile?.displayName?.ifBlank { defaultName } ?: defaultName)
    }
    var selectedBoardId by remember(initialProfile) {
        mutableStateOf(initialProfile?.boardId ?: "cbse")
    }
    var selectedClass by remember(initialProfile) {
        mutableIntStateOf(initialProfile?.classLevel?.toInt() ?: 10)
    }
    var selectedMedium by remember(initialProfile) {
        mutableStateOf(initialProfile?.medium ?: "English")
    }
    var dailyGoal by remember(initialProfile) {
        mutableFloatStateOf((initialProfile?.dailyGoalMinutes ?: 45L).toFloat())
    }
    val availableSubjects = remember(selectedBoardId, selectedClass) {
        OfficialCurriculumCatalog.subjectsFor(selectedBoardId, selectedClass)
    }
    var selectedSubjectIds by remember(selectedBoardId, selectedClass, initialProfile) {
        val initial = initialProfile?.selectedSubjectIds
            ?.filter { id -> availableSubjects.any { it.id == id } }
            .orEmpty()
        mutableStateOf(
            if (initial.isNotEmpty()) initial.toSet()
            else availableSubjects.take(5).map { it.id }.toSet()
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isEditing && onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("onboarding_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Go back")
                    }
                }
                Column {
                    Text(
                        text = if (isEditing) "Update Study Profile" else "Personalize Your Learning",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Choose your board, class, medium, and subjects.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) name = it },
                label = { Text("Student Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("student_name_input")
            )

            // Education Board
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Education Board", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    boards.forEach { board ->
                        FilterChip(
                            selected = selectedBoardId == board.id,
                            onClick = { selectedBoardId = board.id },
                            label = { Text(board.name) },
                            leadingIcon = if (selectedBoardId == board.id) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.testTag("board_chip_${board.id}")
                        )
                    }
                }
            }

            // Class 1-12
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select Class (1–12)", style = MaterialTheme.typography.titleMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..12).forEach { cls ->
                        val active = selectedClass == cls
                        Surface(
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                1.dp,
                                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedClass = cls }
                                .testTag("class_chip_$cls")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$cls",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Medium
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Study Medium", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English", "Hindi", "Bilingual").forEach { medium ->
                        FilterChip(
                            selected = selectedMedium == medium,
                            onClick = { selectedMedium = medium },
                            label = { Text(medium) },
                            modifier = Modifier.testTag("medium_chip_${medium.lowercase()}")
                        )
                    }
                }
            }

            // Daily Goal
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Study Goal", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${dailyGoal.roundToInt()} min/day",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = dailyGoal,
                        onValueChange = { dailyGoal = it },
                        valueRange = 15f..180f,
                        steps = 10,
                        modifier = Modifier.testTag("daily_goal_slider")
                    )
                }
            }

            // Subjects Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Your Subjects (${selectedSubjectIds.size} selected)",
                    style = MaterialTheme.typography.titleMedium
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableSubjects.forEach { subject ->
                        val picked = subject.id in selectedSubjectIds
                        FilterChip(
                            selected = picked,
                            onClick = {
                                selectedSubjectIds = if (picked && selectedSubjectIds.size > 1) {
                                    selectedSubjectIds - subject.id
                                } else {
                                    selectedSubjectIds + subject.id
                                }
                            },
                            label = { Text(subject.name) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    onSave(
                        name.trim().ifBlank { defaultName.ifBlank { "Student" } },
                        selectedBoardId,
                        selectedClass,
                        selectedMedium,
                        dailyGoal.roundToInt(),
                        selectedSubjectIds.toList()
                    )
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_onboarding_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (isEditing) "Save Changes" else "Start Learning",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
