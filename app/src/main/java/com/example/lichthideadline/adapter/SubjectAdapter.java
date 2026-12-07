package com.example.lichthideadline.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lichthideadline.R;
import com.example.lichthideadline.model.MonHoc;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {

    public interface OnSubjectActionListener {
        void onEdit(MonHoc monHoc);
        void onDelete(MonHoc monHoc);
    }

    private final List<MonHoc> list = new ArrayList<>();
    private final OnSubjectActionListener listener;

    public SubjectAdapter(OnSubjectActionListener listener) {
        this.listener = listener;
    }

    public void updateData(List<MonHoc> newList) {
        this.list.clear();
        if (newList != null) {
            this.list.addAll(newList);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        MonHoc monHoc = list.get(position);
        holder.bind(monHoc, listener);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class SubjectViewHolder extends RecyclerView.ViewHolder {
        private final TextView txtItemSubjectName;
        private final TextView txtItemSubjectCode;
        private final MaterialButton btnSuaMon;
        private final MaterialButton btnXoaMon;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            txtItemSubjectName = itemView.findViewById(R.id.txtItemSubjectName);
            txtItemSubjectCode = itemView.findViewById(R.id.txtItemSubjectCode);
            btnSuaMon = itemView.findViewById(R.id.btnSuaMon);
            btnXoaMon = itemView.findViewById(R.id.btnXoaMon);
        }

        public void bind(MonHoc monHoc, OnSubjectActionListener listener) {
            txtItemSubjectName.setText(monHoc.getTen());
            if (monHoc.getMaMon() != null && !monHoc.getMaMon().trim().isEmpty()) {
                txtItemSubjectCode.setText("Mã môn: " + monHoc.getMaMon());
                txtItemSubjectCode.setVisibility(View.VISIBLE);
            } else {
                txtItemSubjectCode.setVisibility(View.GONE);
            }

            if (btnSuaMon != null) {
                btnSuaMon.setOnClickListener(v -> {
                    if (listener != null) listener.onEdit(monHoc);
                });
            }

            if (btnXoaMon != null) {
                btnXoaMon.setOnClickListener(v -> {
                    if (listener != null) listener.onDelete(monHoc);
                });
            }
        }
    }
}
