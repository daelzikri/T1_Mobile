// Nama    : Pudael Zikri
// NIM     : F1D02310088
// Kelas   : C
// Tugas   : Tugas 3 - Sistem Penilaian

fun main() {
    println("===== SISTEM PENILAIAN =====")
    println()

    print("Masukkan Nama Mahasiswa: ")
    val nama = readLine() ?: "Tidak Diketahui"//Untuk menerima input dari user, jika tidak ada input ma user "Tidak Diketahui".

    fun inputNilai(label: String): Int {//fungsi dengan parameter yang menerima string, karena ada keternagan UTS, UAS dan Tugas, dan akan return Int
        while (true) {//akan terus looping hingga kondisi memenuhi, atau input user sesuai
            print("Masukkan Nilai $label (0-100): ")
            val input = readLine()?.toIntOrNull()//akan terima input nilai user, akan diubah ke int dan jika kosong maka null
            if (input != null && input in 0..100) {//kondisi agar input dari user hanya range 0 sampai 100
                return input//tidak akan looping lagi karena nilai input akan di kembalikan
            } else {
                println("Input tidak valid! Masukkan angka antara 0 hingga 100.")//akan meminta input lagi jika input user tidak valid
            }
        }
    }

    val uts   = inputNilai("UTS")//panggil fungsi
    val uas   = inputNilai("UAS")//panggil fungsi
    val tugas = inputNilai("Tugas")//panggil fungsi

    val nilaiAkhir = (uts * 0.3) + (uas * 0.4) + (tugas * 0.3)//rumus untung menghasilkan nilai akhir

    val grade = when (nilaiAkhir.toInt()) {//variabel grade akan simpan hasil dari percabangan berikut:
        in 85..100 -> "A"//jika memneuhi range nya maka nilai "A", dan selanjutnya akan menyesuaikan.
        in 70..84  -> "B"
        in 60..69  -> "C"
        in 50..59  -> "D"
        else       -> "E"
    }

    val keterangan = when (grade) {//grade yang tersimpan di variabel grade akan disesuaikan dengan keterangan.
        "A"  -> "Sangat Baik"
        "B"  -> "Baik"
        "C"  -> "Cukup"
        "D"  -> "Kurang"
        else -> "Sangat Kurang"
    }

    val status = if (nilaiAkhir >= 60) "LULUS" else "TIDAK LULUS"//kondisi untuk menentukan lulus atau tidak sesuai nilai akhir.

    println()
    println("===== HASIL PENILAIAN =====")
    println("Nama      : $nama")
    println("Nilai UTS : $uts (Bobot 30%)")
    println("Nilai UAS : $uas (Bobot 40%)")
    println("Nilai Tugas : $tugas (Bobot 30%)")
    println("----------------------------")
    println("Nilai Akhir : ${"%.1f".format(nilaiAkhir)}")//akan print dengan format  angka di belakang koma
    println("Grade       : $grade")
    println("Keterangan  : $keterangan")
    println("Status      : $status")
    println()

    if (status == "LULUS") {
        println("Selamat! Anda dinyatakan LULUS.")
    } else {
        println("Maaf, Anda dinyatakan TIDAK LULUS. Semangat untuk mencoba lagi!")
    }
}