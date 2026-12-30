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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.gamenotif.core.TaskType

@Composable
fun TaskParamsFields(form: TaskForm, fixedRate: Boolean, fixedReset: Boolean, onChange: (TaskForm) -> Unit) {
    when (form.type) {
        TaskType.RESET -> if (!fixedReset) ResetFields(form, onChange)
        TaskType.COOLDOWN -> CooldownFields(form, onChange)
        TaskType.DEADLINE -> DeadlineFields(form, onChange)
        TaskType.RECHARGE -> {
            NumberField("Current value", form.rechargeCurrent, required = true, ruleError = form.currentError()) {
                onChange(form.copy(rechargeCurrent = it))
            }
            FormField(
                label = "Remind me at",
                value = form.rechargeTarget,
                error = targetError(form.rechargeTarget),
                supporting = "Amount or % of capacity, e.g. 80% or 9600",
                required = true,
                ruleError = form.targetRangeError(),
            ) { onChange(form.copy(rechargeTarget = it)) }
            SectionLabel("Game settings")
            NumberField("Maximum capacity", form.rechargeCap, required = true, ruleError = form.capError()) {
                onChange(form.copy(rechargeCap = it))
            }
            if (!fixedRate) {
                NumberField(
                    "Seconds per unit",
                    form.rechargeSecondsPerUnit,
                    required = true,
                    ruleError = form.secondsPerUnitError(),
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
        error = wholeNumberError(value),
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
