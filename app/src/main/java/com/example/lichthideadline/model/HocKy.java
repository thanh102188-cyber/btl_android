package com.example.lichthideadline.model;

public class HocKy {
    private long id;
    private String ten;
    private String namHoc;

    public HocKy() {}

    public long getId() {
        return id;
    }

    public String getTen() {
        return ten;
    }

    public String getNamHoc() {
        return namHoc;
    }

    public HocKy(long id, String ten, String namHoc) {
        this.id = id;
        this.namHoc = namHoc;
        this.ten = ten;
    }
}
