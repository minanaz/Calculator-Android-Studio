package com.example.calculatorandroidstudio;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        ArrayList<String> history = getIntent()
                .getStringArrayListExtra("HISTORY");

        if (history == null) history = new ArrayList<>();

        ListView lv = findViewById(R.id.lvHistory);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                history
        ) {
            @Override
            public android.view.View getView(int position, android.view.View convertView,
                                             android.view.ViewGroup parent) {
                android.view.View view = super.getView(position, convertView, parent);
                android.widget.TextView tv = view.findViewById(android.R.id.text1);
                tv.setTextColor(android.graphics.Color.WHITE);
                tv.setPadding(16, 24, 16, 24);
                tv.setTextSize(16);
                return view;
            }
        };
        lv.setAdapter(adapter);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
}