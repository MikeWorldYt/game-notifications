// Wording of the notification template mistakes that core/ reports as data.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import com.gamenotif.core.TemplateCheck
import com.gamenotif.core.TemplateProblem

@Composable
fun TemplateProblem.text(): String = when (this) {
    TemplateProblem.UnexpectedClose -> stringResource(R.string.template_unexpected_close)
    is TemplateProblem.Unclosed -> stringResource(R.string.template_unclosed, position)
    TemplateProblem.Empty -> stringResource(R.string.template_empty)
    is TemplateProblem.Unknown -> suggestion
        ?.let { stringResource(R.string.template_unknown_suggestion, name, it) }
        ?: stringResource(R.string.template_unknown_list, name, TemplateCheck.NAMES.joinToString(", ") { "{$it}" })
}
