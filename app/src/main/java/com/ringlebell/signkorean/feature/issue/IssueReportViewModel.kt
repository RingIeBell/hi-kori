package com.ringlebell.signkorean.feature.issue

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringlebell.signkorean.domain.IssueCategory
import com.ringlebell.signkorean.domain.SignCardId
import com.ringlebell.signkorean.domain.usecase.SubmitIssueReport
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class IssueReportUiState(
    val selectedCategory: IssueCategory? = null,
    val details: String = "",
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val saveFailed: Boolean = false,
)

@HiltViewModel
class IssueReportViewModel @Inject constructor(
    private val submitIssueReport: SubmitIssueReport,
) : ViewModel() {
    private val _uiState = MutableStateFlow(IssueReportUiState())
    val uiState = _uiState.asStateFlow()

    fun selectCategory(category: IssueCategory) {
        if (!_uiState.value.isSubmitting && !_uiState.value.submitted) {
            _uiState.value = _uiState.value.copy(selectedCategory = category, saveFailed = false)
        }
    }

    fun setDetails(details: String) {
        if (!_uiState.value.isSubmitting && !_uiState.value.submitted) {
            _uiState.value = _uiState.value.copy(details = details.take(500), saveFailed = false)
        }
    }

    fun submit(cardId: String? = null) {
        val current = _uiState.value
        val category = current.selectedCategory ?: return
        if (current.isSubmitting || current.submitted) return
        _uiState.value = current.copy(isSubmitting = true, saveFailed = false)
        viewModelScope.launch {
            try {
                submitIssueReport(category, cardId?.let(SignCardId::from), current.details)
                _uiState.value = current.copy(isSubmitting = false, submitted = true)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = current.copy(isSubmitting = false, saveFailed = true)
            }
        }
    }
}
