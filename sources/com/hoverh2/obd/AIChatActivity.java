package com.hoverh2.obd;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class AIChatActivity extends Activity {
    CheckBox cbAutoLog;
    EditText etDeepseekKey;
    EditText etMessage;
    SharedPreferences prefs;
    RadioButton rbDeepseek;
    RadioButton rbPollinations;
    RadioGroup rgProvider;
    ScrollView scrollView;
    TextView tvChat;
    Handler h = new Handler(Looper.getMainLooper());
    StringBuilder chatHistory = new StringBuilder();

    @Override // android.app.Activity
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_ai_chat);
        this.etMessage = (EditText) findViewById(R.id.etMessage);
        this.etDeepseekKey = (EditText) findViewById(R.id.etDeepseekKey);
        this.tvChat = (TextView) findViewById(R.id.tvChat);
        this.scrollView = (ScrollView) findViewById(R.id.scrollView);
        this.rgProvider = (RadioGroup) findViewById(R.id.rgProvider);
        this.rbPollinations = (RadioButton) findViewById(R.id.rbPollinations);
        this.rbDeepseek = (RadioButton) findViewById(R.id.rbDeepseek);
        this.cbAutoLog = (CheckBox) findViewById(R.id.cbAutoLog);
        Button btnSend = (Button) findViewById(R.id.btnSend);
        Button btnClear = (Button) findViewById(R.id.btnClear);
        Button btnBack = (Button) findViewById(R.id.btnBack);
        Button btnDiagContext = (Button) findViewById(R.id.btnDiagContext);
        Button btnSendLog = (Button) findViewById(R.id.btnSendLog);
        Button btnSaveKey = (Button) findViewById(R.id.btnSaveKey);
        this.prefs = getSharedPreferences("ai_prefs", 0);
        this.etDeepseekKey.setText(this.prefs.getString("deepseek_key", ""));
        this.rbPollinations.setChecked(this.prefs.getBoolean("provider_pollinations", true));
        this.cbAutoLog.setChecked(this.prefs.getBoolean("auto_log", false));
        btnSend.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AIChatActivity.this.sendMessage();
            }
        });
        btnClear.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AIChatActivity.this.tvChat.setText("");
                AIChatActivity.this.chatHistory.setLength(0);
            }
        });
        String autoQuestion = getIntent().getStringExtra("auto_question");
        if (autoQuestion != null && !autoQuestion.isEmpty()) {
            this.etMessage.setText(autoQuestion);
            aiLog("Авто-вопрос из раздела Безопасность");
            sendMessage();
        }
        btnBack.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AIChatActivity.this.finish();
            }
        });
        Button btnInsertInit = (Button) findViewById(R.id.btnInsertInit);
        btnInsertInit.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AIChatActivity.this.showInitStringsDialog();
            }
        });
        btnDiagContext.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AIChatActivity.this.addDiagnosticContext();
            }
        });
        btnSendLog.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AIChatActivity.this.analyzeLog();
            }
        });
        btnSaveKey.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                AIChatActivity.this.prefs.edit().putString("deepseek_key", AIChatActivity.this.etDeepseekKey.getText().toString().trim()).apply();
                Toast.makeText(AIChatActivity.this, "Ключ сохранён", 0).show();
            }
        });
        this.rgProvider.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.hoverh2.obd.AIChatActivity.8
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public void onCheckedChanged(RadioGroup g, int id) {
                AIChatActivity.this.prefs.edit().putBoolean("provider_pollinations", id == R.id.rbPollinations).apply();
            }
        });
        this.cbAutoLog.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.hoverh2.obd.AIChatActivity.9
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                AIChatActivity.this.prefs.edit().putBoolean("auto_log", isChecked).apply();
                AIChatActivity.this.aiLog("Авто-лог: " + (isChecked ? "ВКЛ" : "ВЫКЛ"));
            }
        });
        aiLog("=== AI Assistant (HoverH2) ===");
        aiLog("Pollinations — бесплатно, без ключа");
        aiLog("DeepSeek — нужен ключ с platform.deepseek.com");
        aiLog("");
        aiLog("Кнопка 'Лог' — полный анализ лога");
        aiLog("Чекбокс 'Авто-лог' — добавлять лог к каждому запросу");
    }

    void aiLog(final String msg) {
        this.h.post(new Runnable() { // from class: com.hoverh2.obd.AIChatActivity.10
            @Override // java.lang.Runnable
            public void run() {
                AIChatActivity.this.tvChat.append(msg + "\n");
                AIChatActivity.this.scrollView.post(new Runnable() { // from class: com.hoverh2.obd.AIChatActivity.10.1
                    @Override // java.lang.Runnable
                    public void run() {
                        AIChatActivity.this.scrollView.fullScroll(130);
                    }
                });
            }
        });
    }

    void addDiagnosticContext() {
        this.etMessage.setText("[Контекст] Great Wall Hover H2, ЭБУ Delphi MT20U2, KWP2000, header 33 51 01, двигатель 2.4L 4G69. Вопрос: ");
    }

    String getRecentLog(int maxLines) {
        SharedPreferences logPrefs = getSharedPreferences("obd_log", 0);
        String log = logPrefs.getString("log", "");
        if (log.isEmpty()) {
            return "Лог пуст";
        }
        String[] lines = log.split("\n");
        int start = Math.max(0, lines.length - maxLines);
        StringBuilder recent = new StringBuilder();
        for (int i = start; i < lines.length; i++) {
            recent.append(lines[i]).append("\n");
        }
        return recent.toString();
    }

    void analyzeLog() {
        String log = getRecentLog(100);
        this.etMessage.setText("Проанализируй лог диагностики OBD2 автомобиля Great Wall Hover H2 (ЭБУ MT20U2). Найди ошибки, объясни их причины и предложи ремонт.\n\nЛОГ:\n" + log);
        aiLog("Лог загружен (последние 100 строк). Нажмите 'Отправить'");
    }

    void showInitStringsDialog() {
        final String[] initStrings = {"MT20U2 (Двигатель):\nATSP3\nATSH335101\nATCRA5133\n3E00 (keep-alive)", "ABS/ESP:\nATSP4\nATSH12F1\nATCRA5133", "SRS (Подушки):\nATSP3\nATSH16F1\nATCRA5133", "BCM (Кузов):\nATSP3\nATSH20F1\nATCRA5133", "TCM (АКПП):\nATSP6\nATSH7E1\nATCRA7E9", "ICC (Климат):\nATSP3\nATSH24F1\nATCRA5133"};
        new AlertDialog.Builder(this).setTitle("Выберите блок для инициализации").setItems(initStrings, new DialogInterface.OnClickListener() { // from class: com.hoverh2.obd.AIChatActivity.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialog, int which) {
                String selected = initStrings[which].replace("\\n", "\n");
                AIChatActivity.this.etMessage.setText("Как инициализировать " + selected.split(":")[0] + "?\n\n" + selected);
                AIChatActivity.this.aiLog("Строки инициализации подставлены: " + selected.split(":")[0]);
            }
        }).setNegativeButton("Отмена", (DialogInterface.OnClickListener) null).show();
    }

    void sendMessage() {
        String message = this.etMessage.getText().toString().trim();
        if (message.isEmpty()) {
            aiLog("Введите сообщение");
            return;
        }
        if (this.cbAutoLog.isChecked()) {
            String recentLog = getRecentLog(30);
            if (!recentLog.equals("Лог пуст")) {
                message = message + "\n\n[Автоматический лог (последние 30 строк)]:\n" + recentLog;
            }
        }
        this.etMessage.setText("");
        aiLog("Вы: " + message.substring(0, Math.min(100, message.length())) + (message.length() > 100 ? "..." : ""));
        aiLog("AI: думаю...");
        final boolean usePollinations = this.rbPollinations.isChecked();
        final String deepseekKey = this.etDeepseekKey.getText().toString().trim();
        final String finalMessage = message;
        new Thread(new Runnable() { // from class: com.hoverh2.obd.AIChatActivity.12
            @Override // java.lang.Runnable
            public void run() {
                String response;
                try {
                    if (usePollinations) {
                        response = AIChatActivity.this.callPollinations(finalMessage);
                    } else {
                        String response2 = deepseekKey;
                        if (response2.isEmpty()) {
                            AIChatActivity.this.aiLog("Введите DeepSeek ключ");
                            return;
                        }
                        response = AIChatActivity.this.callDeepSeek(deepseekKey, finalMessage);
                    }
                    AIChatActivity.this.aiLog("AI: " + response);
                    AIChatActivity.this.chatHistory.append("Q: ").append(finalMessage.substring(0, Math.min(100, finalMessage.length()))).append("\n");
                } catch (Exception e) {
                    AIChatActivity.this.aiLog("Ошибка: " + e.getMessage());
                }
            }
        }).start();
    }

    String callPollinations(String userMessage) throws Exception {
        URL url = new URL("https://text.pollinations.ai/openai");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(120000);
        JSONObject json = new JSONObject();
        json.put("model", "openai");
        json.put("messages", buildMessages(userMessage));
        OutputStream os = conn.getOutputStream();
        os.write(json.toString().getBytes("UTF-8"));
        os.flush();
        os.close();
        int code = conn.getResponseCode();
        if (code != 200) {
            BufferedReader er = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            StringBuilder err = new StringBuilder();
            while (true) {
                String line = er.readLine();
                if (line == null) {
                    er.close();
                    return "HTTP " + code + ": " + err.toString();
                }
                err.append(line);
            }
        } else {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            while (true) {
                String line2 = reader.readLine();
                if (line2 == null) {
                    reader.close();
                    JSONObject respJson = new JSONObject(response.toString());
                    JSONArray choices = respJson.getJSONArray("choices");
                    return choices.getJSONObject(0).getJSONObject("message").getString("content").trim();
                }
                response.append(line2);
            }
        }
    }

    String callDeepSeek(String apiKey, String userMessage) throws Exception {
        URL url = new URL("https://api.deepseek.com/chat/completions");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setDoOutput(true);
        conn.setConnectTimeout(30000);
        conn.setReadTimeout(120000);
        JSONObject json = new JSONObject();
        json.put("model", "deepseek-chat");
        json.put("messages", buildMessages(userMessage));
        OutputStream os = conn.getOutputStream();
        os.write(json.toString().getBytes("UTF-8"));
        os.flush();
        os.close();
        int code = conn.getResponseCode();
        if (code != 200) {
            BufferedReader er = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
            StringBuilder err = new StringBuilder();
            while (true) {
                String line = er.readLine();
                if (line == null) {
                    er.close();
                    return "HTTP " + code + ": " + err.toString();
                }
                err.append(line);
            }
        } else {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            while (true) {
                String line2 = reader.readLine();
                if (line2 == null) {
                    reader.close();
                    JSONObject respJson = new JSONObject(response.toString());
                    JSONArray choices = respJson.getJSONArray("choices");
                    return choices.getJSONObject(0).getJSONObject("message").getString("content").trim();
                }
                response.append(line2);
            }
        }
    }

    JSONArray buildMessages(String userMessage) throws Exception {
        JSONArray messages = new JSONArray();
        JSONObject system = new JSONObject();
        system.put("role", "system");
        system.put("content", "Ты эксперт по автомобильной диагностике OBD2. Специализация: Great Wall Hover H2, ЭБУ Delphi MT20U2, KWP2000, ABS/ESP. Отвечай на русском языке. Давай точные технические рекомендации. Если не знаешь — честно скажи. Анализируй лог диагностики и объясняй ошибки.");
        messages.put(system);
        if (this.chatHistory.length() > 0) {
            JSONObject hist = new JSONObject();
            hist.put("role", "user");
            hist.put("content", "Предыстория:\n" + this.chatHistory.toString());
            messages.put(hist);
        }
        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", userMessage);
        messages.put(user);
        return messages;
    }
}
