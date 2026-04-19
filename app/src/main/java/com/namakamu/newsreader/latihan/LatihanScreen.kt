package com.namakamu.newsreader.latihan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// --- 1. Data Class (Latihan 1) ---
@Serializable
data class Post(val id: Int = 0, val userId: Int, val title: String, val body: String)

// --- 2. Setup Ktor Client ---
val httpClient = HttpClient(Android) {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }
}

// --- 3. Repository (Latihan 1 & 3) ---
class PostRepository(private val client: HttpClient) {
    private val baseUrl = "https://jsonplaceholder.typicode.com/posts"

    suspend fun getPosts(): Result<List<Post>> = try {
        Result.success(client.get(baseUrl).body())
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun createPost(title: String, body: String): Result<Post> = try {
        val newPost: Post = client.post(baseUrl) {
            contentType(ContentType.Application.Json)
            setBody(mapOf("title" to title, "body" to body, "userId" to 1))
        }.body()
        Result.success(newPost)
    } catch (e: Exception) {
        Result.failure(e)
    }
}

// --- 4. UI State (Latihan 2) ---
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

// --- 5. ViewModel (Latihan 2 & 3) ---
class PostViewModel : ViewModel() {
    private val repository = PostRepository(httpClient)
    private val _uiState = MutableStateFlow<UiState<List<Post>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Post>>> = _uiState.asStateFlow()

    init { fetchPosts() }

    fun fetchPosts() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            repository.getPosts().fold(
                onSuccess = { _uiState.value = UiState.Success(it) },
                onFailure = { _uiState.value = UiState.Error(it.message ?: "Error") }
            )
        }
    }

    fun addPost(title: String, body: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.createPost(title, body).onSuccess { newPost ->
                // Update list lokal agar responsif
                if (_uiState.value is UiState.Success) {
                    val currentList = (_uiState.value as UiState.Success<List<Post>>).data
                    _uiState.value = UiState.Success(listOf(newPost) + currentList)
                }
                onSuccess()
            }
        }
    }
}

// --- 6. Layar UI ---
@Composable
fun LatihanAppScreen(viewModel: PostViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val state by viewModel.uiState.collectAsState()
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Form Latihan 3
        OutlinedTextField(value = titleInput, onValueChange = { titleInput = it }, label = { Text("Judul") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = bodyInput, onValueChange = { bodyInput = it }, label = { Text("Isi") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { viewModel.addPost(titleInput, bodyInput) { titleInput = ""; bodyInput = "" } },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) { Text("Kirim Data (POST)") }

        Spacer(modifier = Modifier.height(16.dp))

        // State Management Latihan 2
        when (state) {
            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            is UiState.Error -> {
                Text("Gagal: ${(state as UiState.Error).message}", color = Color.Red)
                Button(onClick = { viewModel.fetchPosts() }) { Text("Coba Lagi") }
            }
            is UiState.Success -> {
                LazyColumn {
                    items((state as UiState.Success).data) { post ->
                        Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(post.title, style = MaterialTheme.typography.titleMedium)
                                Text(post.body, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}