package com.ringlebell.signkorean.feature.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import com.ringlebell.signkorean.domain.port.PackStore
import com.ringlebell.signkorean.domain.port.PackDistribution
import com.ringlebell.signkorean.domain.DownloadablePack
import com.ringlebell.signkorean.domain.usecase.LoadCatalog
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class OfflinePackStatus { BUNDLED, INSTALLED, NOT_INSTALLED, DOWNLOADING, FAILED, REMOVING, REMOVE_FAILED }

data class OfflinePackItem(
    val pack: CatalogPack,
    val status: OfflinePackStatus,
    val installedVersion: String? = null,
    val downloadable: DownloadablePack? = null,
    val progress: Float? = null,
) {
    val isBundled: Boolean get() = pack.id.value == CORE_PACK_ID
}

sealed interface OfflineContentUiState {
    data object Loading : OfflineContentUiState
    data object Empty : OfflineContentUiState
    data class Ready(
        val items: List<OfflinePackItem>,
        val optionalPacksUnavailable: Boolean = false,
    ) : OfflineContentUiState
    data object Failed : OfflineContentUiState
}

internal fun mapOfflinePacks(
    packs: List<CatalogPack>,
    installedVersions: Map<ContentPackId, String>,
): List<OfflinePackItem> = packs.map { pack ->
    val installedVersion = installedVersions[pack.id]
    val status = when {
        pack.id.value == CORE_PACK_ID -> OfflinePackStatus.BUNDLED
        installedVersion != null -> OfflinePackStatus.INSTALLED
        else -> OfflinePackStatus.NOT_INSTALLED
    }
    OfflinePackItem(pack, status, installedVersion)
}

@HiltViewModel
class OfflineContentViewModel @Inject constructor(
    private val loadCatalog: LoadCatalog,
    private val packStore: PackStore,
    private val distribution: PackDistribution,
) : ViewModel() {
    private val downloads = mutableMapOf<ContentPackId, kotlinx.coroutines.Job>()
    private val _uiState = MutableStateFlow<OfflineContentUiState>(OfflineContentUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = OfflineContentUiState.Loading
            try {
                val manifest = withContext(Dispatchers.IO) { loadCatalog() }
                val installed = withContext(Dispatchers.IO) { packStore.installedPackVersions() }
                val releasesResult = runCatching { distribution.availablePacks() }
                val releases = releasesResult.getOrDefault(emptyList())
                val releaseById = releases.associateBy { it.pack.id }
                val packs = (manifest.packs + releases.map { it.pack }).distinctBy { it.id }
                val items = mapOfflinePacks(packs, installed).map { item ->
                    item.copy(downloadable = releaseById[item.pack.id])
                }
                _uiState.value = if (items.isEmpty()) OfflineContentUiState.Empty else OfflineContentUiState.Ready(
                    items = items,
                    optionalPacksUnavailable = releasesResult.isFailure,
                )
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = OfflineContentUiState.Failed
            }
        }
    }

    fun remove(packId: ContentPackId) {
        val ready = _uiState.value as? OfflineContentUiState.Ready ?: return
        val item = ready.items.firstOrNull { it.pack.id == packId } ?: return
        if (item.isBundled || item.status !in setOf(OfflinePackStatus.INSTALLED, OfflinePackStatus.REMOVE_FAILED)) return
        _uiState.value = ready.copy(items = ready.items.map {
            if (it.pack.id == packId) it.copy(status = OfflinePackStatus.REMOVING) else it
        })
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { distribution.remove(packId) }
                refresh()
            } catch (cancellation: CancellationException) {
                val latest = _uiState.value as? OfflineContentUiState.Ready
                if (latest != null) _uiState.value = latest.copy(items = latest.items.map {
                    if (it.pack.id == packId) it.copy(status = OfflinePackStatus.NOT_INSTALLED, progress = null) else it
                })
                throw cancellation
            } catch (_: Exception) {
                val latest = _uiState.value as? OfflineContentUiState.Ready ?: return@launch
                _uiState.value = latest.copy(items = latest.items.map {
                    if (it.pack.id == packId) it.copy(status = OfflinePackStatus.REMOVE_FAILED) else it
                })
            }
        }
    }

    fun download(packId: ContentPackId) {
        val ready = _uiState.value as? OfflineContentUiState.Ready ?: return
        val item = ready.items.firstOrNull { it.pack.id == packId } ?: return
        val release = item.downloadable ?: return
        if (item.isBundled || item.status !in setOf(OfflinePackStatus.NOT_INSTALLED, OfflinePackStatus.FAILED)) return
        _uiState.value = ready.copy(items = ready.items.map {
            if (it.pack.id == packId) it.copy(status = OfflinePackStatus.DOWNLOADING, progress = 0f) else it
        })
        val job = viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) { distribution.download(release) { progress ->
                    viewModelScope.launch {
                        val latest = _uiState.value as? OfflineContentUiState.Ready ?: return@launch
                        _uiState.value = latest.copy(items = latest.items.map {
                            if (it.pack.id == packId && it.status == OfflinePackStatus.DOWNLOADING) it.copy(progress = progress) else it
                        })
                    }
                } }
                refresh()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                val latest = _uiState.value as? OfflineContentUiState.Ready ?: return@launch
                _uiState.value = latest.copy(items = latest.items.map {
                    if (it.pack.id == packId) it.copy(status = OfflinePackStatus.FAILED, progress = null) else it
                })
            } finally { downloads.remove(packId) }
        }
        downloads[packId] = job
    }

    fun cancelDownload(packId: ContentPackId) { downloads[packId]?.cancel() }
}

private const val CORE_PACK_ID = "core"
