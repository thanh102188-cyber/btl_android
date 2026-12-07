package com.example.lichthideadline.adapter;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lichthideadline.R;
import com.example.lichthideadline.model.HocKy;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SemesterAdapter extends RecyclerView.Adapter<SemesterAdapter.SemesterViewHolder> {

    // 1. Định nghĩa Interface lắng nghe sự kiện bấm nút từ người dùng
    public interface OnSemesterActionListener {
        void onOpenSubjects(HocKy hocKy);
        void onEdit(HocKy hocKy);
        void onDelete(HocKy hocKy);
    }

    private final List<HocKy> list = new ArrayList<>();
    private final OnSemesterActionListener listener;

    public SemesterAdapter(OnSemesterActionListener listener) {
        this.listener = listener;
    }

    // 2. Hàm cập nhật dữ liệu mới cho danh sách
    @SuppressLint("NotifyDataSetChanged")
    public void updateData(List<HocKy> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
        notifyDataSetChanged(); // Thông báo cho RecyclerView vẽ lại danh sách
    }

    // 3. nạp file giao diện item_semester.xml cho mỗi ô trong danh sách
    @NonNull
    @Override
    public SemesterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_semester, parent, false);
        return new SemesterViewHolder(view);
    }

    // gán dữ liệu HocKy tương ứng vào ô hiển thi (ViewHolder)
    @Override
    public void onBindViewHolder(@NonNull SemesterViewHolder holder, int position) {
        HocKy hk = list.get(position);
        holder.bind(hk, listener);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // class ViewHolder giữ các View để không phải findViewById nhiều ần
    public static class SemesterViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtItemSemesterName;
        private final TextView txtItemSchoolYear;
        private final MaterialButton btnOpenSubjects;
        private final MaterialButton btnSuaHocKy;
        private final MaterialButton btnXoaHocKy;

        public SemesterViewHolder(@NonNull View itemView) {
            super(itemView);
            txtItemSemesterName = itemView.findViewById(R.id.txtItemSemesterName);
            txtItemSchoolYear = itemView.findViewById(R.id.txtItemSchoolYear);
            btnOpenSubjects = itemView.findViewById(R.id.btnOpenSubjects);
            btnSuaHocKy = itemView.findViewById(R.id.btnSuaHocKy);
            btnXoaHocKy = itemView.findViewById(R.id.btnXoaHocKy);
        }

        public void bind(HocKy hk, OnSemesterActionListener listener) {
            txtItemSemesterName.setText(hk.getNamHoc());
            txtItemSchoolYear.setText(hk.getTen());

            btnOpenSubjects.setOnClickListener(v -> {
                if(listener != null) listener.onOpenSubjects(hk);
            });

            if(btnSuaHocKy != null) {
                btnSuaHocKy.setOnClickListener(v -> {
                    if(listener != null) listener.onEdit(hk);
                });
            }

            if(btnXoaHocKy != null) {
                btnXoaHocKy.setOnClickListener(v -> {
                    if(listener != null) listener.onDelete(hk);
                });
            }
        }
    }
}