package com.example.lichthideadline.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lichthideadline.R;
import com.example.lichthideadline.data.HocKyDao;
import com.example.lichthideadline.model.HocKy;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class SemesterActivity extends AppCompatActivity {
    public static final String EXTRA_HOC_KY_ID = "hoc_ky_id";
    public static final String EXTRA_TEN_HOC_KY = "ten_hoc_ky";
    public static final String EXTRA_NAM_HOC = "nam_hoc";

    private TextView txtAddSemesterHeading;
    private TextInputEditText edtTenHocKy;
    private TextInputEditText edtNamHoc;
    private MaterialButton btnThemHocKy;
    private MaterialButton btnHuyHocKy;
    private TextView txtSemesterCount;
    private LinearLayout listHocKy;
    private LinearLayout layoutEmptySemesters;

    private HocKyDao hocKyDao;
    private long editingHocKyId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_semester);

        hocKyDao = new HocKyDao(this);

        bindView();
        setupEvents();
    }

    private void bindView() {
        txtAddSemesterHeading = findViewById(R.id.txtAddSemesterHeading);
        edtTenHocKy = findViewById(R.id.edtTenHocKy);
        edtNamHoc = findViewById(R.id.edtNamHoc);
        btnThemHocKy = findViewById(R.id.btnThemHocKy);
        btnHuyHocKy = findViewById(R.id.btnHuyHocKy);
        txtSemesterCount = findViewById(R.id.txtSemesterCount);
        listHocKy = findViewById(R.id.listHocKy);
        layoutEmptySemesters = findViewById(R.id.layoutEmptySemesters);
    }

    private void setupEvents() {
        btnThemHocKy.setOnClickListener(view -> luuHocKy());
        if (btnHuyHocKy != null) {
            btnHuyHocKy.setOnClickListener(view -> resetForm());
        }
    }

    private void luuHocKy() {
        String tenHocKy = String.valueOf(edtTenHocKy.getText()).trim();
        String namHoc = String.valueOf(edtNamHoc.getText()).trim();

        if (TextUtils.isEmpty(tenHocKy)) {
            edtTenHocKy.setError("Vui lòng nhập tên học kỳ");
            edtTenHocKy.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(namHoc)) {
            edtNamHoc.setError("Vui lòng nhập năm học");
            edtNamHoc.requestFocus();
            return;
        }

        if (editingHocKyId == -1) {
            // Thêm mới
            HocKy hocKyMoi = new HocKy(0, tenHocKy, namHoc);
            long newId = hocKyDao.store(hocKyMoi);

            if (newId == -1) {
                Toast.makeText(this, "Lỗi khi thêm học kỳ mới!", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Thêm học kỳ mới thành công", Toast.LENGTH_SHORT).show();
        } else {
            // Cập nhật
            HocKy hocKyCapNhat = new HocKy(editingHocKyId, tenHocKy, namHoc);
            int rows = hocKyDao.update(hocKyCapNhat);

            if (rows > 0) {
                Toast.makeText(this, "Cập nhật học kỳ thành công", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Lỗi khi cập nhật học kỳ!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        resetForm();
        loadHocKy();
    }

    private void startEditHocKy(HocKy hk) {
        editingHocKyId = hk.getId();
        edtTenHocKy.setText(hk.getTen());
        edtNamHoc.setText(hk.getNamHoc());

        if (txtAddSemesterHeading != null) {
            txtAddSemesterHeading.setText(R.string.update_semester);
        }
        btnThemHocKy.setText(R.string.update_semester);
        if (btnHuyHocKy != null) {
            btnHuyHocKy.setVisibility(View.VISIBLE);
        }
        edtTenHocKy.requestFocus();
    }

    private void resetForm() {
        editingHocKyId = -1;
        edtTenHocKy.setText("");
        edtNamHoc.setText("");
        edtTenHocKy.setError(null);
        edtNamHoc.setError(null);

        if (txtAddSemesterHeading != null) {
            txtAddSemesterHeading.setText(R.string.add_semester_heading);
        }
        btnThemHocKy.setText(R.string.add_semester);
        if (btnHuyHocKy != null) {
            btnHuyHocKy.setVisibility(View.GONE);
        }
    }

    private void confirmDeleteHocKy(HocKy hk) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_semester)
                .setMessage(getString(R.string.confirm_delete_semester_msg))
                .setPositiveButton(R.string.delete_semester, (dialog, which) -> {
                    int rows = hocKyDao.delete(hk.getId());
                    if (rows > 0) {
                        Toast.makeText(this, "Đã xóa học kỳ", Toast.LENGTH_SHORT).show();
                        if (editingHocKyId == hk.getId()) {
                            resetForm();
                        }
                        loadHocKy();
                    } else {
                        Toast.makeText(this, "Lỗi khi xóa học kỳ!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @SuppressLint("SetTextI18n")
    private void loadHocKy() {
        List<HocKy> danhSachHocKy = hocKyDao.getList();

        listHocKy.removeAllViews();

        int soLuong = danhSachHocKy.size();

        if (soLuong == 0) {
            txtSemesterCount.setText("0 học kỳ");
            listHocKy.setVisibility(View.GONE);
            layoutEmptySemesters.setVisibility(View.VISIBLE);
            return;
        }

        txtSemesterCount.setText(soLuong + " học kỳ");

        listHocKy.setVisibility(View.VISIBLE);
        layoutEmptySemesters.setVisibility(View.GONE);

        for (HocKy hk : danhSachHocKy) {
            View itemView = LayoutInflater.from(this)
                    .inflate(R.layout.item_semester, listHocKy, false);

            TextView txtItemSemesterName = itemView.findViewById(R.id.txtItemSemesterName);
            TextView txtItemSchoolYear = itemView.findViewById(R.id.txtItemSchoolYear);

            MaterialButton btnOpenSubjects = itemView.findViewById(R.id.btnOpenSubjects);
            MaterialButton btnSuaHocKy = itemView.findViewById(R.id.btnSuaHocKy);
            MaterialButton btnXoaHocKy = itemView.findViewById(R.id.btnXoaHocKy);

            txtItemSemesterName.setText(hk.getTen());
            txtItemSchoolYear.setText(hk.getNamHoc());

            btnOpenSubjects.setOnClickListener(view -> moManHinhMonHoc(hk));
            if (btnSuaHocKy != null) {
                btnSuaHocKy.setOnClickListener(view -> startEditHocKy(hk));
            }
            if (btnXoaHocKy != null) {
                btnXoaHocKy.setOnClickListener(view -> confirmDeleteHocKy(hk));
            }

            listHocKy.addView(itemView);
        }
    }

    private void moManHinhMonHoc(HocKy hk) {
        Intent intent = new Intent(SemesterActivity.this, SubjectActivity.class);
        intent.putExtra(EXTRA_HOC_KY_ID, hk.getId());
        intent.putExtra(EXTRA_TEN_HOC_KY, hk.getTen());
        intent.putExtra(EXTRA_NAM_HOC, hk.getNamHoc());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (hocKyDao != null) {
            loadHocKy();
        }
    }

    @Override
    protected void onDestroy() {
        if (hocKyDao != null) {
            hocKyDao.close();
        }

        super.onDestroy();
    }
}
