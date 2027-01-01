// Per-type inputs for the create screen.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.gamenotif.app.R
import com.gamenotif.core.TaskType

@Composable
fun TaskParamsFields(form: TaskForm, fixedRate: Boolean, fixedReset: Boolean, onChange: (TaskForm) -> Unit) {
    when (form.type) {
        TaskType.RESET -> if (!fixedReset) ResetFields(form, onChange)
        TaskType.COOLDOWN -> CooldownFields(form, onChange)
        TaskType.DEADLINE -> DeadlineFields(form, onChange)
        TaskType.RECHARGE -> {
            val currentProblem = form.currentError()?.let { stringResource(it) }
            NumberField(stringResource(R.string.field_current_value), form.rechargeCurrent, required = true, ruleError = currentProblem) {
                onChange(form.copy(rechargeCurrent = it))
            }
            FormField(
                label = stringResource(R.string.field_remind_at),
                value = form.rechargeTarget,
                error = targetError(form.rechargeTarget)?.let { stringResource(it) },
                supporting = stringResource(R.string.field_remind_at_hint),
                required = true,
                ruleError = form.targetRangeError()?.let { stringResource(it) },
            ) { onChange(form.copy(rechargeTarget = it)) }
            SectionLabel(stringResource(R.string.form_game_settings))
            val capProblem = form.capError()?.let { stringResource(it) }
            NumberField(stringResource(R.string.field_max_capacity), form.rechargeCap, required = true, ruleError = capProblem) {
                onChange(form.copy(rechargeCap = it))
            }
            if (!fixedRate) {
                NumberField(
                    stringResource(R.string.field_seconds_per_unit),
                    form.rechargeSecondsPerUnit,
                    required = true,
                    ruleError = form.secondsPerUnitError()?.let { stringResource(it) },
                ) {
                    onChange(form.copy(rechargeSecondsPerUnit = it))
                }
            }
        }
    }
}

@Composable
fun NumberField(
    label: String,
    value: String,
    required: Boolean = false,
    ruleError: String? = null,
    onValueChange: (String) -> Unit,
) =
    FormField(
        label,
        value,
        numeric = true,
        error = wholeNumberError(value)?.let { stringResource(it) },
        required = required,
        ruleError = ruleError,
        onValueChange = onValueChange,
    )

@Composable
fun FormField(
    label: String,
    value: String,
    numeric: Boolean = false,
    error: String? = null,
    supporting: String? = null,
    required: Boolean = false,
    ruleError: String? = null,
    imeAction: ImeAction = ImeAction.Next,
    onValueChange: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var touched by remember { mutableStateOf(false) }
    val shownError = error ?: requiredError(label, value, required, touched) ?: ruleError.takeIf { touched }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = shownError != null,
        supportingText = (shownError ?: supporting)?.let { text -> { Text(text) } },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (numeric) KeyboardType.Number else KeyboardType.Text,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged {
                if (focused && !it.isFocused) touched = true
                focused = it.isFocused
            },
    )
}
