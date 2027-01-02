package com.digitalschool.app.data

import com.digitalschool.app.model.Child

/**
 * Pure restore decision for the persisted active child: returns the child id that should
 * become current once the children list has loaded, or null when there is nothing to
 * restore (nothing persisted, children not loaded yet, or the persisted child no longer
 * exists). Kept free of Android/Compose so the rule is JVM-testable.
 */
internal fun restoredChildId(persistedId: String?, children: List<Child>): String? =
    if (persistedId != null && children.any { it.id == persistedId }) persistedId else null
