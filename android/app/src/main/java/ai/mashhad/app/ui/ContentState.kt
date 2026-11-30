package ai.mashhad.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ai.mashhad.app.data.App
import ai.mashhad.app.data.SiteData
import kotlinx.coroutines.launch

class ContentState : ViewModel() {
    var site by mutableStateOf<SiteData?>(App.site.loadLocal())
        private set
    var loading by mutableStateOf(site == null)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init {
        if (site == null) load()
    }

    fun load(force: Boolean = false) {
        viewModelScope.launch {
            if (site == null) loading = true
            error = null
            runCatching { App.site.fetch(force) }
                .onSuccess {
                    site = it
                    loading = false
                }
                .onFailure {
                    error = it.message ?: "خطأ غير متوقع"
                    loading = false
                }
        }
    }
}
