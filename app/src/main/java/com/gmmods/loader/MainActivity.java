package com.gmmods.loader;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.*;
import java.net.*;

public class MainActivity extends AppCompatActivity {
    EditText etKey; Button btnLogin; TextView tvStatus;
    // GANTI PAKE LINK PINGGY LU
    String SERVER_URL = "https://hxdob-114-10-132-113.run.pinggy-free.link/api/v1/auth?key=";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        etKey = findViewById(R.id.etKey);
        btnLogin = findViewById(R.id.btnLogin);
        tvStatus = findViewById(R.id.tvStatus);

        btnLogin.setOnClickListener(v -> {
            String key = etKey.getText().toString();
            if(key.isEmpty()) { tvStatus.setText("Key kosong!"); return; }
            
            tvStatus.setText("Checking License...");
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
                            tvStatus.setText("Gagal: Key Invalid/Expired");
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
                InputStream is = getAssets().open("libhwext.so");
                File outFile = new File("/data/local/tmp/libhwext.so");
                FileOutputStream fos = new FileOutputStream(outFile);
                byte[] buffer = new byte[1024]; int len;
                while ((len = is.read(buffer)) > 0) fos.write(buffer, 0, len);
                fos.close(); is.close();

                Process p = Runtime.getRuntime().exec("su");
                DataOutputStream os = new DataOutputStream(p.getOutputStream());
                os.writeBytes("chmod 644 /data/local/tmp/libhwext.so\n");
                os.writeBytes("chcon u:object_r:system_file:s0 /data/local/tmp/libhwext.so\n");
                os.writeBytes("setenforce 0\n");
                os.writeBytes("setprop wrap.com.dts.freefireth \"LD_PRELOAD=/data/local/tmp/libhwext.so\"\n");
                os.writeBytes("exit\n"); os.flush();

                new Handler(Looper.getMainLooper()).post(() -> {
                    android.content.Intent i = getPackageManager().getLaunchIntentForPackage("com.dts.freefireth");
                    if (i != null) startActivity(i);
                });
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
}
