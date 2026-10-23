package com.ringlebell.signkorean.data.pack

import android.content.Context
import android.os.Build
import com.ringlebell.signkorean.BuildConfig
import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import com.ringlebell.signkorean.domain.ContentPack
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.DownloadablePack
import com.ringlebell.signkorean.domain.InstalledPackContent
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.catalog.CatalogManifestValidator
import com.ringlebell.signkorean.domain.port.PackDistribution
import com.ringlebell.signkorean.domain.port.PackStore
import com.ringlebell.signkorean.domain.usecase.EpochClock
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.coroutines.coroutineContext

fun interface PackArchiveSource {
    suspend fun download(url: String, target: File, expectedSizeBytes: Long, onProgress: (Float) -> Unit)
}

class HttpPackArchiveSource @Inject constructor() : PackArchiveSource {
    override suspend fun download(url: String, target: File, expectedSizeBytes: Long, onProgress: (Float) -> Unit) {
        withContext(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = CONNECT_TIMEOUT_MS
            connection.readTimeout = READ_TIMEOUT_MS
            connection.requestMethod = "GET"
            connection.instanceFollowRedirects = false
            try {
                val code = connection.responseCode
                require(code == HttpURLConnection.HTTP_OK) { "Pack download returned HTTP $code." }
                val remoteSize = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    connection.contentLengthLong
                } else {
                    connection.contentLength.toLong()
                }
                require(remoteSize < 0 || remoteSize == expectedSizeBytes) { "Pack archive size did not match the index." }
                var received = 0L
                connection.inputStream.use { input ->
                    FileOutputStream(target).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            received += read
                            require(received <= expectedSizeBytes) { "Pack archive exceeded its declared size." }
                            output.write(buffer, 0, read)
                            onProgress((received.toFloat() / expectedSizeBytes).coerceIn(0f, 1f))
                        }
                    }
                }
                require(received == expectedSizeBytes) { "Pack archive ended before its declared size." }
            } finally {
                connection.disconnect()
            }
        }
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 12_000
        const val READ_TIMEOUT_MS = 20_000
    }
}

