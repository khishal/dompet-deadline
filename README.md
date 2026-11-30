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

### Fitur yang belum tersedia

Beberapa fitur yang tercantum di panduan tugas masih perlu dikembangkan:

- Menambah, mengubah, dan menghapus kategori dari aplikasi.
- Menampilkan tiga tenggat terdekat pada dashboard.
- Menampilkan grafik pengeluaran per kategori.
- Memberikan pengingat tenggat melalui System Tray atau dialog.
- Mengekspor transaksi ke CSV.
- Menghitung total biaya pada setiap baris tugas.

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
