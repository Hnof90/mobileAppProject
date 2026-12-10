package com.example.taskorganizer;
import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME="TASKS.db";
    private static final int DATABASE_VERSION=1;

    private static final String TABLE_TASKS="TASKS";

    private static final String COL_TASK_NAME="TaskName";
    private static final String COL_TASK_ID="TaskID";
    private static final String COL_TASK_CATEGORY="TaskCategory";
    private static final String COL_TASK_DATE="TaskDate";
    private static final String COL_TASK_TIME="TaskTime";
    private static final String COL_TASK_DESCRIPTION="TaskDescription";
    private static final String COL_TASK_PRIORITY="TaskPriority";
    private static final String COL_TASK_COMPLETED="IsCompleted";

    public DbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_TASKS + " ("
                + COL_TASK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TASK_NAME + " TEXT, "
                + COL_TASK_CATEGORY + " TEXT, "
                + COL_TASK_DATE + " TEXT, "
                + COL_TASK_TIME + " TEXT, "
                + COL_TASK_DESCRIPTION + " TEXT, "
                + COL_TASK_PRIORITY + " TEXT, "
                + COL_TASK_COMPLETED + " INTEGER DEFAULT 0"
                + ")";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
    public boolean markTaskCompleted(int taskId, boolean isCompleted){
        SQLiteDatabase db =this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_COMPLETED, isCompleted ? 1:0 );

        int rowUpdated= db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ?",
                new String[]{String.valueOf(taskId)}
        );
        return rowUpdated>0;

    }

    public boolean editeTask(int taskId,
                             String taskName,
                             String taskCategory,
                             String taskDate ,
                             String taskTime ,
                             String taskDescription,
                             String taskPriority ){

        SQLiteDatabase db =this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TASK_NAME,taskName );
        values.put(COL_TASK_CATEGORY,taskCategory );
        values.put(COL_TASK_DATE,taskDate );
        values.put(COL_TASK_TIME,taskTime );
        values.put(COL_TASK_DESCRIPTION,taskDescription );
        values.put(COL_TASK_PRIORITY,taskPriority );

        int rowUpdated= db.update(
                TABLE_TASKS,
                values,
                COL_TASK_ID + " = ?",
                new String[]{String.valueOf(taskId)}
        );
        return rowUpdated>0;
    }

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
        values.put(COL_TASK_COMPLETED, 0);

        long result = db.insert(TABLE_TASKS, null, values);

        return result != -1;
    }


}