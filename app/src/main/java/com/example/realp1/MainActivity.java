package com.example.realp1;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    TextView phValue, tdsValue, turbidityValue;
    TextView phStandard, tdsStandard, turbidityStandard;
    DatabaseReference databaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        phValue = findViewById(R.id.phValue);
        tdsValue = findViewById(R.id.tdsValue);
        turbidityValue = findViewById(R.id.turbidityValue);

        phStandard = findViewById(R.id.phStandard);
        tdsStandard = findViewById(R.id.tdsStandard);
        turbidityStandard = findViewById(R.id.turbidityStandard);

        // Set safe range descriptions
        phStandard.setText("Ideal pH Range: 6.5 - 8.5");
        tdsStandard.setText("Safe TDS: < 500 ppm");
        turbidityStandard.setText("Clear Turbidity: < 5 NTU");

        databaseRef = FirebaseDatabase.getInstance().getReference("test");

        databaseRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Double ph = snapshot.child("ph").getValue(Double.class);
                Integer tds = snapshot.child("tds").getValue(Integer.class);
                Integer turbidity = snapshot.child("turbidity").getValue(Integer.class);

                if (ph != null && tds != null && turbidity != null) {
                    phValue.setText(String.valueOf(ph));
                    tdsValue.setText(String.valueOf(tds));
                    turbidityValue.setText(String.valueOf(turbidity));

                    checkAlert(ph, tds, turbidity);
                } else {
                    Toast.makeText(MainActivity.this, "Incomplete data received", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Failed to load data", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkAlert(double ph, int tds, int turbidity) {
        boolean alert = false;

        if (ph < 6.5 || ph > 8.5) {
            phValue.setTextColor(Color.parseColor("#D32F2F"));
            alert = true;
        } else {
            phValue.setTextColor(Color.parseColor("#2E7D32"));
        }

        if (tds > 500) {
            tdsValue.setTextColor(Color.parseColor("#D32F2F"));
            alert = true;
        } else {
            tdsValue.setTextColor(Color.parseColor("#2E7D32"));
        }

        if (turbidity > 5) {
            turbidityValue.setTextColor(Color.parseColor("#D32F2F"));
            alert = true;
        } else {
            turbidityValue.setTextColor(Color.parseColor("#2E7D32"));
        }

        if (alert) {
            Toast.makeText(this, "⚠️ Alert: Water Quality Not Safe!", Toast.LENGTH_LONG).show();
        }
    }
}