@Singleton
class HttpPackDistribution @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val archiveSource: PackArchiveSource,
    private val packStore: PackStore,
    private val clock: EpochClock,
) : PackDistribution {
    private val json = Json { ignoreUnknownKeys = false }
    private val root get() = File(context.filesDir, ROOT_DIRECTORY)

    override suspend fun availablePacks(): List<DownloadablePack> = withContext(Dispatchers.IO) {
        val url = BuildConfig.PACK_CATALOG_URL
        require(url.startsWith("https://", ignoreCase = true)) { "Pack catalog URL must use HTTPS." }
        val body = readHttpsText(url)
        val index = json.decodeFromString<PackIndexDto>(body)
        index.packs.map { release ->
            val id = ContentPackId.from(release.id)
            val pack = com.ringlebell.signkorean.domain.catalog.CatalogPack(
                id = id,
                version = release.version,
                cardIds = release.cardIds.map(com.ringlebell.signkorean.domain.SignCardId::from),
                sizeBytes = release.contentSizeBytes,
            )
            DownloadablePack(
                pack = pack,
                archiveUrl = URI(url).resolve(release.archiveUrl).toString(),
                archiveSha256 = release.sha256,
                downloadSizeBytes = release.downloadSizeBytes,
                titles = release.titles.mapKeys { LocaleTag.from(it.key) },
            )
        }.also { packs -> require(packs.map { it.pack.id }.distinct().size == packs.size) { "Pack catalog contains duplicate IDs." } }
    }

    override suspend fun download(pack: DownloadablePack, onProgress: (Float) -> Unit) {
        val parent = File(root, pack.pack.id.value)
        parent.mkdirs()
        val temporaryArchive = File(context.cacheDir, "${pack.pack.id.value}-${UUID.randomUUID()}.download")
        val staging = File(parent, "${pack.pack.version}.staging-${UUID.randomUUID()}")
        var backup: File? = null
        try {
            archiveSource.download(pack.archiveUrl, temporaryArchive, pack.downloadSizeBytes) { onProgress(it * 0.72f) }
            coroutineContext.ensureActive()
            require(sha256(temporaryArchive) == pack.archiveSha256.lowercase()) { "Pack archive SHA-256 did not match." }
            withContext(Dispatchers.IO) { extractSafely(temporaryArchive, staging) }
            val manifestFile = File(staging, PACK_MANIFEST)
            val manifest = CatalogManifestJsonParser.parse(manifestFile.readText(Charsets.UTF_8))
            val packMetadata = manifest.packs.singleOrNull()
                ?: throw IllegalArgumentException("Pack archive must contain exactly one pack manifest.")
            require(packMetadata.id == pack.pack.id && packMetadata.version == pack.pack.version) {
                "Downloaded pack ID/version did not match the catalog."
            }
            require(packMetadata.cardIds.toSet() == pack.pack.cardIds.toSet()) { "Downloaded card list did not match the catalog." }
            require(manifest.cards.map { it.id }.toSet() == pack.pack.cardIds.toSet()) {
                "Downloaded cards did not match the catalog."
            }
            val media = staging.walkTopDown().filter(File::isFile).mapNotNull { file ->
                file.relativeTo(staging).invariantSeparatorsPath.takeIf { it.startsWith("images/") || it.startsWith("audio/") }
            }.toSet()
            val validation = CatalogManifestValidator.validate(manifest, media)
            require(validation.isValid) { "Downloaded pack is invalid: ${validation.issues.joinToString { it.location }}" }
            onProgress(0.82f)
            coroutineContext.ensureActive()

            val destination = File(parent, pack.pack.version)
            if (destination.exists()) {
                backup = File(parent, "${pack.pack.version}.backup-${UUID.randomUUID()}")
                check(destination.renameTo(backup!!)) { "Could not stage the previous pack version." }
            }
            try {
                check(staging.renameTo(destination)) { "Could not install the downloaded pack files." }
                packStore.install(ContentPack(packMetadata.id, packMetadata.version, packMetadata.cardIds), clock.now())
            } catch (failure: Exception) {
                destination.deleteRecursively()
                backup?.let { previous ->
                    if (previous.renameTo(destination)) backup = null
                    else failure.addSuppressed(IOException("The previous pack version could not be restored from ${previous.name}."))
                }
                throw failure
            }
            backup?.deleteRecursively()
            parent.listFiles()?.filter { it.isDirectory && it.name != pack.pack.version }?.forEach { it.deleteRecursively() }
            onProgress(1f)
        } finally {
            temporaryArchive.delete()
            staging.deleteRecursively()
        }
    }

    override suspend fun remove(packId: ContentPackId) {
        require(packId.value != CORE_PACK_ID) { "The bundled core pack cannot be removed." }
        require(packId.value.matches(Regex("[A-Za-z0-9_-]{1,64}"))) { "Pack ID is not a safe path component." }
        val idDirectory = File(root, packId.value)
        if (idDirectory.exists()) require(idDirectory.deleteRecursively()) { "Could not remove downloaded pack files." }
        packStore.remove(packId)
    }

    override fun installedContent(): List<InstalledPackContent> = root.listFiles().orEmpty()
        .filter(File::isDirectory)
        .flatMap { idDirectory ->
        idDirectory.listFiles().orEmpty().filter {
            it.isDirectory && ".staging-" !in it.name && ".backup-" !in it.name
        }.mapNotNull { versionDirectory ->
                runCatching {
                    val manifest = CatalogManifestJsonParser.parse(File(versionDirectory, PACK_MANIFEST).readText(Charsets.UTF_8))
                    val pack = manifest.packs.single()
                    InstalledPackContent(
                        pack = pack,
                        cards = manifest.cards.map { card ->
                            card.copy(
                                image = card.image.copy(
                                    reference = "offline/${pack.id.value}/${pack.version}/${card.image.reference}",
                                ),
                                audioReference = card.audioReference?.let {
                                    "offline/${pack.id.value}/${pack.version}/$it"
                                },
                            )
                        },
                    )
                }.getOrNull()
            }
        }

    private suspend fun extractSafely(archive: File, destination: File) {
        destination.mkdirs()
        var count = 0
        var expandedBytes = 0L
        ZipInputStream(FileInputStream(archive)).use { zip ->
            while (true) {
                coroutineContext.ensureActive()
                val entry = zip.nextEntry ?: break
                count++
                require(count <= MAX_ARCHIVE_ENTRIES) { "Pack archive contains too many files." }
                val name = entry.name
                require(!name.startsWith('/') && '\\' !in name && name.split('/').none { it == ".." || it.isBlank() }) {
                    "Pack archive contains an unsafe file path."
                }
                require(name == PACK_MANIFEST || name.startsWith("images/") || name.startsWith("audio/")) {
                    "Pack archive contains an unexpected file."
                }
                val output = File(destination, name)
                val canonicalDestination = destination.canonicalFile
                require(output.canonicalPath.startsWith(canonicalDestination.canonicalPath + File.separator)) {
                    "Pack archive path escaped the install directory."
                }
                if (entry.isDirectory) output.mkdirs() else {
                    output.parentFile?.mkdirs()
                    FileOutputStream(output).use { sink ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = zip.read(buffer)
                            if (read < 0) break
                            expandedBytes += read
                            require(expandedBytes <= MAX_EXPANDED_BYTES) { "Pack archive expanded beyond its safe limit." }
                            sink.write(buffer, 0, read)
                        }
                    }
                }
                zip.closeEntry()
            }
        }
        require(File(destination, PACK_MANIFEST).isFile) { "Pack archive is missing manifest.json." }
    }

    private fun readHttpsText(url: String): String {
        val uri = URI(url)
        require(uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()) { "Pack catalog URL must use HTTPS." }
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = CATALOG_CONNECT_TIMEOUT_MS
        connection.readTimeout = CATALOG_READ_TIMEOUT_MS
        connection.instanceFollowRedirects = false
        try {
            require(connection.responseCode == HttpURLConnection.HTTP_OK) { "Pack catalog could not be loaded." }
            val bytes = connection.inputStream.use { input ->
                val result = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    result.write(buffer, 0, read)
                    require(result.size() <= MAX_INDEX_BYTES) { "Pack catalog is too large." }
                }
                result.toByteArray()
            }
            require(bytes.size <= MAX_INDEX_BYTES) { "Pack catalog is too large." }
            return bytes.toString(Charsets.UTF_8)
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                coroutineContext.ensureActive()
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    @Serializable
    private data class PackIndexDto(val packs: List<PackIndexItemDto>)

    @Serializable
    private data class PackIndexItemDto(
        val id: String,
        val version: String,
        val cardIds: List<String>,
        val contentSizeBytes: Long,
        val downloadSizeBytes: Long,
        val archiveUrl: String,
        val sha256: String,
        val titles: Map<String, String>,
    )

    private companion object {
        const val ROOT_DIRECTORY = "offline-packs"
        const val PACK_MANIFEST = "manifest.json"
        const val CORE_PACK_ID = "core"
        const val MAX_INDEX_BYTES = 1_048_576
        const val MAX_ARCHIVE_ENTRIES = 512
        const val MAX_EXPANDED_BYTES = 200L * 1024 * 1024
        const val CATALOG_CONNECT_TIMEOUT_MS = 8_000
        const val CATALOG_READ_TIMEOUT_MS = 12_000
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class PackDistributionBindings {
    @Binds @Singleton abstract fun bindPackDistribution(implementation: HttpPackDistribution): PackDistribution
    @Binds @Singleton abstract fun bindPackArchiveSource(implementation: HttpPackArchiveSource): PackArchiveSource
}
