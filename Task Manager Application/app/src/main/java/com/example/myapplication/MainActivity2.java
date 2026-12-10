package com.example.myapplication;

import android.app.DatePickerDialog;                          // Calendar popup for picking a date
import android.app.TimePickerDialog;                          // Clock popup for picking a time
import android.os.Bundle;                                     // Holds saved screen state
import android.view.View;                                     // Base class of all UI elements
import android.widget.Button;                                 // Date, time and save buttons
import android.widget.EditText;                               // Title and description inputs
import android.widget.RadioGroup;                             // Priority options
import android.widget.Spinner;                                // Category drop-down
import android.widget.Toast;                                  // Short popup messages

import androidx.activity.EdgeToEdge;                          // Draw behind the status bar
import androidx.appcompat.app.AppCompatActivity;              // Base class for screens
import androidx.core.graphics.Insets;                         // Sizes of the system bars
import androidx.core.view.ViewCompat;                         // Listen for system bar sizes
import androidx.core.view.WindowCompat;                       // Control status bar icon color
import androidx.core.view.WindowInsetsCompat;                 // Info about the system bars

import com.google.android.material.appbar.MaterialToolbar;   // Top purple bar

import java.util.Calendar;                                    // Current date and time
import java.util.Locale;                                      // Number formatting rules

public class MainActivity2 extends AppCompatActivity {

    MaterialToolbar toolbar;          // Top bar with back arrow and title
    EditText taskNameInput;           // Task title input
    EditText taskDescriptionInput;    // Task description input

    Button dateButton;                // Opens the date picker
    Button timeButton;                // Opens the time picker
    Button saveTaskButton;            // Saves the task

    Spinner categorySpinner;          // Category drop-down
    RadioGroup priorityGroup;         // Priority options

    DbHelper dbHelper;                // Database helper

    String selectedDate = "";         // Date saved in the database, e.g. "2026-12-08"
    String selectedTime = "";         // Time saved in the database, e.g. "16:30"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);                 // Required first line
        EdgeToEdge.enable(this);                            // Let the purple bar go behind the status bar
        setContentView(R.layout.activity_main2);            // Show the XML design

        // Initialize database
        dbHelper = new DbHelper(this);

        // Connect XML views
        toolbar = findViewById(R.id.newTaskToolbar);
        taskNameInput = findViewById(R.id.taskNameInput);
        taskDescriptionInput = findViewById(R.id.taskDescriptionInput);

        dateButton = findViewById(R.id.dateButton);
        timeButton = findViewById(R.id.timeButton);
        saveTaskButton = findViewById(R.id.saveTaskButton);

        categorySpinner = findViewById(R.id.categorySpinner);
        priorityGroup = findViewById(R.id.priorityGroup);

        // Back arrow: close this screen and return to Home
        toolbar.setNavigationOnClickListener(v -> finish());

        // Spacing with the status bar and navigation bar
        setupSystemBars();

        // Date picker
        dateButton.setOnClickListener(v -> openDatePicker());

        // Time picker
        timeButton.setOnClickListener(v -> openTimePicker());

        // Save task
        saveTaskButton.setOnClickListener(v -> saveTask());
    }

    // Makes the purple bar extend behind the status bar,
    // and keeps the form above the phone's navigation bar
    private void setupSystemBars() {
        View root = findViewById(R.id.newTaskRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());   // Bar heights

            // Push toolbar content below the status bar; its purple color stays behind it
            toolbar.setPadding(toolbar.getPaddingLeft(), bars.top,
                    toolbar.getPaddingRight(), toolbar.getPaddingBottom());

            // Space at the bottom so the form is not hidden by the navigation bar
            v.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        // White status bar icons (clock, battery) on the purple background
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    // Opens a calendar popup; saves the date for the database and shows it on the button
    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();          // Start from today

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePicker = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {

                    // Database format: yyyy-MM-dd (months start at 0, so +1)
                    selectedDate = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            selectedYear,
                            selectedMonth + 1,
                            selectedDay
                    );

                    // Display format on the button: d/M/yyyy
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

    // Opens a clock popup; saves the time for the database and shows it on the button
    private void openTimePicker() {

        Calendar calendar = Calendar.getInstance();          // Start from the current time

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePicker = new TimePickerDialog(
                this,
                (view, selectedHour, selectedMinute) -> {

                    // Database format: 24-hour HH:mm
                    selectedTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            selectedHour,
                            selectedMinute
                    );

                    // Display format on the button: 12-hour with AM/PM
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
                false                                       // false = 12-hour clock
        );

        timePicker.show();
    }

    // Checks the inputs, then saves the task in the database
    private void saveTask() {

        String taskName = taskNameInput.getText().toString().trim();

        String taskDescription =
                taskDescriptionInput.getText().toString().trim();

        String taskCategory =
                categorySpinner.getSelectedItem().toString();

        // Validate title
        if (taskName.isEmpty()) {
            taskNameInput.setError(getString(R.string.new_error_title));
            taskNameInput.requestFocus();
            return;
        }

        // Validate date
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, R.string.new_error_date, Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate time
        if (selectedTime.isEmpty()) {
            Toast.makeText(this, R.string.new_error_time, Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected priority
        int selectedPriorityId = priorityGroup.getCheckedRadioButtonId();

        if (selectedPriorityId == -1) {                     // -1 = nothing selected
            Toast.makeText(this, R.string.new_error_priority, Toast.LENGTH_SHORT).show();
            return;
        }

        // Priority value saved in the database (kept in English on purpose)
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
            Toast.makeText(this, R.string.new_saved, Toast.LENGTH_SHORT).show();
            finish();                                       // Return to Home (it is already behind this screen)
        } else {
            Toast.makeText(this, R.string.new_save_failed, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Close the database when the screen is destroyed
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}