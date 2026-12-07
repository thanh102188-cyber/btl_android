package com.example.lichthideadline.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "thanh_xinh_gai.db";
    public static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Một học kỳ có nhiều môn học.
        db.execSQL(
                "CREATE TABLE HocKy (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "ten TEXT NOT NULL, " +
                        "namHoc TEXT NOT NULL" +
                        ")"
        );

        // Mỗi môn học thuộc một học kỳ.
        db.execSQL("CREATE TABLE MonHoc (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "hocKyId INTEGER NOT NULL," +
                "ten TEXT NOT NULL," +
                "maMon TEXT," +
                "FOREIGN KEY (hocKyId) REFERENCES HocKy(id) ON DELETE CASCADE" +
                ")"
        );

        // Lưu cả lịch thi và hạn nộp bài; cột loai phân biệt hai loại.
        db.execSQL(
                "CREATE TABLE LichThi (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "monHocId INTEGER NOT NULL, " +
                        "loai TEXT NOT NULL " +
                        "CHECK (loai IN ('THI', 'DEADLINE')), " +
                        "tieuDe TEXT NOT NULL, " +
                        "thoiGian INTEGER NOT NULL, " +
                        "diaDiem TEXT, " +
                        "ghiChu TEXT, " +
                        "trangThai TEXT NOT NULL DEFAULT 'CHUA_XONG' " +
                        "CHECK (trangThai IN ('CHUA_XONG', 'DA_XONG', 'BO_QUA')), " +
                        "FOREIGN KEY (monHocId) REFERENCES MonHoc(id) ON DELETE CASCADE" +
                        ")"
        );

        db.execSQL("CREATE INDEX idx_monhoc_hocky ON MonHoc(hocKyId)");
        db.execSQL("CREATE INDEX idx_lichthi_monhoc ON LichThi(monHocId)");
        db.execSQL("CREATE INDEX idx_lichthi_thoigian ON LichThi(thoiGian)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}
}
