package com.bethania.taskorganizer;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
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
    private TextView tvEmpty, tvTotal, tvDone, tvPending, tvProgressPercent;
    private LinearLayout layoutEmpty, chipGroup;
    private ProgressBar progressBar;
    private String currentSort = "date";
    private int currentTab = 0;

    private final String[] chipLabels = {"All", "Pending", "Done", "High", "Work", "Personal"};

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
        chipGroup = findViewById(R.id.chipGroup);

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
        chipGroup.removeAllViews();
        for (int i = 0; i < chipLabels.length; i++) {
            final int index = i;
            TextView chip = new TextView(this);
            chip.setText(chipLabels[i]);
            chip.setTextSize(13f);
            chip.setPadding(40, 18, 40, 18);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMarginEnd(10);
            chip.setLayoutParams(params);

            updateChipStyle(chip, i == currentTab);
            chip.setOnClickListener(v -> {
                currentTab = index;
                setupChips();
                loadTasks();
            });
            chipGroup.addView(chip);
        }
    }

    private void updateChipStyle(TextView chip, boolean selected) {
        if (selected) {
            chip.setBackgroundResource(R.drawable.chip_selected);
            chip.setTextColor(0xFFFFFFFF);
        } else {
            chip.setBackgroundResource(R.drawable.chip_unselected);
            chip.setTextColor(0xFF6B7280);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void loadTasks() {
        List<Task> tasks;
        switch (currentTab) {
            case 1: tasks = db.getTasksByStatus(false); break;
            case 2: tasks = db.getTasksByStatus(true); break;
            case 3: tasks = db.getTasksByPriority("high"); break;
            case 4: tasks = db.getTasksByCategory("Work"); break;
            case 5: tasks = db.getTasksByCategory("Personal"); break;
            default: tasks = db.getAllTasks(currentSort); break;
        }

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

        ObjectAnimator anim = ObjectAnimator.ofInt(progressBar, "progress", progressBar.getProgress(), percent);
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
                .setTitle("🗑 Delete Task")
                .setMessage("Delete \"" + task.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> { db.deleteTask(task.getId()); loadTasks(); })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onToggle(Task task) {
        task.setDone(!task.isDone());
        db.updateTask(task);
        loadTasks();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_sort_date) {
            currentSort = "date"; loadTasks(); return true;
        } else if (item.getItemId() == R.id.action_sort_priority) {
            currentSort = "priority"; loadTasks(); return true;
        }
        return super.onOptionsItemSelected(item);
    }
}