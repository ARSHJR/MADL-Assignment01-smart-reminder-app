package com.example.reminder_assignment;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;

import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private EditText etTitle, etDescription, etTime, etCategory;
    private TextView tvLocation;
    private Button btnGetLocation, btnAddReminder, btnViewReminders;

    private String currentLocation = "";
    private FusedLocationProviderClient fusedLocationClient;
    private DBHelper dbHelper;

    private static final int PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etTime = findViewById(R.id.etTime);
        etCategory = findViewById(R.id.etCategory);
        tvLocation = findViewById(R.id.tvLocation);
        btnGetLocation = findViewById(R.id.btnGetLocation);
        btnAddReminder = findViewById(R.id.btnAddReminder);
        btnViewReminders = findViewById(R.id.btnViewReminders);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        dbHelper = new DBHelper(this);

        btnGetLocation.setOnClickListener(v -> checkPermissionsAndGetLocation());

        btnAddReminder.setOnClickListener(v -> saveReminder());

        btnViewReminders.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewRemindersActivity.class);
            startActivity(intent);
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1002);
        }

        scheduleReminderWorker();
    }

    private void checkPermissionsAndGetLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 
                PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    currentLocation = location.getLatitude() + ", " + location.getLongitude();
                    tvLocation.setText("Location: " + currentLocation);
                } else {
                    // Fallback if last location is null
                    currentLocation = "0.0, 0.0";
                    tvLocation.setText("Location: 0.0, 0.0 (GPS not ready)");
                    Toast.makeText(MainActivity.this, "Last location unknown. Using default coordinates.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void saveReminder() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String time = etTime.getText().toString().trim();
        String category = etCategory.getText().toString().trim();

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a Title", Toast.LENGTH_SHORT).show();
            return;
        }
        if (description.isEmpty()) {
            Toast.makeText(this, "Please enter a Description", Toast.LENGTH_SHORT).show();
            return;
        }
        if (time.isEmpty()) {
            Toast.makeText(this, "Please enter a Time", Toast.LENGTH_SHORT).show();
            return;
        }
        if (category.isEmpty()) {
            Toast.makeText(this, "Please enter a Category", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentLocation.isEmpty()) {
            Toast.makeText(this, "Please tap 'Get Current Location' first", Toast.LENGTH_SHORT).show();
            return;
        }

        ReminderModel reminder = new ReminderModel(title, description, time, currentLocation, category);
        long id = dbHelper.addReminder(reminder);

        if (id != -1) {
            Toast.makeText(this, "Reminder Added Successfully", Toast.LENGTH_SHORT).show();
            clearInputs();
        } else {
            Toast.makeText(this, "Failed to Add Reminder", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearInputs() {
        etTitle.setText("");
        etDescription.setText("");
        etTime.setText("");
        etCategory.setText("");
        tvLocation.setText("Location: Not set");
        currentLocation = "";
    }

    private void scheduleReminderWorker() {
        PeriodicWorkRequest reminderWorkRequest =
                new PeriodicWorkRequest.Builder(ReminderWorker.class, 15, TimeUnit.MINUTES)
                        .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "ReminderWork_46",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderWorkRequest
        );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
