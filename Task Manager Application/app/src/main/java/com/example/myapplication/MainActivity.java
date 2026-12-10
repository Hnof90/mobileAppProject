package com.example.myapplication;

import android.content.Intent;                                          // Message used to open screens
import android.os.Bundle;                                               // Holds saved screen state
import android.view.View;                                               // Base class of all UI elements
import android.widget.Button;                                           // Buttons
import android.widget.CheckBox;                                         // Checkbox inside each task card
import android.widget.LinearLayout;                                     // Sections and the cards container
import android.widget.TextView;                                         // Texts

import androidx.activity.EdgeToEdge;                                    // Draw behind system bars
import androidx.activity.result.ActivityResultLauncher;                 // Opens a screen and waits for its result
import androidx.activity.result.contract.ActivityResultContracts;      // Type of result we wait for
import androidx.appcompat.app.AppCompatActivity;                        // Base class for screens
import androidx.core.graphics.Insets;                                   // Sizes of the system bars
import androidx.core.view.ViewCompat;                                   // Listen for system bar sizes
import androidx.core.view.WindowInsetsCompat;                           // Info about the system bars

import java.util.ArrayList;                                             // List of tasks

public class MainActivity extends AppCompatActivity {

    // ===== UI elements =====
    Button all;                          // "All" filter button
    Button study;                        // "Study" filter button
    Button programming;                  // "Programming" filter button
    Button addTaskButton;                // "+" button
    TextView progressText;               // "x of y • z%" text
    LinearLayout progressSection;        // Progress card
    LinearLayout tasksContainer;         // Holds the task cards (filled from the database)
    TextView emptyMessage;               // Shown when there are no tasks to display

    // ===== Data =====
    DbHelper dbHelper;                                  // Database helper
    ArrayList<Task> dayTasks = new ArrayList<>();       // Tasks of the selected day (all categories)

    // Database dates of the 5 day buttons (same order as button7 ... button11)
    String[] dayDates = {"2026-12-07", "2026-12-08", "2026-12-09", "2026-12-10", "2026-12-11"};
    String selectedDate = "2026-12-08";                 // Dec 8 is selected when the screen opens
    String selectedCategory = "All";                    // "All", "Study" or "Programming"

