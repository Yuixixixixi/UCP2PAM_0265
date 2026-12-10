package com.example.ternakku.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.data.repository.TernakRepository
import kotlinx.coroutines.launch

class TernakViewModel(private val repo: TernakRepository) : ViewModel() {
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var infoMessage by mutableStateOf<String?>(null)

    private var allHewanList by mutableStateOf<List<Hewan>>(emptyList())
    var filteredHewanList by mutableStateOf<List<Hewan>>(emptyList())
    var searchQuery by mutableStateOf("")
    var selectedHewan by mutableStateOf<Hewan?>(null)

    fun isLoggedIn(): Boolean = repo.isLoggedIn()

    fun clearMessages() {
        errorMessage = null
        infoMessage = null
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            repo.login(email, password)
                .onSuccess {
                    isLoading = false
                    onSuccess()
                }
                .onFailure {
                    isLoading = false
                    errorMessage = it.message
                }
        }
    }

    fun register(username: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            repo.register(username, email, password)
                .onSuccess {
                    isLoading = false
                    infoMessage = it
                    onSuccess()
                }
                .onFailure {
                    isLoading = false
                    errorMessage = it.message
                }
        }
    }

    fun loadAllHewan() {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            repo.getAllHewan()
                .onSuccess { list ->
                    allHewanList = list
                    applySearch(searchQuery)
                    isLoading = false
                }
                .onFailure {
                    isLoading = false
                    errorMessage = it.message
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applySearch(query)
    }

    private fun applySearch(query: String) {
        filteredHewanList = if (query.isBlank()) {
            allHewanList
        } else {
            allHewanList.filter {
                it.nama.contains(query, ignoreCase = true) ||
                        it.jenis.contains(query, ignoreCase = true) ||
                        it.status.contains(query, ignoreCase = true)
            }
        }
    }

    fun loadHewanDetail(id: Int) {
        viewModelScope.launch {
            isLoading = true
            selectedHewan = null
            repo.getHewanById(id)
                .onSuccess {
                    selectedHewan = it
                    isLoading = false
                }
                .onFailure {
                    isLoading = false
                    errorMessage = it.message
                }
        }
    }

    fun createHewan(request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            repo.createHewan(request)
                .onSuccess {
                    isLoading = false
                    loadAllHewan()
                    onSuccess()
                }
                .onFailure {
                    isLoading = false
                    errorMessage = it.message
                }
        }
    }

    fun updateHewan(id: Int, request: HewanRequest, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            repo.updateHewan(id, request)
                .onSuccess {
                    isLoading = false
                    loadAllHewan()
                    onSuccess()
                }
                .onFailure {
                    isLoading = false
                    errorMessage = it.message
                }
        }
    }

    fun deleteHewan(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            repo.deleteHewan(id)
                .onSuccess {
                    isLoading = false
                    loadAllHewan()
                    onSuccess()
                }
                .onFailure {
                    isLoading = false
                    errorMessage = it.message
                }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        repo.logout()
        allHewanList = emptyList()
        filteredHewanList = emptyList()
        onLoggedOut()
    }
}

class TernakViewModelFactory(private val repo: TernakRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return TernakViewModel(repo) as T
    }
}