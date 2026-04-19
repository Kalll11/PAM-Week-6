package com.namakamu.newsreader.tugas

import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json


// ==========================================
// 1. DATA CLASS & UISTATE
// ==========================================
@Serializable
data class Post(val id: Int = 0, val userId: Int, val title: String, val body: String)

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

// ==========================================
// 2. KTOR CLIENT & REPOSITORY
// ==========================================
val httpClient = HttpClient(Android) {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

class PostRepository {
    private val baseUrl = "https://jsonplaceholder.typicode.com/posts"
    suspend fun getPosts(): Result<List<Post>> = try {
        Result.success(httpClient.get(baseUrl).body())
    } catch (e: Exception) {
        Result.failure(e)
    }
}

// ==========================================
// 3. VIEWMODEL
// ==========================================
class NewsViewModel : ViewModel() {
    private val repository = PostRepository()
    private val _uiState = MutableStateFlow<UiState<List<Post>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Post>>> = _uiState.asStateFlow()

    var isRefreshing by mutableStateOf(false)
        private set

    init { loadNews() }

    fun loadNews() {
        viewModelScope.launch {
            if (!isRefreshing) _uiState.value = UiState.Loading
            repository.getPosts().fold(
                onSuccess = { apiPosts ->
                    // --- BIKIN ARTIKEL DUMMY INDONESIA ---
                    val artikelIndo = Post(
                        id = 999, // Beri ID khusus agar mudah dibedakan
                        userId = 1,
                        title = "Pusat Riset Teknologi Resmi Dibuka di Sumatera",
                        body = "Hari ini resmi dibuka pusat riset teknologi terpadu. Fasilitas ini diharapkan dapat menjadi pusat inovasi bagi para mahasiswa teknik informatika dalam mengembangkan aplikasi mobile dan kecerdasan buatan."
                    )

                    // Gabungkan artikel kita di urutan paling atas (index 0)
                    val combinedList = listOf(artikelIndo) + apiPosts

                    _uiState.value = UiState.Success(combinedList)
                    isRefreshing = false
                },
                onFailure = {
                    _uiState.value = UiState.Error(it.message ?: "Error")
                    isRefreshing = false
                }
            )
        }
    }

    fun refresh() {
        isRefreshing = true
        loadNews()
    }

    fun getNewsById(id: Int): Post? {
        val currentState = _uiState.value
        return if (currentState is UiState.Success) currentState.data.find { it.id == id } else null
    }
}

// ==========================================
// 4. UI SCREENS & NAVIGATION
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsAppNavigation(viewModel: NewsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            val state by viewModel.uiState.collectAsState()
            Scaffold(topBar = { TopAppBar(title = { Text("News Reader") }) }) { padding ->
                Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                    when (state) {
                        is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        is UiState.Error -> {
                            Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Gagal memuat berita: ${(state as UiState.Error).message}", color = Color.Red)
                                Button(onClick = { viewModel.loadNews() }) { Text("Coba Lagi") }
                            }
                        }
                        is UiState.Success -> {
                            // Menggunakan PullToRefreshBox versi terbaru (1.3.0)
                            PullToRefreshBox(
                                isRefreshing = viewModel.isRefreshing,
                                onRefresh = { viewModel.refresh() },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items((state as UiState.Success).data) { news ->
                                        NewsItem(news = news, onClick = { navController.navigate("detail/${news.id}") })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        composable("detail/{newsId}") { backStackEntry ->
            val newsId = backStackEntry.arguments?.getString("newsId")?.toIntOrNull() ?: 0
            val news = viewModel.getNewsById(newsId)

            Scaffold(topBar = { TopAppBar(title = { Text("Detail Berita") }) }) { padding ->
                if (news != null) {
                    Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                        AsyncImage(
                            model = if (news.id == 999) {
                                // Gunakan URL Unsplash yang sama
                                "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?auto=format&fit=crop&w=400&q=80"
                            } else {
                                "https://picsum.photos/seed/${news.id}/400/200"
                            },
                            contentDescription = "News Image",
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            contentScale = ContentScale.Crop,
                            placeholder = rememberVectorPainter(Icons.Default.Info),
                            error = rememberVectorPainter(Icons.Default.Warning)
                        )
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(news.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(news.body, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewsItem(news: Post, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp).clickable { onClick() }, elevation = CardDefaults.cardElevation(2.dp)) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = if (news.id == 999) {
                    // Gunakan URL Unsplash (Gambar gedung/kota)
                    "https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?auto=format&fit=crop&w=400&q=80"
                } else {
                    "https://picsum.photos/seed/${news.id}/100/100"
                },
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                contentScale = ContentScale.Crop,
                placeholder = rememberVectorPainter(Icons.Default.Info),
                error = rememberVectorPainter(Icons.Default.Warning)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(news.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(news.body, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}