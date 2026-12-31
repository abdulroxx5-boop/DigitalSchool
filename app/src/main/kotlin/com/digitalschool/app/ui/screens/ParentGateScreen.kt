package com.digitalschool.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

/** Honest parent-corner state: the PIN gate itself is built properly in Stage 2 — never faked here. */
@Composable
fun ParentGateScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DsSpacing.l),
        verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            CircleIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
            )
            SectionHeader(text = stringResource(R.string.parent_gate_title))
        }
        Icon(
            Icons.Filled.Shield,
            contentDescription = null,
            tint = DsColor.Secondary,
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.CenterHorizontally),
        )
        Text(
            text = stringResource(R.string.parent_gate_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.parent_locked_note))
    }
}

@Preview(showBackground = true, name = "Parent gate", widthDp = 412)
@Composable
private fun ParentGatePreview() {
    DsTheme { ParentGateScreen(onBack = {}) }
}
