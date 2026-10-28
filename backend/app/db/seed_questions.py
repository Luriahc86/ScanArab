from app.db.seed import load_seed_entries
from app.models.question import Question


EXTRA_WORDS = [
    ("تُفَّاحٌ", "Apel", "Tuffahun"), ("مَوْزٌ", "Pisang", "Mauzun"),
    ("بُرْتُقَالٌ", "Jeruk", "Burtuqalun"), ("عِنَبٌ", "Anggur", "Inabun"),
    ("خُبْزٌ", "Roti", "Khubzun"), ("حَلِيبٌ", "Susu", "Halibun"),
    ("سَمَكٌ", "Ikan", "Samakun"), ("دَجَاجَةٌ", "Ayam", "Dajajah"),
    ("قِطٌّ", "Kucing", "Qittun"), ("كَلْبٌ", "Anjing", "Kalbun"),
    ("حِصَانٌ", "Kuda", "Hisanun"), ("بَقَرَةٌ", "Sapi", "Baqarah"),
    ("طَائِرٌ", "Burung", "Ta'irun"), ("فِيلٌ", "Gajah", "Filun"),
    ("أَسَدٌ", "Singa", "Asadun"), ("وَرْدَةٌ", "Mawar", "Wardah"),
    ("جَبَلٌ", "Gunung", "Jabalun"), ("بَحْرٌ", "Laut", "Bahrun"),
    ("نَهْرٌ", "Sungai", "Nahrun"), ("مَطَرٌ", "Hujan", "Matarun"),
    ("سَاعَةٌ", "Jam", "Sa'ah"), ("حَقِيبَةٌ", "Tas", "Haqibah"),
    ("حِذَاءٌ", "Sepatu", "Hidha'un"), ("قَمِيصٌ", "Kemeja", "Qamisun"),
    ("سَرِيرٌ", "Tempat tidur", "Sarirun"), ("مِصْبَاحٌ", "Lampu", "Misbahun"),
    ("هَاتِفٌ", "Telepon", "Hatifun"), ("حَاسُوبٌ", "Komputer", "Hasubun"),
    ("مِلْعَقَةٌ", "Sendok", "Mil'aqah"), ("صَحْنٌ", "Piring", "Sahnun"),
]


def seed_questions(db):
    for entry in load_seed_entries():
        db.add(Question(harakat_text=entry["harakat_text"], meaning=entry["meaning"], phonetic=entry.get("phonetic")))
    for arabic, meaning, phonetic in EXTRA_WORDS:
        db.add(Question(harakat_text=arabic, meaning=meaning, phonetic=phonetic))
    db.commit()
