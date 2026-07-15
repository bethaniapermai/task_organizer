package com.bethania.taskorganizer;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {
    private List<Task> tasks;
    private Context context;
    private OnTaskListener listener;

    public interface OnTaskListener {
        void onEdit(Task task);
        void onDelete(Task task);
        void onToggle(Task task);
    }

    public TaskAdapter(Context context, List<Task> tasks, OnTaskListener listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvCategory.setText(task.getCategory());
        holder.cbDone.setChecked(task.isDone());

        // Description
        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            holder.tvDesc.setVisibility(View.VISIBLE);
            holder.tvDesc.setText(task.getDescription());
        } else {
            holder.tvDesc.setVisibility(View.GONE);
        }

        // Due date
        if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
            holder.tvDueDate.setVisibility(View.VISIBLE);
            holder.tvDueDate.setText("📅 " + task.getDueDate());
        } else {
            holder.tvDueDate.setVisibility(View.GONE);
        }

        // Priority tag
        switch (task.getPriority()) {
            case "high":
                holder.tvPriority.setText("🔴 HIGH");
                holder.tvPriority.setTextColor(0xFFEF4444);
                holder.tvPriority.setBackgroundResource(0);
                break;
            case "medium":
                holder.tvPriority.setText("🟡 MED");
                holder.tvPriority.setTextColor(0xFFF59E0B);
                break;
            default:
                holder.tvPriority.setText("🟢 LOW");
                holder.tvPriority.setTextColor(0xFF10B981);
                break;
        }

        // Strike through if done
        if (task.isDone()) {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.5f);
        } else {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setAlpha(1f);
        }

        holder.cbDone.setOnClickListener(v -> listener.onToggle(task));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(task));
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    public void updateTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvCategory, tvPriority, tvDueDate;
        CheckBox cbDone;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            cbDone = itemView.findViewById(R.id.cbDone);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}