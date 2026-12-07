package com.example.lichthideadline.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.lichthideadline.model.MonHoc;

import java.util.ArrayList;
import java.util.List;

public class MonHocDao {
    private final DatabaseHelper databaseHelper;

    public MonHocDao(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    // Thêm môn học vào một học kỳ.
    public long store(MonHoc monHoc) {
        ContentValues values = new ContentValues();
        values.put("hocKyId", monHoc.getHocKyId());
        values.put("ten", monHoc.getTen());
        values.put("maMon", monHoc.getMaMon());

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return db.insert("MonHoc", null, values);
    }

    // Chỉ lấy những môn thuộc học kỳ được chọn.
    public List<MonHoc> getListBySemester(long hocKyId) {
        List<MonHoc> ds = new ArrayList<>();
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                "MonHoc",
                new String[]{"id", "hocKyId", "ten", "maMon"},
                "hocKyId = ?",
                new String[]{String.valueOf(hocKyId)},
                null,
                null,
                "ten ASC"
        )) {
            while (cursor.moveToNext()) {
                MonHoc monHoc = new MonHoc(
                        cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        cursor.getLong(cursor.getColumnIndexOrThrow("hocKyId")),
                        cursor.getString(cursor.getColumnIndexOrThrow("ten")),
                        cursor.getString(cursor.getColumnIndexOrThrow("maMon"))
                );

                ds.add(monHoc);
            }
        }

        return ds;
    }


    // Sửa thông tin môn học.
    public int update(MonHoc monHoc) {
        ContentValues values = new ContentValues();
        values.put("hocKyId", monHoc.getHocKyId());
        values.put("ten", monHoc.getTen());
        values.put("maMon", monHoc.getMaMon());

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return db.update(
                "MonHoc",
                values,
                "id = ?",
                new String[]{String.valueOf(monHoc.getId())}
        );
    }

    // Xóa môn học theo ID.
    public int delete(long id) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return db.delete(
                "MonHoc",
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public void close() {
        databaseHelper.close();
    }
}
