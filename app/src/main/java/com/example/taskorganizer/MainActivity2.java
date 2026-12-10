
package com.example.taskorganizer;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity2 extends AppCompatActivity {

    EditText taskNameInput;
    EditText taskDescriptionInput;

    Button dateButton;
    Button timeButton;
    Button saveTaskButton;

    Spinner categorySpinner;
    RadioGroup priorityGroup;

    DbHelper dbHelper;

    String selectedDate = "";
    String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // Initialize database
        dbHelper = new DbHelper(this);

        // Connect XML views
        taskNameInput = findViewById(R.id.taskNameInput);
        taskDescriptionInput = findViewById(R.id.taskDescriptionInput);

        dateButton = findViewById(R.id.dateButton);
        timeButton = findViewById(R.id.timeButton);
        saveTaskButton = findViewById(R.id.saveTaskButton);

        categorySpinner = findViewById(R.id.categorySpinner);
        priorityGroup = findViewById(R.id.priorityGroup);

        // Date picker
        dateButton.setOnClickListener(v -> openDatePicker());

        // Time picker
        timeButton.setOnClickListener(v -> openTimePicker());

        // Save task
        saveTaskButton.setOnClickListener(v -> saveTask());
    }

    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    selectedDate = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    dateButton.setText(
                            String.format(
                                    Locale.getDefault(),
                                    "%d/%d/%d",
                                    selectedDay,
                                    selectedMonth + 1,
                                    selectedYear
                            )
                    );
                },
                year,
                month,
                day
        );

        datePicker.show();
    }

    private void openTimePicker() {

        Calendar calendar = Calendar.getInstance();

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    selectedTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    String displayTime = String.format(
                            Locale.US,
                            "%d:%02d %s",
                            (selectedHour % 12 == 0)
                                    ? 12 : selectedHour % 12,
                            selectedMinute,
                            selectedHour >= 12 ? "PM" : "AM"
                    );

                    timeButton.setText(displayTime);
                },
                hour,
                minute,
                false
        );

        timePicker.show();
    }

    private void saveTask() {

        String taskName = taskNameInput.getText().toString().trim();

        String taskDescription =
                taskDescriptionInput.getText().toString().trim();

        String taskCategory =
                categorySpinner.getSelectedItem().toString();

        // Validate title
        if (taskName.isEmpty()) {
            taskNameInput.setError("Task title is required");
            taskNameInput.requestFocus();
            return;
        }

        // Validate date
        if (selectedDate.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please select a date",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Validate time
        if (selectedTime.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please select a time",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Get selected priority
        int selectedPriorityId = priorityGroup.getCheckedRadioButtonId();

        if (selectedPriorityId == -1) {
            Toast.makeText(
                    this,
                    "Please select a priority",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String taskPriority;

        if (selectedPriorityId == R.id.priorityNormal) {
            taskPriority = "Normal";
        } else if (selectedPriorityId == R.id.priorityImportant) {
            taskPriority = "Important";
        } else {
            taskPriority = "Urgent";
        }

        // Insert task into SQLite
        boolean inserted = dbHelper.addTask(
                taskName,
                taskCategory,
                selectedDate,
                selectedTime,
                taskDescription,
                taskPriority
        );

        if (inserted) {

            Toast.makeText(
                    this,
                    "Task added successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Return to home page
            Intent intent = new Intent(
                    MainActivity2.this,
                    MainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to save task",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
