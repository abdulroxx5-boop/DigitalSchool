package com.digitalschool.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.digitalschool.app.R
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.audio.NarrationPlayer
import com.digitalschool.app.audio.NarrationRegistry
import com.digitalschool.app.engine.AttemptKind
import com.digitalschool.app.engine.AttemptRecord
import com.digitalschool.app.engine.FlowEvent
import com.digitalschool.app.engine.FlowPhase
import com.digitalschool.app.engine.FlowState
import com.digitalschool.app.engine.initialFlowState
import com.digitalschool.app.engine.reduceLessonFlow
import com.digitalschool.app.model.BuddyPose
import com.digitalschool.app.model.Lesson
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.model.LessonText
import com.digitalschool.app.model.LetterBuddies
import com.digitalschool.app.model.Option
import com.digitalschool.app.model.Step
import com.digitalschool.app.ui.components.BannerKind
import com.digitalschool.app.ui.components.CaptionBubble
import com.digitalschool.app.ui.components.ChildActionButton
import com.digitalschool.app.ui.components.ClayListCard
import com.digitalschool.app.ui.components.CircleIconButton
import com.digitalschool.app.ui.components.LetterBuddyFigure
import com.digitalschool.app.ui.components.MomoFigure
import com.digitalschool.app.ui.components.MomoPose
import com.digitalschool.app.ui.components.ProgressDots
import com.digitalschool.app.ui.components.QuietButton
import com.digitalschool.app.ui.components.StatCard
import com.digitalschool.app.ui.components.StateBanner
import com.digitalschool.app.ui.layout.DsLandscapeFrame
import com.digitalschool.app.ui.theme.DsColor
import com.digitalschool.app.ui.theme.DsSpacing
import com.digitalschool.app.ui.theme.DsTheme
import com.digitalschool.app.util.localizeNumber

/**
 * Durable checkpoint saver: survives process death mid-lesson. Attempts come from the pure
 * reducer; the UI only renders and forwards events.
 */
