package com.example.loginsqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Konstanta untuk nama database dan versi
    private static final String DATABASE_NAME = "UserManager.db";
    private static final int DATABASE_VERSION = 1;

    // Nama tabel dan kolom
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_EMAIL = "email";

    // Query untuk membuat tabel
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USERNAME + " TEXT UNIQUE,"
            + COLUMN_EMAIL + " TEXT,"
            + COLUMN_PASSWORD + " TEXT" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Eksekusi query untuk membuat tabel saat database dibuat
        db.execSQL(CREATE_TABLE_USERS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Hapus tabel lama jika ada dan buat yang baru
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    /**
     * Menambahkan data pengguna baru ke database.
     * @param username Nama pengguna
     * @param email Alamat email
     * @param password Kata sandi
     * @return true jika berhasil, false jika gagal
     */
    public boolean addUser(String username, String email, String password) {
        // Ambil database dalam mode tulis
        SQLiteDatabase db = this.getWritableDatabase();

        // Siapkan nilai untuk dimasukkan
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);

        // Masukkan data ke tabel
        long result = db.insert(TABLE_USERS, null, values);

        // Tutup database
        db.close();

        // Kembalikan true jika berhasil (result != -1), false jika gagal
        return result != -1;
    }

    /**
     * Mengecek apakah username dan password cocok dengan data di database.
     * @param username Nama pengguna
     * @param password Kata sandi
     * @return true jika cocok, false jika tidak
     */
    public boolean checkUser(String username, String password) {
        // Ambil database dalam mode baca
        SQLiteDatabase db = this.getReadableDatabase();

        // Tentukan kolom yang akan diambil
        String[] columns = {COLUMN_ID};

        // Kriteria seleksi (where clause)
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        // Jalankan query
        Cursor cursor = db.query(TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null);

        int cursorCount = cursor.getCount();
        cursor.close();
        db.close();

        // Jika jumlah baris lebih dari 0, berarti pengguna ditemukan
        return cursorCount > 0;
    }
}