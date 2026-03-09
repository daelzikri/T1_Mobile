// Nama    : Pudael Zikri
// NIM     : F1D02310088
// Kelas   : C
// Tugas   : Tugas 7 - Manajemen data dengan collections

data class NilaiMahasiswa(
    val nim: String,
    val nama: String,
    val mataKuliah: String,
    val nilai: Int
)


fun getGrade(nilai: Int): String = when (nilai) {//fungsi untuk tentukan grade berdasarkan nilai
    in 85..100 -> "A"
    in 70..84  -> "B"
    in 60..69  -> "C"
    in 50..59  -> "D"
    else       -> "E"
}

fun main() {

    val dataMahasiswa = listOf(//membuat list yang tidak dapat diubah
        NilaiMahasiswa("2024001", "Budi Santoso",   "Pemrograman", 85),
        NilaiMahasiswa("2024002", "Ani Wijaya",     "Pemrograman", 92),
        NilaiMahasiswa("2024003", "Citra Dewi",     "Pemrograman", 68),
        NilaiMahasiswa("2024004", "Dani Pratama",   "Pemrograman", 45),
        NilaiMahasiswa("2024005", "Pudael Zikri",      "Pemrograman", 78),
        NilaiMahasiswa("2024006", "nopal",  "Pemrograman", 55),
        NilaiMahasiswa("2024007", "erin",      "Pemrograman", 88),
        NilaiMahasiswa("2024008", "arta",  "Pemrograman", 72),
        NilaiMahasiswa("2024009", "adit",  "Pemrograman", 63),
        NilaiMahasiswa("2024010", "bagus",    "Pemrograman", 47)
    )

    println("===== DATA NILAI MAHASISWA =====")
    println()
    println("%-4s %-10s %-20s %-15s %s".format("No", "NIM", "Nama", "MataKuliah", "Nilai"))
    dataMahasiswa.forEachIndexed { index, mhs ->//untuk melakukan perulangan list
        println("%-4d %-10s %-20s %-15s %d".format(//tampilkan dengan format agar rapi
            index + 1, mhs.nim, mhs.nama, mhs.mataKuliah, mhs.nilai//pindah ke index berikutnya setelah menampilkan
        ))
    }

    val rataRata     = dataMahasiswa.map { it.nilai }.average()//untuk menghitung rata rata
    val tertinggi    = dataMahasiswa.maxByOrNull { it.nilai }!!//untuk mendapatkan nilai tertinggi
    val terendah     = dataMahasiswa.minByOrNull { it.nilai }!!//untuk mendapatkan nilai terendah

    println()
    println("===== STATISTIK =====")
    println("Total Mahasiswa : ${dataMahasiswa.size}")
    println("Rata-rata Nilai : ${"%.1f".format(rataRata)}")
    println("Nilai Tertinggi : ${tertinggi.nilai} (${tertinggi.nama})")
    println("Nilai Terendah  : ${terendah.nilai} (${terendah.nama})")

    val lulus = dataMahasiswa.filter { it.nilai >= 70 }//untuk filter lulus
    println()
    println("===== MAHASISWA LULUS =====")
    lulus.forEachIndexed { i, mhs ->
        println("${i + 1}. ${mhs.nama} - ${mhs.nilai} (${getGrade(mhs.nilai)})")
    }

    val tidakLulus = dataMahasiswa.filter { it.nilai < 70 }
    println()
    println("===== MAHASISWA TIDAK LULUS =====")
    tidakLulus.forEachIndexed { i, mhs ->
        println("${i + 1}. ${mhs.nama} - ${mhs.nilai} (${getGrade(mhs.nilai)})")
    }

    println()
    println("===== URUTAN NILAI ASCENDING =====")
    dataMahasiswa.sortedBy { it.nilai }.forEachIndexed { i, mhs ->//melakukan sorting secara ascending
        println("${i + 1}. ${mhs.nama} - ${mhs.nilai}")
    }

    println()
    println("===== URUTAN NILAI DESCENDING =====")
    dataMahasiswa.sortedByDescending { it.nilai }.forEachIndexed { i, mhs ->//melakukan sorting secara descending
        println("${i + 1}. ${mhs.nama} - ${mhs.nilai}")
    }

    val perGrade = dataMahasiswa.groupBy { getGrade(it.nilai) }//untuk melakukan grouping

    println()
    println("===== KELOMPOK PER GRADE =====")
    listOf("A", "B", "C", "D", "E").forEach { grade ->
        val kelompok = perGrade[grade] ?: emptyList()
        println("Grade $grade:")
        if (kelompok.isEmpty()) {
            println("  (tidak ada)")
        } else {
            kelompok.forEach { mhs -> println("  - ${mhs.nama} (${mhs.nilai})") }
        }
    }

    println()
    println("===== JUMLAH PER GRADE =====")
    listOf("A", "B", "C", "D", "E").forEach { grade ->
        val jumlah = perGrade[grade]?.size ?: 0
        println("Grade $grade: $jumlah mahasiswa")
    }

    val keyword = "an"
    val hasilCari = dataMahasiswa.filter { it.nama.contains(keyword, ignoreCase = true) }
    println()
    println("===== CARI MAHASISWA (keyword: \"$keyword\") =====")
    if (hasilCari.isEmpty()) {
        println("Tidak ada mahasiswa dengan nama mengandung \"$keyword\"")
    } else {
        hasilCari.forEach { mhs ->
            println("- ${mhs.nim} | ${mhs.nama} | ${mhs.nilai} (${getGrade(mhs.nilai)})")
        }
    }
}