package com.example.myapplication;

import android.os.Bundle;              // Holds saved screen state
import android.view.View;              // Base class of all UI elements
import android.widget.LinearLayout;    // For the bottom buttons bar
import android.widget.TextView;        // For the texts

import androidx.activity.EdgeToEdge;              // Lets the app draw behind the status bar
import androidx.appcompat.app.AppCompatActivity;  // Base class for screens
import androidx.core.graphics.Insets;             // Sizes of the system bars
import androidx.core.view.ViewCompat;             // Helper to listen for system bar sizes
import androidx.core.view.WindowCompat;           // Helper to control status bar icons
import androidx.core.view.WindowInsetsCompat;     // Info about the system bars

import com.google.android.material.appbar.MaterialToolbar;          // Top purple bar
import com.google.android.material.button.MaterialButton;           // Edit & Complete buttons
import com.google.android.material.chip.Chip;                       // Category chip
import com.google.android.material.materialswitch.MaterialSwitch;   // Reminder switch

import android.content.Intent;                     // Message that carries the result back
import android.widget.Toast;                       // Short popup message
import androidx.activity.OnBackPressedCallback;    // Handles the phone back button
import androidx.appcompat.app.AlertDialog;         // Confirmation dialog

public class TaskDetailsActivity extends AppCompatActivity {
    // Key name used to send/receive the task between screens.
    // Teammates use TaskDetailsActivity.EXTRA_TASK so the name is always the same.
    public static final String EXTRA_TASK = "task";

    // Key name used to tell the previous screen that the task was deleted
    public static final String EXTRA_DELETED = "deleted";

    // The task currently shown on this screen
    private Task task;

    //   UI elements (connected to the XML in initViews)
    private MaterialToolbar toolbar;        // Top bar with back arrow and menu
    private TextView tvTitle;               // Task title
    private Chip chipCategory;              // Category chip, e.g. "Study"
    private TextView tvDate;                // Task date
    private TextView tvTime;                // Task time
    private TextView tvDescription;         // Task description
    private TextView tvPriority;            // Priority badge, e.g. "Important"
    private MaterialSwitch switchReminder;  // Reminder ON/OFF
    private MaterialButton btnEdit;         // "Edit Task" button
    private MaterialButton btnComplete;     // "Complete Task" button
    private LinearLayout bottomBar;         // Bar that holds the two buttons

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);                 // Required first line
        EdgeToEdge.enable(this);        // Draw the screen behind the status bar
        setContentView(R.layout.activity_task_details);      // Show our XML design

        initViews();        // Connect XML elements to Java variables
        setupSystemBars();  // Fix spacing with status bar and navigation bar
        // Receive the task sent from the previous screen
        task = (Task) getIntent().getSerializableExtra(EXTRA_TASK);

        // Safety check: if no task was sent, close the screen to avoid a crash
        if (task == null) {
            finish();
            return;
        }

        showTask(); // Put the task data into the UI
        setupActions(); // Set what each button does
    }

    // Connects each variable to its element in the XML using its id
    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTitle = findViewById(R.id.tvTitle);
        chipCategory = findViewById(R.id.chipCategory);
        tvDate = findViewById(R.id.tvDate);
        tvTime = findViewById(R.id.tvTime);
        tvDescription = findViewById(R.id.tvDescription);
        tvPriority = findViewById(R.id.tvPriority);
        switchReminder = findViewById(R.id.switchReminder);
        btnEdit = findViewById(R.id.btnEdit);
        btnComplete = findViewById(R.id.btnComplete);
        bottomBar = findViewById(R.id.bottomBar);
    }

    // Fills each UI element with the task data
    private void showTask() {
        tvTitle.setText(task.getTitle());                 // Title
        chipCategory.setText(task.getCategory());         // Category, e.g."Study"
        tvDate.setText(task.getDisplayDate());            // "2026-12-08" shown as "Dec 8, 2026"
        tvTime.setText(task.getDisplayTime());            // "16:30" shown as "4:30 PM"
        tvDescription.setText(task.getDescription());     // Description
        tvPriority.setText(task.getPriority());           // Priority, e.g."Important"
        switchReminder.setChecked(task.isReminder());     // Reminder ON or OFF
    }

    // Sets what happens when the user taps each button
    private void setupActions() {

        // Back arrow in the toolbar: go back and send the task (reminder may have changed)
        toolbar.setNavigationOnClickListener(v -> returnResult(false));

        // Phone back button/gesture: same as the back arrow, so no change is lost
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                returnResult(false);
            }
        });

        // 3-dots menu: check which item was tapped by its id
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_delete) {
                confirmDelete();      // Ask before deleting
                return true;          // true = we handled this click
            }
            return false;             // false = not our item
        });

        // Reminder switch: save the new ON/OFF value inside the task
        switchReminder.setOnCheckedChangeListener((buttonView, isChecked) ->
                task.setReminder(isChecked));

        // Complete button: mark the task as done, show a message, then go back
        btnComplete.setOnClickListener(v -> {
            task.setCompleted(true);
            Toast.makeText(this, R.string.details_completed_msg, Toast.LENGTH_SHORT).show();
            returnResult(false);
        });

        // Edit button: temporary message until we link the teammate's edit screen (step 11)
        btnEdit.setOnClickListener(v ->
                Toast.makeText(this, R.string.details_edit_soon, Toast.LENGTH_SHORT).show());
    }

    // Shows a dialog to confirm deleting, so the user doesn't delete by mistake
    private void confirmDelete() {
        new AlertDialog.Builder(this)
          .setMessage(R.string.details_delete_confirm)                                 // Question
          .setPositiveButton(R.string.details_delete, (dialog, which) -> returnResult(true)) // Yes: delete
          .setNegativeButton(R.string.details_cancel, null)                            // No: just close dialog
          .show();
    }

    // Sends the task back to the previous screen and closes this screen
    // deleted = true tells the previous screen to remove the task from the list
    private void returnResult(boolean deleted) {
        Intent data = new Intent();                   // Empty message to carry the result
        data.putExtra(EXTRA_TASK, task);              // Put the (maybe updated) task
        data.putExtra(EXTRA_DELETED, deleted);        // Put the delete flag
        setResult(RESULT_OK, data);                   // Mark the result as successful
        finish();                                     // Close this screen
    }

    // Makes the purple bar extend behind the status bar (like the design)
    // and keeps the buttons above the phone's navigation bar
    private void setupSystemBars() {
        int padding16 = dpToPx(16);                         // Original bottom bar padding

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            // Get the heights of the status bar (top) and navigation bar (bottom)
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            // Push toolbar content down below the status bar; purple color stays behind it
            toolbar.setPadding(toolbar.getPaddingLeft(), bars.top,
                    toolbar.getPaddingRight(), toolbar.getPaddingBottom());

            // Keep 16dp padding + extra space for the navigation bar
            bottomBar.setPadding(padding16, padding16, padding16, padding16 + bars.bottom);

            return insets;
        });

        // White status bar icons (clock, battery) on the purple background
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    // Converts dp (design unit) to pixels (screen unit)
    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}