package com.digitalschool.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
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
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.DsCard
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

@Composable
fun RewardsScreen(onBack: () -> Unit) {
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
            SectionHeader(text = stringResource(R.string.rewards_title))
        }
        EmptyState(
            title = stringResource(R.string.rewards_empty_title),
            body = stringResource(R.string.rewards_empty_body),
        )
        listOf(R.string.criteria_1, R.string.criteria_2, R.string.criteria_3).forEach { criteriaRes ->
            DsCard(onClick = null, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(DsSpacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = DsColor.MangoDeep, modifier = Modifier.size(22.dp))
                    Text(text = stringResource(criteriaRes), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Rewards", widthDp = 412)
@Composable
private fun RewardsPreview() {
    DsTheme { RewardsScreen(onBack = {}) }
}
