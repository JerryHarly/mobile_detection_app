package com.example.citrus.data.repository

import android.util.Log
import com.example.citrus.data.Article
import com.example.citrus.data.model.ArticleDao
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EdukasiRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val articleDao: ArticleDao
) {
    // 1. Ambil data dari Lokal (Database SQLite) secara real-time
    fun getArticlesFromLocal(): Flow<List<Article>> = articleDao.getAllArticles()

    // 2. Fungsi untuk menyinkronkan data Firestore ke SQLite
    suspend fun syncArticles() {
        try {
            val articles = fetchArticlesFromFirestore()
            if (articles.isNotEmpty()) {
                articleDao.insertArticles(articles)
                Log.d("EdukasiRepository", "SYNC_SUCCESS: Berhasil sinkronisasi ${articles.size} artikel")
            } else {
                Log.w("EdukasiRepository", "SYNC_WARNING: Tidak ada artikel yang didapat dari Firestore")
            }
        } catch (e: Exception) {
            Log.e("EdukasiRepository", "SYNC_FAILED: ${e.message}")
        }
    }

    // 3. New function to fetch and return directly
    suspend fun syncAndGetArticles(): List<Article> {
        val articles = fetchArticlesFromFirestore()
        if (articles.isNotEmpty()) {
            articleDao.insertArticles(articles)
        }
        return articles
    }

    private suspend fun fetchArticlesFromFirestore(): List<Article> {
        return try {
            Log.d("EdukasiRepository", "Fetching data from Firestore collection 'articles'...")
            val snapshot = firestore.collection("articles").get().await()
            
            Log.d("EdukasiRepository", "Found ${snapshot.size()} documents in Firestore")
            
            snapshot.documents.mapNotNull { document ->
                try {
                    val data = document.data
                    if (data == null) {
                        Log.w("EdukasiRepository", "Document ${document.id} is empty")
                        return@mapNotNull null
                    }

                    // Manual mapping to be more flexible with field names
                    Article(
                        id = document.id,
                        title = data["title"] as? String ?: "",
                        description = data["description"] as? String ?: "",
                        content = data["content"] as? String ?: "",
                        imageUrl = (data["imageUrl"] as? String) 
                                   ?: (data["image_url"] as? String) 
                                   ?: (data["image"] as? String) ?: "",
                        createdAt = try {
                            val timestamp = document.getTimestamp("createdAt")
                            timestamp?.toDate()?.time 
                                ?: (data["createdAt"] as? Long) 
                                ?: System.currentTimeMillis()
                        } catch (e: Exception) {
                            System.currentTimeMillis()
                        }
                    ).also {
                        Log.d("EdukasiRepository", "Mapped Article: ${it.title}")
                    }
                } catch (e: Exception) {
                    Log.e("EdukasiRepository", "Error mapping document ${document.id}: ${e.message}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.e("EdukasiRepository", "Firestore Fetch Error: ${e.message}")
            emptyList()
        }
    }

    suspend fun getArticleById(articleId: String): Article? {
        return try {
            val document = firestore.collection("articles").document(articleId).get().await()
            val data = document.data ?: return null
            Article(
                id = document.id,
                title = data["title"] as? String ?: "",
                description = data["description"] as? String ?: "",
                content = data["content"] as? String ?: "",
                imageUrl = (data["imageUrl"] as? String) ?: (data["image_url"] as? String) ?: "",
                createdAt = System.currentTimeMillis() // Default simple
            )
        } catch (e: Exception) {
            null
        }
    }
}
