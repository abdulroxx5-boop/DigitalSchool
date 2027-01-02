package com.digitalschool.app.ui.screens

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.ClayCharacterBounce
import com.digitalschool.app.ui.components.MomoFigure
import com.digitalschool.app.ui.components.MomoPose
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme

/** Welcome — clay soft-3D style: sky gradient, Momo greeting, the four clay friends. */
@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    DsLandscapeFrame {
        // The deck is short in landscape: the cover stays centred while it fits and scrolls
        // when the child enlarges the text.
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // The viewport height is read once: inside the Column scope the name would mean
            // something else entirely.
            val viewportHeight = maxHeight
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = viewportHeight)
                        .padding(DsSpacing.xl),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MomoFigure(pose = MomoPose.WAVE, size = 140.dp, description = stringResource(R.string.cd_momo))
                    Spacer(Modifier.height(DsSpacing.l))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        ClayCharacterBounce(0, 64.dp, stringResource(R.string.char_name_abc), onClick = { })
                        ClayCharacterBounce(1, 64.dp, stringResource(R.string.char_name_alif), onClick = { })
                        ClayCharacterBounce(2, 64.dp, stringResource(R.string.char_name_bey), onClick = { })
                        ClayCharacterBounce(3, 64.dp, stringResource(R.string.char_name_jeem), onClick = { })
                    }
                    Spacer(Modifier.height(DsSpacing.xl))
                    Text(
                        text = stringResource(R.string.welcome_title),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = DsColor.HeaderBlue,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(DsSpacing.l))
                    Text(
                        text = stringResource(R.string.welcome_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(DsSpacing.xxl))
                    ChildActionButton(
                        text = stringResource(R.string.welcome_cta),
                        onClick = onGetStarted,
                        modifier = Modifier.fillMaxWidth().testTag("welcome-start"),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Welcome")
@Composable
private fun WelcomePreview() {
    DsTheme { WelcomeScreen(onGetStarted = {}) }
}
