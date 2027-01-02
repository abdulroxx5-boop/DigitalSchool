package com.digitalschool.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.ui.components.AvatarGlyph
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.DsChip
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChildCreateScreen(onCreated: () -> Unit) {
    DsLandscapeFrame {
        var nickname by rememberSaveable { mutableStateOf("") }
        var classLevel by rememberSaveable { mutableStateOf(ClassLevel.PLAYGROUP) }
        var avatar by rememberSaveable { mutableIntStateOf(0) }
        var language by rememberSaveable { mutableStateOf("en") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            SectionHeader(text = stringResource(R.string.create_title))
            OutlinedTextField(
                value = nickname,
                onValueChange = { nickname = it },
                label = { Text(stringResource(R.string.create_nickname_label)) },
                supportingText = {
                    if (nickname.isBlank()) {
                        Text(stringResource(R.string.create_invalid_name))
                    }
                },
                isError = nickname.isBlank(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(text = stringResource(R.string.create_avatar_label), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                repeat(4) { variant ->
                    AvatarGlyph(variant = variant, selected = avatar == variant, onClick = { avatar = variant })
                }
            }

            Text(text = stringResource(R.string.create_class_label), style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DsSpacing.s),
                verticalArrangement = Arrangement.spacedBy(DsSpacing.s),
            ) {
                ClassLevel.entries.forEach { level ->
                    DsChip(
                        text = stringResource(level.labelRes),
                        selected = classLevel == level,
                        onClick = { classLevel = level },
                    )
                }
            }

            Text(text = stringResource(R.string.create_language_label), style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.s), verticalAlignment = Alignment.CenterVertically) {
                DsChip(text = stringResource(R.string.lang_english), selected = language == "en", onClick = { language = "en" })
                DsChip(text = stringResource(R.string.lang_urdu), selected = language == "ur", onClick = { language = "ur" })
            }

            ChildActionButton(
                text = stringResource(R.string.create_save),
                enabled = nickname.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    AppStore.addChild(nickname = nickname.trim(), classLevel = classLevel, avatarIndex = avatar, lessonLanguage = language)
                    onCreated()
                },
            )
            StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.create_temp_note))
        }
    }
}

@Preview(showBackground = true, name = "Create child", widthDp = 412, heightDp = 900)
@Composable
private fun CreatePreview() {
    DsTheme { ChildCreateScreen(onCreated = {}) }
}
