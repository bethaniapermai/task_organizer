package com.bethania.taskorganizer;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTaskActivity extends AppCompatActivity {
    private EditText etTitle, etDesc;
    private RadioGroup rgPriority;
    private Spinner spCategory;
    private Button btnDueDate, btnSave;
    private TextView tvToolbarTitle;
    private DatabaseHelper db;
    private String selectedDueDate = "";
    private boolean isEdit = false;
    private int editTaskId = -1;
    private String createdAt = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_task);

        db = new DatabaseHelper(this);
        etTitle = findViewById(R.id.etTitle);
        etDesc = findViewById(R.id.etDesc);
        rgPriority = findViewById(R.id.rgPriority);
        spCategory = findViewById(R.id.spCategory);
        btnDueDate = findViewById(R.id.btnDueDate);
        btnSave = findViewById(R.id.btnSave);
        tvToolbarTitle = findViewById(R.id.tvToolbarTitle);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        String[] categories = {"Personal", "Work", "Study", "Health", "Shopping", "Other"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        // Check if edit mode
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("task_id")) {
            isEdit = true;
            editTaskId = extras.getInt("task_id");
            createdAt = extras.getString("task_created", "");
            tvToolbarTitle.setText("Edit Task");
            btnSave.setText("Save Changes");

            etTitle.setText(extras.getString("task_title"));
            etDesc.setText(extras.getString("task_desc"));
            selectedDueDate = extras.getString("task_due", "");
            btnDueDate.setText(selectedDueDate.isEmpty() ? "Pick Due Date" : selectedDueDate);

            String priority = extras.getString("task_priority", "medium");
            if (priority.equals("high")) rgPriority.check(R.id.rbHigh);
            else if (priority.equals("low")) rgPriority.check(R.id.rbLow);
            else rgPriority.check(R.id.rbMedium);

            String category = extras.getString("task_category", "Personal");
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(category)) {
                    spCategory.setSelection(i);
                    break;
                }
            }
        } else {
            tvToolbarTitle.setText("New Task");
            createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()).format(Calendar.getInstance().getTime());
        }

        btnDueDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDueDate = String.format(Locale.getDefault(),
                        "%04d-%02d-%02d", year, month + 1, day);
                btnDueDate.setText(selectedDueDate);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSave.setOnClickListener(v -> saveTask());
    }

    private void saveTask() {
        String title = etTitle.getText().toString().trim();
        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            return;
        }

        String priority = "medium";
        int checkedId = rgPriority.getCheckedRadioButtonId();
        if (checkedId == R.id.rbHigh) priority = "high";
        else if (checkedId == R.id.rbLow) priority = "low";

        Task task = new Task(
                title,
                etDesc.getText().toString().trim(),
                priority,
                false,
                selectedDueDate,
                spCategory.getSelectedItem().toString(),
                createdAt
        );

        if (isEdit) {
            task.setId(editTaskId);
            task.setDone(getIntent().getBooleanExtra("task_done", false));
            db.updateTask(task);
            Toast.makeText(this, "Task updated!", Toast.LENGTH_SHORT).show();
        } else {
            db.insertTask(task);
            Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}