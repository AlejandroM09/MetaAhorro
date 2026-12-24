package com.example.metaahorro.modelo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "meta_ahorro.db";
    private static final int DB_VERSION = 1;

    private static final String T_META = "meta";
    private static final String T_MODULOS = "modulos";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_META + " ("
                + "id INTEGER PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "objetivo REAL NOT NULL)");
        db.execSQL("CREATE TABLE " + T_MODULOS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT NOT NULL, "
                + "planeado REAL NOT NULL DEFAULT 0, "
                + "ganado REAL NOT NULL DEFAULT 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_META);
        db.execSQL("DROP TABLE IF EXISTS " + T_MODULOS);
        onCreate(db);
    }

    public void guardarMeta(String nombre, double objetivo) {
        ContentValues cv = new ContentValues();
        cv.put("id", 1);
        cv.put("nombre", nombre);
        cv.put("objetivo", objetivo);
        getWritableDatabase().insertWithOnConflict(T_META, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public Meta obtenerMeta() {
        Cursor c = getReadableDatabase().query(T_META, null, "id = 1", null, null, null, null);
        try {
            if (c.moveToFirst()) {
                return new Meta(
                        c.getString(c.getColumnIndexOrThrow("nombre")),
                        c.getDouble(c.getColumnIndexOrThrow("objetivo")));
            }
            return null;
        } finally {
            c.close();
        }
    }

    public void eliminarMetaYModulos() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(T_META, null, null);
            db.delete(T_MODULOS, null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public long crearModulo(String nombre, double planeado, double ganado) {
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("planeado", planeado);
        cv.put("ganado", ganado);
        return getWritableDatabase().insert(T_MODULOS, null, cv);
    }

    public List<Modulo> obtenerModulos() {
        List<Modulo> lista = new ArrayList<>();
        Cursor c = getReadableDatabase().query(T_MODULOS, null, null, null, null, null, "id ASC");
        try {
            while (c.moveToNext()) {
                lista.add(new Modulo(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("nombre")),
                        c.getDouble(c.getColumnIndexOrThrow("planeado")),
                        c.getDouble(c.getColumnIndexOrThrow("ganado"))));
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public void actualizarModulo(long id, String nombre, double planeado, double ganado) {
        ContentValues cv = new ContentValues();
        cv.put("nombre", nombre);
        cv.put("planeado", planeado);
        cv.put("ganado", ganado);
        getWritableDatabase().update(T_MODULOS, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void registrarIngreso(long id, double monto) {
        getWritableDatabase().execSQL(
                "UPDATE " + T_MODULOS + " SET ganado = MAX(0, ganado + ?) WHERE id = ?",
                new Object[]{monto, id});
    }

    public void eliminarModulo(long id) {
        getWritableDatabase().delete(T_MODULOS, "id = ?", new String[]{String.valueOf(id)});
    }

    public double obtenerTotalGanado() {
        Cursor c = getReadableDatabase().rawQuery("SELECT IFNULL(SUM(ganado), 0) FROM " + T_MODULOS, null);
        try {
            return c.moveToFirst() ? c.getDouble(0) : 0;
        } finally {
            c.close();
        }
    }
}
