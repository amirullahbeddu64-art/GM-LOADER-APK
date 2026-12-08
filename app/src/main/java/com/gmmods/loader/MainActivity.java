package com.gmmods.loader;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import java.io.*;
import java.net.*;

public class MainActivity extends Activity {
    EditText etKey; Button btnLogin; TextView tvStatus;
    
    // GANTI PAKE LINK PINGGY LU YANG BARU
    String SERVER_URL = "https://iqsgc-114-10-132-120.run.pinggy-free.link/api/v1/auth?key=";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Bikin UI pake Java (Tanpa XML)
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(android.view.Gravity.CENTER);
        layout.setBackgroundColor(0xFF000000);
        layout.setPadding(50, 50, 50, 50);

        TextView title = new TextView(this);
        title.setText("GM MODS LOADER");
        title.setTextColor(0xFF00FFFF);
        title.setTextSize(24);
        layout.addView(title);

        etKey = new EditText(this);
        etKey.setHint("Masukkan License Key");
        etKey.setTextColor(0xFFFFFFFF);
        layout.addView(etKey);

        btnLogin = new Button(this);
        btnLogin.setText("LOGIN & INJECT");
        btnLogin.setBackgroundColor(0xFF00FFFF);
        layout.addView(btnLogin);

        tvStatus = new TextView(this);
        tvStatus.setText("Status: Waiting...");
        tvStatus.setTextColor(0xFFFFFFFF);
        layout.addView(tvStatus);

        setContentView(layout);

        btnLogin.setOnClickListener(v -> {
            String key = etKey.getText().toString();
            if(key.isEmpty()) { tvStatus.setText("Key kosong!"); return; }
            tvStatus.setText("Checking...");
            new Thread(() -> {
                try {
                    URL url = new URL(SERVER_URL + key);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder(); String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    String resp = sb.toString();

                    new Handler(Looper.getMainLooper()).post(() -> {
                        if(resp.contains("success")) {
                            tvStatus.setText("SUCCESS! Injecting...");
                            injectRoot(); 
                        } else {
                            tvStatus.setText("Gagal: Key Invalid");
                        }
                    });
                } catch (Exception e) {
                    new Handler(Looper.getMainLooper()).post(() -> tvStatus.setText("Server Offline"));
                }
            }).start();
        });
    }

    private void injectRoot() {
        new Thread(() -> {
            try {
                // Copy .so dari assets ke /data/local/tmp
                InputStream is = getAssets().open("libgm_v2.so");
                File outFile = new File("/data/local/tmp/libgm_v2.so");
                FileOutputStream fos = new FileOutputStream(outFile);
                byte[] buffer = new byte[1024]; int len;
                while ((len = is.read(buffer)) > 0) fos.write(buffer, 0, len);
                fos.close(); is.close();

                // Jalanin perintah root
                Process p = Runtime.getRuntime().exec("su");
                DataOutputStream os = new DataOutputStream(p.getOutputStream());
                os.writeBytes("chmod 644 /data/local/tmp/libgm_v2.so\n");
                os.writeBytes("chcon u:object_r:system_file:s0 /data/local/tmp/libgm_v2.so\n");
                os.writeBytes("setenforce 0\n");
                // GANTI PACKAGE NAME KE FF GLOBAL
                os.writeBytes("setprop wrap.com.dts.freefireth \"LD_PRELOAD=/data/local/tmp/libgm_v2.so\"\n");
                os.writeBytes("exit\n"); os.flush();

                // Buka FF GLOBAL
                new Handler(Looper.getMainLooper()).post(() -> {
                    android.content.Intent i = getPackageManager().getLaunchIntentForPackage("com.dts.freefireth");
                    if (i != null) startActivity(i);
                });
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
                                                         }
