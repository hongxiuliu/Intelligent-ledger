package com.ledger.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ledger.model.Bill;
import com.ledger.utils.BillType;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


public class BillDao {
    private final LedgerDatabaseHelper dbHelper;

    public BillDao(Context context) {
        dbHelper = new LedgerDatabaseHelper(context);
    }

    /** ✅ 插入账单 */
    public void insertBill(Bill bill) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", bill.getBillId());
        values.put("userId", bill.getOwnerId());
        values.put("ledgerId", bill.getLedgerId());   // ✅ 新增
        values.put("type", bill.getType().toString());
        values.put("amount", bill.getAmount());
        values.put("date", bill.getDate().getTime());
        values.put("event",bill.getEvent());
        db.insert("bills", null, values);
        db.close();
    }

    /** ✅ 查询所有账单 */
    public List<Bill> getAllBills() {
        List<Bill> bills = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("bills", null, null, null, null, null, "date DESC");

        while (cursor.moveToNext()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow("id"));
            String userId = cursor.getString(cursor.getColumnIndexOrThrow("userId"));
            String ledgerId= cursor.getString(cursor.getColumnIndexOrThrow("ledgerId"));
            String typeStr = cursor.getString(cursor.getColumnIndexOrThrow("type"));
            String event = cursor.getString(cursor.getColumnIndexOrThrow("event"));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
            long dateMillis = cursor.getLong(cursor.getColumnIndexOrThrow("date"));

            BillType type = BillType.valueOf(typeStr);
            bills.add(new Bill(id, userId,ledgerId,type, amount, new Date(dateMillis),event));
        }

        cursor.close();
        db.close();
        return bills;
    }

    /** ✅ 更新账单 */
    public void updateBill(Bill bill) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("type", bill.getType().toString());
        values.put("amount", bill.getAmount());
        values.put("date", bill.getDate().getTime());
        values.put("event",bill.getEvent());
        db.update("bills", values, "id = ?", new String[]{bill.getBillId()});
        db.close();
    }

    /** ✅ 删除账单 */
    public void deleteBill(String billId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("bills", "id = ?", new String[]{billId});
        db.close();
    }

    /** ✅ 按ID查询单个账单（可选） */
    public Bill getBillById(String billId,String ledgerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("bills", null, "id = ?", new String[]{billId}, null, null, null);
        Bill bill = null;

        if (cursor.moveToFirst()) {
            String userId = cursor.getString(cursor.getColumnIndexOrThrow("userId"));
            String typeStr = cursor.getString(cursor.getColumnIndexOrThrow("type"));
            String event = cursor.getString(cursor.getColumnIndexOrThrow("event"));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
            long dateMillis = cursor.getLong(cursor.getColumnIndexOrThrow("date"));

            BillType type = BillType.valueOf(typeStr);
            bill = new Bill(billId, userId,ledgerId, type, amount, new Date(dateMillis),event);
        }

        cursor.close();
        db.close();
        return bill;
    }
    // BillDao.java
    public List<Bill> getBillsByLedgerId(String ledgerId) {
        List<Bill> bills = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("bills",
                null,
                "ledgerId = ?",
                new String[]{ledgerId},
                null, null,
                "date DESC");

        while (cursor.moveToNext()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow("id"));
            String userId = cursor.getString(cursor.getColumnIndexOrThrow("userId"));
            String typeStr = cursor.getString(cursor.getColumnIndexOrThrow("type"));
            String event = cursor.getString(cursor.getColumnIndexOrThrow("event"));
            double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
            long dateMillis = cursor.getLong(cursor.getColumnIndexOrThrow("date"));

            BillType type = BillType.valueOf(typeStr);
            bills.add(new Bill(id, userId, ledgerId, type, amount, new Date(dateMillis),event));
        }

        cursor.close();
        db.close();
        return bills;
    }

}

