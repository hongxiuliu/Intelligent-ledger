package com.ledger.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.ledger.model.Ledger;

import java.util.ArrayList;

import java.util.Date;
import java.util.List;

public class LedgerDao {
    private final LedgerDatabaseHelper dbHelper;

    public LedgerDao(Context context) {
        dbHelper = new LedgerDatabaseHelper(context);
    }

    // 创建账本
    public void insertLedger(Ledger ledger) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id", ledger.getLedgerId());
        values.put("userId", ledger.getOwnerId());
        values.put("name", ledger.getName());
        values.put("createdAt", ledger.getDate().getTime());
        db.insert("ledgers", null, values);
        db.close();
    }
    // ✅ 根据 ledgerId 查询账本
    public Ledger getLedgerById(String ledgerId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("ledgers",
                null,
                "id = ?",
                new String[]{ledgerId},
                null, null, null);

        Ledger ledger = null;
        if (cursor.moveToFirst()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow("id"));
            String userId = cursor.getString(cursor.getColumnIndexOrThrow("userId"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"));
            ledger = new Ledger(id, userId, name,new Date(createdAt));
        }

        cursor.close();
        db.close();
        return ledger;
    }
    // 查询用户的所有账本
    public List<Ledger> getLedgersByUser(String userId) {
        List<Ledger> ledgers = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query("ledgers", null, "userId=?", new String[]{userId}, null, null, "createdAt DESC");

        while (cursor.moveToNext()) {
            String id = cursor.getString(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            long createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("createdAt"));
            ledgers.add(new Ledger(id, userId, name, new Date(createdAt)));
        }

        cursor.close();
        db.close();
        return ledgers;
    }

    // 删除账本
    public void deleteLedger(String ledgerId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("bills", "ledgerId=?", new String[]{ledgerId}); // 同时删除账单
        db.delete("ledgers", "id=?", new String[]{ledgerId});
        db.close();
    }
}
