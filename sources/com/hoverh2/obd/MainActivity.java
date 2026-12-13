package com.hoverh2.obd;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity {
    static final UUID ELM_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    static final int REQ_ENABLE_BT = 1002;
    static final int REQ_PERMS = 1001;
    LinearLayout absContent;
    LinearLayout aiContent;
    BluetoothSocket btSocket;
    Button btnABSHeader;
    Button btnAIHeader;
    Button btnChatHeader;
    Button btnKLineHeader;
    Button btnMT20U2Header;
    Button btnScanHeader;
    LinearLayout chatContent;
    FirmwareDatabase.FirmwareInfo detectedFirmware;
    GraphView graphRPM;
    GraphView graphTemp;
    GraphView graphVolt;
    LinearLayout graphsPanel;
    BufferedReader inStream;
    LinearLayout klineContent;
    Runnable liveRunnable;
    LinearLayout mt20u2Content;
    OutputStream outStream;
    LinearLayout scanContent;
    ScrollView scrollView;
    TextView tvOutput;
    TextView tvStatus;
    Socket wifiSocket;
    boolean connected = false;
    boolean userTouching = false;
    boolean liveMode = false;
    String currentProtocol = "AUTO";
    Handler h = new Handler(Looper.getMainLooper());

    @Override // android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_main);
        this.tvStatus = (TextView) findViewById(R.id.tvStatus);
        this.tvOutput = (TextView) findViewById(R.id.tvOutput);
        this.scrollView = (ScrollView) findViewById(R.id.scrollView);
        this.graphsPanel = (LinearLayout) findViewById(R.id.graphsPanel);
        this.graphRPM = (GraphView) findViewById(R.id.graphRPM);
        this.graphTemp = (GraphView) findViewById(R.id.graphTemp);
        this.graphVolt = (GraphView) findViewById(R.id.graphVolt);
        this.graphRPM.setLabel("RPM", "");
        this.graphTemp.setLabel("ОЖ", "°C");
        this.graphVolt.setLabel("U", "V");
        Button btnBT = (Button) findViewById(R.id.btnBT);
        Button btnDisconnect = (Button) findViewById(R.id.btnDisconnect);
        Button btnExport = (Button) findViewById(R.id.btnExport);
        Button btnHistory = (Button) findViewById(R.id.btnHistory);
        Button btnThanks = (Button) findViewById(R.id.btnThanks);
        this.btnScanHeader = (Button) findViewById(R.id.btnScanHeader);
        this.btnMT20U2Header = (Button) findViewById(R.id.btnMT20U2Header);
        this.btnABSHeader = (Button) findViewById(R.id.btnABSHeader);
        this.btnChatHeader = (Button) findViewById(R.id.btnChatHeader);
        this.btnAIHeader = (Button) findViewById(R.id.btnAIHeader);
        this.btnKLineHeader = (Button) findViewById(R.id.btnKLineHeader);
        this.scanContent = (LinearLayout) findViewById(R.id.scanContent);
        this.mt20u2Content = (LinearLayout) findViewById(R.id.mt20u2Content);
        this.absContent = (LinearLayout) findViewById(R.id.absContent);
        this.chatContent = (LinearLayout) findViewById(R.id.chatContent);
        this.aiContent = (LinearLayout) findViewById(R.id.aiContent);
        this.klineContent = (LinearLayout) findViewById(R.id.klineContent);
        Button btnScanAll = (Button) findViewById(R.id.btnScanAll);
        Button btnGetECUInfo = (Button) findViewById(R.id.btnGetECUInfo);
        Button btnIdentify = (Button) findViewById(R.id.btnIdentify);
        Button btnSelectBlock = (Button) findViewById(R.id.btnSelectBlock);
        Button btnSelectFirmware = (Button) findViewById(R.id.btnSelectFirmware);
        Button btnMT20U2Init = (Button) findViewById(R.id.btnMT20U2Init);
        Button btnMT20U2Data = (Button) findViewById(R.id.btnMT20U2Data);
        Button btnMT20U2Live = (Button) findViewById(R.id.btnMT20U2Live);
        Button btnMT20U2DTC = (Button) findViewById(R.id.btnMT20U2DTC);
        Button btnMT20U2Clear = (Button) findViewById(R.id.btnMT20U2Clear);
        Button btnAdaptCKP = (Button) findViewById(R.id.btnAdaptCKP);
        Button btnAdaptTPS = (Button) findViewById(R.id.btnAdaptTPS);
        Button btnAdaptInj = (Button) findViewById(R.id.btnAdaptInj);
        Button btnABSInit = (Button) findViewById(R.id.btnABSInit);
        Button btnABSData = (Button) findViewById(R.id.btnABSData);
        Button btnABSDTC = (Button) findViewById(R.id.btnABSDTC);
        Button btnABSClear = (Button) findViewById(R.id.btnABSClear);
        Button btnOpenChat = (Button) findViewById(R.id.btnOpenChat);
        Button btnOpenAI = (Button) findViewById(R.id.btnOpenAI);
        Button btnKLineTest = (Button) findViewById(R.id.btnKLineTest);
        Button btnKLineTest2 = this.btnScanHeader;
        btnKLineTest2.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleSection(MainActivity.this.scanContent, MainActivity.this.btnScanHeader, "СКАНЕР БЛОКОВ");
            }
        });
        this.btnMT20U2Header.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleSection(MainActivity.this.mt20u2Content, MainActivity.this.btnMT20U2Header, "MT20U2 (Двигатель)");
            }
        });
        this.btnABSHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleSection(MainActivity.this.absContent, MainActivity.this.btnABSHeader, "ABS/ESP");
            }
        });
        this.btnChatHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleSection(MainActivity.this.chatContent, MainActivity.this.btnChatHeader, "ЧАТ DTC");
            }
        });
        this.btnAIHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleSection(MainActivity.this.aiContent, MainActivity.this.btnAIHeader, "AI ASSISTANT");
            }
        });
        this.btnKLineHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleSection(MainActivity.this.klineContent, MainActivity.this.btnKLineHeader, "K-LINE ТЕСТ");
            }
        });
        btnBT.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.showDevicePicker();
            }
        });
        btnDisconnect.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.disconnect();
            }
        });
        btnExport.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.exportLog();
            }
        });
        btnHistory.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.showProjectHistory();
            }
        });
        btnThanks.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.startActivity(new Intent(MainActivity.this, (Class<?>) ThanksActivity.class));
            }
        });
        btnScanAll.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.scanAllBlocks();
            }
        });
        btnGetECUInfo.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.getECUInfo();
            }
        });
        btnIdentify.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.14
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.identifyBlocks();
            }
        });
        btnSelectBlock.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.showBlockSelector();
            }
        });
        btnSelectFirmware.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.16
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.showFirmwareSelector();
            }
        });
        btnMT20U2Init.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.initMT20U2();
            }
        });
        btnMT20U2Data.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.readMT20U2Data();
            }
        });
        btnMT20U2Live.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleLive();
            }
        });
        btnMT20U2DTC.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.readMT20U2DTC();
            }
        });
        btnMT20U2Clear.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.21
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.clearMT20U2DTC();
            }
        });
        btnAdaptCKP.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.22
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.adaptCKP();
            }
        });
        btnAdaptTPS.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.23
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.adaptTPS();
            }
        });
        btnAdaptInj.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.24
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.adaptInjectors();
            }
        });
        btnABSInit.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.25
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.initABS();
            }
        });
        btnABSData.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.26
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.readABSData();
            }
        });
        btnABSDTC.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.27
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.readABSDTC();
            }
        });
        btnABSClear.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.28
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.clearABSDTC();
            }
        });
        btnOpenChat.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.29
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.startActivity(new Intent(MainActivity.this, (Class<?>) DTCChatActivity.class));
            }
        });
        btnOpenAI.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.30
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.startActivity(new Intent(MainActivity.this, (Class<?>) AIChatActivity.class));
            }
        });
        final Button btnSecurityHeader = (Button) findViewById(R.id.btnSecurityHeader);
        final LinearLayout securityContent = (LinearLayout) findViewById(R.id.securityContent);
        Button btnSecurityTest = (Button) findViewById(R.id.btnSecurityTest);
        btnSecurityHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.31
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.toggleSection(securityContent, btnSecurityHeader, "БЕЗОПАСНОСТЬ");
            }
        });
        btnSecurityTest.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.32
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.startActivity(new Intent(MainActivity.this, (Class<?>) SecurityActivity.class));
            }
        });
        btnKLineTest.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.33
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                MainActivity.this.startActivity(new Intent(MainActivity.this, (Class<?>) KLineTestActivity.class));
            }
        });
        this.scrollView.setOnTouchListener(new View.OnTouchListener() { // from class: com.hoverh2.obd.MainActivity.34
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == 0 || event.getAction() == 2) {
                    MainActivity.this.userTouching = true;
                } else if (event.getAction() == 1 || event.getAction() == 3) {
                    MainActivity.this.userTouching = false;
                    MainActivity.this.scrollView.post(new Runnable() { // from class: com.hoverh2.obd.MainActivity.34.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.scrollView.fullScroll(130);
                        }
                    });
                }
                return false;
            }
        });
        log("=== HoverH2 OBD v9.0 ===");
        log("Новое: обучение ключей, раздел Безопасность, AI-анализ");
        runSecurityChecks();
        requestPermissionsIfNeeded();
    }

    void toggleSection(LinearLayout content, Button header, String name) {
        if (content.getVisibility() != 0) {
            content.setVisibility(0);
            header.setText("▲ " + name);
        } else {
            content.setVisibility(8);
            header.setText("▼ " + name);
        }
    }

    void showProjectHistory() {
        new AlertDialog.Builder(this).setTitle("История проекта").setMessage("ИСТОРИЯ ПРОЕКТА HoverH2 OBD\n\nGreat Wall Hover H2/H3\nЭБУ: Delphi MT20U2 (KWP2000)\n\nv8.0: Защита, кнопка благодарности, SRS тест\nv7.0: Графики, экспорт, адаптации\nv6.0: AI ассистент, база DTC\nv5.0: Адаптация CKP, сканер блоков\nv4.0: Выпадающее меню, ABS/ESP\nv3.0: MT20U2 KWP2000\nv2.0: Bluetooth подключение\nv1.0: Базовая диагностика\n\nРазработчик: zliden").setPositiveButton("Закрыть", (DialogInterface.OnClickListener) null).show();
    }

    void disconnect() {
        this.liveMode = false;
        if (this.liveRunnable != null) {
            this.h.removeCallbacks(this.liveRunnable);
        }
        this.connected = false;
        try {
            if (this.btSocket != null) {
                this.btSocket.close();
                this.btSocket = null;
            }
            if (this.wifiSocket != null) {
                this.wifiSocket.close();
                this.wifiSocket = null;
            }
            if (this.outStream != null) {
                this.outStream.close();
                this.outStream = null;
            }
            if (this.inStream != null) {
                this.inStream.close();
                this.inStream = null;
            }
        } catch (Exception e) {
            log("Ошибка: " + e.getMessage());
        }
        setStatus("Отключено");
        this.graphsPanel.setVisibility(8);
        log("=== Соединение закрыто ===");
    }

    void showDevicePicker() {
        if (this.connected) {
            log("Уже подключено");
            return;
        }
        if (Build.VERSION.SDK_INT >= 31 && checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != 0) {
            requestPermissionsIfNeeded();
            return;
        }
        BluetoothAdapter a = BluetoothAdapter.getDefaultAdapter();
        if (a == null) {
            log("Нет Bluetooth");
        } else if (a.isEnabled()) {
            showDeviceList(a);
        } else {
            startActivityForResult(new Intent("android.bluetooth.adapter.action.REQUEST_ENABLE"), REQ_ENABLE_BT);
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int rc, int rsc, Intent d) {
        super.onActivityResult(rc, rsc, d);
        if (rc != REQ_ENABLE_BT || rsc != -1) {
            return;
        }
        log("Bluetooth включён. Нажмите 'Подключить BT' снова");
    }

    void showDeviceList(BluetoothAdapter a) {
        Set<BluetoothDevice> bonded = a.getBondedDevices();
        if (bonded.isEmpty()) {
            log("Нет сопряжённых устройств");
            return;
        }
        final List<BluetoothDevice> dl = new ArrayList<>(bonded);
        String[] names = new String[dl.size()];
        for (int i = 0; i < dl.size(); i++) {
            String n = dl.get(i).getName();
            names[i] = (n == null ? "Без имени" : n) + " [" + dl.get(i).getAddress() + "]";
        }
        new AlertDialog.Builder(this).setTitle("Выберите адаптер").setItems(names, new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.35
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                MainActivity.this.connectToDevice((BluetoothDevice) dl.get(w));
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void connectToDevice(final BluetoothDevice dev) {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.36
            @Override // java.lang.Runnable
            public void run() {
                try {
                    MainActivity.this.btSocket = dev.createRfcommSocketToServiceRecord(MainActivity.ELM_UUID);
                    MainActivity.this.btSocket.connect();
                    MainActivity.this.outStream = MainActivity.this.btSocket.getOutputStream();
                    MainActivity.this.inStream = new BufferedReader(new InputStreamReader(MainActivity.this.btSocket.getInputStream()));
                    MainActivity.this.connected = true;
                    MainActivity.this.setStatus("Подключено: " + dev.getName());
                    MainActivity.this.log("=== Адаптер подключён ===");
                    MainActivity.this.sendRaw("ATZ");
                    MainActivity.this.delay(1000);
                    MainActivity.this.sendRaw("ATE0");
                    MainActivity.this.sendRaw("ATL0");
                    MainActivity.this.sendRaw("ATS0");
                    MainActivity.this.sendRaw("ATH0");
                    MainActivity.this.sendRaw("ATSP0");
                    MainActivity.this.delay(500);
                    MainActivity.this.log("ELM327 готов");
                } catch (Exception e) {
                    MainActivity.this.log("Ошибка: " + e.getMessage());
                    MainActivity.this.connected = false;
                }
            }
        }).start();
    }

    void requestPermissionsIfNeeded() {
        List<String> perms = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 31) {
            if (checkSelfPermission("android.permission.BLUETOOTH_SCAN") != 0) {
                perms.add("android.permission.BLUETOOTH_SCAN");
            }
            if (checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != 0) {
                perms.add("android.permission.BLUETOOTH_CONNECT");
            }
        }
        if (Build.VERSION.SDK_INT < 29 && checkSelfPermission("android.permission.WRITE_EXTERNAL_STORAGE") != 0) {
            perms.add("android.permission.WRITE_EXTERNAL_STORAGE");
        }
        if (!perms.isEmpty()) {
            requestPermissions((String[]) perms.toArray(new String[0]), REQ_PERMS);
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int rc, String[] p, int[] g) {
        super.onRequestPermissionsResult(rc, p, g);
        if (rc == REQ_PERMS) {
            boolean ok = true;
            for (int r : g) {
                if (r != 0) {
                    ok = false;
                }
            }
            log(ok ? "Разрешения получены" : "Некоторые разрешения не получены");
        }
    }

    void saveLogToPrefs(String m) {
        try {
            SharedPreferences p = getSharedPreferences("obd_log", 0);
            String old = p.getString("log", "");
            String nl = old + "\n" + m;
            if (nl.length() > 5000) {
                nl = nl.substring(nl.length() - 5000);
            }
            p.edit().putString("log", nl).apply();
        } catch (Exception e) {
        }
    }

    void log(final String m) {
        saveLogToPrefs(m);
        this.h.post(new Runnable() { // from class: com.hoverh2.obd.MainActivity.37
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.tvOutput.append(m + "\n");
                if (!MainActivity.this.userTouching) {
                    MainActivity.this.scrollView.post(new Runnable() { // from class: com.hoverh2.obd.MainActivity.37.1
                        @Override // java.lang.Runnable
                        public void run() {
                            MainActivity.this.scrollView.fullScroll(130);
                        }
                    });
                }
            }
        });
    }

    void setStatus(final String s) {
        this.h.post(new Runnable() { // from class: com.hoverh2.obd.MainActivity.38
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.tvStatus.setText("Статус: " + s);
            }
        });
    }

    void delay(int ms) {
        try {
            Thread.sleep(ms);
        } catch (Exception e) {
        }
    }

    void sendRaw(String cmd) throws Exception {
        if (this.outStream == null) {
            return;
        }
        this.outStream.write((cmd + "\r").getBytes());
        this.outStream.flush();
    }

    String sendCmd(String cmd) throws Exception {
        if (this.outStream == null) {
            return "NC";
        }
        sendRaw(cmd);
        delay(600);
        StringBuilder r = new StringBuilder();
        if (this.inStream != null) {
            long end = System.currentTimeMillis() + 1500;
            while (System.currentTimeMillis() < end) {
                if (this.inStream.ready()) {
                    char c = (char) this.inStream.read();
                    if (c == '>') {
                        break;
                    }
                    if (c != '\r' && c != '\n') {
                        r.append(c);
                    }
                } else {
                    Thread.sleep(50L);
                }
            }
        }
        return r.toString().trim();
    }

    String sendCmdLog(String cmd) throws Exception {
        String resp = sendCmd(cmd);
        log("> " + cmd + " => " + resp);
        return resp;
    }

    void exportLog() {
        try {
            SharedPreferences p = getSharedPreferences("obd_log", 0);
            String logData = p.getString("log", "");
            if (logData.isEmpty()) {
                log("Лог пуст");
                return;
            }
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "HoverH2");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File f = new File(dir, "log_" + ts + ".txt");
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(logData.getBytes("UTF-8"));
            fos.close();
            log("✓ Лог сохранён: " + f.getAbsolutePath());
            Toast.makeText(this, "Сохранено: " + f.getName(), 1).show();
        } catch (Exception e) {
            log("Ошибка экспорта: " + e.getMessage());
        }
    }

    void toggleLive() {
        if (!this.connected) {
            log("Сначала подключитесь");
            return;
        }
        if (this.liveMode) {
            this.liveMode = false;
            if (this.liveRunnable != null) {
                this.h.removeCallbacks(this.liveRunnable);
            }
            this.graphsPanel.setVisibility(8);
            log("═══ LIVE-мониторинг ОСТАНОВЛЕН ═══");
            return;
        }
        this.liveMode = true;
        this.graphsPanel.setVisibility(0);
        log("═══ LIVE-мониторинг ЗАПУЩЕН ═══");
        this.liveRunnable = new AnonymousClass39();
        this.h.post(this.liveRunnable);
    }

    /* JADX INFO: renamed from: com.hoverh2.obd.MainActivity$39, reason: invalid class name */
    class AnonymousClass39 implements Runnable {
        AnonymousClass39() {
        }

        @Override // java.lang.Runnable
        public void run() {
            if (MainActivity.this.liveMode) {
                new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.39.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            if (!"MT20U2".equals(MainActivity.this.currentProtocol) && !"MT20U2_CAN".equals(MainActivity.this.currentProtocol)) {
                                MainActivity.this.sendRaw("ATSP5");
                                MainActivity.this.delay(500);
                                MainActivity.this.sendRaw("ATSH8111F1");
                                MainActivity.this.delay(300);
                                MainActivity.this.sendRaw("ATIB10");
                                MainActivity.this.delay(300);
                                MainActivity.this.currentProtocol = "MT20U2";
                            }
                            MainActivity.this.sendCmd("81");
                            final int rpm = MainActivity.this.parseOBD(MainActivity.this.sendCmd("010C"), 2) / 4;
                            final int temp = MainActivity.this.parseOBD(MainActivity.this.sendCmd("0105"), 1) - 40;
                            final double volt = ((double) MainActivity.this.parseOBD(MainActivity.this.sendCmd("0142"), 2)) / 1000.0d;
                            MainActivity.this.h.post(new Runnable() { // from class: com.hoverh2.obd.MainActivity.39.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    MainActivity.this.graphRPM.addValue(rpm);
                                    MainActivity.this.graphTemp.addValue(temp);
                                    MainActivity.this.graphVolt.addValue((float) volt);
                                }
                            });
                        } catch (Exception e) {
                        }
                    }
                }).start();
                MainActivity.this.h.postDelayed(this, 1000L);
            }
        }
    }

    boolean requireECUConnection(String op) {
        if (!this.connected) {
            log("❌ ELM327 не подключён! Нажмите 'Подключить BT'");
            return false;
        }
        if ("MT20U2".equals(this.currentProtocol) || "MT20U2_CAN".equals(this.currentProtocol)) {
            return true;
        }
        log("❌ ЭБУ не инициализирован! Выполните 'Инициализация KWP2000'");
        return false;
    }

    boolean requireABSConnection(String op) {
        if (!this.connected) {
            log("❌ ELM327 не подключён!");
            return false;
        }
        if ("ABS".equals(this.currentProtocol)) {
            return true;
        }
        log("❌ ABS не инициализирован! Выполните 'Инициализация' в ABS/ESP");
        return false;
    }

    void initMT20U2() {
        if (this.connected) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.40
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ MT20U2: KWP2000 5baud ═══");
                        MainActivity.this.sendCmdLog("ATSP5");
                        MainActivity.this.delay(1000);
                        MainActivity.this.sendCmdLog("ATSH8111F1");
                        MainActivity.this.delay(500);
                        MainActivity.this.sendCmdLog("ATIB10");
                        MainActivity.this.delay(500);
                        MainActivity.this.sendCmd("81");
                        MainActivity.this.delay(800);
                        MainActivity.this.sendCmd("81");
                        MainActivity.this.delay(800);
                        String resp = MainActivity.this.sendCmd("2101");
                        MainActivity.this.log("PID: " + resp);
                        if (resp != null && !resp.contains("NO DATA") && resp.length() > 4) {
                            MainActivity.this.currentProtocol = "MT20U2";
                            MainActivity.this.log("✓ MT20U2 инициализирован");
                        } else {
                            MainActivity.this.sendCmdLog("ATSP2");
                            MainActivity.this.delay(1000);
                            MainActivity.this.sendCmdLog("ATSH8111F1");
                            MainActivity.this.sendCmdLog("ATIB10");
                            String resp2 = MainActivity.this.sendCmd("2101");
                            if (resp2 != null && resp2.length() > 4 && !resp2.contains("NO DATA")) {
                                MainActivity.this.currentProtocol = "MT20U2";
                                MainActivity.this.log("✓ MT20U2 через ATSP2");
                            } else {
                                MainActivity.this.sendCmdLog("ATSP6");
                                MainActivity.this.delay(1000);
                                MainActivity.this.sendCmdLog("ATSH7E0");
                                MainActivity.this.sendCmdLog("ATCRA7E8");
                                String resp3 = MainActivity.this.sendCmd("2101");
                                if (resp3 == null || resp3.length() <= 4 || resp3.contains("NO DATA")) {
                                    MainActivity.this.log("❌ MT20U2 не отвечает");
                                } else {
                                    MainActivity.this.currentProtocol = "MT20U2_CAN";
                                    MainActivity.this.log("✓ MT20U2 через CAN");
                                }
                            }
                        }
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        } else {
            log("Сначала подключитесь");
        }
    }

    void readMT20U2Data() {
        if (requireECUConnection("Данные")) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.41
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ MT20U2: Данные двигателя ═══");
                        MainActivity.this.sendCmd("81");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("Обороты: " + (MainActivity.this.parseOBD(MainActivity.this.sendCmd("010C"), 2) / 4) + " RPM");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("Скорость: " + MainActivity.this.parseOBD(MainActivity.this.sendCmd("010D"), 1) + " km/h");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("ОЖ: " + (MainActivity.this.parseOBD(MainActivity.this.sendCmd("0105"), 1) - 40) + " °C");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("Воздух: " + (MainActivity.this.parseOBD(MainActivity.this.sendCmd("010F"), 1) - 40) + " °C");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("ДЗ: " + ((MainActivity.this.parseOBD(MainActivity.this.sendCmd("0111"), 1) * 100) / 255) + " %");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("MAP: " + MainActivity.this.parseOBD(MainActivity.this.sendCmd("010B"), 1) + " kPa");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("U: " + String.format("%.2f", Double.valueOf(((double) MainActivity.this.parseOBD(MainActivity.this.sendCmd("0142"), 2)) / 1000.0d)) + " V");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("Нагрузка: " + ((MainActivity.this.parseOBD(MainActivity.this.sendCmd("0104"), 1) * 100) / 255) + " %");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("УОЗ: " + ((MainActivity.this.parseOBD(MainActivity.this.sendCmd("010E"), 1) / 2) - 64) + "°");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("MAF: " + String.format("%.2f", Double.valueOf(((double) MainActivity.this.parseOBD(MainActivity.this.sendCmd("0110"), 2)) / 100.0d)) + " g/s");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("STFT: " + String.format("%.1f", Double.valueOf((((double) (MainActivity.this.parseOBD(MainActivity.this.sendCmd("0106"), 1) - 128)) * 100.0d) / 128.0d)) + " %");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("LTFT: " + String.format("%.1f", Double.valueOf((((double) (MainActivity.this.parseOBD(MainActivity.this.sendCmd("0107"), 1) - 128)) * 100.0d) / 128.0d)) + " %");
                        MainActivity.this.log("═══ Конец ═══");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void readMT20U2DTC() {
        if (requireECUConnection("Ошибки")) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.42
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ MT20U2: Ошибки ═══");
                        MainActivity.this.sendCmd("81");
                        MainActivity.this.delay(300);
                        String dtc = MainActivity.this.sendCmd("03");
                        MainActivity.this.log("Текущие: " + dtc);
                        MainActivity.this.parseDTC(dtc);
                        MainActivity.this.delay(500);
                        String pending = MainActivity.this.sendCmd("07");
                        MainActivity.this.log("Ожидающие: " + pending);
                        MainActivity.this.parseDTC(pending);
                        MainActivity.this.log("═══ Конец ═══");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void clearMT20U2DTC() {
        if (requireECUConnection("Сброс")) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.43
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ MT20U2: Сброс ═══");
                        MainActivity.this.sendCmd("81");
                        MainActivity.this.delay(300);
                        MainActivity.this.log("Результат: " + MainActivity.this.sendCmd("04"));
                        MainActivity.this.log("═══ Сброс завершён ═══");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void adaptCKP() {
        if (requireECUConnection("Адаптация CKP")) {
            new AlertDialog.Builder(this).setTitle("АДАПТАЦИЯ CKP").setMessage("УСЛОВИЯ:\n• Двигатель ЗАПУЩЕН\n• ОЖ > 60°C\n• Напряжение 12-14V\n• Коробка в нейтрали\n\nПродолжить?").setPositiveButton("ДА", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.44
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    MainActivity.this.startCKPAdaptation();
                }
            }).setNegativeButton("ОТМЕНА", (DialogInterface.OnClickListener) null).show();
        }
    }

    void startCKPAdaptation() {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.45
            @Override // java.lang.Runnable
            public void run() {
                try {
                    MainActivity.this.log("═══ АДАПТАЦИЯ CKP ═══");
                    MainActivity.this.sendRaw("ATSP5");
                    MainActivity.this.delay(1000);
                    MainActivity.this.sendRaw("ATSH8111F1");
                    MainActivity.this.delay(500);
                    MainActivity.this.sendRaw("ATIB10");
                    MainActivity.this.delay(500);
                    int temp = MainActivity.this.parseOBD(MainActivity.this.sendCmd("0105"), 1) - 40;
                    MainActivity.this.log("ОЖ: " + temp + "°C");
                    if (temp < 60) {
                        MainActivity.this.log("❌ Двигатель холодный");
                        return;
                    }
                    double v = ((double) MainActivity.this.parseOBD(MainActivity.this.sendCmd("0142"), 2)) / 1000.0d;
                    MainActivity.this.log("U: " + String.format("%.2f", Double.valueOf(v)) + " V");
                    if (v >= 11.0d && v <= 14.5d) {
                        int rpm = MainActivity.this.parseOBD(MainActivity.this.sendCmd("010C"), 2) / 4;
                        MainActivity.this.log("RPM: " + rpm);
                        if (rpm < 500) {
                            MainActivity.this.log("❌ Двигатель не работает");
                            return;
                        }
                        MainActivity.this.log("✓ Условия в норме");
                        MainActivity.this.delay(500);
                        MainActivity.this.sendCmd("1081");
                        MainActivity.this.delay(1000);
                        MainActivity.this.sendCmd("2701");
                        MainActivity.this.delay(500);
                        MainActivity.this.sendCmd("2702FFFFFFFF");
                        MainActivity.this.delay(1000);
                        MainActivity.this.log("⚠ Запуск адаптации. Не трогайте педаль!");
                        MainActivity.this.delay(2000);
                        MainActivity.this.sendCmd("3101FF00");
                        MainActivity.this.delay(2000);
                        for (int i = 0; i < 20; i++) {
                            MainActivity.this.delay(1000);
                            if (i % 2 == 0) {
                                MainActivity.this.log("RPM: " + (MainActivity.this.parseOBD(MainActivity.this.sendCmd("010C"), 2) / 4) + " (" + (i + 1) + "с)");
                            }
                        }
                        String result = MainActivity.this.sendCmd("3103FF00");
                        MainActivity.this.log("Результат: " + result);
                        if (result.contains("7103") || result.contains("71 03")) {
                            MainActivity.this.log("✓ АДАПТАЦИЯ УСПЕШНА");
                        } else if (result.contains("7F")) {
                            MainActivity.this.log("❌ ОШИБКА: " + result);
                        } else {
                            MainActivity.this.log("⚠ Статус: " + result);
                        }
                        MainActivity.this.sendCmd("82");
                        MainActivity.this.delay(500);
                        MainActivity.this.log("═══ АДАПТАЦИЯ CKP ЗАВЕРШЕНА ═══");
                        return;
                    }
                    MainActivity.this.log("❌ Напряжение вне нормы");
                } catch (Exception e) {
                    MainActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void adaptTPS() {
        if (requireECUConnection("Адаптация TPS")) {
            new AlertDialog.Builder(this).setTitle("АДАПТАЦИЯ ДРОССЕЛЯ").setMessage("УСЛОВИЯ:\n• Зажигание ON\n• Двигатель ЗАГЛУШЕН\n• Педаль газа НЕ нажата\n\nПродолжить?").setPositiveButton("ДА", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.46
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    MainActivity.this.startTPSAdaptation();
                }
            }).setNegativeButton("ОТМЕНА", (DialogInterface.OnClickListener) null).show();
        }
    }

    void startTPSAdaptation() {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.47
            @Override // java.lang.Runnable
            public void run() {
                try {
                    MainActivity.this.log("═══ АДАПТАЦИЯ TPS ═══");
                    MainActivity.this.sendRaw("ATSP5");
                    MainActivity.this.delay(1000);
                    MainActivity.this.sendRaw("ATSH8111F1");
                    MainActivity.this.delay(500);
                    MainActivity.this.sendRaw("ATIB10");
                    MainActivity.this.delay(500);
                    int tps = (MainActivity.this.parseOBD(MainActivity.this.sendCmd("0111"), 1) * 100) / 255;
                    MainActivity.this.log("ДЗ: " + tps + " %");
                    if (tps > 5) {
                        MainActivity.this.log("❌ Дроссель открыт");
                        return;
                    }
                    int rpm = MainActivity.this.parseOBD(MainActivity.this.sendCmd("010C"), 2) / 4;
                    MainActivity.this.log("RPM: " + rpm);
                    if (rpm > 100) {
                        MainActivity.this.log("❌ Двигатель работает");
                        return;
                    }
                    MainActivity.this.log("✓ Условия в норме");
                    MainActivity.this.delay(500);
                    MainActivity.this.sendCmd("1081");
                    MainActivity.this.delay(1000);
                    MainActivity.this.sendCmd("2701");
                    MainActivity.this.delay(500);
                    MainActivity.this.sendCmd("2702FFFFFFFF");
                    MainActivity.this.delay(1000);
                    MainActivity.this.log("⚠ Дроссель будет двигаться!");
                    MainActivity.this.sendCmd("31010100");
                    MainActivity.this.delay(3000);
                    for (int i = 0; i < 10; i++) {
                        MainActivity.this.delay(1000);
                        MainActivity.this.sendCmd("81");
                        MainActivity.this.log("Жду... " + (i + 1) + "с");
                    }
                    String result = MainActivity.this.sendCmd("31030100");
                    MainActivity.this.log("Результат: " + result);
                    if (result.contains("7103")) {
                        MainActivity.this.log("✓ АДАПТАЦИЯ TPS УСПЕШНА");
                    } else {
                        MainActivity.this.log("⚠ Статус: " + result);
                    }
                    MainActivity.this.sendCmd("82");
                    MainActivity.this.delay(500);
                    MainActivity.this.log("═══ АДАПТАЦИЯ TPS ЗАВЕРШЕНА ═══");
                } catch (Exception e) {
                    MainActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void adaptInjectors() {
        if (requireECUConnection("Адаптация форсунок")) {
            new AlertDialog.Builder(this).setTitle("АДАПТАЦИЯ ФОРСУНОК").setMessage("УСЛОВИЯ:\n• Двигатель ЗАПУЩЕН и прогрет\n• ОЖ > 60°C\n• Обороты ХХ стабильны\n\nПродолжить?").setPositiveButton("ДА", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.48
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    MainActivity.this.startInjectorAdaptation();
                }
            }).setNegativeButton("ОТМЕНА", (DialogInterface.OnClickListener) null).show();
        }
    }

    void startInjectorAdaptation() {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.49
            @Override // java.lang.Runnable
            public void run() {
                try {
                    MainActivity.this.log("═══ АДАПТАЦИЯ ФОРСУНОК ═══");
                    MainActivity.this.sendRaw("ATSP5");
                    MainActivity.this.delay(1000);
                    MainActivity.this.sendRaw("ATSH8111F1");
                    MainActivity.this.delay(500);
                    MainActivity.this.sendRaw("ATIB10");
                    MainActivity.this.delay(500);
                    int temp = MainActivity.this.parseOBD(MainActivity.this.sendCmd("0105"), 1) - 40;
                    int rpm = MainActivity.this.parseOBD(MainActivity.this.sendCmd("010C"), 2) / 4;
                    MainActivity.this.log("ОЖ: " + temp + "°C, RPM: " + rpm);
                    if (temp < 60) {
                        MainActivity.this.log("❌ Двигатель холодный");
                        return;
                    }
                    if (rpm < 500) {
                        MainActivity.this.log("❌ Двигатель не работает");
                        return;
                    }
                    MainActivity.this.log("✓ Условия в норме");
                    MainActivity.this.delay(500);
                    MainActivity.this.sendCmd("1081");
                    MainActivity.this.delay(1000);
                    MainActivity.this.sendCmd("2701");
                    MainActivity.this.delay(500);
                    MainActivity.this.sendCmd("2702FFFFFFFF");
                    MainActivity.this.delay(1000);
                    MainActivity.this.sendCmd("31010200");
                    MainActivity.this.delay(2000);
                    for (int i = 0; i < 15; i++) {
                        MainActivity.this.delay(1000);
                        MainActivity.this.sendCmd("81");
                        MainActivity.this.log("RPM: " + (MainActivity.this.parseOBD(MainActivity.this.sendCmd("010C"), 2) / 4) + " (" + (i + 1) + "с)");
                    }
                    String result = MainActivity.this.sendCmd("31030200");
                    MainActivity.this.log("Результат: " + result);
                    if (result.contains("7103")) {
                        MainActivity.this.log("✓ АДАПТАЦИЯ ФОРСУНОК УСПЕШНА");
                    } else {
                        MainActivity.this.log("⚠ Статус: " + result);
                    }
                    MainActivity.this.sendCmd("82");
                    MainActivity.this.delay(500);
                    MainActivity.this.log("═══ АДАПТАЦИЯ ФОРСУНОК ЗАВЕРШЕНА ═══");
                } catch (Exception e) {
                    MainActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void initABS() {
        if (this.connected) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.50
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ ABS/ESP ═══");
                        MainActivity.this.sendCmdLog("ATSP5");
                        MainActivity.this.delay(1000);
                        String resp = MainActivity.this.sendCmd("2101");
                        MainActivity.this.log("Ответ: " + resp);
                        if (resp.contains("NO DATA") || resp.isEmpty()) {
                            MainActivity.this.sendCmdLog("ATSH28F1");
                            MainActivity.this.delay(500);
                            MainActivity.this.log("ATSH12F1: " + MainActivity.this.sendCmd("2101"));
                        }
                        MainActivity.this.currentProtocol = "ABS";
                        MainActivity.this.log("✓ ABS инициализирован");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        } else {
            log("Сначала подключитесь");
        }
    }

    void readABSData() {
        if (requireABSConnection("Данные ABS")) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.51
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("ABS: Данные");
                        MainActivity.this.log("Скорость: " + MainActivity.this.sendCmd("010D"));
                        MainActivity.this.delay(300);
                        MainActivity.this.log("ABS: " + MainActivity.this.sendCmd("0131"));
                        MainActivity.this.delay(300);
                        MainActivity.this.log("ESP: " + MainActivity.this.sendCmd("0132"));
                        MainActivity.this.sendCmd("ATSP0");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void readABSDTC() {
        if (requireABSConnection("Ошибки ABS")) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.52
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("ABS: Ошибки");
                        String dtc = MainActivity.this.sendCmd("03");
                        MainActivity.this.log("Ошибки: " + dtc);
                        MainActivity.this.parseDTC(dtc);
                        MainActivity.this.sendCmd("ATSP0");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void clearABSDTC() {
        if (requireABSConnection("Сброс ABS")) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.53
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("ABS: Сброс");
                        MainActivity.this.log("Результат: " + MainActivity.this.sendCmd("04"));
                        MainActivity.this.sendCmd("ATSP0");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void scanAllBlocks() {
        if (this.connected) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.54
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ СКАНЕР 0x10-0x7F ═══");
                        MainActivity.this.sendRaw("ATSP5");
                        MainActivity.this.delay(1000);
                        int found = 0;
                        for (int addr = 16; addr <= 127; addr++) {
                            String ah = String.format("%02X", Integer.valueOf(addr));
                            MainActivity.this.sendRaw("ATSH" + ah + "F1");
                            MainActivity.this.delay(400);
                            String resp = MainActivity.this.sendCmd("2101");
                            if (!resp.contains("NO DATA") && !resp.isEmpty() && resp.length() > 4) {
                                MainActivity.this.log("✓ 0x" + ah + ": " + resp);
                                found++;
                            }
                        }
                        MainActivity.this.log("Найдено: " + found);
                        MainActivity.this.sendRaw("ATSH00F1");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        } else {
            log("Сначала подключитесь");
        }
    }

    void identifyBlocks() {
        if (this.connected) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.55
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ ИДЕНТИФИКАЦИЯ ═══");
                        MainActivity.this.sendRaw("ATSP5");
                        MainActivity.this.delay(1000);
                        MainActivity.this.sendRaw("ATSH8111F1");
                        MainActivity.this.delay(500);
                        MainActivity.this.sendRaw("ATIB10");
                        MainActivity.this.delay(500);
                        MainActivity.this.log("VIN: " + MainActivity.this.sendCmd("0902"));
                        MainActivity.this.delay(500);
                        MainActivity.this.log("CALID: " + MainActivity.this.sendCmd("22F189"));
                        MainActivity.this.delay(500);
                        MainActivity.this.log("CVN: " + MainActivity.this.sendCmd("22F18A"));
                        MainActivity.this.delay(500);
                        MainActivity.this.log("Serial: " + MainActivity.this.sendCmd("22F18C"));
                        MainActivity.this.delay(500);
                        MainActivity.this.log("HW: " + MainActivity.this.sendCmd("1A91"));
                        MainActivity.this.delay(500);
                        MainActivity.this.log("SW: " + MainActivity.this.sendCmd("1A94"));
                        MainActivity.this.delay(500);
                        MainActivity.this.log("Date: " + MainActivity.this.sendCmd("22F199"));
                        MainActivity.this.delay(500);
                        MainActivity.this.log("Name: " + MainActivity.this.sendCmd("22F197"));
                        MainActivity.this.log("═══ Конец ═══");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        } else {
            log("Сначала подключитесь");
        }
    }

    void getECUInfo() {
        if (this.connected) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.56
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        MainActivity.this.log("═══ ИНФОРМАЦИЯ ЭБУ MT20U2 ═══");
                        MainActivity.this.sendRaw("ATSP5");
                        MainActivity.this.delay(1000);
                        MainActivity.this.sendRaw("ATSH8111F1");
                        MainActivity.this.delay(500);
                        MainActivity.this.sendRaw("ATIB10");
                        MainActivity.this.delay(500);
                        MainActivity.this.log("1. Расширенная сессия...");
                        String sess = MainActivity.this.sendCmd("1081");
                        MainActivity.this.log("Ответ: " + sess);
                        MainActivity.this.delay(1000);
                        MainActivity.this.log("2. Security Access (seed)...");
                        String seed = MainActivity.this.sendCmd("2701");
                        MainActivity.this.log("Seed: " + seed);
                        MainActivity.this.delay(500);
                        MainActivity.this.log("3. Security Access (key)...");
                        String key = MainActivity.this.sendCmd("2702FFFFFFFF");
                        MainActivity.this.log("Ответ: " + key);
                        MainActivity.this.delay(1000);
                        String calid = MainActivity.this.sendCmd("22F189");
                        MainActivity.this.log("4. CALID: " + calid);
                        MainActivity.this.delay(500);
                        String sw = MainActivity.this.sendCmd("1A94");
                        MainActivity.this.log("5. Версия прошивки: " + sw);
                        MainActivity.this.delay(500);
                        String hw = MainActivity.this.sendCmd("1A91");
                        MainActivity.this.log("6. Версия железа: " + hw);
                        MainActivity.this.delay(500);
                        String serial = MainActivity.this.sendCmd("22F18C");
                        MainActivity.this.log("7. Серийный номер: " + serial);
                        MainActivity.this.delay(500);
                        String date = MainActivity.this.sendCmd("22F199");
                        MainActivity.this.log("8. Дата прошивки: " + date);
                        MainActivity.this.delay(500);
                        String name = MainActivity.this.sendCmd("22F197");
                        MainActivity.this.log("9. Название ЭБУ: " + name);
                        MainActivity.this.delay(500);
                        String cvn = MainActivity.this.sendCmd("22F18A");
                        MainActivity.this.log("10. CVN: " + cvn);
                        MainActivity.this.sendCmd("82");
                        MainActivity.this.delay(500);
                        MainActivity.this.detectedFirmware = FirmwareDatabase.detectFirmware(sw, hw, calid);
                        if (MainActivity.this.detectedFirmware != null) {
                            MainActivity.this.log("\n✓ Обнаружена прошивка: " + MainActivity.this.detectedFirmware.version);
                            MainActivity.this.log("Автомобиль: " + MainActivity.this.detectedFirmware.carModel);
                            MainActivity.this.log("Двигатель: " + MainActivity.this.detectedFirmware.engine);
                        } else {
                            MainActivity.this.log("\n⚠ Прошивка не определена автоматически");
                        }
                        MainActivity.this.log("═══ ИНФОРМАЦИЯ ПОЛУЧЕНА ═══");
                    } catch (Exception e) {
                        MainActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        } else {
            log("Сначала подключитесь");
        }
    }

    void showFirmwareSelector() {
        List<FirmwareDatabase.FirmwareInfo> firmwares = FirmwareDatabase.getAllFirmwares();
        FirmwareSelectorDialog dialog = new FirmwareSelectorDialog(this, firmwares, this.detectedFirmware, new FirmwareSelectorDialog.OnFirmwareSelectedListener() { // from class: com.hoverh2.obd.MainActivity.57
            @Override // com.hoverh2.obd.FirmwareSelectorDialog.OnFirmwareSelectedListener
            public void onFirmwareSelected(FirmwareDatabase.FirmwareInfo firmware) {
                MainActivity.this.log("Выбрана прошивка: " + firmware.version);
                MainActivity.this.log("Автомобиль: " + firmware.carModel);
                MainActivity.this.log("Двигатель: " + firmware.engine);
                MainActivity.this.log("Протокол: " + firmware.protocol);
                MainActivity.this.log("Header: " + firmware.header);
                MainActivity.this.applyFirmwareSettings(firmware);
            }
        });
        dialog.show();
    }

    void applyFirmwareSettings(final FirmwareDatabase.FirmwareInfo firmware) {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.MainActivity.58
            @Override // java.lang.Runnable
            public void run() {
                try {
                    MainActivity.this.log("═══ Применение настроек " + firmware.version + " ═══");
                    String[] commands = firmware.initCommands.split("\n");
                    for (String str : commands) {
                        String cmd = str.trim();
                        if (!cmd.isEmpty() && !cmd.startsWith("//")) {
                            int ci = cmd.indexOf(40);
                            if (ci > 0) {
                                cmd = cmd.substring(0, ci).trim();
                            }
                            if (cmd.startsWith("AT")) {
                                MainActivity.this.log("Выполняю: " + cmd);
                                MainActivity.this.sendRaw(cmd);
                                MainActivity.this.delay(500);
                            }
                        }
                    }
                    String resp = MainActivity.this.sendCmd("2101");
                    MainActivity.this.log("Проверка связи: " + resp);
                    if (resp.contains("NO DATA") || resp.length() <= 4) {
                        MainActivity.this.log("⚠ Нет ответа");
                    } else {
                        MainActivity.this.log("✓ Прошивка " + firmware.version + " применена");
                        MainActivity.this.setStatus("Прошивка: " + firmware.version);
                    }
                } catch (Exception e) {
                    MainActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void showBlockSelector() {
        List<BlockInfo> blocks = new ArrayList<>();
        blocks.add(new BlockInfo("MT20U2", "33 51 01", "KWP2000 5baud", "Основной ЭБУ двигателя Delphi MT20U2. Header: source=33, target=51"));
        blocks.add(new BlockInfo("ABS/ESP", "12 F1 01", "ATSP5", "Блок антиблокировочной системы и системы стабилизации"));
        blocks.add(new BlockInfo("SRS", "16 F1 01", "KWP2000 5baud", "Блок подушек безопасности. Пин 12 или 13"));
        blocks.add(new BlockInfo("TCM", "7E1", "CAN 11bit 500k", "Блок управления АКПП"));
        blocks.add(new BlockInfo("BCM", "20 F1 01", "KWP2000 5baud", "Блок управления кузовом"));
        BlockSelectorDialog dialog = new BlockSelectorDialog(this, blocks, new BlockSelectorDialog.OnBlockSelectedListener() { // from class: com.hoverh2.obd.MainActivity.59
            @Override // com.hoverh2.obd.BlockSelectorDialog.OnBlockSelectedListener
            public void onBlockSelected(BlockInfo block) {
                MainActivity.this.log("Выбран блок: " + block.name);
                MainActivity.this.log("Header: " + block.address);
                MainActivity.this.log("Описание: " + block.description);
            }
        });
        dialog.setAiRecommendation("Сначала выполните сканирование блоков");
        dialog.show();
    }

    int parseOBD(String response, int bytes) {
        if (response == null || response.isEmpty()) {
            return 0;
        }
        try {
            String hex = response.replaceAll("\\s+", "").toUpperCase();
            int idx = hex.indexOf("41");
            if (idx >= 0) {
                hex = hex.substring(idx + 4);
            }
            if (hex.length() >= bytes * 2) {
                return Integer.parseInt(hex.substring(0, bytes * 2), 16);
            }
        } catch (Exception e) {
        }
        return 0;
    }

    void parseDTC(String response) {
        if (response == null || response.isEmpty()) {
            return;
        }
        try {
            String hex = response.replaceAll("\\s+", "").toUpperCase();
            int idx = hex.indexOf("43");
            if (idx >= 0) {
                hex = hex.substring(idx + 2);
            }
            for (int i = 0; i + 4 <= hex.length(); i += 4) {
                String code = hex.substring(i, i + 4);
                if (!code.equals("0000")) {
                    log("  DTC: " + decodeDTC(code));
                }
            }
        } catch (Exception e) {
        }
    }

    String decodeDTC(String hex) {
        String prefix;
        if (hex.length() < 4) {
            return hex;
        }
        int firstVal = Integer.parseInt(String.valueOf(hex.charAt(0)), 16);
        switch (firstVal >> 2) {
            case 0:
                prefix = "P0";
                break;
            case 1:
                prefix = "P1";
                break;
            case 2:
                prefix = "P2";
                break;
            case 3:
                prefix = "P3";
                break;
            case 4:
                prefix = "C0";
                break;
            case 5:
                prefix = "C1";
                break;
            case 6:
                prefix = "C2";
                break;
            case 7:
                prefix = "C3";
                break;
            case 8:
                prefix = "B0";
                break;
            case 9:
                prefix = "B1";
                break;
            case 10:
                prefix = "B2";
                break;
            case 11:
                prefix = "B3";
                break;
            case 12:
                prefix = "U0";
                break;
            case 13:
                prefix = "U1";
                break;
            case 14:
                prefix = "U2";
                break;
            case 15:
                prefix = "U3";
                break;
            default:
                prefix = "?";
                break;
        }
        return prefix + hex.substring(1);
    }

    boolean verifySignature() {
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 64);
            Signature[] signatureArr = pi.signatures;
            if (signatureArr.length > 0) {
                Signature sig = signatureArr[0];
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update(sig.toByteArray());
                log("Хеш подписи: " + bytesToHex(md.digest()).substring(0, 16) + "...");
                return true;
            }
        } catch (Exception e) {
            log("Ошибка подписи: " + e.getMessage());
        }
        return false;
    }

    String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", Byte.valueOf(b)));
        }
        return sb.toString();
    }

    boolean isDebugging() {
        return Debug.isDebuggerConnected() || Debug.waitingForDebugger();
    }

    boolean isEmulator() {
        String fp = Build.FINGERPRINT;
        String m = Build.MODEL;
        String hw = Build.HARDWARE;
        return fp.startsWith("generic") || fp.startsWith("unknown") || m.contains("google_sdk") || m.contains("Emulator") || m.contains("Android SDK") || hw.contains("goldfish") || hw.contains("ranchu");
    }

    boolean isRooted() {
        String line;
        BufferedReader br;
        BufferedReader br2;
        log("  Проверка root: запуск...");
        String[] suPaths = {"/system/app/Superuser.apk", "/system/app/SuperSU.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su", "/data/local/xbin/su", "/data/local/bin/su", "/data/local/su", "/system/sd/xbin/su", "/system/bin/failsafe/su", "/system/bin/daemonsu", "/system/xbin/daemonsu", "/dev/su", "/system/bin/.ext/su", "/system/bin/.ext/.su", "/system/xbin/magisk", "/sbin/magisk", "/debug_ramdisk/su"};
        for (String p : suPaths) {
            if (new File(p).exists()) {
                log("  Root: файл " + p);
                return true;
            }
        }
        String[] dirs = {"/data/adb/magisk", "/data/adb/ksu", "/data/adb/ap", "/data/adb/modules"};
        for (String d : dirs) {
            if (new File(d).exists()) {
                log("  Root: директория " + d);
                return true;
            }
        }
        try {
            Process proc = Runtime.getRuntime().exec(new String[]{"which", "su"});
            BufferedReader br3 = new BufferedReader(new InputStreamReader(proc.getInputStream()));
            String line2 = br3.readLine();
            br3.close();
            if (line2 != null && !line2.isEmpty()) {
                log("  Root: which su = " + line2);
                return true;
            }
        } catch (Exception e) {
        }
        try {
            Process proc2 = Runtime.getRuntime().exec(new String[]{"su", "-c", "id"});
            BufferedReader br4 = new BufferedReader(new InputStreamReader(proc2.getInputStream()));
            String line3 = br4.readLine();
            br4.close();
            proc2.waitFor();
            if (line3 != null && line3.contains("uid=0")) {
                log("  Root: su id = " + line3);
                return true;
            }
        } catch (Exception e2) {
        }
        String[] rootPkgs = {"com.topjohnwu.magisk", "me.weishu.kernelsu", "eu.chainfire.supersu", "com.koushikdutta.superuser", "com.noshufou.android.su", "com.thirdparty.superuser", "com.yellowes.su", "com.kingroot.kinguser", "com.su.root", "io.github.vvb2060.magisk", "top.janyo.magisk", "me.bmax.apatch"};
        for (String pkg : rootPkgs) {
            try {
                getPackageManager().getPackageInfo(pkg, 0);
                log("  Root: пакет " + pkg);
                return true;
            } catch (Exception e3) {
            }
        }
        try {
            try {
                try {
                    try {
                        try {
                            try {
                                Process proc3 = Runtime.getRuntime().exec(new String[]{"pm", "list", "packages"});
                                BufferedReader br5 = new BufferedReader(new InputStreamReader(proc3.getInputStream()));
                                while (true) {
                                    String line4 = br5.readLine();
                                    if (line4 != null) {
                                        String low = line4.toLowerCase();
                                        if (!low.contains("magisk") && !low.contains("kernelsu") && !low.contains("supersu") && !low.contains("apatch") && !low.contains("kingroot")) {
                                        }
                                        br5.close();
                                        log("  Root: pm list " + line4);
                                        return true;
                                    }
                                    br5.close();
                                    break;
                                }
                                while (true) {
                                    String line5 = br2.readLine();
                                    if (line5 != null) {
                                        if (line5.contains("magisk") || line5.contains("overlay /system") || line5.contains("tmpfs /system")) {
                                            br2.close();
                                            log("  Root: /proc/mounts magisk");
                                            return true;
                                        }
                                    } else {
                                        br2.close();
                                        break;
                                    }
                                }
                                while (true) {
                                    String line6 = br.readLine();
                                    if (line6 != null) {
                                        if (line6.contains("magiskd") || line6.contains("zygiskd") || line6.contains("ksud")) {
                                            br.close();
                                            log("  Root: процесс " + line6.trim());
                                            return true;
                                        }
                                    } else {
                                        br.close();
                                        break;
                                    }
                                }
                            } catch (Exception e4) {
                            }
                            Process proc4 = Runtime.getRuntime().exec("getprop ro.build.tags");
                            BufferedReader br6 = new BufferedReader(new InputStreamReader(proc4.getInputStream()));
                            String tags = br6.readLine();
                            br6.close();
                            if (tags != null && tags.contains("test-keys")) {
                                log("  Root: test-keys прошивка");
                                return true;
                            }
                        } catch (Exception e5) {
                        }
                        Process proc5 = Runtime.getRuntime().exec("ps -A");
                        br = new BufferedReader(new InputStreamReader(proc5.getInputStream()));
                    } catch (Exception e6) {
                    }
                    br2 = new BufferedReader(new FileReader("/proc/mounts"));
                } catch (Exception e7) {
                }
                Process proc6 = Runtime.getRuntime().exec("getprop service.adb.root");
                BufferedReader br7 = new BufferedReader(new InputStreamReader(proc6.getInputStream()));
                String val = br7.readLine();
                br7.close();
                if ("1".equals(val)) {
                    log("  Root: adb root");
                    return true;
                }
            } catch (Exception e8) {
            }
            Process proc7 = Runtime.getRuntime().exec("getprop ro.debuggable");
            BufferedReader br8 = new BufferedReader(new InputStreamReader(proc7.getInputStream()));
            String val2 = br8.readLine();
            br8.close();
            if ("1".equals(val2)) {
                log("  Root: ro.debuggable=1");
                return true;
            }
        } catch (Exception e9) {
        }
        String env = System.getenv("LD_PRELOAD");
        if (env != null && (env.contains("libriru") || env.contains("libzygisk") || env.contains("magisk"))) {
            log("  Root: LD_PRELOAD=" + env);
            return true;
        }
        try {
            Process proc8 = Runtime.getRuntime().exec(new String[]{"which", "busybox"});
            BufferedReader br9 = new BufferedReader(new InputStreamReader(proc8.getInputStream()));
            String line7 = br9.readLine();
            br9.close();
            if (line7 != null && !line7.isEmpty()) {
                log("  Root: busybox в " + line7);
                return true;
            }
        } catch (Exception e10) {
        }
        try {
            Process proc9 = Runtime.getRuntime().exec("id");
            BufferedReader br10 = new BufferedReader(new InputStreamReader(proc9.getInputStream()));
            String id = br10.readLine();
            br10.close();
            if (id != null && (id.contains("uid=0") || id.contains("u:r:magisk") || id.contains("u:r:ksu"))) {
                log("  Root: id = " + id);
                return true;
            }
        } catch (Exception e11) {
        }
        try {
            Process proc10 = Runtime.getRuntime().exec(new String[]{"ls", "/data/adb"});
            BufferedReader br11 = new BufferedReader(new InputStreamReader(proc10.getInputStream()));
            do {
                line = br11.readLine();
                if (line != null) {
                    if (line.contains("magisk") || line.contains("ksu")) {
                        break;
                    }
                } else {
                    br11.close();
                    log("  Root: не обнаружен");
                    return false;
                }
            } while (!line.contains("apatch"));
            br11.close();
            log("  Root: /data/adb/" + line);
            return true;
        } catch (Exception e12) {
        }
    }

    void runSecurityChecks() {
        log("═══ Проверки безопасности v8.0 ═══");
        verifySignature();
        log(isDebugging() ? "⚠ Отладчик обнаружен" : "✓ Отладчик не обнаружен");
        log(isEmulator() ? "⚠ Запуск на эмуляторе" : "✓ Реальное устройство");
        SharedPreferences prefs = getSharedPreferences("app_prefs", 0);
        if (!prefs.getBoolean("disclaimer_accepted", false)) {
            showDisclaimer();
        } else {
            checkRootWithWarning();
        }
    }

    void showDisclaimer() {
        new AlertDialog.Builder(this).setTitle("⚠ ВАЖНО — Прочитайте перед использованием").setMessage("ОТКАЗ ОТ ОТВЕТСТВЕННОСТИ\n\n1. Использование приложения\nHoverH2 OBD предназначено исключительно для информационных и диагностических целей. Автор (zliden) не несёт ответственности за любой ущерб, возникший в результате использования приложения, включая, но не ограничиваясь:\n• Повреждение электронных блоков управления (ЭБУ)\n• Сброс адаптаций и калибровок\n• Некорректная работа систем автомобиля\n• Потеря данных или настроек\n\n2. Сервисные процедуры\nАдаптации (ДПКВ, дроссель, форсунки) выполняются на ваш страх и риск. Рекомендуется проводить их в присутствии квалифицированного специалиста.\n\n3. Точность данных\nПриложение использует протоколы OBD-II/KWP2000. Результаты диагностики могут отличаться от данных дилерского оборудования.\n\n4. Шифрование данных\n⚠ ВАЖНО: Данные, отправляемые в AI-ассистент (Pollinations, DeepSeek) и открываемые через браузер (Google, DuckDuckGo), ПЕРЕДАЮТСЯ ПО ОТКРЫТЫМ КАНАЛАМ БЕЗ ШИФРОВАНИЯ со стороны приложения.\nНе вводите персональные данные, VIN, номера документов в запросы к AI.\n\n5. Root-доступ\nПриложение может работать на устройствах с root-доступом, но это повышает риски безопасности.\n\nНажимая 'Принимаю', вы подтверждаете что прочитали и согласны с условиями.").setCancelable(false).setPositiveButton("✅ Принимаю", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.61
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                SharedPreferences prefs = MainActivity.this.getSharedPreferences("app_prefs", 0);
                prefs.edit().putBoolean("disclaimer_accepted", true).apply();
                MainActivity.this.log("✓ Disclaimer принят");
                MainActivity.this.checkRootWithWarning();
            }
        }).setNegativeButton("❌ Отмена", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.60
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                MainActivity.this.log("✗ Пользователь отказался от условий");
                Toast.makeText(MainActivity.this, "Приложение закрыто", 1).show();
                MainActivity.this.finish();
            }
        }).show();
    }

    void checkRootWithWarning() {
        boolean rootFound = isRooted();
        log(rootFound ? "⚠ Root-доступ обнаружен" : "✓ Root не обнаружен");
        if (rootFound) {
            SharedPreferences prefs = getSharedPreferences("app_prefs", 0);
            if (!prefs.getBoolean("root_warning_accepted", false)) {
                showRootWarning();
            }
        }
    }

    void showRootWarning() {
        new AlertDialog.Builder(this).setTitle("🔓 Предупреждение о root").setMessage("⚠ ОБНАРУЖЕН ROOT-ДОСТУП ⚠\n\nНа вашем устройстве обнаружены признаки root-прав (Magisk/KernelSU/SuperSU).\n\nРИСКИ:\n• Снижение безопасности устройства\n• Возможность перехвата данных Bluetooth\n• Невозможность использования банковских приложений\n• Потеря гарантии на устройство\n\n⚠ ШИФРОВАНИЕ ДАННЫХ:\nПри использовании AI-ассистента (Pollinations/DeepSeek) и браузера:\n• Запросы передаются через HTTPS (стандартное шифрование сайта)\n• НО: само приложение НЕ шифрует данные перед отправкой\n• На root-устройстве другие приложения могут перехватывать трафик\n• Не вводите конфиденциальные данные в AI-чат\n\nРЕКОМЕНДАЦИИ:\n• Используйте AI только для технических вопросов по диагностике\n• Не отправляйте VIN, номера документов, личные данные\n• Рассмотрите использование Magisk DenyList для этого приложения\n\nВы хотите продолжить использование приложения?").setCancelable(false).setPositiveButton("✅ Понимаю риски, продолжить", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.63
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                SharedPreferences prefs = MainActivity.this.getSharedPreferences("app_prefs", 0);
                prefs.edit().putBoolean("root_warning_accepted", true).apply();
                MainActivity.this.log("✓ Предупреждение о root принято");
            }
        }).setNegativeButton("❌ Выйти", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.MainActivity.62
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                MainActivity.this.log("✗ Пользователь отказался от использования с root");
                Toast.makeText(MainActivity.this, "Приложение закрыто", 1).show();
                MainActivity.this.finish();
            }
        }).show();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        this.liveMode = false;
        if (this.liveRunnable != null) {
            this.h.removeCallbacks(this.liveRunnable);
        }
        try {
            if (this.btSocket != null) {
                this.btSocket.close();
            }
            if (this.wifiSocket != null) {
                this.wifiSocket.close();
            }
        } catch (Exception e) {
        }
    }
}
