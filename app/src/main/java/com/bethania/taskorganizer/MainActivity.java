package com.bethania.taskorganizer;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskListener {
    private DatabaseHelper db;
    private TaskAdapter adapter;
    private RecyclerView recyclerView;
    private TextView tvTotal, tvDone, tvPending, tvProgressPercent;
    private LinearLayout layoutEmpty, chipGroup;
    private ProgressBar progressBar;
    private int currentTab = 0;

    private final String[] chipFilters = {"all", "pending", "done", "high", "Work", "Personal"};
    private final int[] chipIds = {
            R.id.chipAll, R.id.chipPending, R.id.chipDone,
            R.id.chipHigh, R.id.chipWork, R.id.chipPersonal
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        tvTotal = findViewById(R.id.tvTotal);
        tvDone = findViewById(R.id.tvDone);
        tvPending = findViewById(R.id.tvPending);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        progressBar = findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        setupChips();

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            fab.animate().scaleX(0.85f).scaleY(0.85f).setDuration(100).withEndAction(() ->
                    fab.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            ).start();
            startActivity(new Intent(this, AddEditTaskActivity.class));
        });

        loadTasks();
    }

    private void setupChips() {
        for (int i = 0; i < chipIds.length; i++) {
            final int index = i;
            TextView chip = findViewById(chipIds[i]);
            if (chip == null) continue;
            chip.setBackgroundResource(i == currentTab ? R.drawable.chip_selected : R.drawable.chip_unselected);
            chip.setTextColor(i == currentTab ? 0xFFFFFFFF : 0xFF6B7280);
            chip.setOnClickListener(v -> {
                currentTab = index;
                setupChips();
                loadTasks();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        List<Task> tasks = db.getFilteredTasks(chipFilters[currentTab]);

        if (adapter == null) {
            adapter = new TaskAdapter(this, tasks, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateTasks(tasks);
        }

        boolean isEmpty = tasks.isEmpty();
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

        int total = db.getTotalCount();
        int done = db.getDoneCount();
        int percent = total > 0 ? (done * 100 / total) : 0;

        tvTotal.setText(String.valueOf(total));
        tvDone.setText(String.valueOf(done));
        tvPending.setText(String.valueOf(total - done));
        tvProgressPercent.setText(percent + "%");

        ObjectAnimator anim = ObjectAnimator.ofInt(progressBar, "progress",
                progressBar.getProgress(), percent);
        anim.setDuration(600);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.start();
    }

    @Override
    public void onEdit(Task task) {
        Intent intent = new Intent(this, AddEditTaskActivity.class);
        intent.putExtra("task_id", task.getId());
        intent.putExtra("task_title", task.getTitle());
        intent.putExtra("task_desc", task.getDescription());
        intent.putExtra("task_priority", task.getPriority());
        intent.putExtra("task_category", task.getCategory());
        intent.putExtra("task_due", task.getDueDate());
        intent.putExtra("task_done", task.isDone());
        intent.putExtra("task_created", task.getCreatedAt());
        startActivity(intent);
    }

    @Override
    public void onDelete(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteTask(task.getId());
                    loadTasks();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onToggle(Task task) {
        task.setDone(!task.isDone());
        db.updateTask(task);
        loadTasks();
    }
}