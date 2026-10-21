package com.ringlebell.signkorean.feature.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.catalog.CatalogPack
import com.ringlebell.signkorean.domain.port.PackStore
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
) {
    val isBundled: Boolean get() = pack.id.value == CORE_PACK_ID
}

sealed interface OfflineContentUiState {
    data object Loading : OfflineContentUiState
    data object Empty : OfflineContentUiState
    data class Ready(val items: List<OfflinePackItem>) : OfflineContentUiState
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
) : ViewModel() {
    private val _uiState = MutableStateFlow<OfflineContentUiState>(OfflineContentUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = OfflineContentUiState.Loading
            try {
                val manifest = withContext(Dispatchers.IO) { loadCatalog() }
                val installed = withContext(Dispatchers.IO) { packStore.installedPackVersions() }
                val items = mapOfflinePacks(manifest.packs, installed)
                _uiState.value = if (items.isEmpty()) OfflineContentUiState.Empty else OfflineContentUiState.Ready(items)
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
                withContext(Dispatchers.IO) { packStore.remove(packId) }
                refresh()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                val latest = _uiState.value as? OfflineContentUiState.Ready ?: return@launch
                _uiState.value = latest.copy(items = latest.items.map {
                    if (it.pack.id == packId) it.copy(status = OfflinePackStatus.REMOVE_FAILED) else it
                })
            }
        }
    }
}

private const val CORE_PACK_ID = "core"
