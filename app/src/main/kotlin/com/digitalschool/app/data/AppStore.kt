package com.digitalschool.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import java.util.UUID

/**
 * Stage 1d session store. Profiles, badges and activity counts are intentionally in-memory and
 * disclosed as such in the UI; durable Room persistence, isolation and deletion arrive in Stage 2.
 * Everything here records REAL activity — nothing is invented.
 */
object AppStore {
    enum class SessionEventType { LESSON_COMPLETED, GAME_PLAYED, DRAWING_SAVED, DRAWING_DELETED, STORY_OPENED }

    data class SessionEvent(val type: SessionEventType, val atMillis: Long)

    val children = mutableStateListOf<Child>()
    val sessionLog = mutableStateListOf<SessionEvent>()
    /** Story bookmarks: storyId -> last page index (in-memory until Stage 2). */
    val storyBookmarks = mutableStateMapOf<String, Int>()

    var currentChildId by mutableStateOf<String?>(null)
        private set

    val currentChild: Child?
        get() = children.firstOrNull { it.id == currentChildId }

    fun addChild(nickname: String, classLevel: ClassLevel, avatarIndex: Int, lessonLanguage: String): Child {
        val child = Child(
            id = "child-" + UUID.randomUUID().toString(),
            nickname = nickname,
            classLevel = classLevel,
            avatarIndex = avatarIndex,
            lessonLanguage = lessonLanguage,
        )
        children.add(child)
        currentChildId = child.id
        return child
    }

    fun setCurrentChild(id: String) {
        currentChildId = id
    }

    fun recordEvent(type: SessionEventType) {
        sessionLog.add(SessionEvent(type, System.currentTimeMillis()))
    }

    fun countOf(type: SessionEventType): Int = sessionLog.count { it.type == type }
}
