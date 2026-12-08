package com.omarkarimli.calculator.presentation.history

import android.content.ClipData
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omarkarimli.calculator.R
import com.omarkarimli.calculator.domain.model.HistoryItem
import com.omarkarimli.calculator.presentation.calculator.currentLocale
import com.omarkarimli.calculator.presentation.components.AppIcons
import com.omarkarimli.calculator.presentation.components.BackButton
import com.omarkarimli.calculator.presentation.components.CustomTopBar
import com.omarkarimli.calculator.presentation.components.EmptyState
import com.omarkarimli.calculator.presentation.components.HistoryItem
import com.omarkarimli.calculator.presentation.components.ReusableDialog
import com.omarkarimli.calculator.presentation.theme.Dimens
import com.omarkarimli.calculator.presentation.util.DisplayFormatter
import com.omarkarimli.calculator.presentation.util.functionLabels
import kotlinx.coroutines.launch

@Composable
fun HistoryRoute(
    onBack: () -> Unit,
    onReuse: (String) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val copied = stringResource(R.string.copied_to_clipboard)
    val deleted = stringResource(R.string.history_deleted)
    val undo = stringResource(R.string.action_undo)
    val clipLabel = stringResource(R.string.cd_result)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HistoryEffect.Reuse -> onReuse(effect.expression)
                is HistoryEffect.CopyToClipboard -> {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(clipLabel, effect.text)))
                    scope.launch { snackbar.showSnackbar(copied) }
                }
                is HistoryEffect.ShowUndo -> scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    val result = snackbar.showSnackbar(deleted, actionLabel = undo, duration = SnackbarDuration.Short)
                    if (result == SnackbarResult.ActionPerformed) viewModel.onIntent(HistoryIntent.Undo(effect.item))
                }
            }
        }
    }
    HistoryScreen(state, viewModel::onIntent, onBack, snackbar)
}

@Composable
fun HistoryScreen(
    state: HistoryState,
    onIntent: (HistoryIntent) -> Unit,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val locale = currentLocale()
    val labels = functionLabels()
    val formatter = remember(locale, labels) { DisplayFormatter(locale, labels) }
    Scaffold(
        topBar = {
            CustomTopBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
                title = stringResource(R.string.title_history),
                subtitle = if (state.items.isEmpty()) {
                    null
                } else {
                    pluralStringResource(R.plurals.history_count, state.items.size, state.items.size)
                },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    IconButton(
                        onClick = { onIntent(HistoryIntent.RequestClearAll) },
                        enabled = state.items.isNotEmpty(),
                        modifier = Modifier.testTag("clear_history"),
                    ) {
                        Icon(AppIcons.Delete, contentDescription = stringResource(R.string.history_clear_all))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when {
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                state.items.isEmpty() -> EmptyState(
                    icon = AppIcons.History,
                    title = stringResource(R.string.history_empty_title),
                    body = stringResource(R.string.history_empty_body),
                )
                else -> LazyColumn(
                    modifier = Modifier.widthIn(max = Dimens.contentMaxWidth).fillMaxWidth().testTag("history_list"),
                    contentPadding = PaddingValues(Dimens.spaceL),
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceS),
                ) {
                    items(state.items, key = { it.id }) { item ->
                        HistoryItem(
                            expression = formatter.format(item.expression),
                            result = formatter.format(item.result),
                            time = formatTime(item),
                            onClick = { onIntent(HistoryIntent.UseExpression(item)) },
                            onUseResult = { onIntent(HistoryIntent.UseResult(item)) },
                            onCopy = { onIntent(HistoryIntent.Copy(item)) },
                            onDelete = { onIntent(HistoryIntent.Delete(item)) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
    if (state.showClearConfirmation) {
        ReusableDialog(
            title = stringResource(R.string.history_clear_dialog_title),
            message = pluralStringResource(R.plurals.history_clear_dialog_message, state.items.size, state.items.size),
            confirmLabel = stringResource(R.string.history_clear_all),
            onConfirm = { onIntent(HistoryIntent.ConfirmClearAll) },
            onDismiss = { onIntent(HistoryIntent.DismissClearAll) },
            destructive = true,
        )
    }
}

@Composable
private fun formatTime(item: HistoryItem): String {
    val context = LocalContext.current
    return remember(item.timestamp) {
        val time = DateFormat.getTimeFormat(context).format(item.timestamp)
        val day = DateUtils.getRelativeTimeSpanString(
            item.timestamp, System.currentTimeMillis(), DateUtils.DAY_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE,
        )
        "$day, $time"
    }
}
