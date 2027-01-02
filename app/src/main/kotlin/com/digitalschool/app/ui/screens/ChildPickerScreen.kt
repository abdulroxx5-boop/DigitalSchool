package com.digitalschool.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.ui.components.AvatarGlyph
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.DsCard
import com.digitalschool.app.ui.components.EmptyState
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

/** Stateless picker: the caller supplies profiles, so previews never mutate app state. */
@Composable
fun ChildPickerScreen(children: List<Child>, onAddChild: () -> Unit, onEnterHome: () -> Unit) {
    DsLandscapeFrame {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            SectionHeader(text = stringResource(R.string.picker_title))
            if (children.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.picker_empty_title),
                    body = stringResource(R.string.picker_empty_body),
                )
            } else {
                children.forEach { child ->
                    ChildRow(child = child, onEnterHome = onEnterHome)
                }
            }
            ChildActionButton(text = stringResource(R.string.picker_add), onClick = onAddChild, modifier = Modifier.fillMaxWidth())
            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.create_temp_note))
        }
    }
}

@Composable
private fun ChildRow(child: Child, onEnterHome: () -> Unit) {
    DsCard(
        onClick = {
            AppStore.setCurrentChild(child.id)
            onEnterHome()
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(DsSpacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
        ) {
            AvatarGlyph(variant = child.avatarIndex)
            Column {
                Text(text = child.nickname, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(child.classLevel.labelRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Picker empty")
@Composable
private fun PickerEmptyPreview() {
    DsTheme { ChildPickerScreen(children = emptyList(), onAddChild = {}, onEnterHome = {}) }
}

@Preview(showBackground = true, name = "Picker filled", widthDp = 412)
@Composable
private fun PickerFilledPreview() {
    DsTheme {
        val sample = listOf(
            Child("demo-1", "Haroon", ClassLevel.NURSERY, 0, "en"),
            Child("demo-2", "Zimal", ClassLevel.PLAYGROUP, 2, "ur"),
        )
        ChildPickerScreen(children = sample, onAddChild = {}, onEnterHome = {})
    }
}
