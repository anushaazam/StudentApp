package com.example.studentcard;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Tap "Student Card" -> open ProfileActivity
        findViewById(R.id.cardProfile).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class)));

        // Courses, Attendance and Results -> open StudentDataActivity on the right tab
        findViewById(R.id.cardCourses).setOnClickListener(v -> openData(0));
        findViewById(R.id.cardAttendance).setOnClickListener(v -> openData(1));
        findViewById(R.id.cardResults).setOnClickListener(v -> openData(2));
    }

    private void openData(int tab) {
        Intent i = new Intent(MainActivity.this, StudentDataActivity.class);
        i.putExtra("tab", tab);
        startActivity(i);
    }
}