package com.example.utaste.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import java.util.ArrayList;
import java.util.List;
import com.example.utaste.model.SalesReportItem;


public class
DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "utaste.db";
    private static final int DB_VERSION = 16; // Incremente pour forcer la mise a jour

    // Table pour enregistrer les ventes pour le role vendeur
    public static final String TABLE_SALE = "Sale";
    public static final String COLUMN_SALE_ID = "id";
    public static final String COLUMN_SALE_RECIPE_ID = "recipeId";
    public static final String COLUMN_SALE_NOTE = "note";
    public static final String COLUMN_SALE_APPRECIATION = "appreciation";
    public static final String COLUMN_SALE_DATE = "saleDate";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table des utilisateurs admin et chef
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "email TEXT PRIMARY KEY, " +
                        "password TEXT NOT NULL, " +
                        "first_name TEXT, " +
                        "last_name TEXT, " +
                        "role TEXT NOT NULL, " +
                        "created_at INTEGER, " +
                        "updated_at INTEGER)"
        );

        // Table des serveurs waiter
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS waiters (" +
                        "email TEXT PRIMARY KEY, " +
                        "password TEXT NOT NULL, " +
                        "first_name TEXT, " +
                        "last_name TEXT, " +
                        "created_at INTEGER, " +
                        "updated_at INTEGER)"
        );

        // Table des recettes
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS recipes (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "description TEXT, " +
                        "imageUri TEXT)"
        );

        // Table des ingredients
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS ingredients (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "recipe_id INTEGER, " +
                        "qrCode TEXT, " +
                        "name TEXT, " +
                        "quantity REAL, " +
                        "carbohydrates_100g REAL, " +
                        "fat_100g REAL, " +
                        "proteins_100g REAL, " +
                        "fibers_100g REAL, " +
                        "salt_100g REAL, " +
                        "FOREIGN KEY(recipe_id) REFERENCES recipes(id) ON DELETE CASCADE" +
                        ")"
        );

        // Table pour enregistrer chaque vente
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_SALE + " (" +
                        COLUMN_SALE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_SALE_RECIPE_ID + " INTEGER NOT NULL, " +
                        COLUMN_SALE_NOTE + " REAL NOT NULL, " +
                        COLUMN_SALE_APPRECIATION + " TEXT, " +
                        COLUMN_SALE_DATE + " INTEGER NOT NULL, " +
                        "FOREIGN KEY(" + COLUMN_SALE_RECIPE_ID + ") REFERENCES recipes(id)" +
                        ")"
        );

        // Insere admin et chef avec emails corrects
        long now = System.currentTimeMillis();
        db.execSQL("INSERT OR IGNORE INTO users(email,password,first_name,last_name,role,created_at,updated_at) VALUES(" +
                "'admin@utaste.app','admin-pwd','','','Administrator'," + now + "," + now + ")");
        db.execSQL("INSERT OR IGNORE INTO users(email,password,first_name,last_name,role,created_at,updated_at) VALUES(" +
                "'chef@utaste.app','chef-pwd','','','Chef'," + now + "," + now + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Verifie que la table des utilisateurs existe
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS users (" +
                        "email TEXT PRIMARY KEY, " +
                        "password TEXT NOT NULL, " +
                        "first_name TEXT, " +
                        "last_name TEXT, " +
                        "role TEXT NOT NULL, " +
                        "created_at INTEGER, " +
                        "updated_at INTEGER)"
        );

        // Verifie que la table des serveurs existe
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS waiters (" +
                        "email TEXT PRIMARY KEY, " +
                        "password TEXT NOT NULL, " +
                        "first_name TEXT, " +
                        "last_name TEXT, " +
                        "created_at INTEGER, " +
                        "updated_at INTEGER)"
        );

        // Verifie que la table des ventes existe
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS " + TABLE_SALE + " (" +
                        COLUMN_SALE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COLUMN_SALE_RECIPE_ID + " INTEGER NOT NULL, " +
                        COLUMN_SALE_NOTE + " REAL NOT NULL, " +
                        COLUMN_SALE_APPRECIATION + " TEXT, " +
                        COLUMN_SALE_DATE + " INTEGER NOT NULL, " +
                        "FOREIGN KEY(" + COLUMN_SALE_RECIPE_ID + ") REFERENCES recipes(id)" +
                        ")"
        );

        // Reinsere les comptes admin et chef si absents
        long now = System.currentTimeMillis();
        db.execSQL("INSERT OR IGNORE INTO users(email,password,first_name,last_name,role,created_at,updated_at) VALUES(" +
                "'admin@utaste.app','admin-pwd','','','Administrator'," + now + "," + now + ")");
        db.execSQL("INSERT OR IGNORE INTO users(email,password,first_name,last_name,role,created_at,updated_at) VALUES(" +
                "'chef@utaste.app','chef-pwd','','','Chef'," + now + "," + now + ")");

        if (oldVersion < 13) {
            // Ajoute colonnes nutrition si pas deja present
            try {
                db.execSQL("ALTER TABLE ingredients ADD COLUMN carbohydrates_100g REAL");
            } catch (android.database.sqlite.SQLiteException ex) {
                // Colonne existe deja on ignore
            }

            try {
                db.execSQL("ALTER TABLE ingredients ADD COLUMN fat_100g REAL");
            } catch (android.database.sqlite.SQLiteException ex) {
                // Colonne existe deja on ignore
            }

            try {
                db.execSQL("ALTER TABLE ingredients ADD COLUMN proteins_100g REAL");
            } catch (android.database.sqlite.SQLiteException ex) {
                // Colonne existe deja on ignore
            }

            try {
                db.execSQL("ALTER TABLE ingredients ADD COLUMN fibers_100g REAL");
            } catch (android.database.sqlite.SQLiteException ex) {
                // Colonne existe deja on ignore
            }

            try {
                db.execSQL("ALTER TABLE ingredients ADD COLUMN salt_100g REAL");
            } catch (android.database.sqlite.SQLiteException ex) {
                // Colonne existe deja on ignore
            }
        }

        if (oldVersion < 14) {
            // Ajoute colonne nom si pas deja present
            try {
                db.execSQL("ALTER TABLE ingredients ADD COLUMN name TEXT");
            } catch (android.database.sqlite.SQLiteException ex) {
                // Colonne existe deja on ignore
            }
        }
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        // Verifie que admin et chef existent toujours
        long now = System.currentTimeMillis();
        db.execSQL("INSERT OR IGNORE INTO users(email,password,first_name,last_name,role,created_at,updated_at) VALUES(" +
                "'admin@utaste.app','admin-pwd','','','Administrator'," + now + "," + now + ")");
        db.execSQL("INSERT OR IGNORE INTO users(email,password,first_name,last_name,role,created_at,updated_at) VALUES(" +
                "'chef@utaste.app','chef-pwd','','','Chef'," + now + "," + now + ")");
    }

    // Methode pour inserer une nouvelle vente avec note et appreciation
    public long insertSale(long recipeId, float note, String appreciation) {
        // Prend une base en ecriture
        SQLiteDatabase db = this.getWritableDatabase();

        // Prepare les valeurs pour la nouvelle vente
        ContentValues values = new ContentValues();

        // Id de la recette vendue
        values.put(COLUMN_SALE_RECIPE_ID, recipeId);

        // Note donnee par le client
        values.put(COLUMN_SALE_NOTE, note);

        // Commentaire donne par le client
        values.put(COLUMN_SALE_APPRECIATION, appreciation);

        // Date de la vente en millisecondes
        values.put(COLUMN_SALE_DATE, System.currentTimeMillis());

        // Insere la nouvelle ligne dans la table Sale
        long id = db.insert(TABLE_SALE, null, values);

        // Retourne l id de la vente ou moins un en cas d erreur
        return id;
    }

    // Retourne la liste du Sales Report : recette, total ventes, note moyenne
    public List<SalesReportItem> getSalesReport() {
        List<SalesReportItem> report = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        String query =
                "SELECT r.name AS recipeName, " +
                        "       COUNT(s." + COLUMN_SALE_ID + ") AS totalSales, " +
                        "       AVG(s." + COLUMN_SALE_NOTE + ") AS avgRating " +
                        "FROM " + TABLE_SALE + " s " +
                        "JOIN recipes r ON r.id = s." + COLUMN_SALE_RECIPE_ID + " " +
                        "GROUP BY s." + COLUMN_SALE_RECIPE_ID;

        Cursor cursor = db.rawQuery(query, null);

        while (cursor.moveToNext()) {
            String name = cursor.getString(0);
            int total = cursor.getInt(1);
            float avg = cursor.getFloat(2);

            report.add(new SalesReportItem(name, total, avg));
        }

        cursor.close();
        return report;
    }

}
