package com.wallindiagovjobportal_9067942;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText inputWeight;
    private Spinner inputActivityLevel;
    private CardView resultCardHydro;
    private TextView textHydroResult;
    private AppCompatButton btnEstimateHydro, btnCopyHydro, btnShareHydro, btnResetHydro;

    private final DecimalFormat df = new DecimalFormat("#0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputWeight = findViewById(R.id.inputWeight);
        inputActivityLevel = findViewById(R.id.inputActivityLevel);

        // Setup Spinner with activity levels
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.activity_levels, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        inputActivityLevel.setAdapter(adapter);

        resultCardHydro = findViewById(R.id.resultCardHydro);
        textHydroResult = findViewById(R.id.textHydroResult);

        btnEstimateHydro = findViewById(R.id.btnEstimateHydro);
        btnCopyHydro = findViewById(R.id.btnCopyHydro);
        btnShareHydro = findViewById(R.id.btnShareHydro);
        btnResetHydro = findViewById(R.id.btnResetHydro);

        btnEstimateHydro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                estimateWaterIntake();
            }
        });

        btnCopyHydro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyResultToClipboard();
            }
        });

        btnShareHydro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareResult();
            }
        });

        btnResetHydro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetForm();
            }
        });
    }

    private void estimateWaterIntake() {
        String weightStr = inputWeight.getText().toString().trim();
        if (TextUtils.isEmpty(weightStr)) {
            inputWeight.setError("Enter your weight");
            return;
        }

        double weight;
        try {
            weight = Double.parseDouble(weightStr);
            if (weight <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            inputWeight.setError("Enter a valid weight (kg)");
            return;
        }

        int selectedIndex = inputActivityLevel.getSelectedItemPosition();
        // Simple formula: Baseline: 0.03 liters per kg per day, augmented by activity level.
        double base = 0.03 * weight; // liters
        double activityFactor = 0.0;

        // Adjust based on selected activity level
        switch (selectedIndex) {
            case 0: // Low
                activityFactor = 0.0;
                break;
            case 1: // Moderate
                activityFactor = 0.4;
                break;
            case 2: // High
                activityFactor = 0.8;
                break;
        }

        double recommendedIntake = base + activityFactor;
        String resultText = "Recommended daily water intake:\n" + df.format(recommendedIntake) + " liters";

        textHydroResult.setText(resultText);
        resultCardHydro.setVisibility(View.VISIBLE);
        btnCopyHydro.setVisibility(View.VISIBLE);
        btnShareHydro.setVisibility(View.VISIBLE);
    }

    private void copyResultToClipboard() {
        String result = textHydroResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to copy", Toast.LENGTH_SHORT).show();
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("HydroCount Result", result);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Result copied to clipboard!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        String result = textHydroResult.getText().toString();
        if (TextUtils.isEmpty(result) || result.contains("--")) {
            Toast.makeText(this, "No result to share", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "HydroCount estimate:\n" + result);
        sendIntent.setType("text/plain");
        Intent shareIntent = Intent.createChooser(sendIntent, "Share via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        inputWeight.setText("");
        inputActivityLevel.setSelection(0);
        resultCardHydro.setVisibility(View.GONE);
        btnCopyHydro.setVisibility(View.GONE);
        btnShareHydro.setVisibility(View.GONE);
    }
}