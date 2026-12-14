package com.example.project_2application;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.List;

public class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.ReportViewHolder> {

    private List<Report> reportList;

    public ReportsAdapter(List<Report> reportList) {
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Report report = reportList.get(position);
        holder.tvReason.setText("Reason: " + report.getReason());
        holder.tvDetails.setText("Details: " + report.getDetails());
        holder.tvReporterId.setText("Reporter UID: " + report.getReporterId());

        holder.btnRemove.setOnClickListener(v -> {
            FirebaseFirestore.getInstance().collection("reports").document(report.getId()).delete()
                .addOnSuccessListener(aVoid -> {
                    reportList.remove(position);
                    notifyItemRemoved(position);
                    notifyItemRangeChanged(position, reportList.size());
                });
        });
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvReason, tvDetails, tvReporterId;
        Button btnRemove;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReason = itemView.findViewById(R.id.tvReportReason);
            tvDetails = itemView.findViewById(R.id.tvReportDetails);
            tvReporterId = itemView.findViewById(R.id.tvReporterId);
            btnRemove = itemView.findViewById(R.id.btnRemoveReport);
        }
    }
}
