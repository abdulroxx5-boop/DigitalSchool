package com.digitalschool.app.util

import java.io.File

/**
 * Finds files of the repository from a unit test.
 *
 * Gradle runs the tests with the module directory as the working directory, but the exact root
 * differs between a local run and CI. The helper walks upwards until it finds the file, so a
 * test never depends on where it was started from.
 */
object RepoFiles {

    /** The file at [relativePath], searched from the working directory upwards. */
    fun find(relativePath: String): File {
        var directory: File? = File(System.getProperty("user.dir")).absoluteFile
        while (directory != null) {
            val candidate = File(directory, relativePath)
            if (candidate.exists()) return candidate
            directory = directory.parentFile
        }
        throw AssertionError("could not find $relativePath above ${System.getProperty("user.dir")}")
    }

    /** Every file below [relativeDirectory] that matches [suffix]. */
    fun list(relativeDirectory: String, suffix: String): List<File> {
        val root = find(relativeDirectory)
        return root.walkTopDown().filter { it.isFile && it.name.endsWith(suffix) }.toList()
    }

    /** The repository root, found through a file only the root has. */
    fun root(): File = find("settings.gradle.kts").absoluteFile.parentFile

    /** A file's path relative to the repository root, always with forward slashes. */
    fun relativeOf(file: File): String =
        root().toPath().relativize(file.absoluteFile.toPath()).toString().replace('\\', '/')
}
