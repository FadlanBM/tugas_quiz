# JalanSehat

Tema A: pelacak jogging. Home mengirim nama pelari dan target jarak ke Map. Map memakai MapLibre dengan style OpenFreeMap dan pembaruan lokasi tiap 3 detik selama Activity tampil. Tiap posisi baru dicatat sebagai `waktu,latitude,longitude` di penyimpanan internal tanpa cadangan aplikasi (`no_backup/route.csv`); garis biru menampilkan jejak yang tetap ada setelah peta ditutup atau aplikasi dibuka ulang. Rekaman hanya selama peta tampil, belum dibagi per sesi; hapus data aplikasi untuk menghapus rekaman. Tombol **Posisiku** memusatkan kamera; Back/Up kembali ke Home.

Sebelum pengumpulan, isi nama dan NIM asli pada `app/src/main/res/values/strings.xml` (`author_identity`). Identitas saat ini memakai nama dari konfigurasi Git lokal; NIM tidak tersedia di proyek. Ganti juga ikon aplikasi bawaan jika dibutuhkan identitas visual saat dipasang.

Buka proyek di Android Studio, sinkronkan Gradle dengan akses internet untuk mengunduh MapLibre dan Google Play services Location, lalu jalankan pada perangkat/emulator dengan Google Play services serta layanan lokasi aktif. Beri izin lokasi ketika diminta; peta membutuhkan internet untuk memuat tiles.