private fun flowSaver(lesson: Lesson): Saver<FlowState, Any> = listSaver(
    save = { state ->
        listOf(
            state.stepIndex,
            state.phase.name,
            state.hintVisible,
            state.attempts.map { it.stepId + "|" + it.kind.name },
        )
    },
    restore = { raw ->
        val attempts = (raw[3] as List<*>).map { entry ->
            val parts = (entry as String).split("|")
            AttemptRecord(parts[0], AttemptKind.valueOf(parts[1]))
        }
        FlowState(
            lesson = lesson,
            stepIndex = raw[0] as Int,
            phase = FlowPhase.valueOf(raw[1] as String),
            hintVisible = raw[2] as Boolean,
            attempts = attempts,
        )
    },
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClassroomScreen(
    lesson: Lesson,
    lessonLanguage: String,
    onExit: () -> Unit,
    initialState: FlowState? = null,
) {
    DsLandscapeFrame {
        var state by rememberSaveable(lesson.id, stateSaver = flowSaver(lesson)) {
            mutableStateOf(initialState ?: initialFlowState(lesson))
        }
        val view = LocalView.current
        var summaryRecorded by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(state.phase) {
            if (state.phase == FlowPhase.SUMMARY && !summaryRecorded) {
                // Durable attempt transaction: attempts + progress + completion history persist per child.
                AppStore.recordLessonCompletion(lesson.id, state.attempts, lesson.steps.size)
                summaryRecorded = true
            }
        }

        // Bundled-clip narration: Momo speaks lesson captions; captions stay visible regardless.
        // Audio focus releases on pause or exit so nothing plays over other apps or in background.
        val context = LocalContext.current
        val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
        val narrationKey = "classroom-${lesson.id}"
        var narrationMissing by rememberSaveable { mutableStateOf(false) }
        var narrationPlaying by rememberSaveable { mutableStateOf(false) }

        DisposableEffect(lifecycleOwner, narrationKey) {
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) {
                    NarrationPlayer.stop(narrationKey)
                    narrationPlaying = false
                }
            }
            lifecycleOwner?.lifecycle?.addObserver(observer)
            onDispose {
                lifecycleOwner?.lifecycle?.removeObserver(observer)
                NarrationPlayer.stop(narrationKey)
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
                CircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    onClick = onExit,
                    modifier = Modifier.testTag("lesson-exit"),
                )
                Text(
                    text = lesson.title.forLanguage(lessonLanguage),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
            }

            // Letter buddy at the lesson's plate (`docs/design/universe/05_CHARACTER_SYSTEM.md` §7):
            // it exists only in the English and Qaida worlds, and only poses — captions and the
            // bundled clip carry every line, so no character ever appears to speak.
            val buddy = remember(lesson.id) {
                LetterBuddies.buddyForLesson(
                    subjectId = LessonCatalog.subjectOfLesson(lesson.id)?.id ?: "",
                    lessonId = lesson.id,
                    lessonTitleEn = lesson.title.en,
                )
            }
            if (buddy != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                    modifier = Modifier.testTag("lesson-buddy"),
                ) {
                    LetterBuddyFigure(
                        buddy = buddy,
                        pose = buddyPoseFor(state.phase, state.hintVisible),
                        size = 72.dp,
                    )
                    Column {
                        Text(text = stringResource(buddy.nameRes), style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = stringResource(buddy.roleRes),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            ProgressDots(
                total = lesson.steps.size,
                current = if (state.phase == FlowPhase.SUMMARY) lesson.steps.size else state.stepIndex + 1,
                progressDescription = stringResource(R.string.cd_step_progress),
            )

            when (state.phase) {
                FlowPhase.WELCOME -> {
                    val step = state.currentStep as Step.Welcome
                    Text(
                        text = stringResource(R.string.welcome_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = DsColor.Secondary,
                    )
                    CaptionBubble(
                        speaker = stringResource(R.string.caption_speaker),
                        text = step.message.forLanguage(lessonLanguage),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ChildActionButton(
                        text = stringResource(R.string.next),
                        onClick = { state = reduceLessonFlow(state, FlowEvent.Next) },
                        modifier = Modifier.fillMaxWidth().testTag("flow-next"),
                    )
                }

                FlowPhase.LISTEN -> {
                    val step = state.currentStep as Step.Listen
                    Text(
                        text = stringResource(R.string.listen_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = DsColor.Secondary,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        Text(
                            text = step.instruction.forLanguage(lessonLanguage),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    CaptionBubble(
                        speaker = stringResource(R.string.caption_speaker),
                        text = step.line.forLanguage(lessonLanguage),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    // Play the bundled clip for this exact line; captions remain visible either way.
                    val line = step.line.forLanguage(lessonLanguage)
                    LaunchedEffect(step.id, lessonLanguage) {
                        narrationPlaying = false
                        narrationMissing = false
                        val result = NarrationPlayer.play(
                            context = context,
                            key = narrationKey,
                            text = line,
                            language = lessonLanguage,
                            onLineStart = { narrationPlaying = true },
                            onComplete = { narrationPlaying = false },
                            onError = { narrationMissing = true; narrationPlaying = false },
                        )
                        narrationMissing = narrationMissing || result.missing
                    }
                    if (narrationMissing) {
                        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.audio_missing_note))
                    } else {
                        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.audio_note))
                    }
                    ChildActionButton(
                        text = stringResource(R.string.next),
                        onClick = { state = reduceLessonFlow(state, FlowEvent.Next) },
                        modifier = Modifier.fillMaxWidth().testTag("flow-next"),
                    )
                }

                FlowPhase.MATCH -> {
                    val step = state.currentStep as Step.Match
                    // Real matching: pick a left item, then tap its partner on the right.
                    // Right items are shuffled (deterministically per step), a correct pairing
                    // locks in, a wrong one is a recorded retry, and Next unlocks only when
                    // every pair is matched — Skip stays available, as in practice steps.
                    var selectedLeft by rememberSaveable(step.id) { mutableStateOf<Int?>(null) }
                    var matchedPairs by rememberSaveable(
                        step.id,
                        stateSaver = listSaver<Set<Int>, Int>(
                            save = { it.toList() },
                            restore = { saved -> saved.filterIsInstance<Int>().toSet() },
                        ),
                    ) { mutableStateOf<Set<Int>>(emptySet()) }
                    var wrongPairing by rememberSaveable(step.id) { mutableStateOf(false) }
                    val rightOrder = remember(step.id) {
                        com.digitalschool.app.engine.shuffledMatchOrder(step.pairs.size, step.id.hashCode())
                    }
                    val allMatched = step.pairs.isNotEmpty() && matchedPairs.size >= step.pairs.size

                    Text(
                        text = stringResource(R.string.match_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = DsColor.Secondary,
                    )
                    Text(text = step.instruction.forLanguage(lessonLanguage), style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
                        ) {
                            step.pairs.forEachIndexed { index, (left, _) ->
                                val isMatched = index in matchedPairs
                                AnswerCard(
                                    label = left.forLanguage(lessonLanguage),
                                    selected = selectedLeft == index && !isMatched,
                                    matched = isMatched,
                                    onClick = {
                                        if (!isMatched) {
                                            selectedLeft = index
                                            wrongPairing = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
                        ) {
                            rightOrder.forEach { pairIndex ->
                                val isMatched = pairIndex in matchedPairs
                                AnswerCard(
                                    label = step.pairs[pairIndex].second.forLanguage(lessonLanguage),
                                    matched = isMatched,
                                    onClick = {
                                        val chosen = selectedLeft
                                        if (!isMatched && chosen != null) {
                                            if (chosen == pairIndex) {
                                                val nowMatched = matchedPairs + pairIndex
                                                matchedPairs = nowMatched
                                                selectedLeft = null
                                                wrongPairing = false
                                                if (step.pairs.isNotEmpty() && nowMatched.size >= step.pairs.size) {
                                                    state = reduceLessonFlow(state, FlowEvent.MatchAttempt(correct = true))
                                                }
                                            } else {
                                                selectedLeft = null
                                                wrongPairing = true
                                                state = reduceLessonFlow(state, FlowEvent.MatchAttempt(correct = false))
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    if (wrongPairing) {
                        StateBanner(kind = BannerKind.WARNING, text = stringResource(R.string.wrong_title))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        QuietButton(
                            text = stringResource(R.string.skip),
                            onClick = { state = reduceLessonFlow(state, FlowEvent.Skip) },
                            modifier = Modifier.weight(1f).testTag("flow-skip"),
                        )
                        ChildActionButton(
                            text = stringResource(R.string.next),
                            enabled = step.pairs.isEmpty() || allMatched,
                            onClick = { state = reduceLessonFlow(state, FlowEvent.Next) },
                            modifier = Modifier.weight(1f).testTag("flow-next"),
                        )
                    }
                }

                FlowPhase.TEACHING -> {
                    val step = state.currentStep as Step.Teach
                    Text(
                        text = stringResource(R.string.learn_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = DsColor.Secondary,
                    )
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        MomoFigure(pose = MomoPose.TALK, size = 88.dp, description = stringResource(R.string.cd_momo))
                        CaptionBubble(
                            speaker = stringResource(R.string.caption_speaker),
                            text = step.caption.forLanguage(lessonLanguage),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // Bundled-clip narration: plays the registered MP3 for this exact caption.
                    // Captions always stay visible; a missing clip is shown honestly, never faked.
                    val caption = step.caption.forLanguage(lessonLanguage)
                    LaunchedEffect(step.id, lessonLanguage) {
                        narrationPlaying = false
                        narrationMissing = false
                        val result = NarrationPlayer.play(
                            context = context,
                            key = narrationKey,
                            text = caption,
                            language = lessonLanguage,
                            onLineStart = { narrationPlaying = true },
                            onComplete = { narrationPlaying = false },
                            onError = { narrationMissing = true; narrationPlaying = false },
                        )
                        narrationMissing = narrationMissing || result.missing
                    }
                    if (narrationMissing) {
                        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.audio_missing_note))
                    } else {
                        StateBanner(kind = BannerKind.INFO, text = stringResource(R.string.audio_note))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        QuietButton(
                            text = stringResource(R.string.replay),
                            onClick = {
                                // Re-reads the caption for screen readers AND replays the bundled clip.
                                view.announceForAccessibility(caption)
                                val result = NarrationPlayer.play(
                                    context = context,
                                    key = narrationKey,
                                    text = caption,
                                    language = lessonLanguage,
                                    onLineStart = { narrationPlaying = true },
                                    onComplete = { narrationPlaying = false },
                                    onError = { narrationMissing = true; narrationPlaying = false },
                                )
                                narrationMissing = narrationMissing || result.missing
                            },
                            modifier = Modifier.weight(1f),
                        )
                        QuietButton(
                            text = stringResource(R.string.skip),
                            onClick = { state = reduceLessonFlow(state, FlowEvent.Skip) },
                            modifier = Modifier.weight(1f).testTag("flow-skip"),
                        )
                    }
                    ChildActionButton(
                        text = stringResource(R.string.next),
                        onClick = { state = reduceLessonFlow(state, FlowEvent.Next) },
                        modifier = Modifier.fillMaxWidth().testTag("flow-next"),
                    )
                }

                FlowPhase.AWAITING_ANSWER -> {
                    val step = state.currentStep as Step.Pick
                    Text(
                        text = stringResource(R.string.practice_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = DsColor.Secondary,
                    )
                    Text(text = step.prompt.forLanguage(lessonLanguage), style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(DsSpacing.m),
                        verticalArrangement = Arrangement.spacedBy(DsSpacing.m),
                    ) {
                        step.options.forEachIndexed { index, option ->
                            AnswerCard(
                                label = option.label.forLanguage(lessonLanguage),
                                onClick = { state = reduceLessonFlow(state, FlowEvent.Answer(index)) },
                                modifier = Modifier.widthIn(min = 96.dp).testTag("answer-$index"),
                            )
                        }
                    }
                    if (state.hintVisible) {
                        HintCard(hint = step.hint.forLanguage(lessonLanguage))
                    }
                    QuietButton(
                        text = stringResource(R.string.skip),
                        onClick = { state = reduceLessonFlow(state, FlowEvent.Skip) },
                        modifier = Modifier.testTag("flow-skip"),
                    )
                }

                FlowPhase.FEEDBACK_CORRECT -> {
                    StateBanner(
                        kind = BannerKind.SUCCESS,
                        text = stringResource(R.string.correct_title),
                        modifier = Modifier.testTag("feedback-correct"),
                    )
                    MomoFigure(pose = MomoPose.CELEBRATE, size = 110.dp)
                    ChildActionButton(
                        text = stringResource(R.string.next),
                        onClick = { state = reduceLessonFlow(state, FlowEvent.Next) },
                        modifier = Modifier.fillMaxWidth().testTag("flow-next"),
                    )
                }

                FlowPhase.FEEDBACK_WRONG -> {
                    val step = state.currentStep as Step.Pick
                    StateBanner(kind = BannerKind.WARNING, text = stringResource(R.string.wrong_title))
                    if (state.hintVisible) {
                        HintCard(hint = step.hint.forLanguage(lessonLanguage))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
                        QuietButton(
                            text = stringResource(R.string.try_again),
                            onClick = { state = reduceLessonFlow(state, FlowEvent.Retry) },
                            modifier = Modifier.weight(1f).testTag("flow-retry"),
                        )
                        QuietButton(
                            text = stringResource(R.string.skip),
                            onClick = { state = reduceLessonFlow(state, FlowEvent.Skip) },
                            modifier = Modifier.weight(1f).testTag("flow-skip"),
                        )
                    }
                }

                FlowPhase.SUMMARY -> {
                    MomoFigure(pose = MomoPose.CELEBRATE, size = 120.dp)
                    Text(
                        text = stringResource(R.string.summary_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.fillMaxWidth().testTag("lesson-summary"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(DsSpacing.l)) {
                        StatCard(
                            label = stringResource(R.string.summary_attempts, ""),
                            value = localizeNumber(state.attempts.size, lessonLanguage),
                            modifier = Modifier.weight(1f),
                        )
                        StatCard(
                            label = stringResource(R.string.summary_skipped, ""),
                            value = localizeNumber(state.skipCount, lessonLanguage),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        text = stringResource(R.string.summary_note),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    ChildActionButton(
                        text = stringResource(R.string.summary_done),
                        onClick = onExit,
                        modifier = Modifier.fillMaxWidth().testTag("flow-done"),
                    )
                }
            }
            Spacer(Modifier.height(DsSpacing.s))
        }
    }
}

@Composable
private fun HintCard(hint: String) {
    ClayListCard(onClick = {}, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.m)) {
            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = DsColor.Warning)
            Column {
                Text(text = stringResource(R.string.hint_label), style = MaterialTheme.typography.labelLarge, color = DsColor.Warning)
                Text(text = hint, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun AnswerCard(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    matched: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = when {
            matched -> MaterialTheme.colorScheme.primaryContainer
            selected -> DsColor.SecondaryContainer
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (selected || matched) 3.dp else 1.dp,
            color = when {
                matched -> DsColor.Success
                selected -> DsColor.Secondary
                else -> MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .padding(DsSpacing.l),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DsSpacing.s)) {
                if (matched) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.completed_label), tint = DsColor.Success)
                }
                Text(text = label, style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

/** Self-contained demo lesson for previews — never touches the real pack. */
private val demoLesson = Lesson(
    id = "demo-lesson",
    title = LessonText("Demo lesson", "ڈیمو سبق"),
    steps = listOf(
        Step.Teach("d-t1", LessonText("Listen to Momo!", "مومو کی بات سنیں!")),
        Step.Pick(
            "d-p1",
            prompt = LessonText("Tap the number three.", "تین عدد چھوئیے۔"),
            options = listOf(
                Option("1", LessonText("1", "۱")),
                Option("2", LessonText("2", "۲")),
                Option("3", LessonText("3", "۳")),
            ),
            correctIndex = 2,
            hint = LessonText("Count the dots: ● ● ●", "نقطے گنیں: ● ● ●"),
        ),
        Step.Teach("d-t2", LessonText("Great job!", "زبردست!")),
    ),
)

@Preview(showBackground = true, name = "Classroom teaching", widthDp = 412, heightDp = 900)
@Composable
private fun ClassroomTeachPreview() {
    DsTheme { ClassroomScreen(lesson = demoLesson, lessonLanguage = "en", onExit = {}) }
}

@Preview(showBackground = true, name = "Classroom summary", widthDp = 412, heightDp = 900)
@Composable
private fun ClassroomSummaryPreview() {
    val lesson = demoLesson
    val summary = FlowState(
        lesson = lesson,
        stepIndex = lesson.steps.lastIndex,
        phase = FlowPhase.SUMMARY,
        hintVisible = false,
        attempts = lesson.steps.take(3).map { AttemptRecord(it.id, AttemptKind.CORRECT) } +
            AttemptRecord(lesson.steps[1].id, AttemptKind.RETRY),
    )
    DsTheme { ClassroomScreen(lesson = lesson, lessonLanguage = "en", onExit = {}, initialState = summary) }
}

/**
 * Which pose the lesson's letter buddy shows for a flow state.
 *
 * A buddy has exactly the five poses of `docs/design/universe/05_CHARACTER_SYSTEM.md` §7 — there
 * is no `talk` pose, because a buddy never speaks. A wrong answer keeps the buddy calm and idle:
 * encouragement is the guides' job, and the spec forbids a wince or any negative reaction.
 * The precedence is deliberate: celebration and calm first, then a visible hint (being stuck is a
 * question moment, whichever step it happens on), then teaching (point at what is shown), then an
 * open question (think). The test suite caught the opposite order in the first cut — teaching plus
 * a hint returned POINT and hid the hint state.
 */
internal fun buddyPoseFor(phase: FlowPhase, hintVisible: Boolean): BuddyPose = when {
    phase == FlowPhase.WELCOME -> BuddyPose.WAVE
    phase == FlowPhase.FEEDBACK_CORRECT || phase == FlowPhase.SUMMARY -> BuddyPose.CHEER
    phase == FlowPhase.FEEDBACK_WRONG -> BuddyPose.IDLE
    hintVisible -> BuddyPose.THINK
    phase == FlowPhase.TEACHING || phase == FlowPhase.LISTEN -> BuddyPose.POINT
    phase == FlowPhase.MATCH || phase == FlowPhase.AWAITING_ANSWER -> BuddyPose.THINK
    else -> BuddyPose.IDLE
}
