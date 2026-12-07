package com.example.lichthideadline.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.lichthideadline.model.HocKy;

import java.util.ArrayList;
import java.util.List;

public class HocKyDao {
    private final DatabaseHelper databaseHelper;

    public HocKyDao(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    // Thêm học kỳ. Trả về ID mới, hoặc -1 nếu thêm thất bại.
    public long store(HocKy hk) {
        ContentValues values = new ContentValues();
        values.put("ten", hk.getTen());
        values.put("namHoc", hk.getNamHoc());

        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        return db.insert("HocKy", null, values);
    }

    // Lấy toàn bộ học kỳ, học kỳ mới thêm nằm trước.
    public List<HocKy> getList() {
        List<HocKy> ds = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                "HocKy",
                new String[]{"id", "ten", "namHoc"},
                null,
                null,
                null,
                null,
                "id DESC"
        )) {
            while (cursor.moveToNext()) {
                HocKy hk = new HocKy(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("ten")),
                        cursor.getString(cursor.getColumnIndexOrThrow("namHoc"))
                );

                ds.add(hk);
            }
        }
        return ds;
    }

    // Sửa học kỳ theo ID. Trả về số dòng đã sửa.
    public int update(HocKy hk) {
        ContentValues values = new ContentValues();
        values.put("ten", hk.getTen());
        values.put("namHoc", hk.getNamHoc());

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return db.update(
                "HocKy",
                values,
                "id = ?",
                new String[]{String.valueOf(hk.getId())}
        );
    }

    // Xóa học kỳ theo ID. Trả về số dòng đã xóa.
    public int delete(long id) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return db.delete(
                "HocKy",
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public void close() {
        databaseHelper.close();
    }
}
