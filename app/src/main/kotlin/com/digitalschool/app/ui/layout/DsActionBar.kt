package com.digitalschool.app.ui.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.digitalschool.app.ui.theme.DsSpacing

/**
 * Bottom action row of a deck: the child's primary action stays within thumb reach.
 *
 * The row never scrolls away from the child, and the buttons inside keep the 48 dp touch-target
 * minimum from [DsLayoutPolicy.MIN_ACTION_HEIGHT_DP].
 *
 * See `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §5.
 */
@Composable
fun DsActionBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}
