package com.example.lichthideadline.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.lichthideadline.model.LichThi;

import java.util.ArrayList;
import java.util.List;

public class LichThiDao {

    public static final String LOAI_THI = "THI";
    public static final String LOAI_DEADLINE = "DEADLINE";

    public static final String TRANG_THAI_CHUA_XONG = "CHUA_XONG";
    public static final String TRANG_THAI_DA_XONG = "DA_XONG";
    public static final String TRANG_THAI_BO_QUA = "BO_QUA";

    private final DatabaseHelper databaseHelper;

    public LichThiDao(Context context) {
        databaseHelper = new DatabaseHelper(context.getApplicationContext());
    }

    // Thêm lịch thi hoặc deadline. Trả về ID mới; -1 nếu thêm thất bại.
    public long store(LichThi lichThi) {
        ContentValues values = toContentValues(lichThi);

        if (lichThi.getTrangThai() == null) {
            values.put("trangThai", TRANG_THAI_CHUA_XONG);
        }

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return db.insert("LichThi", null, values);
    }

    // Lấy một lịch theo ID, dùng khi mở màn hình sửa.
    public LichThi getById(long id) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                "LichThi",
                null,
                "id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        }

        return null;
    }

    // Lấy lịch của một môn học, sắp xếp theo thời gian tăng dần.
    public List<LichThi> getListBySubject(long monHocId) {
        List<LichThi> danhSach = new ArrayList<>();
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        try (Cursor cursor = db.query(
                "LichThi",
                null,
                "monHocId = ?",
                new String[]{String.valueOf(monHocId)},
                null,
                null,
                "thoiGian ASC"
        )) {
            while (cursor.moveToNext()) {
                danhSach.add(fromCursor(cursor));
            }
        }

        return danhSach;
    }

    // Lấy lịch của tất cả môn thuộc một học kỳ.
    public List<LichThi> getListBySemester(long hocKyId) {
        List<LichThi> danhSach = new ArrayList<>();
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        String sql =
                "SELECT l.id, l.monHocId, l.loai, l.tieuDe, " +
                        "l.thoiGian, l.diaDiem, l.ghiChu, l.trangThai " +
                        "FROM LichThi AS l " +
                        "INNER JOIN MonHoc AS m ON m.id = l.monHocId " +
                        "WHERE m.hocKyId = ? " +
                        "ORDER BY l.thoiGian ASC";

        try (Cursor cursor = db.rawQuery(
                sql,
                new String[]{String.valueOf(hocKyId)}
        )) {
            while (cursor.moveToNext()) {
                danhSach.add(fromCursor(cursor));
            }
        }

        return danhSach;
    }

    // Sửa toàn bộ thông tin của một lịch. Trả về số dòng đã sửa.
    public int update(LichThi lichThi) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        return db.update(
                "LichThi",
                toContentValues(lichThi),
                "id = ?",
                new String[]{String.valueOf(lichThi.getId())}
        );
    }

    // Chỉ sửa trạng thái. Trả về số dòng đã sửa.
    public int convertStatus(long id, String trangThai) {
        ContentValues values = new ContentValues();
        values.put("trangThai", trangThai);

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        return db.update(
                "LichThi",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Xóa một lịch theo ID. Trả về số dòng đã xóa.
    public int delete(long id) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        return db.delete(
                "LichThi",
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Đổi đối tượng Java thành dữ liệu để INSERT hoặc UPDATE.
    private ContentValues toContentValues(LichThi lichThi) {
        ContentValues values = new ContentValues();
        values.put("monHocId", lichThi.getMonHocId());
        values.put("loai", lichThi.getLoai());
        values.put("tieuDe", lichThi.getTieuDe());
        values.put("thoiGian", lichThi.getThoiGian());
        values.put("diaDiem", lichThi.getDiaDiem());
        values.put("ghiChu", lichThi.getGhiChu());
        values.put("trangThai", lichThi.getTrangThai());
        return values;
    }

    // Đổi một dòng kết quả SQLite thành đối tượng Java.
    private LichThi fromCursor(Cursor cursor) {
        return new LichThi(
                cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                cursor.getLong(cursor.getColumnIndexOrThrow("monHocId")),
                cursor.getString(cursor.getColumnIndexOrThrow("loai")),
                cursor.getString(cursor.getColumnIndexOrThrow("tieuDe")),
                cursor.getLong(cursor.getColumnIndexOrThrow("thoiGian")),
                cursor.getString(cursor.getColumnIndexOrThrow("diaDiem")),
                cursor.getString(cursor.getColumnIndexOrThrow("ghiChu")),
                cursor.getString(cursor.getColumnIndexOrThrow("trangThai"))
        );
    }

    public void close() {
        databaseHelper.close();
    }
}