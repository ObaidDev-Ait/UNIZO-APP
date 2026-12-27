package com.example.unizoapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper SQLite local pour les utilisateurs, produits, favoris et messages UNIZO.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "unizo.db";
    private static final int DATABASE_VERSION = 1;

    // Table users
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_USER_FIRSTNAME = "first_name";
    public static final String COLUMN_USER_LASTNAME = "last_name";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_FACULTY = "faculty";

    // Table products
    public static final String TABLE_PRODUCTS = "products";
    public static final String COLUMN_PRODUCT_TITLE = "title";
    public static final String COLUMN_PRODUCT_PRICE = "price";
    public static final String COLUMN_PRODUCT_CATEGORY = "category";
    public static final String COLUMN_PRODUCT_TYPE = "type";
    public static final String COLUMN_PRODUCT_DESCRIPTION = "description";
    public static final String COLUMN_PRODUCT_PHOTO = "photo";
    public static final String COLUMN_PRODUCT_SELLER_ID = "seller_id";

    // Table messages
    public static final String TABLE_MESSAGES = "messages";
    public static final String COLUMN_MSG_ID = COLUMN_ID;
    public static final String COLUMN_MSG_SENDER_ID = "sender_id";
    public static final String COLUMN_MSG_RECEIVER_ID = "receiver_id";
    public static final String COLUMN_MSG_PRODUCT_ID = "product_id";
    public static final String COLUMN_MSG_CONTENT = "content";
    public static final String COLUMN_MSG_TEXT = COLUMN_MSG_CONTENT;
    public static final String COLUMN_MSG_TIMESTAMP = "timestamp";

    // Table favorites
    public static final String TABLE_FAVORITES = "favorites";
    public static final String COLUMN_FAV_USER_ID = "user_id";
    public static final String COLUMN_FAV_PRODUCT_ID = "product_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USER_FIRSTNAME + " TEXT NOT NULL, "
                + COLUMN_USER_LASTNAME + " TEXT, "
                + COLUMN_USER_EMAIL + " TEXT UNIQUE, "
                + COLUMN_USER_FACULTY + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_PRODUCT_TITLE + " TEXT NOT NULL, "
                + COLUMN_PRODUCT_PRICE + " REAL NOT NULL, "
                + COLUMN_PRODUCT_CATEGORY + " TEXT, "
                + COLUMN_PRODUCT_TYPE + " TEXT DEFAULT 'VENTE', "
                + COLUMN_PRODUCT_DESCRIPTION + " TEXT, "
                + COLUMN_PRODUCT_PHOTO + " TEXT, "
                + COLUMN_PRODUCT_SELLER_ID + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_MESSAGES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_MSG_SENDER_ID + " INTEGER NOT NULL, "
                + COLUMN_MSG_RECEIVER_ID + " INTEGER NOT NULL, "
                + COLUMN_MSG_PRODUCT_ID + " INTEGER NOT NULL, "
                + COLUMN_MSG_CONTENT + " TEXT NOT NULL, "
                + COLUMN_MSG_TIMESTAMP + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_FAVORITES + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_FAV_USER_ID + " INTEGER NOT NULL, "
                + COLUMN_FAV_PRODUCT_ID + " INTEGER NOT NULL, "
                + "UNIQUE(" + COLUMN_FAV_USER_ID + ", " + COLUMN_FAV_PRODUCT_ID + "))");

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        insertUser(db, "Imane", "Benaddi", "imane.benaddi@etudiant.univ.ma", "Université Mohammed V - Rabat • L3");
        insertUser(db, "Youssef", "Alami", "youssef.alami@etudiant.univ.ma", "Université Mohammed V - Rabat • M1");

        insertProduct(db, "Manuel d'Algèbre L1", 80.0, "Livres", "VENTE",
                "Très bon état, sans annotations.", "ic_camera", 2L);
        insertProduct(db, "Calculatrice Scientifique Casio", 150.0, "Électronique", "VENTE",
                "Fonctionne parfaitement, idéale pour examens.", "ic_camera", 2L);
        insertProduct(db, "Polycopié Physique S2", 0.0, "Cours", "ECHANGE",
                "À échanger contre annales de chimie S2.", "ic_camera", 2L);
        insertProduct(db, "Blouse de laboratoire M", 60.0, "Matériel", "VENTE",
                "Portée deux fois, 100% coton.", "ic_camera", 2L);
    }

    private void insertUser(SQLiteDatabase db, String firstName, String lastName, String email, String faculty) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_FIRSTNAME, firstName);
        cv.put(COLUMN_USER_LASTNAME, lastName);
        cv.put(COLUMN_USER_EMAIL, email);
        cv.put(COLUMN_USER_FACULTY, faculty);
        db.insert(TABLE_USERS, null, cv);
    }

    private void insertProduct(SQLiteDatabase db, String title, double price, String category,
                               String type, String description, String photo, long sellerId) {
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_PRODUCT_TITLE, title);
        cv.put(COLUMN_PRODUCT_PRICE, price);
        cv.put(COLUMN_PRODUCT_CATEGORY, category);
        cv.put(COLUMN_PRODUCT_TYPE, type);
        cv.put(COLUMN_PRODUCT_DESCRIPTION, description);
        cv.put(COLUMN_PRODUCT_PHOTO, photo);
        cv.put(COLUMN_PRODUCT_SELLER_ID, sellerId);
        db.insert(TABLE_PRODUCTS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    public long sendMessage(long senderId, long receiverId, long productId, String content, String timestamp) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_MSG_SENDER_ID, senderId);
        cv.put(COLUMN_MSG_RECEIVER_ID, receiverId);
        cv.put(COLUMN_MSG_PRODUCT_ID, productId);
        cv.put(COLUMN_MSG_CONTENT, content);
        cv.put(COLUMN_MSG_TIMESTAMP, timestamp);
        return db.insert(TABLE_MESSAGES, null, cv);
    }

    public Cursor getMessagesForProduct(long productId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_MESSAGES, null,
                COLUMN_MSG_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(productId)},
                null, null, COLUMN_ID + " ASC");
    }

    public Cursor getProductById(long productId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_PRODUCTS, null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(productId)},
                null, null, null);
    }

    public Cursor getUserById(long userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_USERS, null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null, null, null);
    }

    public Cursor getUserByEmail(String email) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_USERS, null,
                COLUMN_USER_EMAIL + " = ?",
                new String[]{email},
                null, null, null);
    }

    public long saveOrUpdateUser(String firstName, String lastName, String email, String faculty) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_USER_FIRSTNAME, firstName);
        cv.put(COLUMN_USER_LASTNAME, lastName);
        cv.put(COLUMN_USER_EMAIL, email);
        cv.put(COLUMN_USER_FACULTY, faculty);

        try (Cursor cursor = getUserByEmail(email)) {
            if (cursor != null && cursor.moveToFirst()) {
                long existingId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
                db.update(TABLE_USERS, cv, COLUMN_ID + " = ?", new String[]{String.valueOf(existingId)});
                return existingId;
            }
        }
        return db.insert(TABLE_USERS, null, cv);
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_PRODUCTS, null, null, null, null, null, COLUMN_ID + " DESC")) {
            while (cursor.moveToNext()) {
                products.add(productFromCursor(cursor));
            }
        }
        return products;
    }

    public List<Product> getFavoriteProducts(long userId) {
        List<Product> products = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT p.* FROM " + TABLE_PRODUCTS + " p "
                + "INNER JOIN " + TABLE_FAVORITES + " f ON p." + COLUMN_ID + " = f." + COLUMN_FAV_PRODUCT_ID
                + " WHERE f." + COLUMN_FAV_USER_ID + " = ?";
        try (Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (cursor.moveToNext()) {
                products.add(productFromCursor(cursor));
            }
        }
        return products;
    }

    public boolean toggleFavorite(long userId, long productId) {
        SQLiteDatabase db = getWritableDatabase();
        String selection = COLUMN_FAV_USER_ID + " = ? AND " + COLUMN_FAV_PRODUCT_ID + " = ?";
        String[] args = new String[]{String.valueOf(userId), String.valueOf(productId)};
        try (Cursor c = db.query(TABLE_FAVORITES, new String[]{COLUMN_ID}, selection, args, null, null, null)) {
            if (c.moveToFirst()) {
                db.delete(TABLE_FAVORITES, selection, args);
                return false;
            }
        }
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_FAV_USER_ID, userId);
        cv.put(COLUMN_FAV_PRODUCT_ID, productId);
        db.insert(TABLE_FAVORITES, null, cv);
        return true;
    }

    private Product productFromCursor(Cursor cursor) {
        String id = String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_TITLE));
        double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE));
        String category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_CATEGORY));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION));
        String photo = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PHOTO));
        String sellerId = String.valueOf(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_SELLER_ID)));
        return new Product(id, title, price, category, description, photo, sellerId);
    }
}
