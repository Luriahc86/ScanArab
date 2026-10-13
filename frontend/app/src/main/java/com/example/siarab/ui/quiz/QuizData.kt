package com.example.siarab.ui.quiz

data class PilihanGandaQuestion(
    val id: Int,
    val arabic: String,
    val transliteration: String,
    val correctAnswer: String,
    val options: List<String>,
    // Diisi kalau soal berasal dari GET /quiz/vocab; dipakai saat submit.
    val wordId: Int? = null,
    val questionType: String = "arabic_to_indonesian"
)

data class MatchingItem(
    val id: Int,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val imageUrl: String
)

val pilihanGandaBank = listOf(

    PilihanGandaQuestion(
        id = 1,
        arabic = "كِتَابٌ",
        transliteration = "Kitābun",
        correctAnswer = "Buku",
        options = listOf(
            "Buku", "Pena", "Rumah", "Pintu"
        )
    ),

    PilihanGandaQuestion(
        id = 2,
        arabic = "قَلَمٌ",
        transliteration = "Qalamun",
        correctAnswer = "Pena",
        options = listOf(
            "Rumah", "Pena", "Sekolah", "Meja"
        )
    ),

    PilihanGandaQuestion(
        id = 3,
        arabic = "بَيْتٌ",
        transliteration = "Baytun",
        correctAnswer = "Rumah",
        options = listOf(
            "Rumah", "Buku", "Pintu", "Kursi"
        )
    ),

    PilihanGandaQuestion(
        id = 4,
        arabic = "مَاءٌ",
        transliteration = "Mā'un",
        correctAnswer = "Air",
        options = listOf(
            "Api", "Air", "Batu", "Angin"
        )
    ),

    PilihanGandaQuestion(
        id = 5,
        arabic = "بَابٌ",
        transliteration = "Bābun",
        correctAnswer = "Pintu",
        options = listOf(
            "Jendela", "Atap", "Pintu", "Lantai"
        )
    ),

    PilihanGandaQuestion(
        id = 6,
        arabic = "مَدْرَسَةٌ",
        transliteration = "Madrasatun",
        correctAnswer = "Sekolah",
        options = listOf(
            "Rumah", "Sekolah", "Masjid", "Kantor"
        )
    ),

    PilihanGandaQuestion(
        id = 7,
        arabic = "كُرْسِيٌّ",
        transliteration = "Kursiyyun",
        correctAnswer = "Kursi",
        options = listOf(
            "Meja", "Kursi", "Papan", "Buku"
        )
    ),

    PilihanGandaQuestion(
        id = 8,
        arabic = "طَالِبٌ",
        transliteration = "Ṭālibun",
        correctAnswer = "Siswa",
        options = listOf(
            "Guru", "Siswa", "Dokter", "Petani"
        )
    ),

    PilihanGandaQuestion(
        id = 9,
        arabic = "مُعَلِّمٌ",
        transliteration = "Mu'allimun",
        correctAnswer = "Guru",
        options = listOf(
            "Guru", "Siswa", "Penulis", "Dokter"
        )
    ),

    PilihanGandaQuestion(
        id = 10,
        arabic = "مَكْتَبٌ",
        transliteration = "Maktabun",
        correctAnswer = "Kantor",
        options = listOf(
            "Kantor", "Rumah", "Sekolah", "Toko"
        )
    ),

    PilihanGandaQuestion(
        id = 11,
        arabic = "سَيَّارَةٌ",
        transliteration = "Sayyāratun",
        correctAnswer = "Mobil",
        options = listOf(
            "Mobil", "Sepeda", "Motor", "Bus"
        )
    ),

    PilihanGandaQuestion(
        id = 12,
        arabic = "شَجَرَةٌ",
        transliteration = "Syajaratun",
        correctAnswer = "Pohon",
        options = listOf(
            "Bunga", "Rumput", "Pohon", "Daun"
        )
    ),

    PilihanGandaQuestion(
        id = 13,
        arabic = "شَمْسٌ",
        transliteration = "Syamsun",
        correctAnswer = "Matahari",
        options = listOf(
            "Bulan", "Matahari", "Bintang", "Awan"
        )
    ),

    PilihanGandaQuestion(
        id = 14,
        arabic = "قَمَرٌ",
        transliteration = "Qamarun",
        correctAnswer = "Bulan",
        options = listOf(
            "Langit", "Matahari", "Bulan", "Bintang"
        )
    ),

    PilihanGandaQuestion(
        id = 15,
        arabic = "طَعَامٌ",
        transliteration = "Ṭa'āmun",
        correctAnswer = "Makanan",
        options = listOf(
            "Minuman", "Makanan", "Buah", "Sayur"
        )
    )
)

/*
 * Data matching sementara untuk testing UI.
 *
 * imageUrl sengaja masih kosong karena gambar nantinya
 * berasal dari backend/API, bukan drawable Android.
 */
val matchingBank = listOf(

    MatchingItem(
        id = 1,
        arabic = "كِتَابٌ",
        transliteration = "Kitābun",
        translation = "Buku",
        imageUrl = ""
    ),

    MatchingItem(
        id = 2,
        arabic = "قَلَمٌ",
        transliteration = "Qalamun",
        translation = "Pena",
        imageUrl = ""
    ),

    MatchingItem(
        id = 3,
        arabic = "مَاءٌ",
        transliteration = "Mā'un",
        translation = "Air",
        imageUrl = ""
    ),

    MatchingItem(
        id = 4,
        arabic = "بَيْتٌ",
        transliteration = "Baytun",
        translation = "Rumah",
        imageUrl = ""
    )
)