package com.digitalschool.app.data

import com.digitalschool.app.engine.AttemptKind
import com.digitalschool.app.model.ClassLevel
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Device-local backup format: one JSON document holding profiles and learning records.
 * Media (drawings/recordings) and the parent PIN/security data are deliberately NOT part of
 * a backup — the PIN stays device-local and media files never leave the app's private storage
 * via this path. Restoring always creates NEW profiles; nothing existing is mutated or deleted.
 */
@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val app: String = "digitalschool",
    val exportedAtMillis: Long,
    val children: List<ChildDto> = emptyList(),
    val events: List<EventDto> = emptyList(),
    val bookmarks: List<BookmarkDto> = emptyList(),
    val attempts: List<AttemptDto> = emptyList(),
    val progress: List<ProgressDto> = emptyList(),
    val completions: List<CompletionDto> = emptyList(),
)

@Serializable
data class ChildDto(val id: String, val nickname: String, val classLevel: String, val avatarIndex: Int, val lessonLanguage: String, val createdAtMillis: Long)

@Serializable
data class EventDto(val childId: String, val type: String, val atMillis: Long)

@Serializable
data class BookmarkDto(val childId: String, val storyId: String, val pageIndex: Int)

@Serializable
data class AttemptDto(val childId: String, val lessonId: String, val stepId: String, val kind: String, val atMillis: Long)

@Serializable
data class ProgressDto(val childId: String, val lessonId: String, val completedAtMillis: Long, val attemptsCount: Int, val skipCount: Int)

@Serializable
data class CompletionDto(val childId: String, val lessonId: String, val completedAtMillis: Long, val attemptsCount: Int, val skipCount: Int, val stepCount: Int)

object BackupCodec {
    const val SCHEMA_VERSION = 1
    const val APP_ID = "digitalschool"
    const val FILE_MIME = "application/json"

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun encode(payload: BackupPayload): String = json.encodeToString(BackupPayload.serializer(), payload)

    sealed interface DecodeResult {
        data class Success(val payload: BackupPayload) : DecodeResult
        data class Malformed(val reason: String) : DecodeResult
    }

    fun decode(raw: String): DecodeResult =
        try {
            DecodeResult.Success(json.decodeFromString(BackupPayload.serializer(), raw))
        } catch (e: Exception) {
            DecodeResult.Malformed(e.message ?: "unparseable")
        }
}

/**
 * Validates a decoded payload BEFORE anything is written — import is validate-then-commit,
 * so a bad file can never leave partial rows behind.
 */
object BackupValidator {
    const val MAX_AVATAR = 7

