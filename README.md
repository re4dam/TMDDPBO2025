# Catch The Mouse! — TMDDPBO2025

![Java](https://img.shields.io/badge/Java-JDK%2022%E2%80%9324%20(est.)-ED8B00?logo=openjdk&logoColor=white)
![GUI](https://img.shields.io/badge/GUI-Java%20Swing%20%2F%20AWT-007396)
![Database](https://img.shields.io/badge/Database-MySQL%20(JDBC)-4479A1?logo=mysql&logoColor=white)
![Status](https://img.shields.io/badge/Status-Academic%20Archive-6c757d)

**Catch The Mouse!** adalah game desktop 2D berbasis Java Swing dengan mekanik menangkap target menggunakan laso, timer sesi 30 detik, musik latar *looping*, dan *leaderboard* persisten berbasis MySQL.

Repositori ini merupakan arsip **Tugas Masa Depan (TMD)** mata kuliah **Desain dan Pemrograman Berorientasi Objek (DPBO)** kelas C2 (Juni 2025) yang dipertahankan dalam kondisi *as-is* sebagaimana pada commit awal hingga akhir (9–20 Juni 2025, 10 commit).

---

## Preview / Demo

[![Tonton video presentasi Catch The Mouse! di YouTube](https://img.youtube.com/vi/F0UpR2uxtVI/hqdefault.jpg)](https://www.youtube.com/watch?v=F0UpR2uxtVI)

Video presentasi & demo permainan: [https://www.youtube.com/watch?v=F0UpR2uxtVI](https://www.youtube.com/watch?v=F0UpR2uxtVI)

---

## Fitur Utama & Mekanik Permainan

### Alur Bermain
1. Pemain masuk ke layar **Menu** yang menampilkan input `Username` dan tabel *leaderboard* (`Username`, `Score`, `Count`) yang diurutkan menurun berdasarkan skor.
2. Saat menekan tombol **Play** dengan username yang valid, username diperiksa/didaftarkan ke database MySQL lalu tampilan berpindah ke layar **Game** melalui `CardLayout`.
3. Pemain memiliki waktu awal **30 detik** (`GAME_DURATION = 30000` ms) untuk menggerakkan karakter kucing dan melempar laso guna menangkap objek yang melintas dari sisi kiri maupun kanan layar.
4. Ketika waktu habis (atau pemain menekan `SPACE`), skor dan jumlah tangkapan **diakumulasikan** ke catatan pemain di database secara asinkron (`SwingWorker`), lalu dialog ringkasan ditampilkan sebelum kembali ke Menu.

### Kontrol

| Input | Aksi |
| --- | --- |
| `↑` `↓` `←` `→` | Menggerakkan karakter kucing (`PlayerCharacter`, kecepatan 5 px/frame) |
| Klik kiri mouse | Melempar laso (`Lasso`) menuju koordinat kursor (panjang maks. 300 px) |
| `SPACE` | Mengakhiri sesi permainan lebih cepat |

### Entitas Target (`SkillBall.BallType`)

Setiap frame (~60 FPS via `javax.swing.Timer(16, this)`), terdapat peluang **4%** munculnya objek baru dari tepi kiri atau kanan layar dengan kecepatan horizontal acak `±1` sampai `±3` px/frame:

| Tipe | Asset | Peluang Spawn | Ukuran | Efek Saat Tertangkap |
| --- | --- | --- | --- | --- |
| `NORMAL_IDLE` | `mouse_idle-1.png` | 40% | `60×60` px | Skor acak `+25` s.d. `+50`, `count +1` |
| `PENALTY` | `dynamite.png` | 30% | `50×50` px | Skor `-50` (min. `0`), `count -1` (min. `0`) |
| `TIME_BONUS` | `susu.png` | 20% | `50×50` px | Tambah waktu `+10` detik |
| `NORMAL_RUN` | `mouse_run-1.png` | 10% | `60×60` px | Skor acak `+51` s.d. `+100`, `count +1` |

### HUD & Audio
- HUD di sudut kanan atas menampilkan `Score`, `Count`, dan `Time` (berubah menjadi merah ketika sisa waktu `<= 5` detik).
- Musik latar `BattyMcFaddin.wav` diputar terus-menerus menggunakan `javax.sound.sampled.Clip`.

---

## Arsitektur & Desain

Aplikasi menggunakan pendekatan **MVVM (Model–View–ViewModel)** dengan pemisahan package `model`, `viewmodel`, dan `view`. Pembuatan GUI dijalankan pada *Event Dispatch Thread* (`SwingUtilities.invokeLater`), sedangkan penyimpanan akhir sesi ke database dijalankan melalui `SwingWorker`.

### Diagram Alur Arsitektur

```mermaid
flowchart LR
    Main["Main.java (EDT)"] --> View["GameView (view)"]
    View -->|"CardLayout: Menu & Game"| VM["GameViewModel (viewmodel)"]
    View -->|"SwingWorker (end game)"| VM
    VM --> Player["PlayerCharacter (model)"]
    VM --> Lasso["Lasso (model)"]
    VM --> Ball["SkillBall (model)"]
    VM --> DB["DB Wrapper (model)"]
    DB <-->|"JDBC"| MySQL[("MySQL: tmd_db.thasil")]
```

### Diagram Kelas Inti

```mermaid
classDiagram
    class GameObject {
        <<abstract>>
        #int x
        #int y
        #int width
        #int height
        +draw(Graphics g)*
        +getBounds() Rectangle
    }
    class PlayerCharacter {
        -int velX
        -int velY
        -int speed
        -BufferedImage playerImage
        +update(int gameWidth, int gameHeight)
        +draw(Graphics g)
    }
    class SkillBall {
        -BallType type
        -int score
        -int velX
        -BufferedImage ballImage
        -String displayText
        +update()
        +draw(Graphics g)
    }
    class Lasso {
        -Point start
        -Point end
        -boolean isThrown
        -boolean isRetracting
        -SkillBall caughtBall
        -int maxLength
        -int speed
        +throwLasso(int targetX, int targetY)
        +update()
        +draw(Graphics g)
    }
    class DB {
        -String ConAddress
        -Connection conn
        -Statement stmt
        -ResultSet rs
        +createQuery(String Query)
        +createUpdate(String Query)
        +getResult() ResultSet
        +closeResult()
        +closeConnection()
    }
    class GameViewModel {
        -DB db
        -DefaultTableModel tableModel
        -PlayerCharacter player
        -List~SkillBall~ balls
        -Lasso lasso
        +updateGame()
        +processPlayer(String username)
        +loadPlayers()
        +handleGameEnd()
    }
    class GameView {
        -GameViewModel viewModel
        -CardLayout cardLayout
        -GamePanel gamePanel
        -Clip backgroundMusicClip
    }

    GameObject <|-- PlayerCharacter
    GameObject <|-- SkillBall
    GameView --> GameViewModel
    GameViewModel --> PlayerCharacter
    GameViewModel --> SkillBall
    GameViewModel --> Lasso
    GameViewModel --> DB
    Lasso o-- SkillBall : caughtBall
```

### Ringkasan Tanggung Jawab Package
- `Main.java` — *Entry point* yang menginisialisasi `GameView` di EDT.
- `model/` —
  - `GameObject.java` — *Abstract base class* dengan posisi, dimensi, *bounding box* (`Rectangle`), dan kontrak `draw(Graphics)`.
  - `PlayerCharacter.java` — Subclass `GameObject` (`150×150` px) dengan *screen clamping* dan *fallback* bentuk oval jika gambar gagal dimuat.
  - `SkillBall.java` — Subclass `GameObject` dengan `enum BallType`, *horizontal flip* sprite berdasarkan arah gerak (`velX`), dan teks overlay skor/bonus.
  - `Lasso.java` — Mengelola *state machine* laso (*idle* → *thrown* → *retracting*) berbasis trigonometri (`Math.atan2`, `cos`, `sin`) dan menarik bola tertangkap.
  - `DB.java` — Wrapper koneksi dan eksekusi kueri JDBC MySQL.
- `viewmodel/` —
  - `GameViewModel.java` — Logika *spawn*, *update* posisi, deteksi kolisi *bounding box*, pengelolaan timer, `DefaultTableModel` (*read-only*), serta operasi CRUD ke database.
- `view/` —
  - `GameView.java` — `JFrame` (`800×600`) berisi panel Menu (`ImagePanel`), panel permainan (`GamePanel`), handler keyboard/mouse, HUD, pemutar audio, dan `SwingWorker` untuk akhir sesi.

### Struktur Direktori

```text
TMDDPBO2025/
├── Main.java
├── model/
│   ├── DB.java
│   ├── GameObject.java
│   ├── Lasso.java
│   ├── PlayerCharacter.java
│   └── SkillBall.java
├── viewmodel/
│   └── GameViewModel.java
├── view/
│   └── GameView.java
├── lib/
│   └── mysql-connector-j-9.2.0.jar
├── assets/
│   ├── audio/
│   │   └── BattyMcFaddin.wav
│   ├── background/
│   │   ├── Design-Background.png
│   │   └── menu-2.png
│   └── character/
│       ├── cat_player.png
│       ├── dynamite.png
│       ├── mouse_idle-1.png
│       ├── mouse_run-1.png
│       ├── susu.png
│       ├── mouse_idle-1.png(1).png   # tidak dipakai
│       └── mouse_run-1.png(1).png    # tidak dipakai
└── .gitignore
```

---

## Tech Stack & Prasyarat

- **Bahasa**: Java SE (tanpa *build tool* seperti Maven/Gradle). Versi pasti JDK saat pengembangan pertengahan 2025 tidak tercatat (perkiraan era **JDK 22–24**); kode menggunakan API standar Java SE dan pustaka JDBC yang kompatibel dengan JDK modern.
- **GUI & Rendering**: Java Swing (`JFrame`, `JPanel`, `CardLayout`, `JTable`, `Timer`, `SwingWorker`) & Java AWT (`Graphics2D`, `BufferedImage`, `ImageIO`).
- **Audio**: Java Sound API (`javax.sound.sampled`).
- **Database**: MySQL Server + driver JDBC `lib/mysql-connector-j-9.2.0.jar` (sudah disertakan di repositori).

---

## Setup Database & Cara Menjalankan

### 1. Rekonstruksi Skema Database MySQL

> **Catatan:** Repositori ini tidak menyertakan file `.sql` asli. Skema di bawah ini **direkonstruksi langsung** dari kueri yang terdapat pada `viewmodel/GameViewModel.java` (`tmd_db` dan tabel `thasil`). Tipe panjang kolom seperti `VARCHAR(100)` dan `PRIMARY KEY` merupakan definisi minimal yang kompatibel dengan kode.

```sql
CREATE DATABASE IF NOT EXISTS tmd_db;
USE tmd_db;

CREATE TABLE IF NOT EXISTS thasil (
    username VARCHAR(100) PRIMARY KEY,
    skor INT NOT NULL DEFAULT 0,
    count INT NOT NULL DEFAULT 0
);
```

### 2. Konfigurasi Koneksi (Opsional)

Koneksi default di `model/DB.java`:

```java
private String ConAddress = "jdbc:mysql://localhost:3306/tmd_db?user=root&password=";
```

Jika MySQL lokal Anda menggunakan port, *user*, atau *password* berbeda, sesuaikan baris tersebut sebelum kompilasi.

### 3. Kompilasi & Eksekusi

Jalankan dari direktori root repositori. Direktori root **wajib** masuk ke *classpath* (`.`) agar pemuatan aset melalui `getClass().getResource("/assets/...")` dapat ditemukan saat runtime.

**Linux / macOS:**
```bash
javac -cp .:lib/mysql-connector-j-9.2.0.jar Main.java model/*.java view/*.java viewmodel/*.java
java -cp .:lib/mysql-connector-j-9.2.0.jar Main
```

**Windows (CMD / PowerShell):**
```powershell
javac -cp ".;lib/mysql-connector-j-9.2.0.jar" Main.java model/*.java view/*.java viewmodel/*.java
java -cp ".;lib/mysql-connector-j-9.2.0.jar" Main
```

---

## Keterbatasan yang Diketahui (Snapshot *As-Is*)

Bagian ini mendokumentasikan kondisi repositori **apa adanya** sejak commit pertama hingga terakhir (9–20 Juni 2025) tanpa perubahan kode pasca-pengumpulan:

- **Keamanan & Konfigurasi DB**: Kueri SQL pada `viewmodel/GameViewModel.java` menggunakan konkatenasi string (belum memakai `PreparedStatement`, sehingga rentan terhadap *SQL Injection* atau error saat username mengandung tanda kutip). Kredensial database (`root`, password kosong) ditanam (*hardcoded*) di `model/DB.java`.
- **Driver JDBC & Redundansi Kueri**: `model/DB.java` masih memanggil `Class.forName("com.mysql.jdbc.Driver").newInstance()` yang berstatus *deprecated* pada JDBC/JDK modern (kelas driver baru adalah `com.mysql.cj.jdbc.Driver`). Selain itu, `createQuery()` memanggil `stmt.executeQuery(Query)` lalu langsung diikuti `stmt.execute(Query)` sehingga kueri `SELECT` dijalankan dua kali.
- **Threading & Penanganan Error**: Penyimpanan akhir game (`handleGameEnd()`) sudah dijalankan di *background thread* via `SwingWorker`, tetapi `loadPlayers()` saat *startup* dan `processPlayer()` saat klik tombol `Play` masih berjalan sinkron di EDT. Jika MySQL tidak aktif, field `db` bernilai `null` dan kegagalan hanya dicetak ke konsol (`printStackTrace()`) tanpa pemberitahuan di UI.
- **Lifecycle & Resource Cleanup**: Menutup jendela melalui tombol `X` (`JFrame.EXIT_ON_CLOSE`) langsung mengakhiri proses JVM tanpa memanggil `stopBackgroundMusic()` dan `db.closeConnection()` (pembersihan tersebut hanya dipanggil melalui tombol `Quit`). Pemanggilan `getResource()` yang mengembalikan `null` pada pemuatan gambar juga belum ditangani sebelum diteruskan ke `ImageIO.read(...)`.
- **Coupling & Edge Case**: Lapisan `model` (`GameObject`, `PlayerCharacter`, `SkillBall`, `Lasso`) masih bergantung pada `java.awt.Graphics` untuk metode `draw()`, dan `GameViewModel` mengimpor `javax.swing.table.DefaultTableModel`. Mekanisme `TIME_BONUS` (`gameStartTime += 10000`) belum memiliki batas atas (*cap*), sehingga sisa waktu dapat melebihi durasi awal 30 detik.
- **Kelengkapan & Aset Repositori**: Tidak terdapat file migrasi `.sql`, *build tool*, maupun *automated test*. Repositori menyimpan jar JDBC (`~2,6 MB`) secara langsung (baris `*.jar` di `.gitignore` dikomentari), file audio WAV tanpa kompresi (`~35,4 MB`), serta dua file aset duplikat yang tidak dirujuk kode (`mouse_idle-1.png(1).png` dan `mouse_run-1.png(1).png`).

---

## Kredit, Atribusi Aset & Lisensi

- **Pengembang**: Zaki Adam (`re4dam`) — NIM 2304934, DPBO C2 (2025).
- **Audio Latar** (`assets/audio/BattyMcFaddin.wav`) — *royalty-free* dengan kewajiban atribusi:
  > *"Batty McFaddin" Kevin MacLeod (incompetech.com)*  
  > *Licensed under Creative Commons: By Attribution 4.0 License*  
  > *http://creativecommons.org/licenses/by/4.0/*
- **Aset Visual** (`assets/background/`, `assets/character/`): Sprite dan gambar latar digunakan sebagai bagian dari tugas akademik; hak cipta aset pihak ketiga tetap berada pada pemilik aslinya masing-masing.

### Status Lisensi Repositori

Repositori ini disediakan semata-mata sebagai **arsip proyek akademik (*no license specified*)** untuk keperluan dokumentasi dan portofolio. Proyek ini tidak berada dalam pengembangan aktif dan belum dirilis sebagai proyek *open source*. Pengecualian berlaku untuk aset pihak ketiga yang tunduk pada lisensi masing-masing (seperti atribusi audio Kevin MacLeod di atas).
