package com.digitalschool.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.MomoFigure
import com.digitalschool.app.ui.components.MomoPose
import com.digitalschool.app.ui.components.QuietButton
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

/**
 * Shown in place of every child-facing screen once today's parent-set screen-time limit is
 * reached. The parent corner and the profile picker stay reachable — the limit pauses the
 * child's day, it never locks the grown-ups out.
 */
@Composable
fun TimeUpScreen(onSwitchProfile: () -> Unit, onOpenParent: () -> Unit) {
    DsLandscapeFrame {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MomoFigure(pose = MomoPose.CELEBRATE, size = 120.dp)
            Text(
                text = stringResource(R.string.time_up_title),
                style = MaterialTheme.typography.titleLarge,
            )
            EmptyState(
                title = stringResource(R.string.time_up_title),
                body = stringResource(R.string.time_up_body),
            )
            ChildActionButton(
                text = stringResource(R.string.time_up_switch_profile),
                onClick = onSwitchProfile,
                modifier = Modifier.fillMaxWidth(),
            )
            QuietButton(
                text = stringResource(R.string.parent_gate_title),
                onClick = onOpenParent,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(showBackground = true, name = "Time up", widthDp = 412, heightDp = 700)
@Composable
private fun TimeUpPreview() {
    DsTheme { TimeUpScreen(onSwitchProfile = {}, onOpenParent = {}) }
}
