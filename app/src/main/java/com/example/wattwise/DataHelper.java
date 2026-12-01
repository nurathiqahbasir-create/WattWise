package com.example.wattwise;

import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "WattWise.db";
    private static final int DATABASE_VERSION = 1;

    // Table name
    public static final String TABLE_BILLS = "bills";

    // Database columns
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL = "final_cost";

    // Constructor
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create database table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT NOT NULL, " +
                COL_UNITS + " INTEGER NOT NULL, " +
                COL_TOTAL + " REAL NOT NULL, " +
                COL_REBATE + " INTEGER NOT NULL, " +
                COL_FINAL + " REAL NOT NULL)";

        db.execSQL(sql);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Save electricity bill into database
    public long insertBill(String month, int units,
                           double totalCharges, int rebate,
                           double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        long result = db.insert(TABLE_BILLS, null, values);

        db.close();

        return result;
    }

    // Retrieve all saved electricity bills
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // Retrieve one specific bill from the database using its ID
    public Cursor getBillById(int billId) {
        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(billId)},
                null,
                null,
                null
        );
    }

    // Update an existing bill
    public int updateBill(int billId, String month, int units,
                          double totalCharges, int rebate, double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        return db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(billId)}
        );
    }

    // Delete a saved bill
    public int deleteBill(int billId) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(billId)}
        );
    }
}