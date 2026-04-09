package com.example.libraryapp.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.libraryapp.data.Anggota
import com.example.libraryapp.data.Buku
import com.example.libraryapp.data.BukuPopuler
import com.example.libraryapp.data.DashboardStats
import com.example.libraryapp.data.PeminjamanDetail

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "library.db"
        private const val DATABASE_VERSION = 1

        // Table names
        private const val TABLE_BUKU = "buku"
        private const val TABLE_ANGGOTA = "anggota"
        private const val TABLE_PEMINJAMAN = "peminjaman"

        // Common column names
        private const val KEY_ID = "id"

        // BUKU Table - column names
        private const val KEY_JUDUL = "judul"
        private const val KEY_PENGARANG = "pengarang"
        private const val KEY_ISBN = "isbn"
        private const val KEY_TAHUN = "tahun"
        private const val KEY_STOK = "stok"

        // ANGGOTA Table - column names
        private const val KEY_NAMA = "nama"
        private const val KEY_EMAIL = "email"
        private const val KEY_NO_HP = "no_hp"
        private const val KEY_TGL_DAFTAR = "tgl_daftar"

        // PEMINJAMAN Table - column names
        private const val KEY_BUKU_ID = "buku_id"
        private const val KEY_ANGGOTA_ID = "anggota_id"
        private const val KEY_TGL_PINJAM = "tgl_pinjam"
        private const val KEY_TGL_KEMBALI = "tgl_kembali"
        private const val KEY_STATUS = "status"

        // Table Create Statements
        private const val CREATE_TABLE_BUKU = ("CREATE TABLE " + TABLE_BUKU + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_JUDUL + " TEXT,"
                + KEY_PENGARANG + " TEXT,"
                + KEY_ISBN + " TEXT UNIQUE,"
                + KEY_TAHUN + " INTEGER,"
                + KEY_STOK + " INTEGER DEFAULT 1" + ")")

        private const val CREATE_TABLE_ANGGOTA = ("CREATE TABLE " + TABLE_ANGGOTA + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NAMA + " TEXT,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_NO_HP + " TEXT,"
                + KEY_TGL_DAFTAR + " TEXT DEFAULT (date('now'))" + ")")

        private const val CREATE_TABLE_PEMINJAMAN = ("CREATE TABLE " + TABLE_PEMINJAMAN + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_BUKU_ID + " INTEGER,"
                + KEY_ANGGOTA_ID + " INTEGER,"
                + KEY_TGL_PINJAM + " TEXT DEFAULT (date('now')),"
                + KEY_TGL_KEMBALI + " TEXT,"
                + KEY_STATUS + " TEXT DEFAULT 'dipinjam',"
                + "FOREIGN KEY(" + KEY_BUKU_ID + ") REFERENCES " + TABLE_BUKU + "(" + KEY_ID + "),"
                + "FOREIGN KEY(" + KEY_ANGGOTA_ID + ") REFERENCES " + TABLE_ANGGOTA + "(" + KEY_ID + ")" + ")")
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE_BUKU)
        db.execSQL(CREATE_TABLE_ANGGOTA)
        db.execSQL(CREATE_TABLE_PEMINJAMAN)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUKU)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ANGGOTA)
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PEMINJAMAN)
        onCreate(db)
    }

    // CRUD Buku
    fun insertBuku(buku: Buku): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_JUDUL, buku.judul)
            put(KEY_PENGARANG, buku.pengarang)
            put(KEY_ISBN, buku.isbn)
            put(KEY_TAHUN, buku.tahun)
            put(KEY_STOK, buku.stok)
        }
        return db.insert(TABLE_BUKU, null, values)
    }

    fun getAllBuku(): List<Buku> {
        val list = mutableListOf<Buku>()
        val selectQuery = "SELECT * FROM $TABLE_BUKU"
        val db = this.readableDatabase
        db.rawQuery(selectQuery, null).use { cursor ->
            if (cursor.moveToFirst()) {
                do {
                    list.add(Buku(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        judul = cursor.getString(cursor.getColumnIndexOrThrow(KEY_JUDUL)),
                        pengarang = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PENGARANG)),
                        isbn = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ISBN)),
                        tahun = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_TAHUN)),
                        stok = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_STOK))
                    ))
                } while (cursor.moveToNext())
            }
        }
        return list
    }

    fun getBukuById(id: Int): Buku? {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_BUKU, null, "$KEY_ID=?", arrayOf(id.toString()), null, null, null)
        return cursor.use {
            if (it.moveToFirst()) {
                Buku(
                    id = it.getInt(it.getColumnIndexOrThrow(KEY_ID)),
                    judul = it.getString(it.getColumnIndexOrThrow(KEY_JUDUL)),
                    pengarang = it.getString(it.getColumnIndexOrThrow(KEY_PENGARANG)),
                    isbn = it.getString(it.getColumnIndexOrThrow(KEY_ISBN)),
                    tahun = it.getInt(it.getColumnIndexOrThrow(KEY_TAHUN)),
                    stok = it.getInt(it.getColumnIndexOrThrow(KEY_STOK))
                )
            } else null
        }
    }

    fun updateBuku(buku: Buku): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_JUDUL, buku.judul)
            put(KEY_PENGARANG, buku.pengarang)
            put(KEY_ISBN, buku.isbn)
            put(KEY_TAHUN, buku.tahun)
            put(KEY_STOK, buku.stok)
        }
        return db.update(TABLE_BUKU, values, "$KEY_ID=?", arrayOf(buku.id.toString()))
    }

    fun deleteBuku(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_BUKU, "$KEY_ID=?", arrayOf(id.toString()))
    }

    // CRUD Anggota
    fun insertAnggota(anggota: Anggota): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NAMA, anggota.nama)
            put(KEY_EMAIL, anggota.email)
            put(KEY_NO_HP, anggota.noHp)
        }
        return db.insert(TABLE_ANGGOTA, null, values)
    }

    fun getAllAnggota(): List<Anggota> {
        val list = mutableListOf<Anggota>()
        val selectQuery = "SELECT * FROM $TABLE_ANGGOTA"
        val db = this.readableDatabase
        db.rawQuery(selectQuery, null).use { cursor ->
            if (cursor.moveToFirst()) {
                do {
                    list.add(Anggota(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        nama = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAMA)),
                        email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                        noHp = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NO_HP)),
                        tglDaftar = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TGL_DAFTAR))
                    ))
                } while (cursor.moveToNext())
            }
        }
        return list
    }

    fun getAnggotaById(id: Int): Anggota? {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_ANGGOTA, null, "$KEY_ID=?", arrayOf(id.toString()), null, null, null)
        return cursor.use {
            if (it.moveToFirst()) {
                Anggota(
                    id = it.getInt(it.getColumnIndexOrThrow(KEY_ID)),
                    nama = it.getString(it.getColumnIndexOrThrow(KEY_NAMA)),
                    email = it.getString(it.getColumnIndexOrThrow(KEY_EMAIL)),
                    noHp = it.getString(it.getColumnIndexOrThrow(KEY_NO_HP)),
                    tglDaftar = it.getString(it.getColumnIndexOrThrow(KEY_TGL_DAFTAR))
                )
            } else null
        }
    }

    fun updateAnggota(anggota: Anggota): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NAMA, anggota.nama)
            put(KEY_EMAIL, anggota.email)
            put(KEY_NO_HP, anggota.noHp)
        }
        return db.update(TABLE_ANGGOTA, values, "$KEY_ID=?", arrayOf(anggota.id.toString()))
    }

    fun deleteAnggota(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_ANGGOTA, "$KEY_ID=?", arrayOf(id.toString()))
    }

    // Transactions
    fun prosesPeminjaman(bukuId: Int, anggotaId: Int): Boolean {
        val db = this.writableDatabase
        db.beginTransaction()
        try {
            // Check stok
            val cursor = db.query(TABLE_BUKU, arrayOf(KEY_STOK), "$KEY_ID=?", arrayOf(bukuId.toString()), null, null, null)
            val stok = cursor.use {
                if (it.moveToFirst()) it.getInt(it.getColumnIndexOrThrow(KEY_STOK)) else 0
            }

            if (stok > 0) {
                // Insert peminjaman
                val values = ContentValues().apply {
                    put(KEY_BUKU_ID, bukuId)
                    put(KEY_ANGGOTA_ID, anggotaId)
                }
                db.insert(TABLE_PEMINJAMAN, null, values)

                // Update stok
                db.execSQL("UPDATE $TABLE_BUKU SET $KEY_STOK = $KEY_STOK - 1 WHERE $KEY_ID = $bukuId")

                db.setTransactionSuccessful()
                return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            db.endTransaction()
        }
        return false
    }

    fun prosesKembali(peminjamanId: Int, bukuId: Int): Boolean {
        val db = this.writableDatabase
        db.beginTransaction()
        try {
            // Update status peminjaman
            db.execSQL("UPDATE $TABLE_PEMINJAMAN SET $KEY_STATUS = 'dikembalikan', $KEY_TGL_KEMBALI = date('now') WHERE $KEY_ID = $peminjamanId")

            // Update stok
            db.execSQL("UPDATE $TABLE_BUKU SET $KEY_STOK = $KEY_STOK + 1 WHERE $KEY_ID = $bukuId")

            db.setTransactionSuccessful()
            return true
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            db.endTransaction()
        }
        return false
    }

    // Queries
    fun getPeminjamanAktif(): List<PeminjamanDetail> {
        val list = mutableListOf<PeminjamanDetail>()
        val query = """
            SELECT p.$KEY_ID, b.$KEY_JUDUL, b.$KEY_PENGARANG, a.$KEY_NAMA, p.$KEY_TGL_PINJAM, 
            CAST(julianday('now') - julianday(p.$KEY_TGL_PINJAM) AS INTEGER) AS hari_pinjam
            FROM $TABLE_PEMINJAMAN p 
            INNER JOIN $TABLE_BUKU b ON p.$KEY_BUKU_ID = b.$KEY_ID 
            INNER JOIN $TABLE_ANGGOTA a ON p.$KEY_ANGGOTA_ID = a.$KEY_ID 
            WHERE p.$KEY_STATUS = 'dipinjam' 
            ORDER BY p.$KEY_TGL_PINJAM ASC
        """.trimIndent()

        val db = this.readableDatabase
        db.rawQuery(query, null).use { cursor ->
            if (cursor.moveToFirst()) {
                do {
                    list.add(PeminjamanDetail(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                        judul = cursor.getString(cursor.getColumnIndexOrThrow(KEY_JUDUL)),
                        pengarang = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PENGARANG)),
                        namaAnggota = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAMA)),
                        tglPinjam = cursor.getString(cursor.getColumnIndexOrThrow(KEY_TGL_PINJAM)),
                        hariPinjam = cursor.getInt(cursor.getColumnIndexOrThrow("hari_pinjam"))
                    ))
                } while (cursor.moveToNext())
            }
        }
        return list
    }

    fun getDashboardStats(): DashboardStats {
        val query = """
            SELECT (SELECT COUNT(*) FROM $TABLE_BUKU) AS total_buku, 
            (SELECT COUNT(*) FROM $TABLE_ANGGOTA) AS total_anggota, 
            (SELECT COUNT(*) FROM $TABLE_PEMINJAMAN WHERE $KEY_STATUS='dipinjam') AS sedang_pinjam, 
            (SELECT COALESCE(SUM($KEY_STOK),0) FROM $TABLE_BUKU) AS total_stok
        """.trimIndent()

        val db = this.readableDatabase
        return db.rawQuery(query, null).use { cursor ->
            if (cursor.moveToFirst()) {
                DashboardStats(
                    totalBuku = cursor.getInt(cursor.getColumnIndexOrThrow("total_buku")),
                    totalAnggota = cursor.getInt(cursor.getColumnIndexOrThrow("total_anggota")),
                    sedangPinjam = cursor.getInt(cursor.getColumnIndexOrThrow("sedang_pinjam")),
                    totalStok = cursor.getInt(cursor.getColumnIndexOrThrow("total_stok"))
                )
            } else DashboardStats(0, 0, 0, 0)
        }
    }

    fun getBukuPopuler(): List<BukuPopuler> {
        val list = mutableListOf<BukuPopuler>()
        val query = """
            SELECT b.$KEY_JUDUL, COUNT(p.$KEY_ID) AS frekuensi 
            FROM $TABLE_BUKU b 
            LEFT JOIN $TABLE_PEMINJAMAN p ON b.$KEY_ID = p.$KEY_BUKU_ID 
            GROUP BY b.$KEY_ID 
            ORDER BY frekuensi DESC 
            LIMIT 5
        """.trimIndent()

        val db = this.readableDatabase
        db.rawQuery(query, null).use { cursor ->
            if (cursor.moveToFirst()) {
                do {
                    list.add(BukuPopuler(
                        judul = cursor.getString(cursor.getColumnIndexOrThrow(KEY_JUDUL)),
                        frekuensi = cursor.getInt(cursor.getColumnIndexOrThrow("frekuensi"))
                    ))
                } while (cursor.moveToNext())
            }
        }
        return list
    }
}
