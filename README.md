# Mini Music Player

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![GUI](https://img.shields.io/badge/GUI-Swing-blue)
![Build](https://img.shields.io/badge/Build-Maven-red)
![IDE](https://img.shields.io/badge/IDE-NetBeans-green)

Mini Music Player adalah aplikasi pemutar musik desktop berbasis Java Swing yang dikembangkan sebagai proyek Ujian Akhir Semester (UAS) Praktikum Struktur Data.

Aplikasi ini menerapkan Doubly Linked List, Stack, Queue, Hash Table, dan Quick Sort secara manual dalam pengelolaan playlist, antrian lagu, riwayat pemutaran, pencarian, serta pengurutan data musik. Aplikasi mendukung pemutaran MP3 lokal dan pencarian lagu online melalui Deezer API.

## Fitur Utama

- Manajemen playlist dengan operasi penambahan, penyisipan, dan penghapusan lagu.
- Pemutaran MP3 lokal dan preview musik online.
- Kontrol Play, Stop, Previous, Next, dan Loop Playlist.
- Navigasi dua arah dengan visualisasi pointer `Previous`, `Current`, dan `Next`.
- Antrian lagu berbasis Queue (FIFO) yang diprioritaskan saat tombol Next ditekan.
- Riwayat pemutaran berbasis Stack (LIFO) dengan operasi `pop()` untuk memutar ulang lagu terakhir dalam riwayat.
- Pencarian tepat berdasarkan ID atau judul menggunakan Hash Table.
- Pencegahan duplikasi lagu berdasarkan ID dan filter pencarian parsial.
- Pengurutan playlist berdasarkan judul, artis, atau durasi menggunakan Quick Sort secara ascending maupun descending.
- Antarmuka desktop dengan sidebar navigasi, tabel interaktif, dan panel kontrol pemutaran.

## Implementasi Struktur Data

| Praktikum | Struktur Data / Algoritma | Implementasi | Class |
|---|---|---|---|
| 3 & 4 | Stack berbasis Linked List | Riwayat pemutaran (LIFO) | `HistoryStack.java` |
| 3 & 4 | Queue berbasis Linked List | Antrian pemutaran (FIFO) | `MusicQueue.java` |
| 4 | Doubly Linked List | Playlist dan navigasi Previous/Next | `PlaylistDLL.java`, `SongNode.java` |
| 6 | Quick Sort | Pengurutan playlist | `PlaylistSorter.java` |
| 8 | Hash Table (Separate Chaining) | Pencarian tepat dan deteksi duplikasi | `SongHashTable.java` |

Struktur data inti diimplementasikan secara manual, tanpa menggunakan `java.util.LinkedList`, `java.util.Stack`, `java.util.Queue`, atau `java.util.HashMap` sebagai pengganti implementasi utama. JTable menampilkan hasil traversal struktur data.

### Kompleksitas Operasi

| Operasi | Kompleksitas waktu |
|---|---|
| DLL: `insertFirst`, `insertLast`, navigasi Next/Previous | O(1) |
| DLL: `insertAfter` dan `deleteKey` dengan pencarian ID | O(n) |
| Stack: `push`, `pop`, `peek` | O(1) |
| Queue: `insert`, `remove`, `peekFront` | O(1) |
| Hash Table: pencarian tepat | O(1) rata-rata dengan distribusi hash yang baik dan load factor terkendali; O(n) kasus terburuk |
| Filter pencarian parsial | O(n) terhadap jumlah lagu, dengan biaya pencocokan teks tambahan |
| Quick Sort | O(n log n) rata-rata; O(n²) kasus terburuk |

## Teknologi

| Teknologi | Kegunaan |
|---|---|
| Java (target kompilasi 17) | Bahasa pemrograman |
| Java Swing | Antarmuka desktop |
| Apache NetBeans | IDE pengembangan |
| Apache Maven | Build dan manajemen dependensi |
| FlatLaf | Look and Feel |
| JLayer | Pemutaran audio MP3 |
| Gson | Parsing JSON |
| Deezer API | Pencarian lagu dan preview audio online |

## Screenshot Aplikasi

Screenshot berikut menampilkan kondisi awal dari masing-masing halaman aplikasi.

| Playlist Utama | Antrian Lagu |
| :---: | :---: |
| [![Playlist Utama](screenshots/playlist.png)](screenshots/playlist.png) | [![Antrian Queue](screenshots/queue.png)](screenshots/queue.png) |
| Doubly Linked List, Hash Table, Quick Sort | Queue — FIFO |

| Riwayat Pemutaran | Pencarian Lagu Online |
| :---: | :---: |
| [![Riwayat Stack](screenshots/history.png)](screenshots/history.png) | [![Cari Lagu Online](screenshots/search.png)](screenshots/search.png) |
| Stack — LIFO | Deezer API |

Klik gambar untuk melihat screenshot dalam ukuran penuh.

## Struktur Proyek

```text
MiniMusicPlayer/
├── pom.xml
├── README.md
├── .gitignore
├── screenshots/
│   ├── playlist.png
│   ├── queue.png
│   ├── history.png
│   └── search.png
└── src/
    └── main/
        ├── java/
        │   └── com/musicplayer/
        │       ├── App.java
        │       ├── model/
        │       │   └── Song.java
        │       ├── datastructure/
        │       │   ├── SongNode.java
        │       │   ├── PlaylistDLL.java
        │       │   ├── MusicQueue.java
        │       │   ├── HistoryStack.java
        │       │   ├── SongHashTable.java
        │       │   └── PlaylistSorter.java
        │       ├── service/
        │       │   ├── MusicApiClient.java
        │       │   ├── AudioPlayerService.java
        │       │   └── LocalFallbackLoader.java
        │       ├── controller/
        │       │   ├── MusicPlayerController.java
        │       │   └── PlayerStateListener.java
        │       └── ui/
        │           ├── MainFrame.java
        │           ├── PlaylistPanel.java
        │           ├── QueuePanel.java
        │           ├── HistoryPanel.java
        │           ├── SearchPanel.java
        │           └── PlayerBarPanel.java
        └── resources/  # Opsional: audio demo lokal
```

## Cara Menjalankan

### Persyaratan

- JDK 17 atau lebih tinggi.
- Apache NetBeans dengan dukungan Maven.
- Koneksi internet untuk mengunduh dependensi pada build pertama dan menggunakan pencarian musik online.

### Instalasi melalui NetBeans

1. Clone repository menggunakan Git:

   ```bash
   git clone https://github.com/FarisHazza/MiniMusicPlayer.git
   ```

   Alternatif: pilih **Code > Download ZIP** pada halaman repository, kemudian ekstrak file ZIP.
2. Buka Apache NetBeans.
3. Pilih **File > Open Project**, lalu pilih folder `MiniMusicPlayer` yang berisi `pom.xml`.
4. Klik kanan proyek dan pilih **Clean and Build**.
5. Jalankan proyek melalui **Run Project (F6)**. Jika diminta memilih main class, gunakan `com.musicplayer.App`.

### Panduan Penggunaan

1. Pada menu Playlist Utama, klik **+ Tambah MP3 Lokal** untuk memilih file MP3 dari komputer. Alternatifnya, cari lagu melalui menu Cari Lagu Online dan tambahkan hasil pencarian ke playlist.
2. Pilih lagu pada tabel dan klik **Putar Dipilih**.
3. Gunakan Previous dan Next untuk berpindah lagu.
4. Tambahkan lagu ke Queue untuk menguji urutan FIFO.
5. Pindah lagu lalu buka Riwayat Stack untuk melihat riwayat dan menguji operasi pop.
6. Gunakan Hash Search untuk pencarian tepat berdasarkan ID atau judul, Filter Tabel untuk pencarian parsial, dan Quick Sort untuk mengurutkan playlist.

## Catatan Pemutaran Audio

- Mode online menggunakan Deezer API dengan preview audio 30 detik, sesuai implementasi aplikasi. Durasi asli lagu yang tampil pada hasil pencarian tidak sama dengan durasi preview.
- Pemutaran penuh dapat dilakukan menggunakan file MP3 lokal.
- Fitur online bergantung pada koneksi internet dan ketersediaan layanan API.
- File audio pribadi atau berhak cipta tidak perlu disertakan dalam repository. Playlist dapat kosong ketika aplikasi pertama kali dijalankan tanpa audio demo lokal.

## Pengembang

| Nama | NIM |
|---|---|
| Muhammad Rizky Rafiansyah Sulistyo | 250605110009 |
| Faris Hazza | 250605110193 |
| Ryu Firman Wahyuaji | 250605110110 |

## Informasi Akademik

| Keterangan | Informasi |
|---|---|
| Program Studi | Teknik Informatika |
| Mata Kuliah | Praktikum Struktur Data |
| Jenis Proyek | Ujian Akhir Semester (UAS) |
| Judul Proyek | Mini Music Player |

## Tujuan Pengembangan

Proyek ini bertujuan menerapkan konsep struktur data dan algoritma pada aplikasi desktop yang fungsional dan interaktif, sekaligus memperlihatkan hubungan antara operasi struktur data dan perilaku aplikasi dalam penggunaan nyata.

---

Dikembangkan untuk UAS Praktikum Struktur Data.
