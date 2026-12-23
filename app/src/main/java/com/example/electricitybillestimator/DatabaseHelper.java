package com.example.electricitybillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electricity_bills.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_NAME = "bills";
    private static final String COL_ID = "id";
    private static final String COL_MONTH = "month";
    private static final String COL_UNIT = "unit";
    private static final String COL_TOTAL_CHARGES = "total_charges";
    private static final String COL_REBATE = "rebate";
    private static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNIT + " REAL, " +
                COL_TOTAL_CHARGES + " REAL, " +
                COL_REBATE + " INTEGER, " +
                COL_FINAL_COST + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertBill(String month, double unit, double totalCharges, int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL_COST, finalCost);
        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    public ArrayList<BillModel> getAllBills() {
        ArrayList<BillModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double unit = cursor.getDouble(2);
                double totalCharges = cursor.getDouble(3);
                int rebate = cursor.getInt(4);
                double finalCost = cursor.getDouble(5);
                list.add(new BillModel(id, month, unit, totalCharges, rebate, finalCost));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public BillModel getBillById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(id)});
        BillModel bill = null;
        if (cursor.moveToFirst()) {
            bill = new BillModel(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getDouble(2),
                    cursor.getDouble(3),
                    cursor.getInt(4),
                    cursor.getDouble(5)
            );
        }
        cursor.close();
        return bill;
    }

    public boolean updateBill(int id, String month, double unit, double totalCharges, int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNIT, unit);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL_COST, finalCost);
        int rows = db.update(TABLE_NAME, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public static double calculateCharges(double unit) {
        double charges = 0.0;
        if (unit <= 200) {
            charges = unit * 0.218;
        } else if (unit <= 300) {
            charges = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            charges = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            charges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
        return charges;
    }
}