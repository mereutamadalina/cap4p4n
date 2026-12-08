package com.example.cap4p4n;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }

    // apelata de ambele butoane (android:onClick="MyClick")
    public void MyClick(View v) {
        try {
            Intent intent = new Intent(MainActivity.this, Draw2.class);
            int mode = (v.getId() == R.id.button2) ? 2 : 1;
            intent.putExtra("mode", mode);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getBaseContext(), e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}