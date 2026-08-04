package com.smarthealth.bmi.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.models.HealthLog;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class HealthLogAdapter extends RecyclerView.Adapter<HealthLogAdapter.LogViewHolder> {
    private List<HealthLog> logs = new ArrayList<>();
    private HealthLog previousLog = null;
    private final DecimalFormat bmiFormat = new DecimalFormat("#0.0");
    private final DecimalFormat weightFormat = new DecimalFormat("#0");

    public interface OnItemClickListener {
        void onItemClick(HealthLog log);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setLogs(List<HealthLog> logs) {
        this.logs = logs;
        this.previousLog = null;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_health_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        HealthLog log = logs.get(position);
        String dateStr = com.smarthealth.bmi.utils.DateUtils.formatDate(log.date);
        holder.tvDate.setText(dateStr);
        holder.tvBmi.setText("BMI: " + bmiFormat.format(log.bmi));

        String weightDiffStr;
        if (previousLog == null) {
            weightDiffStr = "—";
        } else {
            double diff = log.weightKg - previousLog.weightKg;
            String sign = diff > 0 ? "+" : "";
            weightDiffStr = sign + weightFormat.format(diff) + " kg";
        }
        holder.tvWeightDiff.setText(weightDiffStr);
        previousLog = log;

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(log);
            }
        });
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvBmi, tvWeightDiff;

        LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvLogDate);
            tvBmi = itemView.findViewById(R.id.tvLogBmi);
            tvWeightDiff = itemView.findViewById(R.id.tvLogWeightDiff);
        }
    }
}
