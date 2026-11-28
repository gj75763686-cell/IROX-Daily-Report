package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ReportConfig
import com.example.ui.ActivityInputState
import com.example.ui.theme.IroxTheme

@Composable
fun IroxCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = IroxTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.cardBackground,
        border = BorderStroke(1.dp, colors.cardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun FieldLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = IroxTheme.colors.labelText,
        modifier = modifier.padding(bottom = 6.dp)
    )
}

@Composable
fun FieldErrorText(error: String?) {
    AnimatedVisibility(visible = !error.isNullOrBlank()) {
        Text(
            text = error.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = IroxTheme.colors.danger,
            modifier = Modifier.padding(top = 6.dp, start = 2.dp, end = 2.dp)
        )
    }
}

@Composable
fun IroxInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    minHeight: Dp = 52.dp,
    textAlign: TextAlign = TextAlign.Start,
    forceLtr: Boolean = false,
    horizontalPadding: Dp = 14.dp,
    verticalPadding: Dp = 12.dp
) {
    val colors = IroxTheme.colors
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        isError -> colors.danger
        isFocused -> MaterialTheme.colorScheme.primary
        else -> colors.inputBorder
    }
    val borderWidth = if (isError || isFocused) 1.5.dp else 1.dp
    val focusHaloModifier = if (isFocused && !isError) {
        Modifier.border(
            width = 3.dp,
            color = colors.accentLime.copy(alpha = 0.28f),
            shape = RoundedCornerShape(14.dp)
        )
    } else {
        Modifier
    }

    val boxDirection = if (forceLtr) LayoutDirection.Ltr else LocalLayoutDirection.current

    Box(
        modifier = modifier
            .then(focusHaloModifier)
            .padding(if (isFocused && !isError) 2.dp else 0.dp)
            .defaultMinSize(minHeight = minHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.inputBackground)
            .border(borderWidth, borderColor, RoundedCornerShape(12.dp))
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides boxDirection) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
                    .onFocusChanged { isFocused = it.isFocused },
                singleLine = singleLine,
                textStyle = MaterialTheme.typography.bodyLarge.merge(
                    TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = textAlign
                    )
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Next) }
                ),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = when (textAlign) {
                            TextAlign.Center -> Alignment.Center
                            else -> Alignment.CenterStart
                        }
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = colors.placeholderText,
                                    textAlign = textAlign
                                ),
                                maxLines = if (singleLine) 1 else 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@Composable
