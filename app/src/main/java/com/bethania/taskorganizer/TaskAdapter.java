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
import androidx.cardview.widget.CardView;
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
        holder.tvEmoji.setText(getCategoryEmoji(task.getCategory()));

        // Priority badge
        String priorityLabel;
        int priorityColor, barColor;
        switch (task.getPriority()) {
            case "high":
                priorityLabel = "🔴 HIGH";
                priorityColor = 0xFFEF4444;
                barColor = 0xFFEF4444;
                break;
            case "low":
                priorityLabel = "🟢 LOW";
                priorityColor = 0xFF10B981;
                barColor = 0xFF10B981;
                break;
            default:
                priorityLabel = "🟡 MED";
                priorityColor = 0xFFF59E0B;
                barColor = 0xFFF59E0B;
                break;
        }
        holder.tvPriority.setText(priorityLabel);
        holder.tvPriority.setTextColor(priorityColor);
        holder.viewPriorityBar.setBackgroundColor(barColor);

        holder.cbDone.setChecked(task.isDone());

        if (task.getDueDate() != null && !task.getDueDate().isEmpty()) {
            holder.tvDueDate.setVisibility(View.VISIBLE);
            holder.tvDueDate.setText("📅 " + task.getDueDate());
        } else {
            holder.tvDueDate.setVisibility(View.GONE);
        }

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            holder.tvDesc.setVisibility(View.VISIBLE);
            holder.tvDesc.setText(task.getDescription());
        } else {
            holder.tvDesc.setVisibility(View.GONE);
        }

        if (task.isDone()) {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.45f);
            holder.cardView.setAlpha(0.75f);
        } else {
            holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTitle.setAlpha(1f);
            holder.cardView.setAlpha(1f);
        }

        holder.cbDone.setOnClickListener(v -> {
            holder.itemView.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100)
                    .withEndAction(() -> holder.itemView.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                    .start();
            listener.onToggle(task);
        });
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(task));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(task));
    }

    private String getCategoryEmoji(String category) {
        switch (category) {
            case "Work": return "💼";
            case "Study": return "📚";
            case "Health": return "💪";
            case "Shopping": return "🛍";
            case "Personal": return "👤";
            default: return "✨";
        }
    }

    @Override
    public int getItemCount() { return tasks.size(); }

    public void updateTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc, tvCategory, tvPriority, tvDueDate, tvEmoji;
        CheckBox cbDone;
        ImageButton btnEdit, btnDelete;
        View viewPriorityBar;
        CardView cardView;

        ViewHolder(View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDesc = itemView.findViewById(R.id.tvDesc);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvEmoji = itemView.findViewById(R.id.tvEmoji);
            cbDone = itemView.findViewById(R.id.cbDone);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            viewPriorityBar = itemView.findViewById(R.id.viewPriorityBar);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}