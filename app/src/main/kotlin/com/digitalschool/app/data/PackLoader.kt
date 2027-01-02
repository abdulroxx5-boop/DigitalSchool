package com.digitalschool.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.digitalschool.app.engine.PackValidator
import com.digitalschool.app.model.Chapter
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.model.Lesson
import com.digitalschool.app.model.LessonText
import com.digitalschool.app.model.Option
import com.digitalschool.app.model.Step
import com.digitalschool.app.model.Subject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Publishes the parsed, validated pack to the UI; null while loading, failed flag on error. */
object CatalogStore {
    var subjects by mutableStateOf<List<Subject>?>(null)
        private set
    var loadFailed by mutableStateOf(false)
        private set

    fun publish(list: List<Subject>?) {
        subjects = list
        loadFailed = false
    }

    fun markFailed() {
        subjects = null
        loadFailed = true
    }
}

/**
 * Loads the schema-versioned curriculum pack from app assets, validates it with
 * [PackValidator], and maps it to the typed domain models. A pack that fails validation is
 * never silently shown — the UI gets an explicit error state with a retry.
 */
object PackLoader {

    const val PACK_ASSET_PREFIX = "packs/core-en-ur-v"
    const val PACK_COUNT = 15

    private val json = Json { ignoreUnknownKeys = true }

    sealed interface LoadResult {
        data class Success(val subjects: List<Subject>, val packIds: List<String>) : LoadResult
        data class Invalid(val problems: List<PackValidator.Problem>) : LoadResult
        data object NotFound : LoadResult
    }

    suspend fun loadFromAssets(context: android.content.Context): LoadResult = withContext(Dispatchers.IO) {
        val subjects = mutableListOf<Subject>()
        val packIds = mutableListOf<String>()
        for (i in 1..PACK_COUNT) {
            val assetName = "$PACK_ASSET_PREFIX$i.json"
            val text: String
            try {
                text = context.assets.open(assetName).bufferedReader().use { it.readText() }
            } catch (e: java.io.IOException) {
                return@withContext LoadResult.NotFound
            }
            val parsed = parse(text)
            when (parsed) {
                is LoadResult.Invalid -> return@withContext parsed
                is LoadResult.Success -> {
                    subjects.addAll(parsed.subjects)
                    packIds.addAll(parsed.packIds)
                }
                LoadResult.NotFound -> return@withContext LoadResult.NotFound
            }
        }
        LoadResult.Success(subjects, packIds)
    }

    /** Pure parse+validate+map — used by JVM/Robolectric tests and by the asset loader. */
    fun parse(raw: String): LoadResult {
        val pack = try {
            json.decodeFromString<PackDto>(raw)
        } catch (e: Exception) {
            return LoadResult.Invalid(listOf(PackValidator.Problem("pack", "Unparseable JSON: ${e.message}")))
        }
        val problems = PackValidator.validate(pack)
        if (problems.isNotEmpty()) return LoadResult.Invalid(problems)
        return LoadResult.Success(mapPack(pack), listOf(pack.packId))
    }

    fun mapPack(pack: PackDto): List<Subject> = pack.subjects.map { subject ->
        Subject(
            id = subject.id,
            chapters = subject.chapters.map { chapter ->
                Chapter(
                    id = chapter.id,
                    title = LessonText(chapter.title.en, chapter.title.ur),
                    lessons = chapter.lessons.map { lesson ->
                        Lesson(
                            id = lesson.id,
                            title = LessonText(lesson.title.en, lesson.title.ur),
                            classes = lesson.classes.mapNotNull { runCatching { ClassLevel.valueOf(it) }.getOrNull() },
                            steps = lesson.steps.map { step ->
                                when (step.type) {
                                    "teach" -> Step.Teach(
                                        id = step.id,
                                        caption = LessonText(step.caption!!.en, step.caption.ur),
                                    )
                                    "welcome" -> Step.Welcome(
                                        id = step.id,
                                        message = LessonText(step.message!!.en, step.message!!.ur),
                                    )
                                    "listen" -> Step.Listen(
                                        id = step.id,
                                        instruction = LessonText(step.prompt!!.en, step.prompt!!.ur),
                                        line = LessonText(step.line!!.en, step.line!!.ur),
                                    )
                                    "match" -> Step.Match(
                                        id = step.id,
                                        instruction = LessonText(step.instruction!!.en, step.instruction!!.ur),
                                        pairs = step.pairs.map { Pair(LessonText(it.left.en, it.left.ur), LessonText(it.right.en, it.right.ur)) },
                                    )
                                    else -> Step.Pick(
                                        id = step.id,
                                        prompt = LessonText(step.prompt!!.en, step.prompt!!.ur),
                                        options = step.options.map { Option(it.id, LessonText(it.label.en, it.label.ur)) },
                                        correctIndex = step.correctIndex,
                                        hint = LessonText(step.hint!!.en, step.hint.ur),
                                    )
                                }
                            },
                        )
                    },
                )
            },
        )
    }
}
