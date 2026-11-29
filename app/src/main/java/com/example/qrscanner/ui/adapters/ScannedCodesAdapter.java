package com.example.qrscanner.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qrscanner.R;
import com.example.qrscanner.models.QRCode;

import java.util.ArrayList;
import java.util.List;
import android.widget.CheckBox;
import java.util.HashSet;
import java.util.Set;

public class ScannedCodesAdapter extends RecyclerView.Adapter<ScannedCodesAdapter.ViewHolder> {
    private List<QRCode> codes = new ArrayList<>();
    private Set<Integer> selectedPositions = new HashSet<>();
    public ScannedCodesAdapter() { }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scanned_code, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QRCode qrCode = codes.get(position);
        holder.tvQRCode.setText("QR-код: " + qrCode.getValue());

        // Сначала снимаем ЧУЖОЙ слушатель: контейнер приехал с другой строки
        holder.checkBoxSelect.setOnCheckedChangeListener(null);
        // Галочка показывает блокнот: отмечена ли эта строка
        holder.checkBoxSelect.setChecked(selectedPositions.contains(position));
        // Теперь вешаем СВОЙ слушатель: тап → запись в блокнот
        holder.checkBoxSelect.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) return;
            if (isChecked) {
                selectedPositions.add(currentPosition);
            } else {
                selectedPositions.remove(currentPosition);
            }
        });
    }

    @Override
    public int getItemCount() {
        return codes.size();
    }

    public void setCodes(List<QRCode> codes) {
        this.codes = codes != null ? codes : new ArrayList<>();
        notifyDataSetChanged();
    }

    /** Отдать блокнот: номера отмеченных строк. */
    public Set<Integer> getSelectedPositions() {
        return selectedPositions;
    }

    /** Очистить блокнот (после удаления). */
    public void clearSelection() {
        selectedPositions.clear();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQRCode;
        CheckBox checkBoxSelect;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQRCode = itemView.findViewById(R.id.tvQRCode);
            checkBoxSelect = itemView.findViewById(R.id.checkBoxSelect);
        }
    }
}




