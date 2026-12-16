package com.example.barcodeoverlay;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREFS_NAME = "BarcodePrefs";
    private static final String KEY_PASSWORD = "admin_password";
    private static final String KEY_BARCODE = "barcode_value";
    private static final String KEY_ENABLED = "overlay_enabled";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        final SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        final EditText etPassword = (EditText) findViewById(R.id.etPassword);
        final EditText etBarcodeValue = (EditText) findViewById(R.id.etBarcodeValue);
        final EditText etNewPassword = (EditText) findViewById(R.id.etNewPassword);
        Button btnSaveStart = (Button) findViewById(R.id.btnSaveStart);
        Button btnStop = (Button) findViewById(R.id.btnStop);

        etBarcodeValue.setText(prefs.getString(KEY_BARCODE, "1234567890"));

        btnSaveStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String savedPass = prefs.getString(KEY_PASSWORD, "1234");
                String enteredPass = etPassword.getText().toString();

                if (!savedPass.equals(enteredPass)) {
                    Toast.makeText(MainActivity.this, "Password errata", Toast.LENGTH_SHORT).show();
                    return;
                }

                String newCode = etBarcodeValue.getText().toString().trim();
                if (newCode.length() == 0) {
                    Toast.makeText(MainActivity.this, "Inserisci un codice valido", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(KEY_BARCODE, newCode);
                editor.putBoolean(KEY_ENABLED, true);

                String newPass = etNewPassword.getText().toString().trim();
                if (newPass.length() > 0) {
                    editor.putString(KEY_PASSWORD, newPass);
                    etNewPassword.setText("");
                }
                editor.commit();

                etPassword.setText("");
                startService(new Intent(MainActivity.this, OverlayService.class));
                Toast.makeText(MainActivity.this, "Codice aggiornato e avviato", Toast.LENGTH_SHORT).show();
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String savedPass = prefs.getString(KEY_PASSWORD, "1234");
                String enteredPass = etPassword.getText().toString();

                if (!savedPass.equals(enteredPass)) {
                    Toast.makeText(MainActivity.this, "Password errata", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean(KEY_ENABLED, false);
                editor.commit();

                etPassword.setText("");
                stopService(new Intent(MainActivity.this, OverlayService.class));
                Toast.makeText(MainActivity.this, "Overlay nascosto", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
