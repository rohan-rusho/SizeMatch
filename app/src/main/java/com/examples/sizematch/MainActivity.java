package com.examples.sizematch;

import android.os.Bundle;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerRegion;
    private EditText editTextSize;
    private AppCompatButton btnConvert, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textSizeResult;
    private String resultText = "";

    private final String[] regions = {"EU", "US", "UK", "JP"};
    // Example lookup tables for men's shoe sizes only (add more if needed)
    private final Map<String, String[]> lookupMenShoe = new HashMap<String, String[]>() {{
        put("EU", new String[]{"39", "40", "41", "42", "43", "44", "45"});
        put("US", new String[]{"6", "7", "8", "9", "10", "11", "12"});
        put("UK", new String[]{"5.5", "6.5", "7.5", "8.5", "9.5", "10.5", "11.5"});
        put("JP", new String[]{"24.5", "25", "25.5", "26", "26.5", "27", "27.5"});
    }};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        spinnerRegion = findViewById(R.id.spinnerRegion);
        editTextSize = findViewById(R.id.editTextSize);
        btnConvert = findViewById(R.id.btnConvertSize);
        btnCopy = findViewById(R.id.btnCopySizeMatch);
        btnShare = findViewById(R.id.btnShareSizeMatch);
        btnReset = findViewById(R.id.btnResetSizeMatch);
        resultCard = findViewById(R.id.resultCardSizeMatch);
        textSizeResult = findViewById(R.id.textSizeResult);

        resultCard.setVisibility(View.VISIBLE);
        textSizeResult.setText("Equivalent sizes will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, regions);
        spinnerRegion.setAdapter(adapter);

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                convertSize();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void convertSize() {
        String region = spinnerRegion.getSelectedItem().toString();
        String inputSize = editTextSize.getText().toString().trim();

        if (inputSize.isEmpty()) {
            Toast.makeText(this, "Enter your size.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] baseSize = lookupMenShoe.get(region);
        int idx = -1;

        // Find the index of the input size in the chosen region
        for (int i = 0; i < baseSize.length; i++) {
            if (baseSize[i].equals(inputSize)) {
                idx = i;
                break;
            }
        }

        if (idx == -1) {
            textSizeResult.setText("Size not found for region: " + region);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        StringBuilder sb = new StringBuilder("Equivalent sizes:\n");
        for (String reg : regions) {
            sb.append(reg).append(": ").append(lookupMenShoe.get(reg)[idx]).append("\n");
        }
        resultText = sb.toString().trim();
        textSizeResult.setText(resultText);

        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("SizeMatch Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextSize.setText("");
        spinnerRegion.setSelection(0);
        resultText = "";
        textSizeResult.setText("Equivalent sizes will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}