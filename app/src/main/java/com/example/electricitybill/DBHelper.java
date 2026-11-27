package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "electricity.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "bills";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "month TEXT, "
                + "month_index INTEGER, "
                + "units INTEGER, "
                + "rebate REAL, "
                + "total REAL, "
                + "final_cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private ContentValues toValues(Bill b) {
        ContentValues v = new ContentValues();
        v.put("month", b.month);
        v.put("month_index", b.monthIndex);
        v.put("units", b.units);
        v.put("rebate", b.rebate);
        v.put("total", b.total);
        v.put("final_cost", b.finalCost);
        return v;
    }

    public long insert(Bill b) {
        return getWritableDatabase().insert(TABLE, null, toValues(b));
    }

    public int update(Bill b) {
        return getWritableDatabase().update(TABLE, toValues(b), "id=?",
                new String[]{String.valueOf(b.id)});
    }

    public int delete(int id) {
        return getWritableDatabase().delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }

    private Bill fromCursor(Cursor c) {
        return new Bill(
                c.getInt(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("month")),
                c.getInt(c.getColumnIndexOrThrow("month_index")),
                c.getInt(c.getColumnIndexOrThrow("units")),
                c.getDouble(c.getColumnIndexOrThrow("rebate")),
                c.getDouble(c.getColumnIndexOrThrow("total")),
                c.getDouble(c.getColumnIndexOrThrow("final_cost")));
    }

    public List<Bill> getAll() {
        List<Bill> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE + " ORDER BY month_index ASC, id ASC", null);
        while (c.moveToNext()) list.add(fromCursor(c));
        c.close();
        return list;
    }

    public Bill getById(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT * FROM " + TABLE + " WHERE id=?", new String[]{String.valueOf(id)});
        Bill b = c.moveToFirst() ? fromCursor(c) : null;
        c.close();
        return b;
    }
}