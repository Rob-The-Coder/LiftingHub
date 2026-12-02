package com.liftinghub.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.liftinghub.ui.theme.Metrics
import com.liftinghub.ui.theme.Spacing

/**
 * DESIGN §10.5, the sheet. 32dp top corners that morph as it rises, `surfaceContainerLow`,
 * no tonal elevation, drag handle, 24dp content padding. No close button: drag, scrim, back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(
            topStart = Metrics.sheetTopRadius,
            topEnd = Metrics.sheetTopRadius,
        ),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = Metrics.sheetTonalElevation,
        content = {
            Column(modifier = Modifier.padding(Spacing.md), content = content)
        },
    )
}
