package com.digitalschool.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.ParentSecurityStore
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.SectionHeader
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private sealed interface GateUi {
    data object Loading : GateUi
    data object Setup : GateUi
    data class RecoveryShown(val code: String) : GateUi
    data object Unlock : GateUi
    data object RecoveryEntry : GateUi
}

/**
 * Real parent gate: PIN setup (4–6 digits, salted PBKDF2 hash), persisted attempt lockout,
 * and a one-time recovery code that removes a forgotten PIN. No fake security claims:
 * the state shown here is the actual stored state.
 */
@Composable
fun ParentGateScreen(onBack: () -> Unit, onEnter: () -> Unit) {
    DsLandscapeFrame {
        val context = LocalContext.current
        val store = remember { ParentSecurityStore(context) }
        val scope = rememberCoroutineScope()
        // Deliberately NOT rememberSaveable: GateUi has no Saver (a sealed hierarchy with data
        // objects cannot be written to the saved-state Bundle), and RecoveryShown carries the
        // one-time recovery code, which must never be persisted into saved state. On recreation
        // the gate re-reads the stored PIN state and lands on Setup/Unlock again.
        var ui by remember { mutableStateOf<GateUi>(GateUi.Loading) }
        var banner by remember { mutableStateOf<Pair<BannerKind, String>?>(null) }

        LaunchedEffect(Unit) {
            store.snapshot.collect { snap ->
                if (ui is GateUi.Loading) {
                    ui = if (snap.hasPin) GateUi.Unlock else GateUi.Setup
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(DsSpacing.l),
            verticalArrangement = Arrangement.spacedBy(DsSpacing.l),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                CircleIconButton(icon = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), onClick = onBack)
                SectionHeader(text = stringResource(R.string.parent_gate_title))
            }
            Icon(
                Icons.Filled.Shield,
                contentDescription = null,
                tint = DsColor.Secondary,
                modifier = Modifier
                    .size(56.dp)
                    .align(Alignment.CenterHorizontally),
            )

            banner?.let { (kind, text) -> StateBanner(kind = kind, text = text) }

            when (val gate = ui) {
                GateUi.Loading -> {}

                GateUi.Setup -> PinSetupSection(
                    onSaved = { recoveryCode -> ui = GateUi.RecoveryShown(recoveryCode) },
                )

                is GateUi.RecoveryShown -> {
                    Text(text = stringResource(R.string.recovery_title), style = MaterialTheme.typography.titleLarge)
                    Text(text = stringResource(R.string.recovery_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = gate.code,
                        style = MaterialTheme.typography.displaySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.CenterHorizontally),
                        color = DsColor.Secondary,
                    )
                    ChildActionButton(
                        text = stringResource(R.string.recovery_saved),
                        onClick = onEnter,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                GateUi.Unlock -> UnlockSection(
                    store = store,
                    onUnlocked = onEnter,
                    onForgot = { ui = GateUi.RecoveryEntry },
                )

                GateUi.RecoveryEntry -> {
                    // Typed recovery code is a secret: memory only, never saved state.
                    var code by remember { mutableStateOf("") }
                    var error by remember { mutableStateOf(false) }
                    Text(text = stringResource(R.string.recovery_enter_title), style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it.uppercase() },
                        label = { Text(stringResource(R.string.recovery_code_hint)) },
                        isError = error,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (error) {
                        Text(text = stringResource(R.string.recovery_invalid), color = DsColor.Error, style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        ChildActionButton(
                            text = stringResource(R.string.recovery_use),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                scope.launch {
                                    when (store.unlockWithRecoveryCode(code)) {
                                        ParentSecurityStore.UnlockResult.Success -> {
                                            banner = BannerKind.INFO to context.getString(R.string.recovery_success)
                                            ui = GateUi.Setup
                                        }
                                        else -> error = true
                                    }
                                }
                            },
                        )
                        TextButton(onClick = { ui = GateUi.Unlock }, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.gallery_cancel))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinSetupSection(onSaved: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember { ParentSecurityStore(context) }
    // PIN entry is never written to saved state.
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showInvalid by remember { mutableStateOf(false) }

    Text(text = stringResource(R.string.pin_setup_title), style = MaterialTheme.typography.titleLarge)
    Text(text = stringResource(R.string.pin_setup_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    OutlinedTextField(
        value = pin,
        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) },
        label = { Text(stringResource(R.string.pin_field)) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = confirm,
        onValueChange = { confirm = it.filter { c -> c.isDigit() }.take(6) },
        label = { Text(stringResource(R.string.pin_confirm_field)) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        isError = pin != confirm,
        supportingText = {
            if (pin.isNotEmpty() && confirm.isNotEmpty() && pin != confirm) {
                Text(stringResource(R.string.pin_mismatch))
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
    if (showInvalid && pin.length !in 4..6) {
        Text(text = stringResource(R.string.pin_invalid), color = DsColor.Error, style = MaterialTheme.typography.bodyMedium)
    }
    ChildActionButton(
        text = stringResource(R.string.pin_save),
        onClick = {
            if (pin.length in 4..6 && pin == confirm) {
                scope.launch { onSaved(store.setupPin(pin)) }
            } else {
                showInvalid = true
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun UnlockSection(
    store: ParentSecurityStore,
    onUnlocked: () -> Unit,
    onForgot: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // PIN entry is never written to saved state.
    var pin by remember { mutableStateOf("") }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var snap by remember { mutableStateOf(ParentSecurityStore.PinSnapshot(hasPin = true, failedAttempts = 0, lockoutUntilMillis = 0L)) }
    var errorText by remember { mutableStateOf<String?>(null) }

    // Real lockout countdown: ticks every second from the persisted lockout deadline.
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    LaunchedEffect(Unit) {
        store.snapshot.collect { snap = it }
    }

    val locked = com.digitalschool.app.util.LockoutPolicy.isLocked(snap.lockoutUntilMillis, now)
    if (locked) {
        StateBanner(
            kind = BannerKind.WARNING,
            text = stringResource(
                R.string.unlock_locked,
                com.digitalschool.app.util.LockoutPolicy.secondsRemaining(snap.lockoutUntilMillis, now).toString(),
            ),
        )
    }
    errorText?.let { StateBanner(kind = BannerKind.WARNING, text = it) }

    Text(text = stringResource(R.string.unlock_title), style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(
        value = pin,
        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(6) },
        label = { Text(stringResource(R.string.pin_field)) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
    )
    ChildActionButton(
        text = stringResource(R.string.unlock_unlock),
        enabled = pin.length in 4..6 && !locked,
        onClick = {
            scope.launch {
                when (val result = store.unlock(pin)) {
                    ParentSecurityStore.UnlockResult.Success -> {
                        pin = ""
                        errorText = null
                        onUnlocked()
                    }
                    is ParentSecurityStore.UnlockResult.Wrong -> {
                        pin = ""
                        errorText = context.getString(R.string.unlock_wrong, result.attemptsLeft.toString())
                    }
                    is ParentSecurityStore.UnlockResult.Locked -> {
                        pin = ""
                        errorText = context.getString(R.string.unlock_locked, result.secondsLeft.toString())
                    }
                    else -> {}
                }
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
    TextButton(onClick = onForgot) {
        Text(stringResource(R.string.forgot_pin))
    }
}

@Preview(showBackground = true, name = "Parent gate", widthDp = 412)
@Composable
private fun GatePreview() {
    DsTheme { ParentGateScreen(onBack = {}, onEnter = {}) }
}
