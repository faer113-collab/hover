package com.hoverh2.obd;

import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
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
public class SecurityActivity extends Activity {
    static final UUID ELM_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    static final int REQ_BT = 3001;
    BluetoothSocket btSocket;
    Button btnExpertHeader;
    Button btnImmobilizerHeader;
    Button btnReadWriteHeader;
    Button btnSRSHeader;
    Button btnSecurityHeader;
    EditText etCommand;
    LinearLayout expertContent;
    LinearLayout immobilizerContent;
    BufferedReader inStream;
    OutputStream outStream;
    LinearLayout readWriteContent;
    ScrollView scrollView;
    LinearLayout securityContent;
    LinearLayout srsContent;
    TextView tvOutput;
    boolean userTouching = false;
    Handler h = new Handler(Looper.getMainLooper());
    boolean connected = false;
    String currentProtocol = "MT20U2";
    String lastRawData = "";
    String lastCommand = "";

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security);
        this.tvOutput = (TextView) findViewById(R.id.tvOutput);
        this.scrollView = (ScrollView) findViewById(R.id.scrollView);
        this.etCommand = (EditText) findViewById(R.id.etCommand);
        Button btnConnect = (Button) findViewById(R.id.btnConnect);
        Button btnSRSStatus = (Button) findViewById(R.id.btnSRSStatus);
        Button btnSRSReadDTC = (Button) findViewById(R.id.btnSRSReadDTC);
        Button btnSRSClear = (Button) findViewById(R.id.btnSRSClear);
        Button btnImmobilizerStatus = (Button) findViewById(R.id.btnImmobilizerStatus);
        Button btnReadKeyIDs = (Button) findViewById(R.id.btnReadKeyIDs);
        Button btnReadPIN = (Button) findViewById(R.id.btnReadPIN);
        Button btnSecurityAccess = (Button) findViewById(R.id.btnSecurityAccess);
        Button btnServiceRoutine = (Button) findViewById(R.id.btnServiceRoutine);
        Button btnReadDID = (Button) findViewById(R.id.btnReadDID);
        Button btnWriteDID = (Button) findViewById(R.id.btnWriteDID);
        Button btnExpertMode = (Button) findViewById(R.id.btnExpertMode);
        Button btnAskAI = (Button) findViewById(R.id.btnAskAI);
        Button btnBack = (Button) findViewById(R.id.btnBack);
        btnConnect.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.connectELM();
            }
        });
        btnSRSStatus.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.readSRSStatus();
            }
        });
        btnSRSReadDTC.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.readSRSDTC();
            }
        });
        btnSRSClear.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.clearSRS();
            }
        });
        btnImmobilizerStatus.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.readImmobilizerStatus();
            }
        });
        btnReadKeyIDs.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.readKeyIDs();
            }
        });
        btnReadPIN.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.readPIN();
            }
        });
        btnSecurityAccess.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.showSecurityAccessDialog();
            }
        });
        btnServiceRoutine.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.showServiceRoutineDialog();
            }
        });
        btnReadDID.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.showReadDIDDialog();
            }
        });
        btnWriteDID.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.showWriteDIDDialog();
            }
        });
        btnExpertMode.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.sendExpertCommand();
            }
        });
        btnAskAI.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.13
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.askAIAboutLastData();
            }
        });
        Button btnLearnKey = (Button) findViewById(R.id.btnLearnKey);
        btnLearnKey.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.14
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.showLearnKeyDialog();
            }
        });
        this.srsContent = (LinearLayout) findViewById(R.id.srsContent);
        this.immobilizerContent = (LinearLayout) findViewById(R.id.immobilizerContent);
        this.securityContent = (LinearLayout) findViewById(R.id.securityContent);
        this.readWriteContent = (LinearLayout) findViewById(R.id.readWriteContent);
        this.expertContent = (LinearLayout) findViewById(R.id.expertContent);
        this.btnSRSHeader = (Button) findViewById(R.id.btnSRSHeader);
        this.btnImmobilizerHeader = (Button) findViewById(R.id.btnImmobilizerHeader);
        this.btnSecurityHeader = (Button) findViewById(R.id.btnSecurityHeader);
        this.btnReadWriteHeader = (Button) findViewById(R.id.btnReadWriteHeader);
        this.btnExpertHeader = (Button) findViewById(R.id.btnExpertHeader);
        this.btnSRSHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.toggleSection(SecurityActivity.this.srsContent, SecurityActivity.this.btnSRSHeader, "SRS (Подушки)");
            }
        });
        this.btnImmobilizerHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.16
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.toggleSection(SecurityActivity.this.immobilizerContent, SecurityActivity.this.btnImmobilizerHeader, "Иммобилайзер");
            }
        });
        this.btnSecurityHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.toggleSection(SecurityActivity.this.securityContent, SecurityActivity.this.btnSecurityHeader, "Security Access");
            }
        });
        this.btnReadWriteHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.toggleSection(SecurityActivity.this.readWriteContent, SecurityActivity.this.btnReadWriteHeader, "Read/Write Data");
            }
        });
        this.btnExpertHeader.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.toggleSection(SecurityActivity.this.expertContent, SecurityActivity.this.btnExpertHeader, "Режим эксперта");
            }
        });
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.20
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SecurityActivity.this.disconnectELM();
                SecurityActivity.this.finish();
            }
        });
        this.scrollView.setOnTouchListener(new View.OnTouchListener() { // from class: com.hoverh2.obd.SecurityActivity.21
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == 0 || event.getAction() == 2) {
                    SecurityActivity.this.userTouching = true;
                } else if (event.getAction() == 1 || event.getAction() == 3) {
                    SecurityActivity.this.userTouching = false;
                    SecurityActivity.this.scrollView.post(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.21.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SecurityActivity.this.scrollView.fullScroll(130);
                        }
                    });
                }
                return false;
            }
        });
        log("=== Раздел Безопасность v8.0 ===");
        log("SRS, Иммобилайзер, Security Access, Service Routines");
        log("⚠ ELM327 не подключён. Нажмите '🔌 Подключить ELM327'");
    }

    void showProcedureInfo(String title, String description, String conditions, String risks, DialogInterface.OnClickListener onConfirm) {
        String fullText = "📋 ОПИСАНИЕ:\n" + description + "\n\n✅ УСЛОВИЯ:\n" + conditions + "\n\n⚠ РИСКИ:\n" + risks;
        new AlertDialog.Builder(this).setTitle(title).setMessage(fullText).setPositiveButton("✅ Выполнить", onConfirm).setNegativeButton("❌ Отмена", (DialogInterface.OnClickListener) null).show();
    }

    boolean checkConnection() {
        if (!this.connected) {
            log("❌ ELM327 не подключён!");
            log("💡 Нажмите '🔌' в правом верхнем углу");
            return false;
        }
        return true;
    }

    boolean checkExtendedSession() {
        try {
            String resp = sendCmd("1081");
            if (!resp.contains("5003") && !resp.contains("50 03")) {
                log("⚠ Расширенная сессия не активна, пытаюсь войти...");
                sendCmd("1081");
                delay(1000);
                return true;
            }
            log("✓ Расширенная сессия активна");
            return true;
        } catch (Exception e) {
            log("❌ Ошибка проверки сессии: " + e.getMessage());
            return false;
        }
    }

    String getAITip(String command, String response) {
        if (response.contains("NO DATA") || response.isEmpty()) {
            return "💡 AI: Нет ответа от ЭБУ. Проверьте:\n• Правильность протокола (ATSP3/ATSP4)\n• Header (ATSH)\n• Зажигание включено\n• Подключение к OBD2";
        }
        if (response.contains("7F")) {
            String negCode = response.length() > 4 ? response.substring(4, 6) : "??";
            return "💡 AI: Отрицательный ответ (NRC " + negCode + "):\n• 11 - ServiceNotSupported\n• 12 - SubFunctionNotSupported\n• 22 - ConditionsNotCorrect\n• 31 - RequestOutOfRange\n• 33 - SecurityAccessDenied\n• 35 - InvalidKey";
        }
        if (command.contains("2701")) {
            return "💡 AI: Seed получен. Теперь нужно вычислить key по алгоритму OEM и отправить через 2702.";
        }
        if (command.contains("2702")) {
            if (response.contains("6702")) {
                return "💡 AI: ✓ Security Access успешен! Теперь доступны защищённые сервисы.";
            }
            return "💡 AI: ✗ Security Access не удался. Проверьте алгоритм вычисления key.";
        }
        if (command.contains("03") || command.contains("07")) {
            if (response.contains("430000") || response.contains("43 00 00")) {
                return "💡 AI: ✓ Ошибок нет (43 00 00).";
            }
            return "💡 AI: Обнаружены ошибки DTC. Расшифруйте коды через раздел 'Чат DTC'.";
        }
        if (command.contains("22")) {
            return "💡 AI: Данные прочитаны. Для расшифровки DID обратитесь к документации OEM.";
        }
        if (command.contains("31")) {
            if (response.contains("71")) {
                return "💡 AI: ✓ Процедура выполнена успешно.";
            }
            return "💡 AI: Процедура завершена с кодом. Проверьте результат.";
        }
        return "💡 AI: Операция завершена. Проверьте результат.";
    }

    void showAITip(String command, String response) {
        String tip = getAITip(command, response);
        log(tip);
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

    void connectELM() {
        if (this.connected) {
            log("✓ Уже подключён");
            return;
        }
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null) {
            log("❌ Bluetooth не поддерживается");
            return;
        }
        if (!adapter.isEnabled()) {
            startActivityForResult(new Intent("android.bluetooth.adapter.action.REQUEST_ENABLE"), REQ_BT);
            return;
        }
        Set<BluetoothDevice> bonded = adapter.getBondedDevices();
        if (bonded.isEmpty()) {
            log("❌ Нет сопряжённых устройств");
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
        new AlertDialog.Builder(this).setTitle("Выберите ELM327").setItems(deviceNames, new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.22
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                SecurityActivity.this.connectToDevice((BluetoothDevice) deviceList.get(which));
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void connectToDevice(final BluetoothDevice device) {
        log("Подключение к " + device.getName() + "...");
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.23
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.btSocket = device.createRfcommSocketToServiceRecord(SecurityActivity.ELM_UUID);
                    SecurityActivity.this.btSocket.connect();
                    SecurityActivity.this.outStream = SecurityActivity.this.btSocket.getOutputStream();
                    SecurityActivity.this.inStream = new BufferedReader(new InputStreamReader(SecurityActivity.this.btSocket.getInputStream()));
                    SecurityActivity.this.connected = true;
                    SecurityActivity.this.sendRaw("ATZ");
                    SecurityActivity.this.delay(1500);
                    SecurityActivity.this.sendRaw("ATE0");
                    SecurityActivity.this.sendRaw("ATL0");
                    SecurityActivity.this.sendRaw("ATS0");
                    SecurityActivity.this.sendRaw("ATH0");
                    String version = SecurityActivity.this.sendCmd("ATI");
                    SecurityActivity.this.h.post(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.23.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Button btnConnect = (Button) SecurityActivity.this.findViewById(R.id.btnConnect);
                            btnConnect.setText("✓ Подключено");
                            btnConnect.setBackgroundColor(-11751600);
                        }
                    });
                    SecurityActivity.this.log("✓ ELM327 подключён: " + device.getName());
                    SecurityActivity.this.log("Версия: " + version);
                } catch (Exception e) {
                    SecurityActivity.this.connected = false;
                    SecurityActivity.this.log("❌ Ошибка: " + e.getMessage());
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
    }

    void readSRSStatus() {
        if (checkConnection()) {
            showProcedureInfo("📊 Статус SRS", "Чтение статуса блока подушек безопасности:\n• Текущее состояние SRS\n• VIN автомобиля\n• Версия прошивки SRS\n• Количество crash-событий", "• Зажигание включено\n• ELM327 подключён\n• Протокол KWP2000 (ATSP3)", "• Процедура безопасна\n• Только чтение данных", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.24
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.24.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                SecurityActivity.this.log("═══ SRS СТАТУС ═══");
                                SecurityActivity.this.log("1. Инициализация KWP2000...");
                                SecurityActivity.this.sendRaw("ATSP5");
                                SecurityActivity.this.delay(1000);
                                SecurityActivity.this.sendRaw("ATSH58F1");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.sendRaw("ATIB10");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.log("2. Расширенная сессия...");
                                String sess = SecurityActivity.this.sendCmd("1081");
                                SecurityActivity.this.log("   Ответ: " + sess);
                                SecurityActivity.this.delay(1000);
                                SecurityActivity.this.log("3. Чтение статуса SRS...");
                                String status = SecurityActivity.this.sendCmd("1A90");
                                SecurityActivity.this.log("   Статус: " + status);
                                SecurityActivity.this.lastRawData = status;
                                SecurityActivity.this.lastCommand = "SRS Status (22F190)";
                                SecurityActivity.this.showAITip(SecurityActivity.this.lastCommand, status);
                                SecurityActivity.this.log("4. Чтение VIN...");
                                String vin = SecurityActivity.this.sendCmd("0902");
                                SecurityActivity.this.log("   VIN: " + vin);
                                SecurityActivity.this.log("5. Версия прошивки SRS...");
                                String sw = SecurityActivity.this.sendCmd("1A94");
                                SecurityActivity.this.log("   SW: " + sw);
                                SecurityActivity.this.log("═══ SRS СТАТУС ПРОЧИТАН ═══");
                            } catch (Exception e) {
                                SecurityActivity.this.log("Ошибка: " + e.getMessage());
                            }
                        }
                    }).start();
                }
            });
        }
    }

    void readSRSDTC() {
        if (checkConnection()) {
            showProcedureInfo("⚠️ Ошибки SRS", "Чтение кодов ошибок блока подушек:\n• Текущие ошибки (03)\n• Ожидающие ошибки (07)\n• Постоянные ошибки (0A)\n\nФормат DTC: B0xxx, B1xxx, B2xxx, B3xxx", "• Зажигание включено\n• ELM327 подключён\n• Протокол KWP2000 (ATSP3)", "• Процедура безопасна\n• Только чтение данных", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.25
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.25.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                SecurityActivity.this.log("═══ SRS ОШИБКИ ═══");
                                SecurityActivity.this.sendRaw("ATSP5");
                                SecurityActivity.this.delay(1000);
                                SecurityActivity.this.sendRaw("ATSH58F1");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.sendRaw("ATIB10");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.log("1. Текущие ошибки...");
                                String dtc = SecurityActivity.this.sendCmd("03");
                                SecurityActivity.this.log("   DTC: " + dtc);
                                SecurityActivity.this.lastRawData = dtc;
                                SecurityActivity.this.lastCommand = "SRS DTC (03)";
                                SecurityActivity.this.showAITip(SecurityActivity.this.lastCommand, dtc);
                                SecurityActivity.this.log("2. Ожидающие ошибки...");
                                String pending = SecurityActivity.this.sendCmd("07");
                                SecurityActivity.this.log("   Pending: " + pending);
                                SecurityActivity.this.log("3. Постоянные ошибки...");
                                String permanent = SecurityActivity.this.sendCmd("0A");
                                SecurityActivity.this.log("   Permanent: " + permanent);
                                SecurityActivity.this.log("═══ ОШИБКИ ПРОЧИТАНЫ ═══");
                            } catch (Exception e) {
                                SecurityActivity.this.log("Ошибка: " + e.getMessage());
                            }
                        }
                    }).start();
                }
            });
        }
    }

    void clearSRS() {
        if (this.connected) {
            new AlertDialog.Builder(this).setTitle("⚠ СБРОС SRS").setMessage("ВНИМАНИЕ!\n\nСброс SRS удалит все ошибки и crash-данные.\n\nУСЛОВИЯ:\n• Все повреждения устранены\n• Подушки исправны\n• Датчики работают\n\nПродолжить?").setPositiveButton("ДА", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.26
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    SecurityActivity.this.executeClearSRS();
                }
            }).setNegativeButton("ОТМЕНА", (DialogInterface.OnClickListener) null).show();
        } else {
            log("❌ ELM327 не подключён");
        }
    }

    void executeClearSRS() {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.27
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ СБРОС SRS ═══");
                    SecurityActivity.this.sendRaw("ATSP5");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.sendRaw("ATSH58F1");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendRaw("ATIB10");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.log("1. Расширенная сессия...");
                    SecurityActivity.this.sendCmd("1081");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("2. Security Access...");
                    String seed = SecurityActivity.this.sendCmd("2701");
                    SecurityActivity.this.log("   Seed: " + seed);
                    SecurityActivity.this.showAITip("2701", seed);
                    SecurityActivity.this.delay(500);
                    String key = SecurityActivity.this.sendCmd("2702FFFFFFFF");
                    SecurityActivity.this.log("   Key: " + key);
                    SecurityActivity.this.showAITip("2702", key);
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("3. Сброс ошибок...");
                    String result = SecurityActivity.this.sendCmd("04");
                    SecurityActivity.this.log("   Результат: " + result);
                    SecurityActivity.this.lastRawData = result;
                    SecurityActivity.this.lastCommand = "SRS Clear (04)";
                    SecurityActivity.this.showAITip(SecurityActivity.this.lastCommand, result);
                    SecurityActivity.this.log("4. Проверка...");
                    String dtc = SecurityActivity.this.sendCmd("03");
                    SecurityActivity.this.log("   DTC после сброса: " + dtc);
                    SecurityActivity.this.log("═══ СБРОС ЗАВЕРШЁН ═══");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void readImmobilizerStatus() {
        if (checkConnection()) {
            showProcedureInfo("🔒 Статус иммобилайзера", "Чтение данных иммобилайзера:\n• Статус системы (активен/неактивен)\n• Количество обученных ключей\n• Статус обучения\n• Версия прошивки IMMO", "• Зажигание включено\n• ELM327 подключён\n• Протокол KWP2000 (ATSP3)\n• Header: 33 51 01", "• Процедура безопасна\n• Только чтение данных\n• Не требует Security Access", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.28
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.28.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                SecurityActivity.this.log("═══ ИММОБИЛАЙЗЕР СТАТУС ═══");
                                SecurityActivity.this.sendRaw("ATSP5");
                                SecurityActivity.this.delay(1000);
                                SecurityActivity.this.sendRaw("ATSH8111F1");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.sendRaw("ATIB10");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.log("1. Расширенная сессия...");
                                SecurityActivity.this.sendCmd("1081");
                                SecurityActivity.this.delay(1000);
                                SecurityActivity.this.log("2. Чтение статуса иммобилайзера...");
                                String status = SecurityActivity.this.sendCmd("1A80");
                                SecurityActivity.this.log("   IMMO Status: " + status);
                                SecurityActivity.this.lastRawData = status;
                                SecurityActivity.this.lastCommand = "IMMO Status (22F19A)";
                                SecurityActivity.this.showAITip(SecurityActivity.this.lastCommand, status);
                                SecurityActivity.this.log("3. Количество ключей...");
                                String keyCount = SecurityActivity.this.sendCmd("22F19B");
                                SecurityActivity.this.log("   Key Count: " + keyCount);
                                SecurityActivity.this.log("4. Статус обучения...");
                                String learnStatus = SecurityActivity.this.sendCmd("22F19C");
                                SecurityActivity.this.log("   Learn Status: " + learnStatus);
                                SecurityActivity.this.log("═══ ИММО СТАТУС ПРОЧИТАН ═══");
                            } catch (Exception e) {
                                SecurityActivity.this.log("Ошибка: " + e.getMessage());
                            }
                        }
                    }).start();
                }
            });
        }
    }

    void readKeyIDs() {
        if (checkConnection()) {
            showProcedureInfo("🔑 ID ключей", "Чтение идентификаторов обученных ключей:\n• ID ключа 1 (основной)\n• ID ключа 2 (дополнительный)\n• Общий список ID\n\nТребует Security Access!", "• Зажигание включено\n• ELM327 подключён\n• Протокол KWP2000 (ATSP3)\n• Security Access (27 сервис)", "• Требует Security Access\n• Алгоритм seed→key должен быть известен\n• На Delphi MT20U2 может быть заблокировано", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.29
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.29.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                SecurityActivity.this.log("═══ ID КЛЮЧЕЙ ═══");
                                SecurityActivity.this.sendRaw("ATSP5");
                                SecurityActivity.this.delay(1000);
                                SecurityActivity.this.sendRaw("ATSH8111F1");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.sendRaw("ATIB10");
                                SecurityActivity.this.delay(500);
                                SecurityActivity.this.log("1. Security Access...");
                                String seed = SecurityActivity.this.sendCmd("2701");
                                SecurityActivity.this.log("   Seed: " + seed);
                                SecurityActivity.this.showAITip("2701", seed);
                                SecurityActivity.this.delay(500);
                                String key = SecurityActivity.this.sendCmd("2702FFFFFFFF");
                                SecurityActivity.this.log("   Key: " + key);
                                SecurityActivity.this.showAITip("2702", key);
                                SecurityActivity.this.delay(1000);
                                SecurityActivity.this.log("2. Чтение ID ключей...");
                                String keyIDs = SecurityActivity.this.sendCmd("22F1A0");
                                SecurityActivity.this.log("   Key IDs: " + keyIDs);
                                SecurityActivity.this.lastRawData = keyIDs;
                                SecurityActivity.this.lastCommand = "Key IDs (22F1A0)";
                                SecurityActivity.this.showAITip(SecurityActivity.this.lastCommand, keyIDs);
                                SecurityActivity.this.log("3. ID ключа 1...");
                                String key1 = SecurityActivity.this.sendCmd("22F1A1");
                                SecurityActivity.this.log("   Key 1: " + key1);
                                SecurityActivity.this.log("4. ID ключа 2...");
                                String key2 = SecurityActivity.this.sendCmd("22F1A2");
                                SecurityActivity.this.log("   Key 2: " + key2);
                                SecurityActivity.this.log("═══ ID КЛЮЧЕЙ ПРОЧИТАНЫ ═══");
                            } catch (Exception e) {
                                SecurityActivity.this.log("Ошибка: " + e.getMessage());
                            }
                        }
                    }).start();
                }
            });
        }
    }

    void readPIN() {
        if (this.connected) {
            new AlertDialog.Builder(this).setTitle("⚠ ЧТЕНИЕ PIN-КОДА").setMessage("ВНИМАНИЕ!\n\nЧтение PIN-кода иммобилайзера требует:\n• Security Access с OEM-алгоритмом\n• Специальный DID (зависит от ЭБУ)\n\nНа Delphi MT20U2 PIN хранится в EEPROM и читается через JTAG, а не через OBD.\n\nПродолжить попытку?").setPositiveButton("ДА", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.30
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface d, int w) {
                    SecurityActivity.this.executeReadPIN();
                }
            }).setNegativeButton("ОТМЕНА", (DialogInterface.OnClickListener) null).show();
        } else {
            log("❌ ELM327 не подключён");
        }
    }

    void executeReadPIN() {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.31
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ ЧТЕНИЕ PIN ═══");
                    SecurityActivity.this.sendRaw("ATSP5");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.sendRaw("ATSH8111F1");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendRaw("ATIB10");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.log("1. Security Access...");
                    String seed = SecurityActivity.this.sendCmd("2701");
                    SecurityActivity.this.log("   Seed: " + seed);
                    SecurityActivity.this.showAITip("2701", seed);
                    SecurityActivity.this.delay(500);
                    String key = SecurityActivity.this.sendCmd("2702FFFFFFFF");
                    SecurityActivity.this.log("   Key: " + key);
                    SecurityActivity.this.showAITip("2702", key);
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("2. Попытка чтения PIN (DID F1A5)...");
                    String pin = SecurityActivity.this.sendCmd("22F1A5");
                    SecurityActivity.this.log("   PIN: " + pin);
                    SecurityActivity.this.lastRawData = pin;
                    SecurityActivity.this.lastCommand = "PIN Read (22F1A5)";
                    SecurityActivity.this.showAITip(SecurityActivity.this.lastCommand, pin);
                    if (pin.contains("NO DATA") || pin.isEmpty()) {
                        SecurityActivity.this.log("⚠ PIN не доступен через OBD");
                        SecurityActivity.this.log("💡 AI: Требуется JTAG/BDM программатор для чтения EEPROM");
                    }
                    SecurityActivity.this.log("═══ ЧТЕНИЕ PIN ЗАВЕРШЕНО ═══");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void showSecurityAccessDialog() {
        if (!this.connected) {
            log("❌ ELM327 не подключён");
            return;
        }
        final EditText etSeed = new EditText(this);
        etSeed.setHint("Seed (например: 1A2B3C4D)");
        new AlertDialog.Builder(this).setTitle("Security Access (27 сервис)").setMessage("Введите seed от ЭБУ:\n\n1. Нажмите 'Запросить seed'\n2. Вставьте полученный seed\n3. Введите вычисленный key\n4. Нажмите 'Отправить key'").setView(etSeed).setPositiveButton("Запросить seed", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.33
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                SecurityActivity.this.requestSeed();
            }
        }).setNeutralButton("Отправить key", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.32
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String seed = etSeed.getText().toString().trim();
                if (!seed.isEmpty()) {
                    SecurityActivity.this.sendKey(seed);
                }
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void requestSeed() {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.34
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ ЗАПРОС SEED ═══");
                    SecurityActivity.this.sendRaw("ATSP5");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.sendRaw("ATSH8111F1");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendRaw("ATIB10");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendCmd("1081");
                    SecurityActivity.this.delay(1000);
                    String seed = SecurityActivity.this.sendCmd("2701");
                    SecurityActivity.this.log("Seed: " + seed);
                    SecurityActivity.this.lastRawData = seed;
                    SecurityActivity.this.lastCommand = "Security Access Seed (2701)";
                    SecurityActivity.this.log("💡 Извлеките seed из ответа и вычислите key");
                    SecurityActivity.this.log("═══ SEED ПОЛУЧЕН ═══");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void sendKey(final String seed) {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.35
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ ОТПРАВКА KEY ═══");
                    SecurityActivity.this.log("Seed: " + seed);
                    SecurityActivity.this.log("Key: FFFFFFFF");
                    String result = SecurityActivity.this.sendCmd("2702FFFFFFFF");
                    SecurityActivity.this.log("Результат: " + result);
                    SecurityActivity.this.lastRawData = result;
                    SecurityActivity.this.lastCommand = "Security Access Key (2702)";
                    if (result.contains("6702")) {
                        SecurityActivity.this.log("✓ Security Access успешен!");
                    } else {
                        SecurityActivity.this.log("✗ Ошибка Security Access");
                    }
                    SecurityActivity.this.log("═══ KEY ОТПРАВЛЕН ═══");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void showServiceRoutineDialog() {
        if (!this.connected) {
            log("❌ ELM327 не подключён");
            return;
        }
        final EditText etRID = new EditText(this);
        etRID.setHint("RID (например: FF00)");
        new AlertDialog.Builder(this).setTitle("Service Routine (31 сервис)").setMessage("Введите RID процедуры:\n\nПримеры RID для Delphi MT20U2:\n• FF00 - Адаптация CKP\n• 0100 - Адаптация TPS\n• 0200 - Адаптация форсунок\n• FF80 - Кодирование ключа").setView(etRID).setPositiveButton("Запустить", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.36
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String rid = etRID.getText().toString().trim();
                if (!rid.isEmpty()) {
                    SecurityActivity.this.executeServiceRoutine(rid);
                }
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void executeServiceRoutine(final String rid) {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.37
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ SERVICE ROUTINE ═══");
                    SecurityActivity.this.sendRaw("ATSP5");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.sendRaw("ATSH8111F1");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendRaw("ATIB10");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendCmd("1081");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("1. Запуск процедуры RID=" + rid + "...");
                    String start = SecurityActivity.this.sendCmd("3101" + rid);
                    SecurityActivity.this.log("   Start: " + start);
                    SecurityActivity.this.delay(2000);
                    SecurityActivity.this.log("2. Проверка результата...");
                    String result = SecurityActivity.this.sendCmd("3103" + rid);
                    SecurityActivity.this.log("   Result: " + result);
                    SecurityActivity.this.lastRawData = result;
                    SecurityActivity.this.lastCommand = "Service Routine (31) RID=" + rid;
                    SecurityActivity.this.log("═══ ПРОЦЕДУРА ЗАВЕРШЕНА ═══");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void showReadDIDDialog() {
        if (!this.connected) {
            log("❌ ELM327 не подключён");
            return;
        }
        final EditText etDID = new EditText(this);
        etDID.setHint("DID (например: F190)");
        new AlertDialog.Builder(this).setTitle("Read Data By Identifier (22 сервис)").setMessage("Введите DID для чтения:\n\nПримеры DID:\n• F190 - VIN\n• F195 - Версия прошивки\n• F19A - IMMO Status\n• F19B - Количество ключей\n• F1A0 - ID ключей").setView(etDID).setPositiveButton("Читать", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.38
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String did = etDID.getText().toString().trim();
                if (!did.isEmpty()) {
                    SecurityActivity.this.readDID(did);
                }
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void readDID(final String did) {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.39
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ ЧТЕНИЕ DID " + did + " ═══");
                    SecurityActivity.this.sendRaw("ATSP5");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.sendRaw("ATSH8111F1");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendRaw("ATIB10");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendCmd("1081");
                    SecurityActivity.this.delay(1000);
                    String data = SecurityActivity.this.sendCmd("22" + did);
                    SecurityActivity.this.log("DID " + did + ": " + data);
                    SecurityActivity.this.lastRawData = data;
                    SecurityActivity.this.lastCommand = "Read DID (22) " + did;
                    SecurityActivity.this.log("═══ DID ПРОЧИТАН ═══");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void showWriteDIDDialog() {
        if (!this.connected) {
            log("❌ ELM327 не подключён");
            return;
        }
        final EditText etDID = new EditText(this);
        etDID.setHint("DID (например: F190)");
        final EditText etData = new EditText(this);
        etData.setHint("Данные (hex)");
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.addView(etDID);
        layout.addView(etData);
        new AlertDialog.Builder(this).setTitle("Write Data By Identifier (2E сервис)").setMessage("⚠ ОСТОРОЖНО! Запись в ЭБУ может повредить данные!\n\nВведите DID и данные для записи.").setView(layout).setPositiveButton("Записать", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.40
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String did = etDID.getText().toString().trim();
                String data = etData.getText().toString().trim();
                if (did.isEmpty() || data.isEmpty()) {
                    return;
                }
                SecurityActivity.this.writeDID(did, data);
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void writeDID(final String did, final String data) {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.41
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ ЗАПИСЬ DID " + did + " ═══");
                    SecurityActivity.this.sendRaw("ATSP5");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.sendRaw("ATSH8111F1");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendRaw("ATIB10");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendCmd("1081");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("1. Security Access...");
                    String seed = SecurityActivity.this.sendCmd("2701");
                    SecurityActivity.this.log("   Seed: " + seed);
                    SecurityActivity.this.delay(500);
                    String key = SecurityActivity.this.sendCmd("2702FFFFFFFF");
                    SecurityActivity.this.log("   Key: " + key);
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("2. Запись данных...");
                    String result = SecurityActivity.this.sendCmd("2E" + did + data);
                    SecurityActivity.this.log("   Результат: " + result);
                    SecurityActivity.this.lastRawData = result;
                    SecurityActivity.this.lastCommand = "Write DID (2E) " + did;
                    SecurityActivity.this.log("═══ ЗАПИСЬ ЗАВЕРШЕНА ═══");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    void sendExpertCommand() {
        if (!this.connected) {
            log("❌ ELM327 не подключён");
            return;
        }
        final String cmd = this.etCommand.getText().toString().trim();
        if (cmd.isEmpty()) {
            log("Введите команду");
        } else {
            new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.42
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        SecurityActivity.this.log("═══ ЭКСПЕРТ: " + cmd + " ═══");
                        String response = SecurityActivity.this.sendCmd(cmd);
                        SecurityActivity.this.log("Ответ: " + response);
                        SecurityActivity.this.lastRawData = response;
                        SecurityActivity.this.lastCommand = "Expert: " + cmd;
                        SecurityActivity.this.log("═══ КОМАНДА ВЫПОЛНЕНА ═══");
                    } catch (Exception e) {
                        SecurityActivity.this.log("Ошибка: " + e.getMessage());
                    }
                }
            }).start();
        }
    }

    void showLearnKeyDialog() {
        if (!this.connected) {
            log("❌ ELM327 не подключён");
            return;
        }
        final EditText etPIN = new EditText(this);
        etPIN.setHint("PIN-код (4 цифры)");
        etPIN.setInputType(2);
        new AlertDialog.Builder(this).setTitle("🔑 Обучение нового ключа").setMessage("⚠ ВАЖНО: Это НЕ клонирование!\n\nДля обучения нужно:\n• ОДИН рабочий ключ (для авторизации)\n• Новый чистый ключ (transponder)\n• PIN-код иммобилайзера\n\nПроцедура:\n1. Введите PIN\n2. Вставьте рабочий ключ\n3. Поднесите новый ключ к кольцу\n4. Дождитесь подтверждения\n\n⚠ На Delphi MT20U2 эта процедура может быть заблокирована OEM-защитой.").setView(etPIN).setPositiveButton("Начать", new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.SecurityActivity.43
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface d, int w) {
                String pin = etPIN.getText().toString().trim();
                if (!pin.isEmpty()) {
                    SecurityActivity.this.executeLearnKey(pin);
                }
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void executeLearnKey(final String pin) {
        new Thread(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.44
            @Override // java.lang.Runnable
            public void run() {
                try {
                    SecurityActivity.this.log("═══ ОБУЧЕНИЕ КЛЮЧА ═══");
                    SecurityActivity.this.log("⚠ Вставьте рабочий ключ в замок зажигания");
                    SecurityActivity.this.delay(3000);
                    SecurityActivity.this.sendRaw("ATSP5");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.sendRaw("ATSH8111F1");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.sendRaw("ATIB10");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.log("1. Расширенная сессия...");
                    SecurityActivity.this.sendCmd("1081");
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("2. Security Access...");
                    String seed = SecurityActivity.this.sendCmd("2701");
                    SecurityActivity.this.log("   Seed: " + seed);
                    SecurityActivity.this.delay(500);
                    String key = SecurityActivity.this.sendCmd("2702FFFFFFFF");
                    SecurityActivity.this.log("   Key: " + key);
                    SecurityActivity.this.delay(1000);
                    SecurityActivity.this.log("3. Запуск обучения (RID FF80)...");
                    SecurityActivity.this.log("   PIN: " + pin);
                    String start = SecurityActivity.this.sendCmd("3101FF80" + SecurityActivity.this.padPin(pin));
                    SecurityActivity.this.log("   Start: " + start);
                    SecurityActivity.this.lastRawData = start;
                    SecurityActivity.this.lastCommand = "Learn Key Start (3101FF80)";
                    SecurityActivity.this.log("4. ⚠ Поднесите НОВЫЙ ключ к кольцу! (10 сек)");
                    SecurityActivity.this.delay(10000);
                    SecurityActivity.this.log("5. Проверка результата...");
                    String result = SecurityActivity.this.sendCmd("3103FF80");
                    SecurityActivity.this.log("   Result: " + result);
                    SecurityActivity.this.lastRawData = result;
                    SecurityActivity.this.lastCommand = "Learn Key Result (3103FF80)";
                    if (result.contains("7103") || result.contains("71 03")) {
                        SecurityActivity.this.log("✓ Ключ успешно обучен!");
                    } else if (result.contains("7F")) {
                        SecurityActivity.this.log("❌ Ошибка обучения: " + result);
                        SecurityActivity.this.log("💡 Возможно, процедура заблокирована на этом ЭБУ");
                    } else {
                        SecurityActivity.this.log("⚠ Статус: " + result);
                    }
                    SecurityActivity.this.log("6. Выход...");
                    SecurityActivity.this.sendCmd("82");
                    SecurityActivity.this.delay(500);
                    SecurityActivity.this.log("═══ ОБУЧЕНИЕ ЗАВЕРШЕНО ═══");
                    SecurityActivity.this.log("💡 Нажмите 'Спросить AI' для анализа");
                } catch (Exception e) {
                    SecurityActivity.this.log("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    String padPin(String pin) {
        while (pin.length() < 8) {
            pin = "0" + pin;
        }
        return pin;
    }

    void askAIAboutLastData() {
        if (this.lastRawData.isEmpty()) {
            log("❌ Нет данных для анализа");
            return;
        }
        String question = "Проанализируй сырые данные диагностики автомобиля:\n\nКоманда: " + this.lastCommand + "\nОтвет ЭБУ: " + this.lastRawData + "\n\nЧто означают эти данные? Есть ли ошибки? Что рекомендуется сделать?";
        Intent intent = new Intent(this, (Class<?>) AIChatActivity.class);
        intent.putExtra("auto_question", question);
        startActivity(intent);
        log("💡 Открыт AI-ассистент с вопросом о последних данных");
    }

    void log(final String msg) {
        this.h.post(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.45
            @Override // java.lang.Runnable
            public void run() {
                SecurityActivity.this.tvOutput.append(msg + "\n");
                if (!SecurityActivity.this.userTouching) {
                    SecurityActivity.this.scrollView.post(new Runnable() { // from class: com.hoverh2.obd.SecurityActivity.45.1
                        @Override // java.lang.Runnable
                        public void run() {
                            SecurityActivity.this.scrollView.fullScroll(130);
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
        if (requestCode == REQ_BT && resultCode == -1) {
            log("Bluetooth включён. Нажмите 'Подключить ELM327' снова");
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        disconnectELM();
    }
}
