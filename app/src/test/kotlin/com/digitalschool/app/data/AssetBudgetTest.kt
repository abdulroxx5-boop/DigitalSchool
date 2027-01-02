package com.digitalschool.app.data

import com.digitalschool.app.audio.NarrationRegistry
import com.digitalschool.app.util.RepoFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The shipped asset weight, kept honest as the curriculum grows (ledger R7).
 *
 * Every content batch adds caption text plus one MP3 per caption per language, and the ALPHA
 * build ships all of it inside the APK — nothing is downloaded. That is deliberate for offline
 * use, but it is a real cost: at the batch-4 size the CI artifacts measured a release APK of
 * 15.9 MB and a release AAB of 18.6 MB (`gh api .../actions/runs/<id>/artifacts`), of which the
 * narration folder alone is 17.0 MiB of bytes.
 *
 * So this test is a tripwire, not a target: if the bundled audio and packs grow past
 * [MAX_ASSET_BYTES], the next content batch has to be an owner decision between install size and
 * moving packs + narration to on-demand delivery. Nothing else in the app silently absorbs it.
 */
class AssetBudgetTest {

    private fun bytesOf(directory: File): Long =
        directory.walkTopDown().filter { it.isFile }.sumOf { it.length() }

    /** Bundled narration and pack JSON must stay inside the documented install-size budget. */
    @Test
    fun `bundled audio and packs stay inside the documented asset budget`() {
        val audio = bytesOf(RepoFiles.find("app/src/main/assets/audio/narration"))
        val packs = bytesOf(RepoFiles.find("app/src/main/assets/packs"))
        val total = audio + packs
        assertTrue(
            "bundled assets are ${total / 1048576} MiB, over the ${MAX_ASSET_BYTES / 1048576} MiB " +
                "budget — decide between install size and on-demand packs before adding content",
            total <= MAX_ASSET_BYTES,
        )
    }

    /** No empty or truncated clip sneaks in: every registry asset exists and has real bytes. */
    @Test
    fun `every registry caption points at a clip with real bytes on disk`() {
        NarrationRegistry.seedRegistry()
        val root = RepoFiles.find("app/src/main/assets/audio/narration")
        val missing = ArrayList<String>()
        val stubs = ArrayList<String>()
        for (entry in NarrationRegistry.allEntries()) {
            val name = entry.asset.substringAfterLast('/')
            val hit = File(root, entry.language).listFiles()?.firstOrNull { it.name == name }
            when {
                hit == null -> missing.add(entry.asset)
                hit.length() < MIN_CLIP_BYTES -> stubs.add("${entry.asset} (${hit.length()} B)")
            }
        }
        assertTrue("clips missing from assets: ${missing.take(5)} (${missing.size})", missing.isEmpty())
        assertTrue("near-empty clips: ${stubs.take(5)} (${stubs.size})", stubs.isEmpty())
    }

    /** The asset tree holds exactly the registry's clips — no orphans shipping to devices. */
    @Test
    fun `bundled clip count matches the registry`() {
        NarrationRegistry.seedRegistry()
        val files = RepoFiles.list("app/src/main/assets/audio/narration", ".mp3")
        assertEquals(
            "assets hold ${files.size} clips but the registry declares " +
                "${NarrationRegistry.totalCount()}",
            NarrationRegistry.totalCount(),
            files.size,
        )
    }

    private companion object {
        /** 26 MiB: roughly one more growth batch of headroom before install size is a decision. */
        const val MAX_ASSET_BYTES = 26L * 1024 * 1024

        /** Anything smaller than this is a truncated or silent file, not a spoken line. */
        const val MIN_CLIP_BYTES = 512L
    }
}
