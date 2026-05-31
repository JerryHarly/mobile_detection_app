package com.example.citrus.ui.screens.edukasi

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.citrus.data.Article
import com.example.citrus.data.repository.EdukasiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EdukasiViewModel @Inject constructor(
    private val repository: EdukasiRepository
) : ViewModel() {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadArticles()
    }

    fun loadArticles() {
        // 1. Ambil data dari lokal (Room) secara real-time
        viewModelScope.launch {
            repository.getArticlesFromLocal().collect { cachedArticles ->
                Log.d("EdukasiViewModel", "Articles from local: ${cachedArticles.size}")
                _articles.value = cachedArticles
            }
        }

        // 2. Sinkronisasi dari Firestore
        viewModelScope.launch {
            _isLoading.value = true
            try {
                Log.d("EdukasiViewModel", "Starting sync...")
                repository.syncArticles()
            } catch (e: Exception) {
                Log.e("EdukasiViewModel", "Sync failed: ${e.message}")
            } finally {
                _isLoading.value = false
                Log.d("EdukasiViewModel", "Sync finished. Loading set to false.")
            }
        }
    }

    suspend fun getArticleById(articleId: String): Article? {
        return repository.getArticleById(articleId)
    }
}