    fun validate(payload: BackupPayload): List<String> {
        val problems = mutableListOf<String>()
        if (payload.schemaVersion != BackupCodec.SCHEMA_VERSION) problems += "unsupported schemaVersion ${payload.schemaVersion}"
        if (payload.app != BackupCodec.APP_ID) problems += "not a Digital School backup (app=${payload.app})"
        if (payload.exportedAtMillis <= 0) problems += "invalid exportedAtMillis"
        val ids = payload.children.map { it.id }.toSet()
        if (payload.children.isEmpty() && (
                payload.events.isNotEmpty() || payload.bookmarks.isNotEmpty() ||
                    payload.attempts.isNotEmpty() || payload.progress.isNotEmpty() || payload.completions.isNotEmpty()
            )
        ) {
            problems += "records reference children but the file lists none"
        }
        payload.children.forEach { child ->
            if (child.nickname.isBlank()) problems += "child ${child.id}: blank nickname"
            if (ClassLevel.entries.none { it.name == child.classLevel }) problems += "child ${child.id}: unknown classLevel ${child.classLevel}"
            if (child.lessonLanguage !in listOf("en", "ur")) problems += "child ${child.id}: lessonLanguage must be en or ur"
            if (child.avatarIndex !in 0..MAX_AVATAR) problems += "child ${child.id}: avatarIndex out of range"
            if (child.createdAtMillis <= 0) problems += "child ${child.id}: invalid createdAtMillis"
        }
        // Event types and attempt kinds are enum names in the app: anything else would crash
        // the import path (valueOf) or silently corrupt history, so it is rejected here.
        val eventTypes = AppStore.SessionEventType.entries.map { it.name }.toSet()
        payload.events.forEach { event ->
            if (event.type !in eventTypes) problems += "event for child ${event.childId}: unknown type ${event.type}"
            if (event.atMillis <= 0) problems += "event for child ${event.childId}: invalid atMillis"
        }
        val attemptKinds = AttemptKind.entries.map { it.name }.toSet()
        payload.attempts.forEach { attempt ->
            if (attempt.kind !in attemptKinds) problems += "attempt for child ${attempt.childId}: unknown kind ${attempt.kind}"
            if (attempt.atMillis <= 0) problems += "attempt for child ${attempt.childId}: invalid atMillis"
        }
        payload.progress.forEach { row ->
            if (row.completedAtMillis <= 0) problems += "progress for child ${row.childId}: invalid completedAtMillis"
        }
        payload.completions.forEach { row ->
            if (row.completedAtMillis <= 0) problems += "completion for child ${row.childId}: invalid completedAtMillis"
        }
        (payload.events.map { it.childId } + payload.bookmarks.map { it.childId } + payload.attempts.map { it.childId } +
            payload.progress.map { it.childId } + payload.completions.map { it.childId })
            .distinct()
            .forEach { ref -> if (ref !in ids) problems += "rows reference unknown child $ref" }
        return problems
    }
}

/**
 * Pure remap step of import: every child gets a FRESH id from [newIdFor] and every row follows
 * its child. Attempt rows drop their stored id so Room regenerates them. The payload itself is
 * never mutated; an invalid payload yields null (checked by [BackupValidator] first).
 */
object RestorePlan {

    data class Plan(
        val children: List<ChildEntity>,
        val events: List<SessionEventEntity>,
        val bookmarks: List<StoryBookmarkEntity>,
        val attempts: List<AttemptEntity>,
        val progress: List<LessonProgressEntity>,
        val completions: List<CompletionEntity>,
    ) {
        val rowCount: Int get() = events.size + bookmarks.size + attempts.size + progress.size + completions.size
    }

    fun build(payload: BackupPayload, newIdFor: (String) -> String = { "child-" + UUID.randomUUID().toString() }): Plan? {
        if (BackupValidator.validate(payload).isNotEmpty()) return null
        val idMap = payload.children.associate { it.id to newIdFor(it.id) }
        return Plan(
            children = payload.children.map {
                ChildEntity(
                    id = idMap.getValue(it.id),
                    nickname = it.nickname,
                    classLevel = it.classLevel,
                    avatarIndex = it.avatarIndex,
                    lessonLanguage = it.lessonLanguage,
                    createdAtMillis = it.createdAtMillis,
                )
            },
            events = payload.events.map {
                SessionEventEntity(id = 0, childId = idMap.getValue(it.childId), type = it.type, atMillis = it.atMillis)
            },
            bookmarks = payload.bookmarks.map {
                StoryBookmarkEntity(childId = idMap.getValue(it.childId), storyId = it.storyId, pageIndex = it.pageIndex)
            },
            attempts = payload.attempts.map {
                AttemptEntity(id = 0, childId = idMap.getValue(it.childId), lessonId = it.lessonId, stepId = it.stepId, kind = it.kind, atMillis = it.atMillis)
            },
            progress = payload.progress.map {
                LessonProgressEntity(childId = idMap.getValue(it.childId), lessonId = it.lessonId, completedAtMillis = it.completedAtMillis, attemptsCount = it.attemptsCount, skipCount = it.skipCount)
            },
            completions = payload.completions.map {
                CompletionEntity(id = 0, childId = idMap.getValue(it.childId), lessonId = it.lessonId, completedAtMillis = it.completedAtMillis, attemptsCount = it.attemptsCount, skipCount = it.skipCount, stepCount = it.stepCount)
            },
        )
    }
}
