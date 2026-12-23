package com.autoforcestop;

import android.app.Activity;
import android.content.pm.ApplicationInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.InputMethodInfo;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.widget.ScrollView;
import android.widget.ImageView;
import android.widget.CheckBox;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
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

    private ForceStopConnection forceStopConnection;
    private TextView status;
    private Button connectButton;
    private LinearLayout appsContainer;
    private final Set<String> selectedApps = new HashSet<>();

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

        forceStopConnection = new ForceStopConnection(this);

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

        Button testServiceButton = new Button(this);
        testServiceButton.setText("Testar serviço Shizuku");

        testServiceButton.setOnClickListener(v -> {
            if (!Shizuku.pingBinder()
                    || Shizuku.checkSelfPermission()
                    != PackageManager.PERMISSION_GRANTED) {
                status.setText("Autorize o Shizuku primeiro.");
                return;
            }

            if (forceStopConnection.isConnected()) {
                int uid = forceStopConnection.getServiceUid();
                boolean allowed =
                        forceStopConnection.hasForceStopPermission();

                status.setText("UID do serviço: " + uid
                        + "\nPermissão Force Stop: "
                        + (allowed ? "Concedida" : "Negada"));
            } else {
                try {
                    forceStopConnection.connect();
                    status.setText("Conectando... Toque novamente para testar.");
                } catch (Exception e) {
                    status.setText("Falha na conexão com o serviço.");
                }
            }
        });

        layout.addView(testServiceButton);
        Button usageAccessButton = new Button(this);
        usageAccessButton.setText("Autorizar acesso ao uso");

        usageAccessButton.setOnClickListener(v -> {

            if (UsageAccessManager.hasPermission(this)) {

                status.setText("Acesso ao uso concedido!");

            } else {

                UsageAccessManager.requestPermission(this);
            }
        });

        layout.addView(usageAccessButton);
          AppMonitor appMonitor = new AppMonitor(this);

        Button monitorButton = new Button(this);
        monitorButton.setText("Testar monitoramento");

        monitorButton.setOnClickListener(v -> {

            if (!UsageAccessManager.hasPermission(this)) {
                status.setText("Autorize o acesso ao uso.");
                return;
            }

            String pkg = appMonitor.getForegroundApp();

            status.setText(pkg != null
                    ? "Último aplicativo retomado:\n" + pkg
                    : "Nenhum evento recente detectado.");
        });

        layout.addView(monitorButton);

        Button startMonitorButton = new Button(this);
        startMonitorButton.setText("Ativar monitoramento");

        startMonitorButton.setOnClickListener(v -> {

            if (android.os.Build.VERSION.SDK_INT >= 33
                    && checkSelfPermission(
                        android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                    new String[]{
                        android.Manifest.permission.POST_NOTIFICATIONS
                    }, 101);

                status.setText("Autorize as notificações e tente novamente.");
                return;
            }

            if (!UsageAccessManager.hasPermission(this)) {
                UsageAccessManager.requestPermission(this);
                return;
            }

            Intent serviceIntent =
                    new Intent(this, AutoStopService.class);

            if (android.os.Build.VERSION.SDK_INT >= 26) {
                startForegroundService(serviceIntent);
            } else {
                startService(serviceIntent);
            }

            status.setText("Monitoramento solicitado.");
        });

        layout.addView(startMonitorButton);

        Button stopMonitorButton = new Button(this);
        stopMonitorButton.setText("Desativar monitoramento");

        stopMonitorButton.setOnClickListener(v -> {
            stopService(new Intent(this, AutoStopService.class));
            status.setText("Monitoramento desativado.");
        });

        layout.addView(stopMonitorButton);

        Button diagnosticsButton = new Button(this);
        diagnosticsButton.setText("Ver diagnóstico");

        diagnosticsButton.setOnClickListener(v -> {

            android.content.SharedPreferences diagnostics =
                    getSharedPreferences("diagnostics", MODE_PRIVATE);

            String pkg = diagnostics.getString(
                    "last_exit", "Nenhuma saída detectada");

            long time = diagnostics.getLong("last_exit_time", 0);

            String date = time > 0
                    ? new java.util.Date(time).toString()
                    : "---";

            status.setText("Última possível saída:\\n"
                    + pkg + "\\n" + date);
        });

        layout.addView(diagnosticsButton);

     
 TextView appsTitle = new TextView(this);
        appsTitle.setText("Aplicativos instalados");
        appsTitle.setTextColor(Color.WHITE);
        appsTitle.setTextSize(20);
        appsTitle.setPadding(0, 30, 0, 20);

        layout.addView(appsTitle);

        ScrollView scrollView = new ScrollView(this);

        appsContainer = new LinearLayout(this);
        appsContainer.setOrientation(LinearLayout.VERTICAL);

        scrollView.addView(appsContainer);

        layout.addView(scrollView,
                new LinearLayout.LayoutParams(
                        -1, 0, 1f));

        setContentView(layout);
        selectedApps.addAll(
                getSharedPreferences("settings", MODE_PRIVATE)
                .getStringSet("selected_apps", new HashSet<>())
        );

        loadApps();

        Shizuku.addRequestPermissionResultListener(permissionListener);

        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener);
        Shizuku.addBinderDeadListener(binderDeadListener);
        updateShizukuStatus();
    }

    private void saveSelectedApps() {
        getSharedPreferences("settings", MODE_PRIVATE)
                .edit()
                .putStringSet("selected_apps",
                        new HashSet<>(selectedApps))
                .apply();
    }

    private boolean isProtectedApp(ResolveInfo app) {
        String pkg = app.activityInfo.packageName;

        if (pkg.equals(getPackageName())
                || pkg.equals("moe.shizuku.privileged.api")) {
            return true;
        }

        int flags = app.activityInfo.applicationInfo.flags;

        if ((flags & ApplicationInfo.FLAG_SYSTEM) != 0
                || (flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0) {
            return true;
        }

        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);

        for (ResolveInfo launcher :
                getPackageManager().queryIntentActivities(home, 0)) {
            if (pkg.equals(launcher.activityInfo.packageName)) {
                return true;
            }
        }

        InputMethodManager imm =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);

        if (imm != null) {
            for (InputMethodInfo keyboard : imm.getInputMethodList()) {
                if (pkg.equals(keyboard.getPackageName())) {
                    return true;
                }
            }
        }

        return false;
    }

    private void loadApps() {
        appsContainer.removeAllViews();

        PackageManager pm = getPackageManager();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> apps =
                pm.queryIntentActivities(intent, 0);

        apps.sort(new ResolveInfo.DisplayNameComparator(pm));

        Set<String> displayed = new HashSet<>();

        for (ResolveInfo app : apps) {
            String pkg = app.activityInfo.packageName;

            if (isProtectedApp(app)) {
                selectedApps.remove(pkg);
                continue;
            }

            if (pkg.equals(getPackageName())
                    || pkg.equals("moe.shizuku.privileged.api")
                    || !displayed.add(pkg)) {
                continue;
            }

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(8, 12, 8, 12);

            ImageView icon = new ImageView(this);
            icon.setImageDrawable(app.loadIcon(pm));

            int size = (int) (40 *
                    getResources().getDisplayMetrics().density);

            row.addView(icon,
                    new LinearLayout.LayoutParams(size, size));

            CheckBox check = new CheckBox(this);
            check.setText(app.loadLabel(pm));
            check.setTextColor(Color.WHITE);
            check.setPadding(16, 0, 0, 0);
            check.setChecked(selectedApps.contains(pkg));

            check.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    selectedApps.add(pkg);
                } else {
                    selectedApps.remove(pkg);
                }

                saveSelectedApps();
            });

            row.addView(check,
                    new LinearLayout.LayoutParams(0, -2, 1f));

            Button stopButton = new Button(this);
            stopButton.setText("Parar");

            stopButton.setOnClickListener(v -> {
                if (isProtectedApp(app)) {
                    return;
                }

                new android.app.AlertDialog.Builder(this)
                        .setTitle("Forçar parada")
                        .setMessage("Deseja parar " + app.loadLabel(pm) + "?")
                        .setNegativeButton("Cancelar", null)
                        .setPositiveButton("Confirmar", (dialog, which) -> {
                            if (!isProtectedApp(app)) {
                                if (!Shizuku.pingBinder()
        || Shizuku.checkSelfPermission()
        != PackageManager.PERMISSION_GRANTED) {
    status.setText("Autorize o Shizuku primeiro.");
    return;
}

if (!forceStopConnection.isConnected()) {
    forceStopConnection.connect();
    status.setText("Conectando ao serviço. Tente novamente.");
    return;
}

if (!forceStopConnection.hasForceStopPermission()) {
    status.setText("Permissão Force Stop negada.");
    return;
}

boolean success =
        forceStopConnection.forceStopPackage(pkg);

status.setText(success
        ? "Force Stop solicitado: " + app.loadLabel(pm)
        : "Falha ao executar Force Stop.");
                            }
                        })
                        .show();
            });

            row.addView(stopButton,
                    new LinearLayout.LayoutParams(-2, -2));

            appsContainer.addView(row);
        }

        saveSelectedApps();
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

