# 🎵 Mini Music Player

Mini Music Player merupakan aplikasi pemutar musik desktop
berbasis Java Swing yang dikembangkan sebagai proyek Ujian
Akhir Semester (UAS) Praktikum Struktur Data.

Aplikasi ini mengimplementasikan berbagai struktur data
dan algoritma secara manual dalam sebuah sistem pemutar
musik interaktif.

## 📌 Fitur Utama

- Manajemen playlist musik
- Pemutaran audio MP3
- Pencarian lagu melalui API
- Penambahan file MP3 lokal
- Navigasi Next dan Previous
- Play dan Stop
- Antrian pemutaran musik (FIFO)
- Riwayat pemutaran musik (LIFO)
- Pencarian cepat menggunakan Hash Table
- Pencegahan duplikasi lagu
- Pengurutan playlist menggunakan Quick Sort
- Antarmuka desktop modern menggunakan FlatLaf

## 🧠 Implementasi Struktur Data

| Praktikum | Struktur Data | Implementasi |
|---|---|---|
| 3 | Stack | Riwayat pemutaran lagu |
| 3 | Queue | Antrian pemutaran lagu |
| 4 | Doubly Linked List | Manajemen playlist |
| 4 | Linked List | Implementasi Stack dan Queue |
| 6 | Quick Sort | Pengurutan playlist |
| 8 | Hash Table | Pencarian dan deteksi duplikasi |

Struktur data inti diimplementasikan secara manual tanpa
menggunakan LinkedList, Stack, Queue, atau HashMap bawaan
Java sebagai pengganti implementasi utama.

## 🛠️ Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Java | Bahasa pemrograman |
| Java Swing | Graphical User Interface |
| Apache NetBeans | Integrated Development Environment |
| Apache Maven | Dependency dan build management |
| FlatLaf | Modern Look and Feel |
| JLayer | Pemutaran audio MP3 |
| Gson | JSON parsing |
| Deezer API | Pencarian musik online |

## 📂 Struktur Proyek

```text
MiniMusicPlayer/
├── pom.xml
├── README.md
├── .gitignore
├── screenshots/
└── src/
    └── main/
        ├── java/
        │   └── com/musicplayer/
        │       ├── App.java
        │       ├── model/
        │       ├── datastructure/
        │       ├── service/
        │       ├── controller/
        │       └── ui/
        └── resources/
            └── audio/
```

## 🖼️ Screenshots

### Playlist

![Playlist](screenshots/playlist.png)

### Queue

![Queue](screenshots/queue.png)

### History

![History](screenshots/history.png)

### Music Search

![Music Search](screenshots/search.png)

## 🚀 Cara Menjalankan Aplikasi

### Requirements

- JDK 17 atau lebih tinggi
- Apache NetBeans
- Apache Maven
- Koneksi internet untuk mengunduh dependensi
  dan menggunakan fitur pencarian online

### Installation

1. Download atau clone repository ini.
2. Buka Apache NetBeans.
3. Pilih File > Open Project.
4. Pilih folder MiniMusicPlayer.
5. Jalankan Clean and Build.
6. Jalankan proyek melalui Run Project (F6).

Main class:

```text
com.musicplayer.App
```

## 🎧 Catatan Pemutaran Audio

Pemutaran musik online bergantung pada ketersediaan
layanan API dan batasan durasi audio yang disediakan.

File MP3 lokal dapat ditambahkan melalui menu aplikasi.

File audio berhak cipta tidak disertakan dalam repository.

## 👥 Pengembang

| Nama | NIM |
|---|---|
| Nama Anggota 1 | NIM |
| Nama Anggota 2 | NIM |
| Nama Anggota 3 | NIM |

## 🎓 Informasi Akademik

- Mata Kuliah: Praktikum Struktur Data
- Program Studi: Teknik Informatika
- Jenis Proyek: Ujian Akhir Semester
- Judul: Mini Music Player

## 📚 Tujuan Pengembangan

Proyek ini dikembangkan untuk menerapkan konsep struktur
data dan algoritma dalam aplikasi desktop yang fungsional,
interaktif, serta relevan dengan kebutuhan pengguna.

---

Developed for Data Structure Practicum.