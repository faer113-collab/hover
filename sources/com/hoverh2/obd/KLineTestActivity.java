package com.hoverh2.obd;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public class KLineTestActivity extends Activity {
    static final UUID ELM_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    static final int REQ_BT = 2001;
    static final int REQ_PERMS = 2002;
    BluetoothSocket btSocket;
    BufferedReader inStream;
    OutputStream outStream;
    ScrollView scrollView;
    TextView tvOutput;
    boolean userTouching = false;
    Handler h = new Handler(Looper.getMainLooper());
    boolean connected = false;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kline_test);
        this.tvOutput = (TextView) findViewById(R.id.tvOutput);
        this.scrollView = (ScrollView) findViewById(R.id.scrollView);
        Button btnConnect = (Button) findViewById(R.id.btnConnect);
        Button btnCheckVoltage = (Button) findViewById(R.id.btnCheckVoltage);
        Button btnMonitorBus = (Button) findViewById(R.id.btnMonitorBus);
        Button btnTestInit = (Button) findViewById(R.id.btnTestInit);
        Button btnEmulateECU = (Button) findViewById(R.id.btnEmulateECU);
        Button btnTestShort = (Button) findViewById(R.id.btnTestShort);
        Button btnTestSRS = (Button) findViewById(R.id.btnTestSRS);
        Button btnBack = (Button) findViewById(R.id.btnBack);
        btnConnect.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.connectELM();
            }
        });
        btnCheckVoltage.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.checkVoltage();
            }
        });
        btnMonitorBus.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.monitorBus();
            }
        });
        btnTestInit.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.testInitialization();
            }
        });
        btnEmulateECU.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.emulateECU();
            }
        });
        btnTestShort.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.testShortCircuit();
            }
        });
        btnTestSRS.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.testSRS();
            }
        });
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                KLineTestActivity.this.disconnectELM();
                KLineTestActivity.this.finish();
            }
        });
        this.scrollView.setOnTouchListener(new View.OnTouchListener() { // from class: com.hoverh2.obd.KLineTestActivity.9
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == 0 || event.getAction() == 2) {
                    KLineTestActivity.this.userTouching = true;
                } else if (event.getAction() == 1 || event.getAction() == 3) {
                    KLineTestActivity.this.userTouching = false;
                    KLineTestActivity.this.scrollView.post(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.9.1
                        @Override // java.lang.Runnable
                        public void run() {
                            KLineTestActivity.this.scrollView.fullScroll(130);
                        }
                    });
                }
                return false;
            }
        });
        log("=== Тест K-line и SRS ===");
        log("⚠ ELM327 НЕ подключён");
        log("Нажмите '🔌 Подключить ELM327' для начала работы");
        log("");
        log("ИНФОРМАЦИЯ:");
        log("• SRS на Hover H2 — пин 12 или 13");
        log("• Двигатель MT20U2 — пин 7");
        log("• ELM327 по умолчанию работает только с пином 7");
    }

    void connectELM() {
        if (this.connected) {
            log("✓ ELM327 уже подключён");
            return;
        }
        if (Build.VERSION.SDK_INT >= 31 && (checkSelfPermission("android.permission.BLUETOOTH_CONNECT") != 0 || checkSelfPermission("android.permission.BLUETOOTH_SCAN") != 0)) {
            requestPermissions(new String[]{"android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_SCAN"}, REQ_PERMS);
            log("Запрашиваем разрешения Bluetooth...");
            return;
        }
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null) {
            log("❌ Bluetooth не поддерживается на этом устройстве");
        } else if (!adapter.isEnabled()) {
            log("Bluetooth выключен. Включаем...");
            startActivityForResult(new Intent("android.bluetooth.adapter.action.REQUEST_ENABLE"), REQ_BT);
        } else {
            showDeviceList(adapter);
        }
    }

    void showDeviceList(BluetoothAdapter adapter) {
        Set<BluetoothDevice> bonded = adapter.getBondedDevices();
        if (bonded.isEmpty()) {
            log("❌ Нет сопряжённых устройств");
            log("Сопрягите ELM327 в настройках Bluetooth телефона");
            return;
        }
        final List<BluetoothDevice> deviceList = new ArrayList<>(bonded);
        String[] deviceNames = new String[deviceList.size()];
        for (int i = 0; i < deviceList.size(); i++) {
            String name = deviceList.get(i).getName();
            if (name == null) {
                name = "Без имени";
            }
            deviceNames[i] = name + " [" + deviceList.get(i).getAddress() + "]";
        }
        new AlertDialog.Builder(this).setTitle("Выберите ELM327 адаптер").setItems(deviceNames, new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.KLineTestActivity.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                KLineTestActivity.this.connectToDevice((BluetoothDevice) deviceList.get(which));
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void connectToDevice(final BluetoothDevice device) {
        log("Подключение к " + device.getName() + "...");
        new Thread(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.11
            @Override // java.lang.Runnable
            public void run() {
                try {
                    KLineTestActivity.this.btSocket = device.createRfcommSocketToServiceRecord(KLineTestActivity.ELM_UUID);
                    KLineTestActivity.this.btSocket.connect();
                    KLineTestActivity.this.outStream = KLineTestActivity.this.btSocket.getOutputStream();
                    KLineTestActivity.this.inStream = new BufferedReader(new InputStreamReader(KLineTestActivity.this.btSocket.getInputStream()));
                    KLineTestActivity.this.connected = true;
                    KLineTestActivity.this.sendRaw("ATZ");
                    KLineTestActivity.this.delay(1500);
                    KLineTestActivity.this.sendRaw("ATE0");
                    KLineTestActivity.this.delay(500);
                    KLineTestActivity.this.sendRaw("ATL0");
                    KLineTestActivity.this.delay(500);
                    KLineTestActivity.this.sendRaw("ATS0");
                    KLineTestActivity.this.delay(500);
                    KLineTestActivity.this.sendRaw("ATH0");
                    KLineTestActivity.this.delay(500);
                    String version = KLineTestActivity.this.sendCmd("ATI");
                    KLineTestActivity.this.h.post(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.11.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Button btnConnect = (Button) KLineTestActivity.this.findViewById(R.id.btnConnect);
                            btnConnect.setText("✓ ELM327 подключён");
                            btnConnect.setBackgroundColor(-11751600);
                        }
                    });
                    KLineTestActivity.this.log("✓ ELM327 подключён: " + device.getName());
                    KLineTestActivity.this.log("Версия: " + version);
                    KLineTestActivity.this.log("Теперь можно запускать тесты");
                } catch (Exception e) {
                    KLineTestActivity.this.connected = false;
                    KLineTestActivity.this.log("❌ Ошибка подключения: " + e.getMessage());
                    KLineTestActivity.this.log("Проверьте что адаптер включён и находится рядом");
                }
            }
        }).start();
    }

    void disconnectELM() {
        this.connected = false;
        try {
            if (this.btSocket != null) {
                this.btSocket.close();
            }
            if (this.outStream != null) {
                this.outStream.close();
            }
            if (this.inStream != null) {
                this.inStream.close();
            }
        } catch (Exception e) {
        }
        this.btSocket = null;
        this.outStream = null;
        this.inStream = null;
    }

    boolean requireConnection() {
        if (!this.connected) {
            log("❌ ELM327 не подключён!");
            log("Нажмите '🔌 Подключить ELM327' вверху экрана");
            return false;
        }
        return true;
    }

    void checkVoltage() {
        if (requireConnection()) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.12
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        KLineTestActivity.this.log("═══ Проверка напряжения K-line ═══");
                        String voltage = KLineTestActivity.this.sendCmd("ATRV");
                        KLineTestActivity.this.log("Напряжение бортсети: " + voltage + " V");
                        double volt = 0.0d;
                        try {
                            volt = Double.parseDouble(voltage.trim());
                        } catch (Exception e) {
                        }
                        if (volt < 10.0d) {
                            KLineTestActivity.this.log("⚠ Низкое напряжение! Проверьте подключение к OBD2");
                            KLineTestActivity.this.log("═══ Тест прерван ═══");
                            return;
                        }
                        KLineTestActivity.this.log("\nМониторинг K-line (5 секунд)...");
                        KLineTestActivity.this.sendRaw("ATMA");
                        StringBuilder busData = new StringBuilder();
                        long startTime = System.currentTimeMillis();
                        while (System.currentTimeMillis() - startTime < 5000) {
                            if (KLineTestActivity.this.inStream != null && KLineTestActivity.this.inStream.ready()) {
                                char c = (char) KLineTestActivity.this.inStream.read();
                                if (c != '\r' && c != '\n') {
                                    busData.append(c);
                                }
                            } else {
                                Thread.sleep(100L);
                            }
                        }
                        KLineTestActivity.this.sendRaw("\r");
                        KLineTestActivity.this.delay(500);
                        if (busData.length() > 0) {
                            KLineTestActivity.this.log("Данные на шине: " + busData.toString().substring(0, Math.min(100, busData.length())));
                            KLineTestActivity.this.log("✓ K-line активен");
                        } else {
                            KLineTestActivity.this.log("✗ K-line молчит");
                            KLineTestActivity.this.log("Возможные причины: зажигание выключено, обрыв, КЗ");
                        }
                        KLineTestActivity.this.log("═══ Проверка завершена ═══");
                    } catch (Exception e2) {
                        KLineTestActivity.this.log("Ошибка: " + e2.getMessage());
                    }
                }
            }).start();
        }
    }

    void monitorBus() {
        if (requireConnection()) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.13
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        KLineTestActivity.this.log("═══ Мониторинг K-line ═══");
                        KLineTestActivity.this.log("Слушаю шину 10 секунд...\n");
                        KLineTestActivity.this.sendRaw("ATMA");
                        long startTime = System.currentTimeMillis();
                        int lineCount = 0;
                        while (System.currentTimeMillis() - startTime < 10000 && lineCount < 50) {
                            if (KLineTestActivity.this.inStream != null && KLineTestActivity.this.inStream.ready()) {
                                StringBuilder line = new StringBuilder();
                                while (KLineTestActivity.this.inStream.ready()) {
                                    char c = (char) KLineTestActivity.this.inStream.read();
                                    if (c != '\r' && c != '\n') {
                                        line.append(c);
                                    }
                                    if (line.length() <= 0) {
                                        break;
                                    }
                                    KLineTestActivity.this.log(line.toString());
                                    lineCount++;
                                    break;
                                }
                            }
                            Thread.sleep(100L);
                        }
                        KLineTestActivity.this.sendRaw("\r");
                        KLineTestActivity.this.delay(500);
                        KLineTestActivity.this.log("\nМониторинг завершён. Получено строк: " + lineCount);
                        if (lineCount == 0) {
                            KLineTestActivity.this.log("⚠ Шина молчит");
                        } else {
                            KLineTestActivity.this.log("✓ Шина активна");
                        }
                        KLineTestActivity.this.log("═══ Конец мониторинга ═══");
                    } catch (Exception e) {
                        KLineTestActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void testInitialization() {
        if (requireConnection()) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.14
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        KLineTestActivity.this.log("═══ Тест инициализации KWP2000 ═══");
                        KLineTestActivity.this.sendCmd("ATZ");
                        KLineTestActivity.this.delay(1000);
                        KLineTestActivity.this.sendCmd("ATE0");
                        KLineTestActivity.this.sendCmd("ATS0");
                        KLineTestActivity.this.sendCmd("ATL0");
                        KLineTestActivity.this.sendCmd("ATH0");
                        String[][] tests = {new String[]{"ATSP5", "KWP2000 5baud", "335101", "5133"}, new String[]{"ATSP5", "KWP2000 fast", "335101", "5133"}, new String[]{"ATSP2", "KWP2000 fast (alt)", "335101", "5133"}, new String[]{"ATSP5", "KWP2000 SRS пин7", "16F101", "5133"}};
                        for (String[] test : tests) {
                            KLineTestActivity.this.log("\nПробуем " + test[1] + "...");
                            KLineTestActivity.this.sendCmd(test[0]);
                            KLineTestActivity.this.delay(1000);
                            KLineTestActivity.this.sendCmd("ATSH" + test[2]);
                            KLineTestActivity.this.delay(500);
                            KLineTestActivity.this.sendCmd("ATCRA" + test[3]);
                            KLineTestActivity.this.delay(500);
                            String data = KLineTestActivity.this.sendCmd("2101");
                            KLineTestActivity.this.log("  Ответ: " + data);
                            if (!data.contains("NO DATA") && data.length() > 4) {
                                KLineTestActivity.this.log("  ✓ Успех! Header: " + test[2]);
                                KLineTestActivity.this.log("═══ Инициализация успешна ═══");
                                return;
                            }
                        }
                        KLineTestActivity.this.log("\n⚠ Ни один протокол не ответил");
                        KLineTestActivity.this.log("═══ Тест завершён ═══");
                    } catch (Exception e) {
                        KLineTestActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void emulateECU() {
        if (requireConnection()) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.15
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        KLineTestActivity.this.log("═══ Эмуляция ответа ЭБУ ═══");
                        KLineTestActivity.this.sendCmd("ATL1");
                        KLineTestActivity.this.sendCmd("ATS1");
                        KLineTestActivity.this.sendCmd("ATH1");
                        KLineTestActivity.this.sendCmd("ATSH51F1");
                        KLineTestActivity.this.delay(500);
                        KLineTestActivity.this.log("Мониторю запросы 15 секунд...\n");
                        KLineTestActivity.this.sendRaw("ATMA");
                        long startTime = System.currentTimeMillis();
                        int count = 0;
                        while (System.currentTimeMillis() - startTime < 15000 && count < 20) {
                            if (KLineTestActivity.this.inStream != null && KLineTestActivity.this.inStream.ready()) {
                                StringBuilder req = new StringBuilder();
                                while (KLineTestActivity.this.inStream.ready()) {
                                    char c = (char) KLineTestActivity.this.inStream.read();
                                    if (c != '\r' && c != '\n') {
                                        req.append(c);
                                    }
                                    if (req.length() <= 0) {
                                        break;
                                    }
                                    String r = req.toString().trim();
                                    KLineTestActivity.this.log("Запрос: " + r);
                                    if (r.contains("2101")) {
                                        KLineTestActivity.this.log("  → 41 00 BE 3E B8 13");
                                        KLineTestActivity.this.sendRaw("4100BE3EB813\r");
                                    } else if (r.contains("010C")) {
                                        KLineTestActivity.this.log("  → 41 0C 1A F8");
                                        KLineTestActivity.this.sendRaw("410C1AF8\r");
                                    } else if (r.contains("0105")) {
                                        KLineTestActivity.this.log("  → 41 05 5A");
                                        KLineTestActivity.this.sendRaw("41055A\r");
                                    } else if (r.contains("03")) {
                                        KLineTestActivity.this.log("  → 43 00 00");
                                        KLineTestActivity.this.sendRaw("430000\r");
                                    } else {
                                        KLineTestActivity.this.log("  → 7F " + r.substring(0, 2) + " 11");
                                        KLineTestActivity.this.sendRaw("7F" + r.substring(0, 2) + "11\r");
                                    }
                                    count++;
                                    break;
                                }
                            }
                            Thread.sleep(100L);
                        }
                        KLineTestActivity.this.sendRaw("\r");
                        KLineTestActivity.this.delay(500);
                        KLineTestActivity.this.log("\nЭмуляция завершена. Обработано: " + count);
                        KLineTestActivity.this.log("═══ Конец эмуляции ═══");
                    } catch (Exception e) {
                        KLineTestActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void testShortCircuit() {
        if (requireConnection()) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.16
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        KLineTestActivity.this.log("═══ Тест замыкания K-line ═══");
                        String voltage = KLineTestActivity.this.sendCmd("ATRV");
                        KLineTestActivity.this.log("1. Напряжение: " + voltage + " V");
                        double volt = 0.0d;
                        try {
                            volt = Double.parseDouble(voltage.trim());
                        } catch (Exception e) {
                        }
                        if (volt < 10.0d) {
                            KLineTestActivity.this.log("⚠ Низкое напряжение!");
                            KLineTestActivity.this.log("═══ Тест прерван ═══");
                            return;
                        }
                        KLineTestActivity.this.log("\n2. Тест инициализации...");
                        KLineTestActivity.this.sendCmd("ATSP5");
                        KLineTestActivity.this.delay(1000);
                        KLineTestActivity.this.sendCmd("ATSH8111F1");
                        KLineTestActivity.this.sendCmd("ATIB10");
                        KLineTestActivity.this.delay(500);
                        String resp = KLineTestActivity.this.sendCmd("2101");
                        KLineTestActivity.this.log("   Ответ: " + resp);
                        if (resp.contains("NO DATA") || resp.isEmpty()) {
                            KLineTestActivity.this.log("\n⚠ Нет ответа. Проверка на КЗ...");
                            KLineTestActivity.this.sendRaw("ATMA");
                            KLineTestActivity.this.delay(2000);
                            StringBuilder noise = new StringBuilder();
                            while (KLineTestActivity.this.inStream != null && KLineTestActivity.this.inStream.ready()) {
                                char c = (char) KLineTestActivity.this.inStream.read();
                                if (c != '\r' && c != '\n') {
                                    noise.append(c);
                                }
                            }
                            KLineTestActivity.this.sendRaw("\r");
                            KLineTestActivity.this.delay(500);
                            if (noise.length() > 50) {
                                KLineTestActivity.this.log("   Шум: " + noise.toString().substring(0, Math.min(50, noise.length())));
                                KLineTestActivity.this.log("   ⚠ Возможно КЗ K-line");
                            } else {
                                KLineTestActivity.this.log("   Шина чистая. ⚠ Возможен обрыв K-line");
                            }
                        } else {
                            KLineTestActivity.this.log("\n✓ ЭБУ отвечает — КЗ нет");
                        }
                        KLineTestActivity.this.log("═══ Тест завершён ═══");
                    } catch (Exception e2) {
                        KLineTestActivity.this.log("Ошибка: " + e2.getMessage());
                    }
                }
            }).start();
        }
    }

    void testSRS() {
        if (requireConnection()) {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.17
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        KLineTestActivity.this.log("═══ ТЕСТ ПОДКЛЮЧЕНИЯ К SRS ═══");
                        KLineTestActivity.this.log("");
                        KLineTestActivity.this.log("ИНФОРМАЦИЯ:");
                        KLineTestActivity.this.log("• SRS на Hover H2 — пин 12 или 13");
                        KLineTestActivity.this.log("• ELM327 по умолчанию — пин 7");
                        KLineTestActivity.this.log("• Нужно переключить ELM327 на другой пин");
                        KLineTestActivity.this.log("");
                        KLineTestActivity.this.sendCmd("ATZ");
                        KLineTestActivity.this.delay(1000);
                        KLineTestActivity.this.sendCmd("ATE0");
                        KLineTestActivity.this.sendCmd("ATS0");
                        KLineTestActivity.this.sendCmd("ATL0");
                        KLineTestActivity.this.sendCmd("ATH0");
                        String version = KLineTestActivity.this.sendCmd("ATI");
                        KLineTestActivity.this.log("Версия ELM327: " + version);
                        if (!version.contains("ELM327")) {
                            KLineTestActivity.this.log("⚠ Не ELM327 адаптер!");
                            return;
                        }
                        KLineTestActivity.this.log("\n1. Пробуем пин 7 (стандартный)...");
                        KLineTestActivity.this.sendCmd("ATSP5");
                        KLineTestActivity.this.delay(1000);
                        KLineTestActivity.this.sendCmd("ATSH58F1");
                        KLineTestActivity.this.sendCmd("ATIB10");
                        KLineTestActivity.this.delay(500);
                        String resp = KLineTestActivity.this.sendCmd("2101");
                        KLineTestActivity.this.log("   Ответ: " + resp);
                        if (!resp.contains("NO DATA") && resp.length() > 4) {
                            KLineTestActivity.this.log("   ✓ SRS найден на пине 7!");
                            KLineTestActivity.this.log("   Header: 16 F1 01");
                            KLineTestActivity.this.log("═══ SRS НАЙДЕН ═══");
                            return;
                        }
                        KLineTestActivity.this.log("   ✗ Нет ответа");
                        KLineTestActivity.this.log("\n2. Переключаем на пин 12 (ATPP)...");
                        KLineTestActivity.this.sendCmd("ATPP0CON");
                        KLineTestActivity.this.delay(500);
                        KLineTestActivity.this.sendCmd("ATPP0CSV0C");
                        KLineTestActivity.this.delay(500);
                        KLineTestActivity.this.sendCmd("ATSP5");
                        KLineTestActivity.this.delay(1000);
                        KLineTestActivity.this.sendCmd("ATSH58F1");
                        KLineTestActivity.this.sendCmd("ATIB10");
                        KLineTestActivity.this.delay(500);
                        String resp2 = KLineTestActivity.this.sendCmd("2101");
                        KLineTestActivity.this.log("   Ответ: " + resp2);
                        if (!resp2.contains("NO DATA") && resp2.length() > 4) {
                            KLineTestActivity.this.log("   ✓ SRS найден на пине 12!");
                            KLineTestActivity.this.log("   Команды: ATPP0CON, ATPP0CSV0C, ATSP3, ATSH16F1");
                            KLineTestActivity.this.log("═══ SRS НАЙДЕН ═══");
                            return;
                        }
                        KLineTestActivity.this.log("   ✗ Нет ответа");
                        KLineTestActivity.this.log("\n3. Переключаем на пин 13...");
                        KLineTestActivity.this.sendCmd("ATPP0CSV0D");
                        KLineTestActivity.this.delay(500);
                        KLineTestActivity.this.sendCmd("ATSP5");
                        KLineTestActivity.this.delay(1000);
                        KLineTestActivity.this.sendCmd("ATSH58F1");
                        KLineTestActivity.this.sendCmd("ATIB10");
                        KLineTestActivity.this.delay(500);
                        String resp3 = KLineTestActivity.this.sendCmd("2101");
                        KLineTestActivity.this.log("   Ответ: " + resp3);
                        if (!resp3.contains("NO DATA") && resp3.length() > 4) {
                            KLineTestActivity.this.log("   ✓ SRS найден на пине 13!");
                            KLineTestActivity.this.log("   Команды: ATPP0CON, ATPP0CSV0D, ATSP3, ATSH16F1");
                            KLineTestActivity.this.log("═══ SRS НАЙДЕН ═══");
                            return;
                        }
                        KLineTestActivity.this.log("   ✗ Нет ответа");
                        KLineTestActivity.this.log("\n⚠ SRS не найден ни на одном пине");
                        KLineTestActivity.this.log("\nРЕШЕНИЯ:");
                        KLineTestActivity.this.log("1. Кабель-переходник: пин 7 → пин 12/13");
                        KLineTestActivity.this.log("2. VAG-COM KKL 409.1 (надёжнее ELM327)");
                        KLineTestActivity.this.log("3. Мультимарочник: Launch, Delphi DS150E, Сканматик");
                        KLineTestActivity.this.log("4. TiggoDiag для KKL 409.1");
                        KLineTestActivity.this.log("═══ ТЕСТ ЗАВЕРШЁН ═══");
                    } catch (Exception e) {
                        KLineTestActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void log(final String msg) {
        this.h.post(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.18
            @Override // java.lang.Runnable
            public void run() {
                KLineTestActivity.this.tvOutput.append(msg + "\n");
                if (!KLineTestActivity.this.userTouching) {
                    KLineTestActivity.this.scrollView.post(new Runnable() { // from class: com.hoverh2.obd.KLineTestActivity.18.1
                        @Override // java.lang.Runnable
                        public void run() {
                            KLineTestActivity.this.scrollView.fullScroll(130);
                        }
                    });
                }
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
        delay(800);
        StringBuilder r = new StringBuilder();
        if (this.inStream != null) {
            long end = System.currentTimeMillis() + 2000;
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

    @Override // android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_BT) {
            if (resultCode == -1) {
                log("Bluetooth включён. Нажмите 'Подключить ELM327' снова");
            } else {
                log("Bluetooth не включён");
            }
        }
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMS) {
            boolean ok = true;
            for (int r : grantResults) {
                if (r != 0) {
                    ok = false;
                }
            }
            if (ok) {
                log("Разрешения получены. Нажмите 'Подключить ELM327'");
            } else {
                log("Разрешения не получены");
            }
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        disconnectELM();
    }
}
