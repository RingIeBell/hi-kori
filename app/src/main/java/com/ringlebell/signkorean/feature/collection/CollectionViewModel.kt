package com.ringlebell.signkorean.feature.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.CollectedSign
import com.ringlebell.signkorean.domain.usecase.ListCollectedSigns
import com.ringlebell.signkorean.domain.usecase.SaveCollectedSign
import com.ringlebell.signkorean.domain.usecase.RemoveCollectedSign
import com.ringlebell.signkorean.domain.port.SettingsStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CollectionViewModel @Inject constructor(
    private val listCollectedSigns: ListCollectedSigns,
    private val saveCollectedSign: SaveCollectedSign,
    private val removeCollectedSign: RemoveCollectedSign,
    private val settingsStore: SettingsStore,
) : ViewModel() {
    private val _items = MutableStateFlow<List<CollectedSign>>(emptyList())
    val items: StateFlow<List<CollectedSign>> = _items.asStateFlow()
    private val _gridColumns = MutableStateFlow(3)
    val gridColumns: StateFlow<Int> = _gridColumns.asStateFlow()

    init {
        refresh()
        viewModelScope.launch { settingsStore.settings.collect { _gridColumns.value = it.collectionGridColumns.coerceIn(2, 3) } }
    }

    fun savePhoto(path: String, onSaved: () -> Unit = {}) = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            saveCollectedSign(CollectedSign(UUID.randomUUID().toString(), path, "", "", System.currentTimeMillis()))
            _items.value = listCollectedSigns()
        }
        onSaved()
    }

    fun refresh() = viewModelScope.launch { _items.value = withContext(Dispatchers.IO) { listCollectedSigns() } }

    fun remove(id: String) = viewModelScope.launch {
        withContext(Dispatchers.IO) { removeCollectedSign(id); _items.value = listCollectedSigns() }
    }

    fun updateNote(sign: CollectedSign, note: String) = viewModelScope.launch {
        withContext(Dispatchers.IO) {
            saveCollectedSign(sign.copy(note = note.trim()))
            _items.value = listCollectedSigns()
        }
    }

    fun setGridColumns(columns: Int) = viewModelScope.launch {
        val selected = columns.coerceIn(2, 3)
        _gridColumns.value = selected
        withContext(Dispatchers.IO) {
            settingsStore.update(settingsStore.settings.first().copy(collectionGridColumns = selected))
        }
    }
}
