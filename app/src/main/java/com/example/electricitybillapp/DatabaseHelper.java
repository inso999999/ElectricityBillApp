package com.example.electricitybillapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "electricity.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "bills";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "unit INTEGER, " +
                "total_charges REAL, " +
                "rebate REAL, " +
                "final_cost REAL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long insertBill(String month, int unit, double total, double rebate, double finalCost) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("month", month);
        cv.put("unit", unit);
        cv.put("total_charges", total);
        cv.put("rebate", rebate);
        cv.put("final_cost", finalCost);
        return db.insert(TABLE, null, cv);
    }

    public ArrayList<BillRecord> getAllBills() {
        ArrayList<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                BillRecord record = new BillRecord(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getDouble(3),
                        cursor.getDouble(4),
                        cursor.getDouble(5)
                );
                list.add(record);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public BillRecord getBillById(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " WHERE id=?",
                new String[]{String.valueOf(id)});
        if (cursor.moveToFirst()) {
            BillRecord record = new BillRecord(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getInt(2),
                    cursor.getDouble(3),
                    cursor.getDouble(4),
                    cursor.getDouble(5)
            );
            cursor.close();
            return record;
        }
        cursor.close();
        return null;
    }

    public int updateBill(int id, String month, int unit, double total, double rebate, double finalCost) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("month", month);
        cv.put("unit", unit);
        cv.put("total_charges", total);
        cv.put("rebate", rebate);
        cv.put("final_cost", finalCost);
        return db.update(TABLE, cv, "id=?", new String[]{String.valueOf(id)});
    }

    public int deleteBill(int id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }
}