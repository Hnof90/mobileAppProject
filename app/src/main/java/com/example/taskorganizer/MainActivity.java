package com.example.taskorganizer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    Button all;
    Button study;
    Button programming;
    CheckBox task1;
    CheckBox task2;
    CheckBox task3;
    Button addTaskButton;
    TextView progressText;
    LinearLayout progressSection;
    LinearLayout tasksContainer;
    TextView emptyMessage;
    LinearLayout filter;
    LinearLayout studyTaskCard;
    LinearLayout programmingTaskCard;
    LinearLayout projectTaskCard;
    Button selectedButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        addTaskButton = findViewById(R.id.addTaskButton);
        progressText = findViewById(R.id.progressText);
        task1 = findViewById(R.id.task1);
        task2 = findViewById(R.id.task2);
        task3 = findViewById(R.id.task3);
        progressSection = findViewById(R.id.progressSection);
        tasksContainer = findViewById(R.id.tasksContainer);
        emptyMessage = findViewById(R.id.emptyMessage);
        filter= findViewById(R.id.filter);
        all=findViewById(R.id.buttonAll);
        study=findViewById(R.id.buttonStudy);
        programming=findViewById(R.id.buttonProgramming);
        studyTaskCard = findViewById(R.id.studyTaskCard);
        programmingTaskCard = findViewById(R.id.programmingTaskCard);
        projectTaskCard = findViewById(R.id.projectTaskCard);



        all.setOnClickListener(v -> {
            studyTaskCard.setVisibility(View.VISIBLE);
            programmingTaskCard.setVisibility(View.VISIBLE);
            projectTaskCard.setVisibility(View.VISIBLE);

            updateFilterButtonColors(
                    all, all, study, programming
            );
        });

        study.setOnClickListener(v -> {
            studyTaskCard.setVisibility(View.VISIBLE);
            programmingTaskCard.setVisibility(View.GONE);
            projectTaskCard.setVisibility(View.GONE);
            updateFilterButtonColors(
                    study, all, study, programming
            );
        });


        programming.setOnClickListener(v -> {
            studyTaskCard.setVisibility(View.GONE);
            programmingTaskCard.setVisibility(View.VISIBLE);
            projectTaskCard.setVisibility(View.GONE);
            updateFilterButtonColors(
                    programming, all, study, programming
            );
        });

        CheckBox[] tasks = {task1, task2, task3};

        for (CheckBox task : tasks) {
            task.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int completed = 0;

                for (CheckBox item : tasks) {
                    if (item.isChecked()) {
                        completed++;
                    }
                }

                int total = tasks.length;
                int percentage = total == 0 ? 0 : (completed * 100) / total;

                progressText.setText(
                        completed + " of " + total + " • " + percentage + "%"
                );
            });
        }
        Button[] dateButtons = {
                findViewById(R.id.button7),
                findViewById(R.id.button8),
                findViewById(R.id.button9),
                findViewById(R.id.button10),
                findViewById(R.id.button11)
        };


        for (int i = 0; i < dateButtons.length; i++) {
            final int selectedIndex = i;

            dateButtons[i].setOnClickListener(view -> {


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

                dateButtons[selectedIndex].setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.parseColor("#E8DDFB")
                        )
                );
                dateButtons[selectedIndex].setTextColor(
                        android.graphics.Color.parseColor("#49347F")
                );


                if (selectedIndex == 1) {
                    progressSection.setVisibility(View.VISIBLE);
                    tasksContainer.setVisibility(View.VISIBLE);
                    emptyMessage.setVisibility(View.GONE);

                } else {
                    progressSection.setVisibility(View.GONE);
                    tasksContainer.setVisibility(View.GONE);
                    emptyMessage.setVisibility(View.VISIBLE);
                }
            });
        }
        Intent intent =new Intent(this, MainActivity2.class);
        addTaskButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(intent);
            }
        });



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                });
    }

    void updateFilterButtonColors (Button selectedButton,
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
                button.setTextColor(
                        android.graphics.Color.WHITE
                );
            } else {
                button.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                android.graphics.Color.parseColor("#F0E8FF")
                        )
                );
                button.setTextColor(
                        android.graphics.Color.parseColor("#49347F")
                );
            }
        }
    }
}