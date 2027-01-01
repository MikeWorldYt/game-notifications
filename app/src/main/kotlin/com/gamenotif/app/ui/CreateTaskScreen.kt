// Three-step create flow: game, reminder kind, then the prefilled form; saves through the same path as before.
package com.gamenotif.app.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import com.gamenotif.app.data.ImageCrop
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.app.data.catalog.GameCatalog
import com.gamenotif.core.TaskParams
import java.time.Instant

private const val STEP_MS = 250

enum class CreateStep { GAME, KIND, FORM }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    onSave: (name: String, game: String, params: TaskParams, notification: NotificationPrefs, imagePath: String?) -> Unit,
    stageImage: (uri: Uri, staged: String?, original: String?, onStaged: (String) -> Unit) -> Unit,
    reframeImage: (staged: String, original: String?, crop: ImageCrop, onDone: (String) -> Unit) -> Unit,
    discardImage: (staged: String?, original: String?) -> Unit,
    onCancel: () -> Unit,
    defaultZone: String,
    modifier: Modifier = Modifier,
) {
    var step by rememberSaveable { mutableStateOf(CreateStep.GAME) }
    // A null id after the game step means "Other game".
    var gameId by rememberSaveable { mutableStateOf<String?>(null) }
    var presetId by rememberSaveable { mutableStateOf("") }
    var serverIndex by rememberSaveable { mutableIntStateOf(0) }
    var form by rememberSaveable(stateSaver = TaskFormSaver) { mutableStateOf(TaskForm()) }
    var notification by rememberSaveable(stateSaver = NotificationPrefsSaver) { mutableStateOf(NotificationPrefs()) }
    var imagePath by rememberSaveable { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val game = GameCatalog.find(gameId)
    val preset = GameCatalog.presetsFor(game).firstOrNull { it.id == presetId }

    val back: () -> Unit = {
        when (step) {
            CreateStep.GAME -> {
                discardImage(imagePath, null)
                onCancel()
            }
            CreateStep.KIND -> step = CreateStep.GAME
            CreateStep.FORM -> step = CreateStep.KIND
        }
    }
    BackHandler(onBack = back)

    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text(stringResource(step.titleRes())) },
            navigationIcon = {
                IconButton(onClick = back) {
                    if (step == CreateStep.GAME) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_cancel))
                    } else {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                }
            },
            actions = { if (step == CreateStep.FORM) SaveButton(form, notification, imagePath, onSave) },
        )
        AnimatedContent(
            targetState = step,
            transitionSpec = { stepTransition() },
            label = "createStep",
            modifier = Modifier.weight(1f),
        ) { shown ->
            // The outgoing step stays composed and clickable while it animates out, so only the current step may act.
            when (shown) {
                CreateStep.GAME -> GamePickerStep(onPick = { picked ->
                    if (step != CreateStep.GAME) return@GamePickerStep
                    if (picked?.id != gameId) form = TaskForm()
                    gameId = picked?.id
                    step = CreateStep.KIND
                })
                CreateStep.KIND -> KindPickerStep(game, onPick = { picked ->
                    if (step != CreateStep.KIND) return@KindPickerStep
                    val now = Instant.now()
                    val servers = game?.servers.orEmpty()
                    serverIndex = defaultServerIndex(servers, now)
                    presetId = picked.id
                    form = picked.toForm(context.getString(picked.title), game, game?.name ?: form.game, servers.getOrNull(serverIndex), defaultZone, now)
                    step = CreateStep.FORM
                })
                CreateStep.FORM -> if (preset != null) {
                    TaskFormStep(
                        game = game,
                        preset = preset,
                        form = form,
                        serverIndex = serverIndex,
                        notification = notification,
                        imagePath = imagePath,
                        onImagePicked = { stageImage(it, imagePath, null) { path -> imagePath = path } },
                        onImageFramed = { crop -> imagePath?.let { reframeImage(it, null, crop) { path -> imagePath = path } } },
                        onImageRemoved = {
                            discardImage(imagePath, null)
                            imagePath = null
                        },
                        onFormChange = { form = it },
                        onNotificationChange = { notification = it },
                        onServerChange = { index ->
                            serverIndex = index
                            game?.servers?.getOrNull(index)?.let { form = form.withServer(preset.values, it, Instant.now()) }
                        },
                        onChangeGame = { if (step == CreateStep.FORM) step = CreateStep.GAME },
                    )
                }
            }
        }
    }
}

@StringRes
private fun CreateStep.titleRes(): Int = when (this) {
    CreateStep.GAME -> R.string.create_choose_game
    CreateStep.KIND -> R.string.create_choose_kind
    CreateStep.FORM -> R.string.create_new_reminder
}

private fun AnimatedContentTransitionScope<CreateStep>.stepTransition(): ContentTransform {
    val forward = targetState.ordinal > initialState.ordinal
    val enterFrom = if (forward) 1 else -1
    return (fadeIn(tween(STEP_MS)) + slideInHorizontally(tween(STEP_MS)) { enterFrom * it / 4 }) togetherWith
        (fadeOut(tween(STEP_MS)) + slideOutHorizontally(tween(STEP_MS)) { -enterFrom * it / 4 })
}
