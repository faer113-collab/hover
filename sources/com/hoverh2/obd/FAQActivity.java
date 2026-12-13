package com.hoverh2.obd;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class FAQActivity extends Activity {
    Button btnClose;
    Button btnNext;
    Button btnPrev;
    CheckBox cbDontShow;
    LinearLayout layoutPages;
    SharedPreferences prefs;
    TextView tvContent;
    TextView tvTitle;
    int currentPage = 0;
    String[] titles = {"Добро пожаловать в HoverH2 OBD!", "Подключение к автомобилю", "Диагностика двигателя MT20U2", "Адаптации и сервисные процедуры", "ABS/ESP диагностика", "AI Ассистент", "Экспорт и графики"};
    String[] contents = {"Это приложение для диагностики Great Wall Hover H2 с ЭБУ Delphi MT20U2.\n\nОсновные возможности:\n• Чтение данных двигателя в реальном времени\n• Чтение и сброс ошибок (DTC)\n• Диагностика ABS/ESP\n• Адаптации (CKP, TPS, форсунки)\n• AI-ассистент для анализа\n• Графики параметров\n• Экспорт логов\n\nНажмите 'Далее' для подробностей.", "ПОДКЛЮЧЕНИЕ:\n\n1. Нажмите 'Подключить BT' вверху\n2. Если Bluetooth выключен — включится автоматически\n3. Выберите ваш ELM327 адаптер из списка\n4. Дождитесь 'ELM327 готов'\n\nВАЖНО:\n• Адаптер должен быть сопряжён в настройках Bluetooth\n• Зажигание должно быть включено\n• Для WiFi адаптеров используйте 'Подключить WiFi'\n\nКнопка 'Отключить' закрывает соединение.", "ДИАГНОСТИКА ДВИГАТЕЛЯ:\n\nРаскройте секцию 'MT20U2 (Двигатель)':\n\n• 'Инициализация KWP2000' — подключение к ЭБУ\n• 'Данные двигателя' — однократное чтение параметров\n• 'LIVE-МОНИТОРИНГ' — непрерывное чтение с графиками\n• 'Ошибки двигателя' — чтение DTC\n• 'Сбросить ошибки' — очистка Check Engine\n\nПараметры: RPM, скорость, температура ОЖ/воздуха, MAP, напряжение, нагрузка, УОЗ, MAF, STFT/LTFT.", "АДАПТАЦИИ:\n\n⚙️ АДАПТАЦИЯ ДПКВ (CKP):\n• Двигатель ЗАПУЩЕН и прогрет (>60°C)\n• 13 шагов с проверками\n• Двигатель меняет обороты автоматически\n\n⚙️ АДАПТАЦИЯ ДРОССЕЛЯ (TPS):\n• Зажигание ON, двигатель ЗАГЛУШЕН\n• Педаль газа не нажимать\n• ~15 секунд\n\n⚙️ АДАПТАЦИЯ ФОРСУНОК:\n• Двигатель работает на ХХ\n• ~20 секунд", "ABS/ESP ДИАГНОСТИКА:\n\nРаскройте секцию 'ABS/ESP':\n\n• 'Инициализация' — подключение к блоку ABS\n• 'Данные' — скорость колёс, статус ABS/ESP\n• 'Ошибки' — чтение DTC блока ABS\n• 'Сбросить ошибки' — очистка ламп ABS/ESP\n\nВАЖНО:\n• ABS использует другой протокол (ATSP4)\n• Если не отвечает — пробует адрес 0x12", "AI АССИСТЕНТ:\n\nРаскройте секцию 'AI ASSISTANT':\n\n• 'Открыть AI' — чат с нейросетью\n• Pollinations — бесплатно, без ключа\n• DeepSeek — нужен ключ (platform.deepseek.com)\n\nКнопки в AI:\n• 'Лог' — анализ последнего лога диагностики\n• 'Контекст' — добавить информацию об авто\n• 'Авто-лог' — автоматически добавлять лог к запросам\n\nAI знает про MT20U2, KWP2000, Hover H2.", "ЭКСПОРТ И ГРАФИКИ:\n\n📊 ГРАФИКИ:\n• Нажмите 'LIVE-МОНИТОРИНГ' в секции MT20U2\n• Появятся 3 графика: RPM, ОЖ, Напряжение\n• Обновление каждую секунду\n• Нажмите снова для остановки\n\n💾 ЭКСПОРТ:\n• Кнопка 'Экспорт' вверху справа\n• Сохраняет лог в Documents/HoverH2/\n• Файл: log_дата_время.txt\n\n🔍 СКАНЕР БЛОКОВ:\n• Сканирует адреса 0x10-0x7F\n• Идентификация: VIN, прошивка, дата\n\nУдачи в диагностике! 🚗"};

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faq);
        this.tvTitle = (TextView) findViewById(R.id.tvTitle);
        this.tvContent = (TextView) findViewById(R.id.tvContent);
        this.cbDontShow = (CheckBox) findViewById(R.id.cbDontShow);
        this.btnPrev = (Button) findViewById(R.id.btnPrev);
        this.btnNext = (Button) findViewById(R.id.btnNext);
        this.btnClose = (Button) findViewById(R.id.btnClose);
        this.prefs = getSharedPreferences("faq_prefs", 0);
        this.btnPrev.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.FAQActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (FAQActivity.this.currentPage > 0) {
                    FAQActivity.this.currentPage--;
                    FAQActivity.this.updatePage();
                }
            }
        });
        this.btnNext.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.FAQActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                if (FAQActivity.this.currentPage < FAQActivity.this.titles.length - 1) {
                    FAQActivity.this.currentPage++;
                    FAQActivity.this.updatePage();
                    return;
                }
                FAQActivity.this.closeFAQ();
            }
        });
        this.btnClose.setOnClickListener(new View.OnClickListener() { // from class: com.hoverh2.obd.FAQActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                FAQActivity.this.closeFAQ();
            }
        });
        updatePage();
    }

    void updatePage() {
        this.tvTitle.setText(this.titles[this.currentPage]);
        this.tvContent.setText(this.contents[this.currentPage]);
        this.btnPrev.setEnabled(this.currentPage > 0);
        this.btnPrev.setAlpha(this.currentPage > 0 ? 1.0f : 0.5f);
        if (this.currentPage == this.titles.length - 1) {
            this.btnNext.setText("Завершить");
        } else {
            this.btnNext.setText("Далее");
        }
    }

    void closeFAQ() {
        if (this.cbDontShow.isChecked()) {
            this.prefs.edit().putBoolean("dont_show_faq", true).apply();
        }
        finish();
    }
}
