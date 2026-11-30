# Dompet Deadline

Nama: Muhammad Khishal Ardana  
NPM: 250810701100070

Dompet Deadline adalah aplikasi desktop Java untuk mencatat pemasukan dan
pengeluaran sekaligus mengelola tugas kuliah. Aplikasi ini membantu mahasiswa
memantau sisa uang bulanan dan menghubungkan pengeluaran dengan tugas terkait,
misalnya biaya cetak laporan atau pembelian bahan tugas.

## Screenshot

![Dashboard Dompet Deadline](docs/images/dashboard.png)


## Fitur

- Mencatat, mengubah, dan menghapus transaksi pemasukan maupun pengeluaran.
- Menyimpan tanggal, jumlah dalam rupiah, kategori, catatan, serta tugas terkait
  yang bersifat opsional.
- Menampilkan transaksi pada tabel yang dapat diurutkan.
- Menambahkan, mengubah, menghapus, dan menandai tugas sebagai selesai.
- Mengatur tugas dengan judul, mata kuliah, tenggat, dan prioritas.
- Menampilkan ringkasan saldo bulan berjalan, total pengeluaran, dan biaya
  pengeluaran yang terkait dengan tugas aktif.
- Menyimpan data secara permanen di SQLite pada folder pengguna.
- Menyediakan kategori awal pemasukan dan pengeluaran secara otomatis.
- Menyaring transaksi dan tugas dengan pencarian teks.
- Mengekspor seluruh data transaksi ke berkas CSV.
- Menambah, mengubah, dan menghapus kategori langsung dari aplikasi.
- Memilih periode ringkasan keuangan bulanan.
- Menampilkan grafik pengeluaran per kategori pada bulan dipilih.
- Menampilkan tiga tenggat terdekat pada dashboard beserta pengingat saat aplikasi dibuka.
- Menampilkan total biaya transaksi pada setiap baris tugas.
- Membuat backup dan restore database SQLite.
- Menyediakan tema terang dan gelap.

## Teknologi

- Java (disarankan JDK 17 atau lebih baru)
- Java Swing
- JDBC
- SQLite
- SQLite JDBC driver di `lib/sqlite-jdbc.jar`

## Cara Menjalankan

Pastikan JDK sudah terpasang dan perintah `java` serta `javac` tersedia di
PowerShell. Dari direktori utama proyek, kompilasi seluruh berkas Java:

```powershell
javac -cp "lib\sqlite-jdbc.jar" -d out (Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
```

Kemudian jalankan aplikasi:

```powershell
java -cp "out;lib\sqlite-jdbc.jar" Main
```

Database dibuat otomatis di folder pengguna:

```text
<folder-pengguna>/DompetDeadline/dompet_deadline.db
```

## Struktur Proyek

```text
dompet-deadline/
├── lib/
│   └── sqlite-jdbc.jar
├── src/
│   ├── database/
│   │   └── Database.java
│   ├── model/
│   │   ├── Kategori.java
│   │   ├── Transaksi.java
│   │   └── Tugas.java
│   ├── repository/
│   │   ├── DatabaseInitializer.java
│   │   ├── KategoriRepository.java
│   │   ├── TransaksiRepository.java
│   │   └── TugasRepository.java
│   ├── view/
│   │   ├── Dashboard.java
│   │   ├── TambahTransaksiDialog.java
│   │   ├── TambahTugasDialog.java
│   │   ├── TransaksiPanel.java
│   │   ├── TugasPanel.java
│   │   └── UbahTugasDialog.java
│   ├── Main.java
│   └── TestRepository.java
├── LICENSE
└── README.md
```

## Lisensi

Lihat berkas [LICENSE](LICENSE).