fun TimePairField(
    label: String,
    hour: String,
    minute: String,
    preview: String,
    error: String?,
    onHourChange: (String) -> Unit,
    onMinuteChange: (String) -> Unit,
    hourTag: String,
    minuteTag: String,
    modifier: Modifier = Modifier
) {
    val isError = !error.isNullOrBlank()
    Column(modifier = modifier) {
        FieldLabel(text = label)
        // LTR pair so Hour is visually on the left and Minute on the right, matching "8:05"
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IroxInputField(
                    value = hour,
                    onValueChange = onHourChange,
                    placeholder = stringResource(R.string.hint_hour),
                    testTag = hourTag,
                    isError = isError,
                    keyboardType = KeyboardType.Number,
                    textAlign = TextAlign.Center,
                    forceLtr = true,
                    horizontalPadding = 4.dp,
                    modifier = Modifier.weight(1f)
                )
                IroxInputField(
                    value = minute,
                    onValueChange = onMinuteChange,
                    placeholder = stringResource(R.string.hint_minute),
                    testTag = minuteTag,
                    isError = isError,
                    keyboardType = KeyboardType.Number,
                    textAlign = TextAlign.Center,
                    forceLtr = true,
                    horizontalPadding = 4.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (preview.isNotEmpty()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = preview,
                    style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.6.sp),
                    color = IroxTheme.colors.mutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }
        }
        FieldErrorText(error = error)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProjectQuickSuggestions(
    currentProject: String,
    onSelectProject: (String) -> Unit
) {
    val colors = IroxTheme.colors
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        ReportConfig.PROJECTS.forEach { suggestion ->
            val selected = currentProject.trim() == suggestion
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onSelectProject(suggestion) }
                    .testTag("project_suggestion_$suggestion"),
                shape = RoundedCornerShape(999.dp),
                color = if (selected) colors.limeSoftBg else colors.pageBackground,
                border = BorderStroke(
                    1.dp,
                    if (selected) colors.limeSoftBorder else colors.cardBorder
                )
            ) {
                Text(
                    text = suggestion,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (selected) colors.limeSoftText else colors.labelText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun ForemanTriggerField(
    selectedForeman: String,
    error: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = IroxTheme.colors
    val isError = !error.isNullOrBlank()
    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(text = stringResource(R.string.label_foreman))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .testTag("foreman_trigger"),
            shape = RoundedCornerShape(12.dp),
            color = colors.inputBackground,
            border = BorderStroke(
                width = if (isError) 1.5.dp else 1.dp,
                color = if (isError) colors.danger else colors.inputBorder
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedForeman.ifBlank { stringResource(R.string.hint_foreman) },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (selectedForeman.isBlank()) colors.placeholderText else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.hint_foreman),
                    tint = colors.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        FieldErrorText(error = error)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApprenticesTriggerField(
    selectedApprentices: List<String>,
    error: String?,
    onOpenSheet: () -> Unit,
    onRemoveApprentice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = IroxTheme.colors
    val isError = !error.isNullOrBlank()
    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(text = stringResource(R.string.label_apprentices))
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenSheet)
                .testTag("apprentices_trigger"),
            shape = RoundedCornerShape(12.dp),
            color = colors.inputBackground,
            border = BorderStroke(
                width = if (isError) 1.5.dp else 1.dp,
                color = if (isError) colors.danger else colors.inputBorder
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (selectedApprentices.isEmpty()) {
                    Text(
                        text = stringResource(R.string.hint_apprentices),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.placeholderText,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedApprentices.forEach { name ->
                            ApprenticeChip(
                                name = name,
                                onRemove = { onRemoveApprentice(name) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.hint_apprentices),
                    tint = colors.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        FieldErrorText(error = error)
    }
}

@Composable
private fun ApprenticeChip(
    name: String,
    onRemove: () -> Unit
) {
    val colors = IroxTheme.colors
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.limeSoftBg,
        border = BorderStroke(1.dp, colors.limeSoftBorder)
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.limeSoftText
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .clickable(
                        role = Role.Button,
                        onClick = onRemove
                    )
                    .testTag("remove_apprentice_$name"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_remove_apprentice, name),
                    tint = colors.limeIcon,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun ActivityCard(
    index: Int,
    label: String,
    state: ActivityInputState,
    onTitleChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onOpenUnitPicker: () -> Unit,
    onDurationHourChange: (String) -> Unit,
    onDurationMinuteChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = IroxTheme.colors
    IroxCard(modifier = modifier.testTag("activity_card_$index")) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        FieldLabel(text = stringResource(R.string.label_activity_title))
        IroxInputField(
            value = state.title,
            onValueChange = onTitleChange,
            placeholder = stringResource(R.string.hint_activity_title),
            testTag = "activity_title_$index",
            isError = !state.titleError.isNullOrBlank(),
            singleLine = false,
            minHeight = 52.dp,
            imeAction = ImeAction.Next
        )
        FieldErrorText(error = state.titleError)

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Quantity
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(text = stringResource(R.string.label_quantity))
                IroxInputField(
                    value = state.quantity,
                    onValueChange = onQuantityChange,
                    placeholder = stringResource(R.string.hint_quantity),
                    testTag = "activity_qty_$index",
                    isError = !state.quantityError.isNullOrBlank(),
                    keyboardType = KeyboardType.Decimal,
                    textAlign = TextAlign.Center,
                    forceLtr = true,
                    horizontalPadding = 6.dp
                )
                FieldErrorText(error = state.quantityError)
            }

            // Unit button
            Column(modifier = Modifier.weight(1f)) {
                FieldLabel(text = stringResource(R.string.label_unit))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenUnitPicker)
                        .testTag("activity_unit_btn_$index"),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.limeSoftBg,
                    border = BorderStroke(1.dp, colors.inputBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.unit,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = colors.limeSoftText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.label_unit),
                            tint = colors.limeSoftText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Duration pair (Hour : Minute in LTR)
            Column(modifier = Modifier.weight(1.15f)) {
                FieldLabel(text = stringResource(R.string.label_duration))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        IroxInputField(
                            value = state.durationHour,
                            onValueChange = onDurationHourChange,
                            placeholder = stringResource(R.string.hint_hour),
                            testTag = "activity_dur_hour_$index",
                            isError = !state.durationError.isNullOrBlank(),
                            keyboardType = KeyboardType.Number,
                            textAlign = TextAlign.Center,
                            forceLtr = true,
                            horizontalPadding = 3.dp,
                            modifier = Modifier.weight(1f)
                        )
                        IroxInputField(
                            value = state.durationMinute,
                            onValueChange = onDurationMinuteChange,
                            placeholder = stringResource(R.string.hint_minute),
                            testTag = "activity_dur_min_$index",
                            isError = !state.durationError.isNullOrBlank(),
                            keyboardType = KeyboardType.Number,
                            textAlign = TextAlign.Center,
                            forceLtr = true,
                            horizontalPadding = 3.dp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                FieldErrorText(error = state.durationError)
            }
        }
    }
}
