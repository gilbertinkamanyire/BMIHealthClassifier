package com.smarthealth.bmi.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.smarthealth.bmi.R;
import com.smarthealth.bmi.adapters.HealthLogAdapter;
import com.smarthealth.bmi.database.DatabaseClient;
import com.smarthealth.bmi.models.HealthLog;
import com.smarthealth.bmi.utils.BottomNavHelper;
import com.smarthealth.bmi.utils.SessionManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class LogsActivity extends AppCompatActivity {
    private HealthLogAdapter adapter;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logs);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        RecyclerView rvLogs = findViewById(R.id.rvLogs);
        rvLogs.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HealthLogAdapter();
        adapter.setOnItemClickListener(this::openDetail);
        rvLogs.setAdapter(adapter);

        findViewById(R.id.btnViewProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });

        BottomNavigationView navView = findViewById(R.id.bottom_navigation);
        BottomNavHelper.setup(this, navView, R.id.nav_logs);

        loadLogs();
    }

    private void openDetail(HealthLog log) {
        Intent intent = new Intent(this, LogDetailActivity.class);
        intent.putExtra("LOG_ID", log.id);
        startActivity(intent);
    }

    private void loadLogs() {
        new Thread(() -> {
            int userId = sessionManager.getUserId();
            List<HealthLog> logs = DatabaseClient.getInstance(this)
                    .getAppDatabase().healthLogDao().getAllByUser(userId);
            runOnUiThread(() -> adapter.setLogs(logs));
        }).start();
    }
}
