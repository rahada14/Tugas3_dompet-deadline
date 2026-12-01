# Dompet Deadline

Aplikasi desktop berbasis Java Swing untuk membantu mahasiswa mengelola keuangan bulanan sekaligus memantau tenggat waktu (*deadline*) tugas kuliah beserta estimasi biaya penyelesaiannya dalam satu antarmuka terpadu dengan tema **Royal Maroon & Champagne Gold**.

---

## Masalah yang Diselesaikan

Mahasiswa sering mengalami kesulitan menyeimbangkan pengeluaran harian dengan biaya tak terduga yang muncul dari tugas kuliah (seperti cetak laporan, pembelian alat/bahan praktikum, hingga kuota internet), serta kerap melewatkan tenggat pengumpulan tugas karena pencatatan keuangan dan jadwal tugas dilakukan secara terpisah. **Dompet Deadline** menyatukan pencatatan transaksi keuangan, batas anggaran bulanan, dan daftar tugas kuliah yang terhubung langsung dengan biaya tiap tugas.

---

## Tangkapan Layar & Demo Aplikasi

### Demo Interaksi Aplikasi

https://github.com/user-attachments/assets/20f8fe2d-77b1-482e-8aa5-ccbd072cca06


### Tangkapan Layar Antarmuka
| Dashboard (Light Mode) | Dashboard (Dark Mode) |
| :---: | :---: |
| ![Dashboard Light](docs/dashboard-light.png) | ![Dashboard Dark](docs/dashboard-dark.png) |

| Manajemen Transaksi & Filter | Manajemen Tugas Kuliah |
| :---: | :---: |
| ![Manajemen Transaksi](docs/transaksi.png) | ![Manajemen Tugas](docs/tugas-kuliah.png) |

---

## Daftar Fitur

### Fitur Utama
- **Manajemen Transaksi Keuangan (CRUD):** Mencatat pemasukan dan pengeluaran lengkap dengan tanggal, nominal, kategori, dan catatan.
- **Manajemen Tugas & Tenggat Kuliah (CRUD):** Mengelola daftar tugas berdasarkan mata kuliah, waktu tenggat (*deadline*), dan status penyelesaian.
- **Penautan Biaya ke Tugas:** Menghubungkan transaksi pengeluaran tertentu langsung ke tugas kuliah terkait untuk menghitung total biaya per tugas.
- **Dashboard & Ringkasan Otomatis:** Menampilkan kartu indikator utama (sisa uang bulan berjalan, pemasukan, pengeluaran, jumlah tugas aktif, dan total biaya tugas aktif) serta 3 tenggat waktu terdekat.
- **Grafik Pengeluaran per Kategori:** Visualisasi diagram batang distribusi pengeluaran bulanan per kategori.
- **Pengingat Tenggat Otomatis:** Pop-up pengingat otomatis saat aplikasi dijalankan untuk tugas yang tenggatnya mendekati batas waktu.
- **Penyimpanan Lokal SQLite:** Data tersimpan secara persisten menggunakan database lokal SQLite dengan arsitektur berlapis (`model`, `repository`, `service`, `view`).

### Fitur Tambahan (Bonus)
- **Kemasan Proyek Maven:** Konfigurasi build dan manajemen dependensi terstandar melalui `pom.xml`.
- **Tema Modern FlatLaf (Light & Dark Mode):** Pergantian tema terang dan gelap secara instan dengan palet kustom *Royal Maroon* (`#881337`) dan *Champagne Gold* (`#B45309`).
- **Impor & Ekspor CSV:** Mendukung impor massal transaksi dari file CSV (tersedia contoh pada `contoh_import_transaksi.csv`) serta ekspor laporan ke CSV.
- **Pencarian & Filter Real-Time:** Penyaringan transaksi dan tugas secara langsung berdasarkan kata kunci, kategori, atau status.
- **Monitoring Anggaran Bulanan:** Penetapan batas anggaran per kategori pengeluaran dengan peringatan otomatis ketika pemakaian mencapai >= 80% (Hampir Habis) maupun >= 100% (Melebihi Batas).

---

## Cara Menjalankan

### Prasyarat
- **Java Development Kit (JDK) 21** atau versi lebih baru.
- **Apache Maven** (opsional, jika ingin melakukan build ulang dari kode sumber).

### Opsi 1: Menjalankan File JAR Rilis (Paling Cepat)
1. Unduh file **`dompet-deadline-1.0.0.jar`** pada halaman [**Releases**](../../releases) di repositori ini.
2. Jalankan melalui terminal / Command Prompt:
   ```bash
   java -jar dompet-deadline-1.0.0.jar
   ```

### Opsi 2: Menjalankan dari Kode Sumber (Maven)
1. Clone repositori ini:
   ```bash
   git clone [https://github.com/rahada14/Tugas3_dompet-deadline.git](https://github.com/rahada14/Tugas3_dompet-deadline.git)
   cd Tugas3_dompet-deadline
   ```
2. Kompilasi dan jalankan proyek:
   ```bash
   mvn clean compile exec:java -Dexec.mainClass="com.dompetdeadline.Main"
   ```

---

## Pengujian Unit (*Unit Testing*)

Pengujian logika bisnis (perhitungan sisa uang bulanan, distribusi pengeluaran per kategori, peringatan anggaran, total biaya tugas aktif, dan urutan tenggat terdekat) diuji menggunakan **JUnit 5**:
```bash
mvn test
```

---

## Struktur Proyek

```text
tugas3-dompet-deadline/
├── docs/                                         # Tangkapan layar & GIF demo untuk README
├── src/
│   ├── main/
│   │   └── java/com/dompetdeadline/
│   │       ├── model/                            # Entitas data (Kategori, Transaksi, Tugas)
│   │       ├── repository/                       # Akses database SQLite & skema tabel
│   │       ├── service/                          # Logika bisnis, CSV, & pengingat tenggat
│   │       ├── view/                             # Antarmuka Java Swing, grafik, & tema UI
│   │       └── Main.java                         # Titik masuk utama aplikasi
│   └── test/
│       └── java/com/dompetdeadline/service/
│           └── DompetDeadlineServiceTest.java    # Unit test JUnit 5
├── .gitignore                                    # Pengecualian folder build & database lokal
├── build-jpackage.bat                            # Skrip otomasi pemaketan jpackage
├── contoh_import_transaksi.csv                   # Contoh format file untuk fitur Impor CSV
├── LICENSE                                       # Lisensi proyek
├── pom.xml                                       # Konfigurasi proyek & dependensi Maven
└── README.md                                     # Dokumentasi proyek
```

---

## Lisensi

Proyek ini didistribusikan di bawah lisensi yang tercantum pada berkas [LICENSE](LICENSE).
