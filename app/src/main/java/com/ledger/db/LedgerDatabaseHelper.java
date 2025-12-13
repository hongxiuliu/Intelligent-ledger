package com.ledger.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class LedgerDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "ledger.db";
    private static final int DB_VERSION = 2;

    public LedgerDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 创建账单表
        db.execSQL("CREATE TABLE ledgers (" +
                "id TEXT PRIMARY KEY, " +
                "userId TEXT, " +
                "name TEXT, " +
                "createdAt INTEGER)");

        db.execSQL("CREATE TABLE bills (" +
                "id TEXT PRIMARY KEY, " +
                "userId TEXT, " +
                "ledgerId TEXT, " +  // ✅ 新字段
                "type TEXT, " +
                "amount REAL, " +
                "event TEXT,"+
                "date INTEGER)");

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        db.execSQL("DROP TABLE IF EXISTS ledgers");
        onCreate(db);
    }
}

