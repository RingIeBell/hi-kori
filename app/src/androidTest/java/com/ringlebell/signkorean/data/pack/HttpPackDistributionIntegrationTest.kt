package com.ringlebell.signkorean.data.pack

import android.content.Context
import android.content.ContextWrapper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ringlebell.signkorean.data.local.RoomPackStore
import com.ringlebell.signkorean.data.local.SignKoreanDatabase
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.DownloadablePack
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import com.ringlebell.signkorean.domain.usecase.EpochClock
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HttpPackDistributionIntegrationTest {
    private lateinit var database: SignKoreanDatabase
    private lateinit var temporaryRoot: File
    private lateinit var distribution: HttpPackDistribution
    private lateinit var pack: DownloadablePack

    @Before
    fun setUp() {
        val baseContext = ApplicationProvider.getApplicationContext<Context>()
        temporaryRoot = File(baseContext.cacheDir, "pack-distribution-${System.nanoTime()}").apply { mkdirs() }
        val isolatedContext = object : ContextWrapper(baseContext) {
            override fun getFilesDir() = File(temporaryRoot, "files").apply { mkdirs() }
            override fun getCacheDir() = File(temporaryRoot, "cache").apply { mkdirs() }
        }
        database = Room.inMemoryDatabaseBuilder(baseContext, SignKoreanDatabase::class.java).build()
        val archive = createArchive()
        pack = DownloadablePack(
            pack = CatalogPack(ContentPackId.from("museum"), "1.0", listOf(SignCardId.from("museum-exit")), 32),
            archiveUrl = "https://example.org/museum.zip",
            archiveSha256 = sha256(archive),
            downloadSizeBytes = archive.size.toLong(),
            titles = mapOf(LocaleTag.from("en") to "Museum signs", LocaleTag.from("ja") to "博物館の表示"),
        )
        val archiveSource = PackArchiveSource { _, target, expectedSizeBytes, onProgress ->
            require(archive.size.toLong() == expectedSizeBytes)
            target.writeBytes(archive)
            onProgress(1f)
        }
        distribution = HttpPackDistribution(
            isolatedContext,
            archiveSource,
            RoomPackStore(database.learningStorageDao()),
            EpochClock { 1_000L },
        )
    }

    @After
    fun tearDown() {
        database.close()
        temporaryRoot.deleteRecursively()
    }

    @Test
    fun downloadPersistsFilesAndRoomIndexRestoresThemThenRemovalClearsBoth() = runBlocking {
        val progress = mutableListOf<Float>()
        distribution.download(pack, progress::add)

        val image = File(temporaryRoot, "files/offline-packs/museum/1.0/images/museum-exit.webp")
        val audio = File(temporaryRoot, "files/offline-packs/museum/1.0/audio/museum-exit.mp3")
        assertTrue(image.isFile)
        assertTrue(audio.isFile)
        assertArrayEquals(byteArrayOf(1, 2, 3), image.readBytes())
        assertTrue(File(temporaryRoot, "cache").listFiles().isNullOrEmpty())
        assertEquals(mapOf(ContentPackId.from("museum") to "1.0"), RoomPackStore(database.learningStorageDao()).installedPackVersions())
        assertEquals(1f, progress.last())

        val restored = distribution.installedContent().single()
        assertEquals(pack.pack, restored.pack)
        assertEquals("offline/museum/1.0/images/museum-exit.webp", restored.cards.single().image.reference)
        assertEquals("offline/museum/1.0/audio/museum-exit.mp3", restored.cards.single().audioReference)

        distribution.remove(pack.pack.id)
        assertFalse(File(temporaryRoot, "files/offline-packs/museum").exists())
        assertTrue(RoomPackStore(database.learningStorageDao()).installedPackVersions().isEmpty())
    }

    private fun createArchive(): ByteArray {
        val manifest = """
            {"schemaVersion":1,"defaultLocale":"en","cards":[{"id":"museum-exit","order":0,"koreanText":"출구","romanizedPronunciation":"chul-gu","meanings":{"en":{"label":"Exit","context":"Follow this sign."},"ja":{"label":"出口","context":"この表示に従います。"}},"image":{"reference":"images/museum-exit.webp","altText":"Korean exit sign","focalPoint":[0.5,0.5]},"audioReference":"audio/museum-exit.mp3","source":{"creator":"Test Photographer","sourceUrl":"https://example.org/photo","licenseId":"CC0","rightsStatus":"VERIFIED"}}],"packs":[{"id":"museum","version":"1.0","cardIds":["museum-exit"],"sizeBytes":32}]}
        """.trimIndent().toByteArray(Charsets.UTF_8)
        return ByteArrayOutputStream().use { bytes ->
            ZipOutputStream(bytes).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json"))
                zip.write(manifest)
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("images/museum-exit.webp"))
                zip.write(byteArrayOf(1, 2, 3))
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("audio/museum-exit.mp3"))
                zip.write(byteArrayOf(4, 5, 6))
                zip.closeEntry()
            }
            bytes.toByteArray()
        }
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it) }
}
