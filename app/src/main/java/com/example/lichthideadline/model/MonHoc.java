package com.example.lichthideadline.model;

public class MonHoc {
    private long id;
    private long hocKyId;
    private String ten;
    private String maMon;

    public MonHoc() {}

    public MonHoc(long id, long hocKyId, String ten, String maMon) {
        this.id = id;
        this.hocKyId = hocKyId;
        this.ten = ten;
        this.maMon = maMon;
    }

    public long getId() {
        return id;
    }

    public long getHocKyId() {
        return hocKyId;
    }

    public String getTen() {
        return ten;
    }

    public String getMaMon() {
        return maMon;
    }
}
