package com.example.ui

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DailyProgress
import com.example.data.GitaQuote
import com.example.data.GitaQuotesRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SadhanaCalendarScreen(viewModel: DailyTrackerViewModel) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val progress by viewModel.currentProgress.collectAsState()
    val quote by viewModel.currentQuote.collectAsState()
    val streak by viewModel.streakCount.collectAsState()
    
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var showAllQuotesDialog by remember { mutableStateOf(false) }

    // Floating scroll controller state
    val scrollState = rememberScrollState()

    // Setup dates for calendar strip (loads 15 days surrounding current calendar date)
    val calendarDays = remember(selectedDate) {
        getCalendarStripDays(selectedDate)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.saveProgress(progress)
                    // Feedback notification can be standard Toast
                    android.widget.Toast.makeText(context, "Sadhana progress saved for selected date!", android.widget.Toast.LENGTH_SHORT).show()
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .testTag("save_progress_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Done, contentDescription = "Save Progress")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Sadhana Log", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            // 1. Devotional Header Banner area with Immersive UI Styling
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
            ) {
                // Background Illustration
                Image(
                    painter = painterResource(id = R.drawable.img_krishna_gita_1779964002074),
                    contentDescription = "Sri Krishna Arjuna Discourse",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // High-fidelity vertical gradient overlay from deep transparent to pure background pigment
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.2f),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                )

                // Streak counter badge top left for balanced asymmetry
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 20.dp, start = 16.dp)
                        .background(
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🔥", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$streak Days Sadhana",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Peacock Emblem Avatar - Round, golden-orange gradient badge on the Right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 16.dp, end = 16.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFFFD700), // Pure gold start
                                    Color(0xFFFF8C00)  // Deep holy orange end
                                )
                            )
                        )
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🦚", fontSize = 24.sp)
                }

                // Title and formatted date in bottom-left anchor
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
                ) {
                    // Date formatted uppercase uppercase and tracking
                    val dateFormatted = remember(selectedDate) {
                        try {
                            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            val date = parser.parse(selectedDate)
                            val dayOfWeek = SimpleDateFormat("EEEE", Locale.getDefault()).format(date ?: Date())
                            val monthDay = SimpleDateFormat("MMM d", Locale.getDefault()).format(date ?: Date())
                            "$monthDay • $dayOfWeek".uppercase(Locale.getDefault())
                        } catch (e: Exception) {
                            selectedDate.uppercase(Locale.getDefault())
                        }
                    }

                    Text(
                        text = dateFormatted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        letterSpacing = 2.sp
                    )
                    
                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Jai Shri Krishna",
                        fontSize = 28.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "Under the sacred guidance of Srimad Bhagavad Gita",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            // 2. Horizontal Calendar Strip Picker
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                ),
                shape = RoundedCornerShape(16.dp),
                border = borderBrush()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SELECT DATE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(start = 8.dp)
                        )

                        IconButton(
                            onClick = {
                                // Launch standard Android date picker dialog
                                showDatePicker(context, selectedDate) { year, month, day ->
                                    val newDateStr = String.format(Locale.getDefault(), "%d-%02d-%02d", year, month + 1, day)
                                    viewModel.selectDate(newDateStr)
                                }
                            },
                            modifier = Modifier.testTag("calendar_picker_icon")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Pick Custom Date",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Horizontal Days Scroller
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(calendarDays) { day ->
                            val isSelected = day.dateString == selectedDate
                            val isToday = day.isToday
                            
                            Box(
                                modifier = Modifier
                                    .size(width = 54.dp, height = 75.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else if (isToday) 1.5.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.secondary
                                        else if (isToday) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.selectDate(day.dateString)
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = day.dayOfWeek,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = day.dayOfMonth,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Bhagavad Gita Daily Quote Inspiration Card (with expander detail)
            GitaQuoteCard(
                quote = quote,
                onViewAllQuotes = { showAllQuotesDialog = true }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Tab selection structure for current date trackers
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column {
                    TabRow(
                        selectedTabIndex = activeTab,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        indicator = { tabPositions ->
                            if (activeTab < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                                    color = MaterialTheme.colorScheme.primary,
                                    height = 3.dp
                                )
                            }
                        }
                    ) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { Text("🏋️‍♂️ GYM", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { Text("🎥 YOUTUBE", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        )
                        Tab(
                            selected = activeTab == 2,
                            onClick = { activeTab = 2 },
                            text = { Text("📚 MPC", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        when (activeTab) {
                            0 -> GymTrackerView(
                                progress = progress,
                                onUpdate = { updated -> viewModel.saveProgress(updated) }
                            )
                            1 -> YouTubeTrackerView(
                                progress = progress,
                                onUpdate = { updated -> viewModel.saveProgress(updated) }
                            )
                            2 -> MpcTrackerView(
                                progress = progress,
                                onUpdate = { updated -> viewModel.saveProgress(updated) }
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(120.dp)) // Cushion for FAB placement
        }
    }

    // Modal List of All Bhagavad Gita quotes for reference/guidance
    if (showAllQuotesDialog) {
        AllQuotesDialog(
            onDismiss = { showAllQuotesDialog = false },
            currentlySelectedQuote = quote
        )
    }
}

// ---------------------- Sub-Composables ----------------------

@Composable
fun GitaQuoteCard(quote: GitaQuote, onViewAllQuotes: () -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        shape = RoundedCornerShape(24.dp),
        border = borderBrush()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Saffron background pill tag matching Immersive UI
                Box(
                    modifier = Modifier
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(100.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(100.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Verse of the Day",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.2.sp
                    )
                }

                TextButton(
                    onClick = onViewAllQuotes
                ) {
                    Text(
                        "All Verses",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sanskrit text in elegant displayed font
            Text(
                text = "\"${quote.sanskrit.trim()}\"",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Serif,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // English translation with vertical accent bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(38.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            ),
                            shape = RoundedCornerShape(2.dp)
                        )
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = quote.translation,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    lineHeight = 17.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Expandable block for daily application guide
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { isExpanded = !isExpanded }
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Guidance Information",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Krishna's Wisdom for your Sadhana",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = if (isExpanded) "▲ Tap to collapse" else "▼ Tap to view Guidance",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = fadeIn(animationSpec = spring()),
                    exit = fadeOut(animationSpec = spring())
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = quote.application,
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

// 4.1 Gym Sadhana tracker panel view
@Composable
fun GymTrackerView(progress: DailyProgress, onUpdate: (DailyProgress) -> Unit) {
    var workoutDone by remember(progress) { mutableStateOf(progress.gymCompleted) }
    var weightStr by remember(progress) { mutableStateOf(if (progress.gymWeight > 0) progress.gymWeight.toString() else "") }
    var exercises by remember(progress) { mutableStateOf(progress.gymExercises) }
    var duration by remember(progress) { mutableIntStateOf(progress.gymDuration) }
    var gymNotes by remember(progress) { mutableStateOf(progress.gymNotes) }

    // Quick Select chips list for exercises
    val commonExercises = listOf("Squats", "Bench Press", "Deadlifts", "Shoulder Press", "Cardio Run", "Abs Core", "Biceps/Triceps")

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    workoutDone = !workoutDone
                    onUpdate(progress.copy(gymCompleted = workoutDone))
                }
                .padding(vertical = 4.dp)
        ) {
            Checkbox(
                checked = workoutDone,
                onCheckedChange = {
                    workoutDone = it
                    onUpdate(progress.copy(gymCompleted = it))
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("gym_completed_checkbox")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text("Completed Daily Workout ?", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Mark after completing your physical exercise routine", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Weight Lifted Input
        OutlinedTextField(
            value = weightStr,
            onValueChange = { newVal ->
                weightStr = newVal
                val floatWt = newVal.toFloatOrNull() ?: 0.0f
                onUpdate(progress.copy(gymWeight = floatWt))
            },
            label = { Text("Lift Weight / Body Weight (kg)") },
            placeholder = { Text("e.g. 75") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gym_weight_input"),
            colors = customTextFieldColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Workout duration slider
        Text(
            text = "Workout Duration: $duration Mins",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Slider(
            value = duration.toFloat(),
            onValueChange = { newVal ->
                duration = newVal.toInt()
                onUpdate(progress.copy(gymDuration = duration))
            },
            valueRange = 0f..180f,
            steps = 11,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Pick Exercise Chips labels
        Text(
            text = "Tap to Record Exercises:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        // Wrap rows to construct chips layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Display first few chips
            commonExercises.take(4).forEach { ex ->
                val included = exercises.contains(ex, ignoreCase = true)
                InputChip(
                    selected = included,
                    onClick = {
                        exercises = if (included) {
                            exercises.replace(ex, "").replace(", ,", ",").trim(',', ' ')
                        } else {
                            if (exercises.isEmpty()) ex else "$exercises, $ex"
                        }
                        onUpdate(progress.copy(gymExercises = exercises))
                    },
                    label = { Text(ex, fontSize = 11.sp) },
                    colors = InputChipDefaults.inputChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(30.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            commonExercises.drop(4).forEach { ex ->
                val included = exercises.contains(ex, ignoreCase = true)
                InputChip(
                    selected = included,
                    onClick = {
                        exercises = if (included) {
                            exercises.replace(ex, "").replace(", ,", ",").trim(',', ' ')
                        } else {
                            if (exercises.isEmpty()) ex else "$exercises, $ex"
                        }
                        onUpdate(progress.copy(gymExercises = exercises))
                    },
                    label = { Text(ex, fontSize = 11.sp) },
                    colors = InputChipDefaults.inputChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Exercises Full Text Area
        OutlinedTextField(
            value = exercises,
            onValueChange = {
                exercises = it
                onUpdate(progress.copy(gymExercises = it))
            },
            label = { Text("Exercises List / Sets completed") },
            placeholder = { Text("Specify exercise name, reps & sets...") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp),
            colors = customTextFieldColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = gymNotes,
            onValueChange = {
                gymNotes = it
                onUpdate(progress.copy(gymNotes = it))
            },
            label = { Text("Workout Notes (Recovery, limits reached)") },
            placeholder = { Text("How energetic did you feel today?") },
            modifier = Modifier.fillMaxWidth(),
            colors = customTextFieldColors()
        )
    }
}

// 4.2 YouTube Creator tracker panel view
@Composable
fun YouTubeTrackerView(progress: DailyProgress, onUpdate: (DailyProgress) -> Unit) {
    var ytDone by remember(progress) { mutableStateOf(progress.ytCompleted) }
    var title by remember(progress) { mutableStateOf(progress.ytVideoTitle) }
    var viewsStr by remember(progress) { mutableStateOf(if (progress.ytViews > 0) progress.ytViews.toString() else "") }
    var subsStr by remember(progress) { mutableStateOf(if (progress.ytSubscribers > 0) progress.ytSubscribers.toString() else "") }
    var stage by remember(progress) { mutableStateOf(progress.ytStage) }
    var notes by remember(progress) { mutableStateOf(progress.ytNotes) }

    val stagesList = listOf("Scripting", "Recording", "Editing", "Uploading", "Published")

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    ytDone = !ytDone
                    onUpdate(progress.copy(ytCompleted = ytDone))
                }
                .padding(vertical = 4.dp)
        ) {
            Checkbox(
                checked = ytDone,
                onCheckedChange = {
                    ytDone = it
                    onUpdate(progress.copy(ytCompleted = it))
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("yt_completed_checkbox")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text("Worked on your Creator Journey ?", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Mark if you invested focus on your YouTube content goals", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Running Video concept/ideas
        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                onUpdate(progress.copy(ytVideoTitle = it))
            },
            label = { Text("Current Video Title / Concept Name") },
            placeholder = { Text("e.g. My Gym Progress Journey Episode 1") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("yt_title_input"),
            colors = customTextFieldColors()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Production Stages
        Text(
            text = "Content Production Stage: $stage",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(stagesList) { st ->
                val active = stage == st
                InputChip(
                    selected = active,
                    onClick = {
                        stage = if (active) "None" else st
                        onUpdate(progress.copy(ytStage = stage))
                    },
                    label = { Text(st, fontSize = 11.sp) },
                    colors = InputChipDefaults.inputChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Daily Views Metric
            OutlinedTextField(
                value = viewsStr,
                onValueChange = { newVal ->
                    viewsStr = newVal
                    val intVal = newVal.toIntOrNull() ?: 0
                    onUpdate(progress.copy(ytViews = intVal))
                },
                label = { Text("Views Tracked") },
                placeholder = { Text("e.g. 1500") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("yt_views_input"),
                colors = customTextFieldColors()
            )

            // Lifetime/Daily Subs Metric
            OutlinedTextField(
                value = subsStr,
                onValueChange = { newVal ->
                    subsStr = newVal
                    val intVal = newVal.toIntOrNull() ?: 0
                    onUpdate(progress.copy(ytSubscribers = intVal))
                },
                label = { Text("Subs Tracked") },
                placeholder = { Text("e.g. 540") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .weight(1f)
                    .testTag("yt_subs_input"),
                colors = customTextFieldColors()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // General creative scribbles
        OutlinedTextField(
            value = notes,
            onValueChange = {
                notes = it
                onUpdate(progress.copy(ytNotes = it))
            },
            label = { Text("Creation Brainstorming / Script Snippets") },
            placeholder = { Text("Write video cues, upload timelines, keyword research tips...") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 90.dp),
            colors = customTextFieldColors()
        )
    }
}

// 4.3 MPC Academic tracker panel view
@Composable
fun MpcTrackerView(progress: DailyProgress, onUpdate: (DailyProgress) -> Unit) {
    var hrsStudied by remember(progress) { mutableStateOf(progress.mpcHoursStudied) }
    
    // Subjects tracking states
    var mathActive by remember(progress) { mutableStateOf(progress.mpcMathsCompleted) }
    var mathTopics by remember(progress) { mutableStateOf(progress.mpcMathsTopics) }
    
    var physActive by remember(progress) { mutableStateOf(progress.mpcPhysicsCompleted) }
    var physTopics by remember(progress) { mutableStateOf(progress.mpcPhysicsTopics) }
    
    var chemActive by remember(progress) { mutableStateOf(progress.mpcChemistryCompleted) }
    var chemTopics by remember(progress) { mutableStateOf(progress.mpcChemistryTopics) }
    
    var scholarlyNotes by remember(progress) { mutableStateOf(progress.mpcNotes) }

    Column(modifier = Modifier.fillMaxWidth()) {
        
        // Studies progress slider
        Text(
            text = "Total Academic Studying: %.1f Hours".format(hrsStudied),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Slider(
            value = hrsStudied,
            onValueChange = { newVal ->
                hrsStudied = newVal
                onUpdate(progress.copy(mpcHoursStudied = hrsStudied))
            },
            valueRange = 0f..12f,
            steps = 23, // Increments of 0.5 hour
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Track Subject Targets:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Math Tracker Card
        SubjectFocusRow(
            subjectName = "📐 Mathematics",
            activeState = mathActive,
            onActiveChange = {
                mathActive = it
                onUpdate(progress.copy(mpcMathsCompleted = it))
            },
            topicText = mathTopics,
            onTopicTextChange = {
                mathTopics = it
                onUpdate(progress.copy(mpcMathsTopics = it))
            },
            hint = "E.g. Limits, Integration, Matrices..."
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Physics Tracker Card
        SubjectFocusRow(
            subjectName = "⚡ Physics",
            activeState = physActive,
            onActiveChange = {
                physActive = it
                onUpdate(progress.copy(mpcPhysicsCompleted = it))
            },
            topicText = physTopics,
            onTopicTextChange = {
                physTopics = it
                onUpdate(progress.copy(mpcPhysicsTopics = it))
            },
            hint = "E.g. Electrostatics, Sound derivation..."
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Chemistry Tracker Card
        SubjectFocusRow(
            subjectName = "🧪 Chemistry",
            activeState = chemActive,
            onActiveChange = {
                chemActive = it
                onUpdate(progress.copy(mpcChemistryCompleted = it))
            },
            topicText = chemTopics,
            onTopicTextChange = {
                chemTopics = it
                onUpdate(progress.copy(mpcChemistryTopics = it))
            },
            hint = "E.g. Organic naming, Thermodynamics..."
        )

        Spacer(modifier = Modifier.height(16.dp))

        // General academic goals/equations
        OutlinedTextField(
            value = scholarlyNotes,
            onValueChange = {
                scholarlyNotes = it
                onUpdate(progress.copy(mpcNotes = it))
            },
            label = { Text("Study Notes / Remaining Chapters List") },
            placeholder = { Text("Write remaining assignments, formulas to look up or upcoming tests...") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 90.dp),
            colors = customTextFieldColors()
        )
    }
}

// Modular helper for individual subject tracking in MPC view
@Composable
fun SubjectFocusRow(
    subjectName: String,
    activeState: Boolean,
    onActiveChange: (Boolean) -> Unit,
    topicText: String,
    onTopicTextChange: (String) -> Unit,
    hint: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(12.dp),
        border = borderBrush()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = activeState,
                    onCheckedChange = onActiveChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                Text(
                    text = subjectName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            AnimatedVisibility(visible = activeState) {
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = "Topics / Chapters studied:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = topicText,
                        onValueChange = onTopicTextChange,
                        placeholder = { Text(hint, fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        singleLine = true,
                        colors = customTextFieldColors()
                    )
                }
            }
        }
    }
}

// ----------------- Model Helpers & Dialogs -----------------

// Helper structure to model Calendar Items in Strip
data class CalendarDay(
    val dateString: String,
    val dayOfWeek: String,
    val dayOfMonth: String,
    val isToday: Boolean
)

// Computes 15 days of context centered on selected date
fun getCalendarStripDays(selectedDateStr: String): List<CalendarDay> {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val baseCal = Calendar.getInstance()
    
    // Try to parse the currently selected date to center around it
    try {
        val parsed = formatter.parse(selectedDateStr)
        if (parsed != null) {
            baseCal.time = parsed
        }
    } catch (e: Exception) {
        // Fallback to today
    }

    val daysList = mutableListOf<CalendarDay>()
    
    // Shift Calendar back by 7 days to initiate loop
    baseCal.add(Calendar.DAY_OF_YEAR, -7)
    
    val todayFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayStr = todayFormatter.format(Date())

    val dayOfWeekFormatter = SimpleDateFormat("E", Locale.getDefault())
    val dayOfMonthFormatter = SimpleDateFormat("d", Locale.getDefault())

    for (i in 0..14) {
        val dateString = formatter.format(baseCal.time)
        val dayOfWeek = dayOfWeekFormatter.format(baseCal.time).uppercase(Locale.getDefault())
        val dayOfMonth = dayOfMonthFormatter.format(baseCal.time)
        val isToday = dateString == todayStr

        daysList.add(
            CalendarDay(
                dateString = dateString,
                dayOfWeek = dayOfWeek,
                dayOfMonth = dayOfMonth,
                isToday = isToday
            )
        )
        baseCal.add(Calendar.DAY_OF_YEAR, 1) // Increment by 1 day
    }

    return daysList
}

// Formats date string "yyyy-MM-dd" to "Thursday, 28 May 2026"
fun formatDisplayDate(dateString: String): String {
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val formatter = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
    return try {
        val date = parser.parse(dateString)
        if (date != null) formatter.format(date) else dateString
    } catch (e: Exception) {
        dateString
    }
}

// Launches native date picker dialog with safe activity context retrieval to prevent BadTokenException crashes
fun showDatePicker(context: android.content.Context, initialDateStr: String, onDateSet: (Int, Int, Int) -> Unit) {
    var activityCtx = context
    var current = context
    while (current is android.content.ContextWrapper) {
        if (current is android.app.Activity) {
            activityCtx = current
            break
        }
        current = current.baseContext
    }

    val formatting = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val calendar = Calendar.getInstance()
    try {
        val parsed = formatting.parse(initialDateStr)
        if (parsed != null) calendar.time = parsed
    } catch (e: Exception) {
        // use default Calendar values
    }

    val year = calendar.get(Calendar.YEAR)
    val month = calendar.get(Calendar.MONTH)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val datePickerDialog = DatePickerDialog(
        activityCtx,
        { _, y, m, d -> onDateSet(y, m, d) },
        year,
        month,
        day
    )
    
    // Design matching colors setup optionally
    datePickerDialog.show()
}

// Dialog that showcases all Srimad Bhagavad Gita quotes
@Composable
fun AllQuotesDialog(onDismiss: () -> Unit, currentlySelectedQuote: GitaQuote) {
    val allQuotes = GitaQuotesRepository.getAllQuotes()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = borderBrush()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🦚 Bhagavad Gita Repository",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = MaterialTheme.colorScheme.secondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    allQuotes.forEach { q ->
                        val isActiveNow = q.id == currentlySelectedQuote.id
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isActiveNow) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                    else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isActiveNow) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(
                                    text = "Chapter ${q.chapter}, Verse ${q.verse} ${if (isActiveNow) "(Selected Today)" else ""}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = q.sanskrit,
                                    fontSize = 12.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Text(
                                    text = q.translation,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Reusable styling helpers
@Composable
fun borderBrush() = androidx.compose.foundation.BorderStroke(
    width = 1.dp,
    brush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun customTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
)
