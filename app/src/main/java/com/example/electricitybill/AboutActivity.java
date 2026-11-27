package com.example.electricitybill;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        InsetsHelper.apply(this);
        // Everything (including the clickable URL via android:autoLink="web")
        // is defined in activity_about.xml and strings.xml
    }
}