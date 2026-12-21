package com.autoforcestop;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private static final int REQUEST_CODE = 1001;

    private TextView status;
    private Button connectButton;

    private final Shizuku.OnBinderReceivedListener
            binderReceivedListener = () ->
            runOnUiThread(this::updateShizukuStatus);

    private final Shizuku.OnBinderDeadListener
            binderDeadListener = () ->
            runOnUiThread(this::updateShizukuStatus);

    private final Shizuku.OnRequestPermissionResultListener
            permissionListener = (requestCode, grantResult) -> {
        if (requestCode == REQUEST_CODE) {
            if (grantResult == PackageManager.PERMISSION_GRANTED) {
                status.setText("Shizuku autorizado!");
            } else {
                status.setText("Autorização não concedida.");
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(Color.rgb(18, 18, 24));

        TextView title = new TextView(this);
        title.setText("AUTO FORCE STOP");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Gerenciamento inteligente de aplicativos");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("Verificando Shizuku...");
        status.setTextSize(16);
        status.setTextColor(Color.WHITE);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 40, 0, 30);

        connectButton = new Button(this);
        connectButton.setText("Conectar ao Shizuku");
        connectButton.setOnClickListener(v -> connectShizuku());

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(status);
        layout.addView(connectButton);

        setContentView(layout);

        Shizuku.addRequestPermissionResultListener(permissionListener);

        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener);
        Shizuku.addBinderDeadListener(binderDeadListener);
        updateShizukuStatus();
    }

    private void updateShizukuStatus() {
        if (Shizuku.pingBinder()) {
            if (Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                status.setText("Shizuku autorizado!");
            } else {
                status.setText("Shizuku conectado. Autorize o acesso.");
            }
        } else {
            status.setText("Shizuku não está conectado.");
        }
    }

    private void connectShizuku() {
        if (!Shizuku.pingBinder()) {
            status.setText("Inicie o Shizuku primeiro.");
            return;
        }

        if (Shizuku.checkSelfPermission()
                == PackageManager.PERMISSION_GRANTED) {
            status.setText("Shizuku autorizado!");
        } else {
            status.setText("Solicitando autorização...");
            Shizuku.requestPermission(REQUEST_CODE);
        }
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener);
        Shizuku.removeBinderReceivedListener(binderReceivedListener);
        Shizuku.removeBinderDeadListener(binderDeadListener);
        super.onDestroy();
    }
}

