package com.example.lichthideadline.model;

public class LichThi {
    private long id;
    private long monHocId;
    private String loai;
    private String tieuDe;
    private long thoiGian;
    private String diaDiem;
    private String ghiChu;
    private String trangThai;

    public LichThi() {}

    public LichThi(long id, long monHocId, String loai, String tieuDe,
                   long thoiGian, String diaDiem, String ghiChu,
                   String trangThai) {
        this.id = id;
        this.monHocId = monHocId;
        this.loai = loai;
        this.tieuDe = tieuDe;
        this.thoiGian = thoiGian;
        this.diaDiem = diaDiem;
        this.ghiChu = ghiChu;
        this.trangThai = trangThai;
    }

    public long getId() {
        return id;
    }

    public long getMonHocId() {
        return monHocId;
    }

    public String getLoai() {
        return loai;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public long getThoiGian() {
        return thoiGian;
    }

    public String getDiaDiem() {
        return diaDiem;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public String getTrangThai() {
        return trangThai;
    }
}