    ActivityResultLauncher<Intent> detailsLauncher;     // Opens Task Details and receives its result

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);              // Required first line
        EdgeToEdge.enable(this);                         // Draw behind system bars
        setContentView(R.layout.activity_main);          // Show the XML design

        dbHelper = new DbHelper(this);                   // Open the database

        // Connect XML elements to Java variables
        addTaskButton = findViewById(R.id.addTaskButton);
        progressText = findViewById(R.id.progressText);
        progressSection = findViewById(R.id.progressSection);
        tasksContainer = findViewById(R.id.tasksContainer);
        emptyMessage = findViewById(R.id.emptyMessage);
        all = findViewById(R.id.buttonAll);
        study = findViewById(R.id.buttonStudy);
        programming = findViewById(R.id.buttonProgramming);

        // Result from Task Details: save the change in the database
        // (the list reloads in onResume, which runs right after this)
        detailsLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // Ignore if Task Details sent nothing back
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) return;

                    // Read the task and the delete flag sent back by Task Details
                    Task updated = (Task) result.getData().getSerializableExtra(TaskDetailsActivity.EXTRA_TASK);
                    boolean deleted = result.getData().getBooleanExtra(TaskDetailsActivity.EXTRA_DELETED, false);
                    if (updated == null) return;

                    if (deleted) {
                        dbHelper.deleteTask(updated.getId());                               // Remove it from the database
                    } else {
                        dbHelper.markTaskCompleted(updated.getId(), updated.isCompleted()); // Save completed / not completed
                    }
                });

        // Filter buttons: remember the category, color the buttons, redraw the cards
        all.setOnClickListener(v -> {
            selectedCategory = "All";
            updateFilterButtonColors(all, all, study, programming);
            showTasks();
        });

        study.setOnClickListener(v -> {
            selectedCategory = "Study";
            updateFilterButtonColors(study, all, study, programming);
            showTasks();
        });

        programming.setOnClickListener(v -> {
            selectedCategory = "Programming";
            updateFilterButtonColors(programming, all, study, programming);
            showTasks();
        });

        // Date buttons (Mon 7 to Fri 11)
        Button[] dateButtons = {
                findViewById(R.id.button7),
                findViewById(R.id.button8),
                findViewById(R.id.button9),
                findViewById(R.id.button10),
                findViewById(R.id.button11)
        };

        for (int i = 0; i < dateButtons.length; i++) {
            final int selectedIndex = i;                 // Needed inside the lambda

            dateButtons[i].setOnClickListener(view -> {

                // Reset all date buttons to the normal colors
                for (Button dateButton : dateButtons) {
                    dateButton.setBackgroundTintList(
                            android.content.res.ColorStateList.valueOf(
                                    android.graphics.Color.parseColor("#F5F1FA")
                            )
                    );
                    dateButton.setTextColor(
                            android.graphics.Color.parseColor("#30205F")
                    );
                }

                // Highlight the selected date button
                dateButtons[selectedIndex].setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.parseColor("#E8DDFB")
                        )
                );
                dateButtons[selectedIndex].setTextColor(
                        android.graphics.Color.parseColor("#49347F")
                );

                // Load the tasks of the chosen day from the database
                selectedDate = dayDates[selectedIndex];
                loadTasks();
            });
        }

        // "+" button opens the New Task screen (the list reloads in onResume when it closes)
        addTaskButton.setOnClickListener(v ->
                startActivity(new Intent(this, MainActivity2.class)));

        // Keep content away from the status bar and navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
    }

    // Runs every time the screen appears (first open, and after returning from another screen)
    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();                                     // Always show the latest data
    }

    // Reads the tasks of the selected day from the database, then shows them
    void loadTasks() {
        dayTasks = dbHelper.getTasksByDate(selectedDate);
        showTasks();
    }

    // Builds one card per task (only the selected category) and updates the progress
    void showTasks() {
        tasksContainer.removeAllViews();                 // Remove the old cards first
        int shown = 0;                                   // Number of cards added

        for (Task task : dayTasks) {
            // Skip tasks of other categories (unless "All" is selected)
            if (!selectedCategory.equals("All") && !task.getCategory().equals(selectedCategory)) continue;

            // Make a new card from the item_task.xml template
            View card = getLayoutInflater().inflate(R.layout.item_task, tasksContainer, false);
            CheckBox taskCheck = card.findViewById(R.id.taskCheck);
            TextView taskInfo = card.findViewById(R.id.taskInfo);

            // The database decides each box's state, so Android must not restore old states
            // (all cards share the same ids, so a restored state could land on the wrong card)
            taskCheck.setSaveEnabled(false);
            taskCheck.setId(View.generateViewId());          // Give each checkbox its own unique id

            // Fill the card with this task's data
            taskCheck.setText(task.getTitle());
            taskCheck.setChecked(task.isCompleted());    // Set BEFORE the listener so it does not fire now
            taskInfo.setText(task.getDisplayTime() + "  •  " + task.getCategory());

            // Checkbox: save completed / not completed in the database, then update the progress
            taskCheck.setOnCheckedChangeListener((buttonView, isChecked) -> {
                task.setCompleted(isChecked);
                dbHelper.markTaskCompleted(task.getId(), isChecked);
                updateProgress();
            });

            // Tapping the card opens Task Details with this task
            card.setOnClickListener(v -> openTaskDetails(task));

            tasksContainer.addView(card);                // Put the card on the screen
            shown++;
        }

        // Empty message: no tasks this day, or none in the chosen category
        if (dayTasks.isEmpty()) {
            emptyMessage.setText(R.string.home_no_tasks_day);
            emptyMessage.setVisibility(View.VISIBLE);
        } else if (shown == 0) {
            emptyMessage.setText(R.string.home_no_tasks_category);
            emptyMessage.setVisibility(View.VISIBLE);
        } else {
            emptyMessage.setVisibility(View.GONE);
        }

        // Progress card only appears when the day has tasks
        progressSection.setVisibility(dayTasks.isEmpty() ? View.GONE : View.VISIBLE);
        updateProgress();
    }

    // Counts completed tasks of the selected day and shows "x of y • z%"
    void updateProgress() {
        int completed = 0;
        for (Task task : dayTasks) {
            if (task.isCompleted()) completed++;
        }
        int total = dayTasks.size();
        int percentage = total == 0 ? 0 : (completed * 100) / total;   // Avoid dividing by zero
        progressText.setText(completed + " of " + total + " • " + percentage + "%");
    }

    // Sends the selected task to the Task Details screen and opens it
    void openTaskDetails(Task task) {
        Intent intent = new Intent(this, TaskDetailsActivity.class);   // Target screen
        intent.putExtra(TaskDetailsActivity.EXTRA_TASK, task);         // Attach the task (same key on both sides)
        detailsLauncher.launch(intent);                                // Open and wait for the result
    }

    // Colors the selected filter button dark purple and the others light purple
    void updateFilterButtonColors(Button selectedButton,
                                  Button all,
                                  Button study,
                                  Button programming) {

        Button[] buttons = {all, study, programming};

        for (Button button : buttons) {
            if (button == selectedButton) {
                button.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.parseColor("#49347F")
                        )
                );
                button.setTextColor(android.graphics.Color.WHITE);
            } else {
                button.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.parseColor("#F0E8FF")
                        )
                );
                button.setTextColor(android.graphics.Color.parseColor("#49347F"));
            }
        }
    }

    // Close the database when the screen is destroyed
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}