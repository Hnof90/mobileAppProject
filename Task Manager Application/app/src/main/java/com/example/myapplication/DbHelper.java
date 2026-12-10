package com.example.myapplication;

import android.content.ContentValues;                       // Holds column values for insert/update
import android.content.Context;                             // Needed to create the database
import android.database.Cursor;                             // NEW: reads rows returned by a query
import android.database.sqlite.SQLiteDatabase;              // The database object
import android.database.sqlite.SQLiteOpenHelper;            // Base class that creates/opens the database

import androidx.annotation.Nullable;                        // Marks a parameter that can be null

import java.util.ArrayList;                                 // NEW: list of tasks returned to the Home screen

// Creates the TASKS.db database and provides methods to work with the TASKS table
public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "TASKS.db";   // Database file name
    private static final int DATABASE_VERSION = 2;            // NEW: 2 = rebuild the table once and add the sample tasks

    private static final String TABLE_TASKS = "TASKS";        // Table name

    // Column names
    private static final String COL_TASK_NAME = "TaskName";
    private static final String COL_TASK_ID = "TaskID";
    private static final String COL_TASK_CATEGORY = "TaskCategory";
    private static final String COL_TASK_DATE = "TaskDate";
    private static final String COL_TASK_TIME = "TaskTime";
    private static final String COL_TASK_DESCRIPTION = "TaskDescription";
    private static final String COL_TASK_PRIORITY = "TaskPriority";
    private static final String COL_TASK_COMPLETED = "IsCompleted";

    public DbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Runs once, the first time the database is created: builds the TASKS table
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TASKS + " ("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "   // Unique id, generated automatically
                + COL_TASK_NAME + " TEXT, "
                + COL_TASK_CATEGORY + " TEXT, "
                + COL_TASK_DATE + " TEXT, "
                + COL_TASK_TIME + " TEXT, "
                + COL_TASK_DESCRIPTION + " TEXT, "
                + COL_TASK_PRIORITY + " TEXT, "
                + COL_TASK_COMPLETED + " INTEGER DEFAULT 0"              // 0 = not completed, 1 = completed
                + ")";

        db.execSQL(createTable);

        // NEW: sample tasks so the Home screen is not empty on first launch
        insertSample(db, "Review Android Lecture", "Study", "2026-12-08", "16:30",
                "Review the Android lecture content and summarize the key points to prepare for the exam.",
                "Important");
        insertSample(db, "Submit Programming Assignment", "Programming", "2026-12-08", "18:00",
                "Finish the remaining questions and upload the assignment before the deadline.",
                "Urgent");
        insertSample(db, "Buy Project Supplies", "Project", "2026-12-08", "20:00",
                "Buy the materials needed for the course project.",
                "Normal");
    }

    // Runs when DATABASE_VERSION increases: deletes the old table and creates the new one
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);   // Remove the old table
        onCreate(db);                                         // Create it again (with the sample tasks)
    }

    // NEW: inserts one sample task (uses the db given by onCreate, not getWritableDatabase)
    private void insertSample(SQLiteDatabase db, String name, String category, String date,
                              String time, String description, String priority) {
        ContentValues values = new ContentValues();
        values.put(COL_TASK_NAME, name);
        values.put(COL_TASK_CATEGORY, category);
        values.put(COL_TASK_DATE, date);
        values.put(COL_TASK_TIME, time);
        values.put(COL_TASK_DESCRIPTION, description);
        values.put(COL_TASK_PRIORITY, priority);
        values.put(COL_TASK_COMPLETED, 0);
        db.insert(TABLE_TASKS, null, values);
    }

    // Adds a new task; returns true if it was saved
    public boolean addTask(
            String taskName,
            String taskCategory,
            String taskDate,
            String taskTime,
            String taskDescription,
            String taskPriority) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_TASK_NAME, taskName);
        values.put(COL_TASK_CATEGORY, taskCategory);
        values.put(COL_TASK_DATE, taskDate);
        values.put(COL_TASK_TIME, taskTime);
        values.put(COL_TASK_DESCRIPTION, taskDescription);
        values.put(COL_TASK_PRIORITY, taskPriority);
        values.put(COL_TASK_COMPLETED, 0);                    // New tasks start as not completed

        long result = db.insert(TABLE_TASKS, null, values);   // Returns -1 if it failed

        return result != -1;
    }

    // NEW: returns all tasks of one day (date as "yyyy-MM-dd"), sorted by time
    public ArrayList<Task> getTasksByDate(String date) {
        ArrayList<Task> tasks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_TASKS,
                null,                                          // null = all columns
                COL_TASK_DATE + " = ?",                        // Only rows of this date
                new String[]{date},
                null, null,
                COL_TASK_TIME + " ASC"                         // Earliest time first
        );

        // Turn each row into a Task object
        while (cursor.moveToNext()) {
            Task task = new Task(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DESCRIPTION)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_TIME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_CATEGORY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_TASK_PRIORITY)),
                    false                                      // Reminder is not stored in the database
            );
            task.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_COMPLETED)) == 1);
            tasks.add(task);
        }

        cursor.close();                                        // Always close the cursor
        return tasks;
    }

    // Marks a task as completed or not completed; returns true if a row was updated
    public boolean markTaskCompleted(int taskId, boolean isCompleted) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_COMPLETED, isCompleted ? 1 : 0);

        int rowUpdated = db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ?",                          // Only the row with this id
                new String[]{String.valueOf(taskId)}
        );
        return rowUpdated > 0;
    }

    // Updates all the data of a task; returns true if a row was updated
    public boolean editTask(int taskId,
                            String taskName,
                            String taskCategory,
                            String taskDate,
                            String taskTime,
                            String taskDescription,
                            String taskPriority) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_NAME, taskName);
        values.put(COL_TASK_CATEGORY, taskCategory);
        values.put(COL_TASK_DATE, taskDate);
        values.put(COL_TASK_TIME, taskTime);
        values.put(COL_TASK_DESCRIPTION, taskDescription);
        values.put(COL_TASK_PRIORITY, taskPriority);

        int rowUpdated = db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ?",                          // Only the row with this id
                new String[]{String.valueOf(taskId)}
        );
        return rowUpdated > 0;
    }

    // NEW: deletes a task; returns true if a row was deleted
    public boolean deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(
                TABLE_TASKS,
                COL_TASK_ID + " = ?",                          // Only the row with this id
                new String[]{String.valueOf(taskId)}
        );
        return rowsDeleted > 0;
    }
}