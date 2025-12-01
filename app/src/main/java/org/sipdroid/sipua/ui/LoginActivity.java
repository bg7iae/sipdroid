/*
 * Copyright (C) 2009 The Sipdroid Open Source Project
 * 
 * This file is part of Sipdroid (http://www.sipdroid.org)
 * 
 * Sipdroid is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This source code is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this source code; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */

package org.sipdroid.sipua.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import org.sipdroid.sipua.R;

public class LoginActivity extends Activity {
    
    private EditText editServer;
    private EditText editPort;
    private EditText editUsername;
    private EditText editPassword;
    private EditText editCustomHeaders;
    private Button btnLogin;
    private Button btnAdvanced;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editServer = findViewById(R.id.edit_server);
        editPort = findViewById(R.id.edit_port);
        editUsername = findViewById(R.id.edit_username);
        editPassword = findViewById(R.id.edit_password);
        editCustomHeaders = findViewById(R.id.edit_custom_headers);
        btnLogin = findViewById(R.id.btn_login);
        btnAdvanced = findViewById(R.id.btn_advanced);

        loadSavedSettings();

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validateAndSave()) {
                    Receiver.engine(LoginActivity.this).halt();
                    Receiver.engine(LoginActivity.this).StartEngine();
                    
                    Intent intent = new Intent(LoginActivity.this, Sipdroid.class);
                    startActivity(intent);
                    finish();
                }
            }
        });

        btnAdvanced.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, Settings.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSavedSettings();
    }

    private void loadSavedSettings() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        
        String server = prefs.getString(Settings.PREF_SERVER, Settings.DEFAULT_SERVER);
        String port = prefs.getString(Settings.PREF_PORT, Settings.DEFAULT_PORT);
        String username = prefs.getString(Settings.PREF_USERNAME, Settings.DEFAULT_USERNAME);
        String password = prefs.getString(Settings.PREF_PASSWORD, Settings.DEFAULT_PASSWORD);
        String customHeaders = prefs.getString(Settings.PREF_CUSTOM_HEADERS, Settings.DEFAULT_CUSTOM_HEADERS);

        if (editServer != null) editServer.setText(server);
        if (editPort != null) editPort.setText(port);
        if (editUsername != null) editUsername.setText(username);
        if (editPassword != null) editPassword.setText(password);
        if (editCustomHeaders != null) editCustomHeaders.setText(customHeaders);
    }

    private boolean validateAndSave() {
        String server = editServer.getText().toString().trim();
        String port = editPort.getText().toString().trim();
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString().trim();
        String customHeaders = editCustomHeaders.getText().toString().trim();

        if (TextUtils.isEmpty(server)) {
            Toast.makeText(this, "Please enter server address", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(username)) {
            Toast.makeText(this, "Please enter username", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (TextUtils.isEmpty(port)) {
            port = Settings.DEFAULT_PORT;
        }

        SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(this).edit();
        editor.putString(Settings.PREF_SERVER, server);
        editor.putString(Settings.PREF_PORT, port);
        editor.putString(Settings.PREF_USERNAME, username);
        editor.putString(Settings.PREF_PASSWORD, password);
        editor.putString(Settings.PREF_CUSTOM_HEADERS, customHeaders);
        editor.putBoolean(Settings.PREF_ON, true);
        editor.commit();

        CustomSipHeaders.getInstance().parseHeaders(customHeaders);

        Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show();
        return true;
    }
}

