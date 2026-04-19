# Tugas Praktikum Modul 6 - News Reader App

Aplikasi **News Reader** ini dikembangkan menggunakan Jetpack Compose dengan mengimplementasikan pengambilan data dari internet (Networking). Aplikasi ini mendemonstrasikan penggunaan **Ktor Client**, **REST API**, pengelolaan *UI States* (Loading, Success, Error), serta arsitektur *Repository Pattern*.

## 🌐 API yang Digunakan
- **Teks Artikel:** [JSONPlaceholder API](https://jsonplaceholder.typicode.com/posts) (REST API Publik untuk *dummy text*).
- **Gambar Thumbnail & Detail:** Menggunakan integrasi URL dari Unsplash dan Picsum Photos.

## ✨ Fitur Utama
1. **Fetch Data:** Mengambil berita dari API publik menggunakan Ktor dan `Kotlinx Serialization`.
2. **List Artikel:** Menampilkan daftar artikel (LazyColumn) lengkap dengan judul, deskripsi, dan gambar (menggunakan library `Coil`).
3. **Detail Screen:** Navigasi antar layar untuk menampilkan versi penuh dari berita dan gambar saat item diklik.
4. **Pull-to-Refresh:** Pengguna dapat menarik layar ke bawah (`PullToRefreshBox`) untuk memuat ulang data berita.
5. **UI States Management:** Menangani 3 kondisi utama dengan rapi tanpa membuat aplikasi *crash*:
   - **Loading:** Menampilkan indikator berputar saat data sedang diunduh.
   - **Success:** Menampilkan daftar berita saat data berhasil diambil.
   - **Error:** Menampilkan pesan gagal dan tombol "Coba Lagi" saat tidak ada koneksi internet.
6. **Repository Pattern:** Memisahkan logika pemanggilan API (`PostRepository`) dari *ViewModel* dan *UI*.

---

## 📸 Screenshot UI States

Berikut adalah tangkapan layar yang menunjukkan bagaimana aplikasi merespons dalam berbagai kondisi jaringan:

| 1. State Loading | 2. State Success | 3. State Error |
| :---: | :---: | :---: |
| <img width="535" height="857" alt="image" src="https://github.com/user-attachments/assets/d45c2908-f522-4218-9416-7212201a06e8" />| <img width="429" height="763" alt="image" src="https://github.com/user-attachments/assets/248d9d52-89b4-48c8-9da7-42c1bfa3abb1" />| <img width="434" height="767" alt="image" src="https://github.com/user-attachments/assets/d38e5a74-d342-400a-b8f9-78850d9a5245" />|

*(Catatan: Anda dapat melihat tampilan Layar Detail Berita pada tautan video demo di bawah)*

---

## 🎥 Video Demo (30 Detik)

[**▶️ Tonton Video Demo Navigasi dan States di sini**] 

https://github.com/user-attachments/assets/9fff42dc-f300-4598-ab67-ac0ec14b794d

