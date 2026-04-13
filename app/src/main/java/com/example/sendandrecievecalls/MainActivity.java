package com.example.sendandrecievecalls;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int CALL_PERMISSION_CODE = 1;
    private static final int READ_CALL_LOG_CODE = 2;

    EditText etPhone;
    Button btnCall, btnReceive;
    TextView tvStatus;
    RecyclerView recyclerView;

    List<CallLogModel> callList;
    CallLogAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecyclerView();
        setupListeners();
        loadCallLogs();
    }

    private void initViews() {
        etPhone = findViewById(R.id.etPhone);
        btnCall = findViewById(R.id.btnCall);
        btnReceive = findViewById(R.id.btnReceive);
        tvStatus = findViewById(R.id.tvStatus);
        recyclerView = findViewById(R.id.recyclerViewCalls);
    }

    private void setupRecyclerView() {
        callList = new ArrayList<>();
        adapter = new CallLogAdapter(callList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {

        btnCall.setOnClickListener(v -> {
            String number = etPhone.getText().toString().trim();

            if (number.isEmpty()) {
                Toast.makeText(this, "Enter phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            makeCall(number);
        });

        btnReceive.setOnClickListener(v -> {
            String number = etPhone.getText().toString().trim();

            if (number.isEmpty()) {
                Toast.makeText(this, "Enter number for incoming call", Toast.LENGTH_SHORT).show();
                return;
            }

            addCallToList(number, "Incoming");
            tvStatus.setText("Incoming call from: " + number);
        });
    }

    private void makeCall(String number) {

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    CALL_PERMISSION_CODE);
            return;
        }

        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + number));
        startActivity(intent);

        addCallToList(number, "Outgoing");
        tvStatus.setText("Calling: " + number);
    }

    private void addCallToList(String number, String type) {
        callList.add(0, new CallLogModel(number, type));
        adapter.notifyItemInserted(0);
        recyclerView.scrollToPosition(0);
    }

    // 🔥 LOAD REAL CALL LOGS
    private void loadCallLogs() {

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_CALL_LOG},
                    READ_CALL_LOG_CODE);
            return;
        }

        callList.clear();

        Cursor cursor = getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                null, null, null,
                CallLog.Calls.DATE + " DESC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {

                String number = cursor.getString(
                        cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER));

                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME));

                int typeCode = cursor.getInt(
                        cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE));

                String type;

                switch (typeCode) {
                    case CallLog.Calls.OUTGOING_TYPE:
                        type = "Outgoing";
                        break;
                    case CallLog.Calls.INCOMING_TYPE:
                        type = "Incoming";
                        break;
                    case CallLog.Calls.MISSED_TYPE:
                        type = "Missed";
                        break;
                    default:
                        type = "Other";
                }

                // 🔥 Use name if available
                if (name != null && !name.isEmpty()) {
                    number = name;
                } else if (number == null || number.trim().isEmpty() || number.equals("-1")) {
                    number = "Unknown Number";
                }

                callList.add(new CallLogModel(number, type));
            }
            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CALL_PERMISSION_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this, "Call permission granted", Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == READ_CALL_LOG_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                loadCallLogs();
            }
        }
    }
}