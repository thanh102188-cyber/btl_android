package com.example.lichthideadline.ui;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lichthideadline.R;
import com.example.lichthideadline.adapter.SubjectAdapter;
import com.example.lichthideadline.data.MonHocDao;
import com.example.lichthideadline.model.MonHoc;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class SubjectActivity extends AppCompatActivity implements SubjectAdapter.OnSubjectActionListener {

    private TextView txtSubjectSemesterTitle;
    private TextView txtSubjectFormTitle;
    private TextInputEditText edtTenMon;
    private TextInputEditText edtMaMon;
    private MaterialButton btnLuuMon;
    private MaterialButton btnHuyMon;
    private RecyclerView rvMonHoc;
    private LinearLayout layoutEmptySubjects;

    private SubjectAdapter adapter;
    private MonHocDao monHocDao;

    private long currentHocKyId = -1;
    private long editingMonHocId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);

        monHocDao = new MonHocDao(this);

        getIntentData();
        bindView();
        setupRecyclerView();
        setupEvents();

        loadMonHoc();
    }

    private void getIntentData() {
        if (getIntent() != null) {
            currentHocKyId = getIntent().getLongExtra(SemesterActivity.EXTRA_HOC_KY_ID, -1);
            String tenHocKy = getIntent().getStringExtra(SemesterActivity.EXTRA_TEN_HOC_KY);
            String namHoc = getIntent().getStringExtra(SemesterActivity.EXTRA_NAM_HOC);

            txtSubjectSemesterTitle = findViewById(R.id.txtSubjectSemesterTitle);
            if (txtSubjectSemesterTitle != null && tenHocKy != null) {
                if (namHoc != null && !namHoc.isEmpty()) {
                    txtSubjectSemesterTitle.setText(tenHocKy + " · " + namHoc);
                } else {
                    txtSubjectSemesterTitle.setText(tenHocKy);
                }
            }
        }
    }

    private void bindView() {
        txtSubjectFormTitle = findViewById(R.id.txtSubjectFormTitle);
        edtTenMon = findViewById(R.id.edtTenMon);
        edtMaMon = findViewById(R.id.edtMaMon);
        btnLuuMon = findViewById(R.id.btnLuuMon);
        btnHuyMon = findViewById(R.id.btnHuyMon);
        rvMonHoc = findViewById(R.id.rvMonHoc);
        layoutEmptySubjects = findViewById(R.id.layoutEmptySubjects);
    }

    private void setupRecyclerView() {
        adapter = new SubjectAdapter(this);
        rvMonHoc.setLayoutManager(new LinearLayoutManager(this));
        rvMonHoc.setAdapter(adapter);
    }

    private void setupEvents() {
        btnLuuMon.setOnClickListener(view -> luuMonHoc());
        if (btnHuyMon != null) {
            btnHuyMon.setOnClickListener(view -> resetForm());
        }
    }

    private void luuMonHoc() {
        String tenMon = String.valueOf(edtTenMon.getText()).trim();
        String maMon = String.valueOf(edtMaMon.getText()).trim();

        if (TextUtils.isEmpty(tenMon)) {
            edtTenMon.setError("Vui lòng nhập tên môn học");
            edtTenMon.requestFocus();
            return;
        }

        if (editingMonHocId == -1) {
            // Thêm mới môn học
            MonHoc monHocMoi = new MonHoc(0, currentHocKyId, tenMon, maMon);
            long newId = monHocDao.store(monHocMoi);

            if (newId == -1) {
                Toast.makeText(this, "Lỗi khi thêm môn học mới!", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(this, "Thêm môn học thành công", Toast.LENGTH_SHORT).show();
        } else {
            // Cập nhật môn học
            MonHoc monHocCapNhat = new MonHoc(editingMonHocId, currentHocKyId, tenMon, maMon);
            int rows = monHocDao.update(monHocCapNhat);

            if (rows > 0) {
                Toast.makeText(this, "Cập nhật môn học thành công", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Lỗi khi cập nhật môn học!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        resetForm();
        loadMonHoc();
    }

    private void startEditMonHoc(MonHoc monHoc) {
        editingMonHocId = monHoc.getId();
        edtTenMon.setText(monHoc.getTen());
        edtMaMon.setText(monHoc.getMaMon());

        if (txtSubjectFormTitle != null) {
            txtSubjectFormTitle.setText(R.string.update_subject);
        }
        btnLuuMon.setText(R.string.update_subject);
        if (btnHuyMon != null) {
            btnHuyMon.setVisibility(View.VISIBLE);
        }
        edtTenMon.requestFocus();
    }

    private void resetForm() {
        editingMonHocId = -1;
        edtTenMon.setText("");
        edtMaMon.setText("");
        edtTenMon.setError(null);
        edtMaMon.setError(null);

        if (txtSubjectFormTitle != null) {
            txtSubjectFormTitle.setText(R.string.add_subject_heading);
        }
        btnLuuMon.setText(R.string.save_subject);
        if (btnHuyMon != null) {
            btnHuyMon.setVisibility(View.GONE);
        }
    }

    private void confirmDeleteMonHoc(MonHoc monHoc) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_subject)
                .setMessage(getString(R.string.confirm_delete_subject_msg))
                .setPositiveButton(R.string.delete_event, (dialog, which) -> {
                    int rows = monHocDao.delete(monHoc.getId());
                    if (rows > 0) {
                        Toast.makeText(this, "Đã xóa môn học", Toast.LENGTH_SHORT).show();
                        if (editingMonHocId == monHoc.getId()) {
                            resetForm();
                        }
                        loadMonHoc();
                    } else {
                        Toast.makeText(this, "Lỗi khi xóa môn học!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @SuppressLint("SetTextI18n")
    private void loadMonHoc() {
        if (currentHocKyId == -1) return;

        List<MonHoc> danhSachMonHoc = monHocDao.getListBySemester(currentHocKyId);

        if (danhSachMonHoc == null || danhSachMonHoc.isEmpty()) {
            rvMonHoc.setVisibility(View.GONE);
            layoutEmptySubjects.setVisibility(View.VISIBLE);
            adapter.updateData(danhSachMonHoc);
            return;
        }

        rvMonHoc.setVisibility(View.VISIBLE);
        layoutEmptySubjects.setVisibility(View.GONE);

        adapter.updateData(danhSachMonHoc);
    }

    @Override
    public void onEdit(MonHoc monHoc) {
        startEditMonHoc(monHoc);
    }

    @Override
    public void onDelete(MonHoc monHoc) {
        confirmDeleteMonHoc(monHoc);
    }

    @Override
    protected void onDestroy() {
        if (monHocDao != null) {
            monHocDao.close();
        }
        super.onDestroy();
    }
}
