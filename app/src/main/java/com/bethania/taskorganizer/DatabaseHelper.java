package com.bethania.taskorganizer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "taskorganizer.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE = "tasks";

    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESC = "description";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_DONE = "isDone";
    public static final String COL_DUE = "dueDate";
    public static final String COL_CATEGORY = "category";
    public static final String COL_CREATED = "createdAt";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_DESC + " TEXT, " +
                COL_PRIORITY + " TEXT NOT NULL, " +
                COL_DONE + " INTEGER DEFAULT 0, " +
                COL_DUE + " TEXT, " +
                COL_CATEGORY + " TEXT NOT NULL, " +
                COL_CREATED + " TEXT NOT NULL)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public long insertTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, task.getTitle());
        values.put(COL_DESC, task.getDescription());
        values.put(COL_PRIORITY, task.getPriority());
        values.put(COL_DONE, task.isDone() ? 1 : 0);
        values.put(COL_DUE, task.getDueDate());
        values.put(COL_CATEGORY, task.getCategory());
        values.put(COL_CREATED, task.getCreatedAt());
        long id = db.insert(TABLE, null, values);
        db.close();
        return id;
    }

    public List<Task> getAllTasks(String sortBy) {
        List<Task> tasks = new ArrayList<>();
        String orderBy;
        if (sortBy.equals("priority")) {
            orderBy = "CASE " + COL_PRIORITY +
                    " WHEN 'high' THEN 1 WHEN 'medium' THEN 2 ELSE 3 END";
        } else {
            orderBy = COL_CREATED + " DESC";
        }
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE, null, null, null, null, null, orderBy);
        if (cursor.moveToFirst()) {
            do {
                tasks.add(cursorToTask(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    public List<Task> getTasksByStatus(boolean isDone) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE, null,
                COL_DONE + "=?",
                new String[]{isDone ? "1" : "0"},
                null, null, COL_CREATED + " DESC");
        if (cursor.moveToFirst()) {
            do {
                tasks.add(cursorToTask(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    public List<Task> getTasksByPriority(String priority) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE priority = ? ORDER BY createdAt DESC",
                new String[]{priority});
        if (cursor.moveToFirst()) {
            do { tasks.add(cursorToTask(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    public List<Task> getTasksByCategory(String category) {
        List<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE category = ? ORDER BY createdAt DESC",
                new String[]{category});
        if (cursor.moveToFirst()) {
            do { tasks.add(cursorToTask(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return tasks;
    }

    public int updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, task.getTitle());
        values.put(COL_DESC, task.getDescription());
        values.put(COL_PRIORITY, task.getPriority());
        values.put(COL_DONE, task.isDone() ? 1 : 0);
        values.put(COL_DUE, task.getDueDate());
        values.put(COL_CATEGORY, task.getCategory());
        int rows = db.update(TABLE, values, COL_ID + "=?",
                new String[]{String.valueOf(task.getId())});
        db.close();
        return rows;
    }

    public void deleteTask(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int getTotalCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE, null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    public int getDoneCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE + " WHERE " + COL_DONE + "=1", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        db.close();
        return count;
    }

    private Task cursorToTask(Cursor cursor) {
        Task task = new Task();
        task.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
        task.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)));
        task.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)));
        task.setPriority(cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)));
        task.setDone(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DONE)) == 1);
        task.setDueDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_DUE)));
        task.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)));
        task.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED)));
        return task;
    }
}