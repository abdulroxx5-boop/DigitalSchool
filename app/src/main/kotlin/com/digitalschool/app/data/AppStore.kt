package com.digitalschool.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.digitalschool.app.model.Child
import com.digitalschool.app.model.ClassLevel
import java.util.UUID

/**
 * Stage 1c session store. Profiles are intentionally in-memory and disclosed as such in the UI;
 * durable Room persistence, isolation and deletion arrive in Stage 2. Never fake saved state here.
 */
object AppStore {
    val children = mutableStateListOf<Child>()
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
}
