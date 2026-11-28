package com.example.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.domain.ReportConfig
import com.example.ui.components.ActivityCard
import com.example.ui.components.ApprenticesPickerSheet
import com.example.ui.components.ApprenticesTriggerField
import com.example.ui.components.FieldErrorText
import com.example.ui.components.FieldLabel
import com.example.ui.components.ForemanPickerSheet
import com.example.ui.components.ForemanTriggerField
import com.example.ui.components.HistoryBottomSheet
import com.example.ui.components.IroxCard
import com.example.ui.components.IroxInputField
import com.example.ui.components.IroxToastOverlay
import com.example.ui.components.ProjectQuickSuggestions
import com.example.ui.components.TimePairField
import com.example.ui.components.UnitPickerSheet
import com.example.ui.theme.IroxTheme

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DailyReportScreen(
    viewModel: DailyReportViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = IroxTheme.colors
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    val requesters = remember {
        ScrollAnchor.entries.associateWith { BringIntoViewRequester() }
    }

    LaunchedEffect(state.scrollRequest?.id) {
        val req = state.scrollRequest ?: return@LaunchedEffect
        if (req.anchor == ScrollAnchor.TOP) {
            scrollState.animateScrollTo(0)
        } else {
            requesters[req.anchor]?.bringIntoView()
        }
        viewModel.clearScrollRequest()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBackground)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .navigationBarsPadding()
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Forest Header with Lime Accent Border
            IroxHeader(
                hasHistory = state.recentReports.isNotEmpty(),
                onOpenHistory = { viewModel.openSheet(ActiveSheet.History) },
                onResetForm = {
                    focusManager.clearFocus()
                    viewModel.resetForm()
                }
            )

            // Main Form Column (max 560dp centered, overlapping header by 14dp)
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .offset(y = (-14).dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Card 1: Time, Project, Foreman, Apprentices
                IroxCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        TimePairField(
                            label = stringResource(R.string.label_start_time),
                            hour = state.startHour,
                            minute = state.startMinute,
                            preview = state.startTimePreview,
                            error = state.startTimeError,
                            onHourChange = viewModel::onStartHourChange,
                            onMinuteChange = viewModel::onStartMinuteChange,
                            hourTag = "start_hour_input",
                            minuteTag = "start_minute_input",
                            modifier = Modifier
                                .weight(1f)
                                .bringIntoViewRequester(requesters.getValue(ScrollAnchor.START_TIME))
                        )
                        TimePairField(
                            label = stringResource(R.string.label_end_time),
                            hour = state.endHour,
                            minute = state.endMinute,
                            preview = state.endTimePreview,
                            error = state.endTimeError,
                            onHourChange = viewModel::onEndHourChange,
                            onMinuteChange = viewModel::onEndMinuteChange,
                            hourTag = "end_hour_input",
                            minuteTag = "end_minute_input",
                            modifier = Modifier
                                .weight(1f)
                                .bringIntoViewRequester(requesters.getValue(ScrollAnchor.END_TIME))
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Project Name
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(requesters.getValue(ScrollAnchor.PROJECT))
                    ) {
                        FieldLabel(text = stringResource(R.string.label_project))
                        IroxInputField(
                            value = state.project,
                            onValueChange = viewModel::onProjectChange,
                            placeholder = stringResource(R.string.hint_project),
                            testTag = "project_input",
                            isError = !state.projectError.isNullOrBlank(),
                            imeAction = ImeAction.Next
                        )
                        ProjectQuickSuggestions(
                            currentProject = state.project,
                            onSelectProject = viewModel::onProjectChange
                        )
                        FieldErrorText(error = state.projectError)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Foreman Picker
                    ForemanTriggerField(
                        selectedForeman = state.foreman,
                        error = state.foremanError,
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.openSheet(ActiveSheet.Foreman)
                        },
                        modifier = Modifier.bringIntoViewRequester(requesters.getValue(ScrollAnchor.FOREMAN))
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Apprentices Picker
                    ApprenticesTriggerField(
                        selectedApprentices = state.apprentices,
                        error = state.apprenticesError,
                        onOpenSheet = {
                            focusManager.clearFocus()
                            viewModel.openSheet(ActiveSheet.Apprentices)
                        },
                        onRemoveApprentice = viewModel::onRemoveApprentice,
                        modifier = Modifier.bringIntoViewRequester(requesters.getValue(ScrollAnchor.APPRENTICES))
                    )
                }

                // Activities Section Header
                Text(
                    text = stringResource(R.string.section_activities),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.headerBg,
                    modifier = Modifier.padding(top = 8.dp, start = 2.dp, end = 2.dp)
                )

                // 4 Activity Cards
                state.activities.forEachIndexed { index, activityState ->
                    val anchor = when (index) {
                        0 -> ScrollAnchor.ACTIVITY_0
                        1 -> ScrollAnchor.ACTIVITY_1
                        2 -> ScrollAnchor.ACTIVITY_2
                        else -> ScrollAnchor.ACTIVITY_3
                    }
                    ActivityCard(
                        index = index,
                        label = ReportConfig.ACTIVITY_LABELS.getOrElse(index) { "فعالیت ${index + 1}" },
                        state = activityState,
                        onTitleChange = { viewModel.onActivityTitleChange(index, it) },
                        onQuantityChange = { viewModel.onActivityQuantityChange(index, it) },
                        onOpenUnitPicker = {
                            focusManager.clearFocus()
                            viewModel.openSheet(ActiveSheet.Unit(index))
                        },
                        onDurationHourChange = { viewModel.onActivityDurationHourChange(index, it) },
                        onDurationMinuteChange = { viewModel.onActivityDurationMinuteChange(index, it) },
                        modifier = Modifier.bringIntoViewRequester(requesters.getValue(anchor))
                    )
                }

                // Extra Notes Card
                IroxCard {
                    FieldLabel(text = stringResource(R.string.label_notes))
                    IroxInputField(
                        value = state.notes,
                        onValueChange = viewModel::onNotesChange,
                        placeholder = stringResource(R.string.hint_notes),
                        testTag = "notes_input",
                        singleLine = false,
                        minHeight = 92.dp,
                        imeAction = ImeAction.Default
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Submit CTA Button
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.submit()
                    },
                    enabled = !state.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 58.dp)
                        .testTag("submit_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.headerBg,
                        contentColor = colors.headerText,
                        disabledContainerColor = colors.headerBg.copy(alpha = 0.78f),
                        disabledContentColor = colors.headerText.copy(alpha = 0.9f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 1.dp
                    )
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.headerText
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = stringResource(R.string.btn_submitting),
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.btn_submit),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Bottom Floating Toast
        IroxToastOverlay(
            toast = state.toast,
            onDismiss = viewModel::dismissToast,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Active Bottom Sheets
    when (val sheet = state.activeSheet) {
        is ActiveSheet.Foreman -> {
            ForemanPickerSheet(
                currentSelection = state.foreman,
                onConfirm = viewModel::onForemanSelected,
                onDismiss = viewModel::closeSheet
            )
        }
        is ActiveSheet.Apprentices -> {
            ApprenticesPickerSheet(
                currentSelection = state.apprentices,
                onConfirm = viewModel::onApprenticesConfirmed,
                onDismiss = viewModel::closeSheet
            )
        }
        is ActiveSheet.Unit -> {
            val idx = sheet.activityIndex
            UnitPickerSheet(
                activityIndex = idx,
                currentUnit = state.activities.getOrNull(idx)?.unit ?: ReportConfig.DEFAULT_UNIT,
                onSelect = { unit -> viewModel.onActivityUnitSelected(idx, unit) },
                onDismiss = viewModel::closeSheet
            )
        }
        is ActiveSheet.History -> {
            HistoryBottomSheet(
                reports = state.recentReports,
                onReuse = viewModel::reuseReport,
                onDelete = viewModel::deleteHistoryReport,
                onDismiss = viewModel::closeSheet
            )
        }
        null -> Unit
    }
}

@Composable
private fun IroxHeader(
    hasHistory: Boolean,
    onOpenHistory: () -> Unit,
    onResetForm: () -> Unit
) {
    val colors = IroxTheme.colors
    val headerShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
    val limeColor = colors.accentLime

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(headerShape)
            .background(colors.headerBg)
            .drawBehind {
                // Draw subtle 2.5dp lime accent along the rounded bottom border
                val strokeWidth = 2.5.dp.toPx()
                val radius = 22.dp.toPx()
                drawLine(
                    color = limeColor,
                    start = Offset(radius, size.height - strokeWidth / 2f),
                    end = Offset(size.width - radius, size.height - strokeWidth / 2f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                drawArc(
                    color = limeColor,
                    startAngle = 0f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(size.width - radius * 2, size.height - radius * 2 - strokeWidth / 2f),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth)
                )
                drawArc(
                    color = limeColor,
                    startAngle = 90f,
                    sweepAngle = 90f,
                    useCenter = false,
                    topLeft = Offset(0f, size.height - radius * 2 - strokeWidth / 2f),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth)
                )
            }
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 14.dp, bottom = 30.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = stringResource(R.string.brand_irox),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accentLime
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Box {
                        IconButton(
                            onClick = onOpenHistory,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = stringResource(R.string.cd_history),
                                tint = colors.headerSubtitle
                            )
                        }
                        if (hasHistory) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentLime)
                            )
                        }
                    }

                    IconButton(
                        onClick = onResetForm,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = stringResource(R.string.cd_clear_form),
                            tint = colors.headerSubtitle
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.header_title),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.headerText
            )
            Text(
                text = stringResource(R.string.header_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.headerSubtitle,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
