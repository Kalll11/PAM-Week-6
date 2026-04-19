package com.namakamu.newsreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface

// Import file Latihan dan Tugas Anda
import com.namakamu.newsreader.tugas.NewsAppNavigation
import com.namakamu.newsreader.latihan.LatihanAppScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    // ==========================================
                    // UNTUK MENJALANKAN TUGAS PRAKTIKUM:
                    // ==========================================
                    NewsAppNavigation()

                    // ==========================================
                    // UNTUK MENJALANKAN LATIHAN 1, 2, & 3:
                    // (Hapus tanda komentar // di bawah ini, dan
                    // beri komentar pada NewsAppNavigation di atas)
                    // ==========================================
                    // LatihanAppScreen()
                }
            }
        }
    }
}