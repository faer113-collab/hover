package com.hoverh2.obd;

/* JADX INFO: loaded from: classes.dex */
public class ConditionChecker {

    public static class CheckResult {
        public String message;
        public boolean passed;
        public int value;

        public CheckResult(boolean passed, String message, int value) {
            this.passed = passed;
            this.message = message;
            this.value = value;
        }
    }

    public static CheckResult checkCoolantTemp(int tempCelsius, int minTemp) {
        if (tempCelsius >= minTemp) {
            return new CheckResult(true, "Температура ОЖ: " + tempCelsius + "°C ✓", tempCelsius);
        }
        return new CheckResult(false, "Температура ОЖ: " + tempCelsius + "°C ✗ (требуется > " + minTemp + "°C)", tempCelsius);
    }

    public static CheckResult checkVoltage(double voltage, double minV, double maxV) {
        if (voltage >= minV && voltage <= maxV) {
            return new CheckResult(true, String.format("Напряжение: %.2fV ✓", Double.valueOf(voltage)), (int) (100.0d * voltage));
        }
        return new CheckResult(false, String.format("Напряжение: %.2fV ✗ (требуется %.1f-%.1fV)", Double.valueOf(voltage), Double.valueOf(minV), Double.valueOf(maxV)), (int) (100.0d * voltage));
    }

    public static CheckResult checkRPM(int rpm, int minRPM, int maxRPM) {
        if (rpm >= minRPM && rpm <= maxRPM) {
            return new CheckResult(true, "Обороты: " + rpm + " RPM ✓", rpm);
        }
        return new CheckResult(false, "Обороты: " + rpm + " RPM ✗ (требуется " + minRPM + "-" + maxRPM + ")", rpm);
    }

    public static CheckResult checkEngineRunning(int rpm) {
        return checkRPM(rpm, 500, 8000);
    }

    public static CheckResult checkEngineStopped(int rpm) {
        if (rpm < 100) {
            return new CheckResult(true, "Двигатель заглушен ✓", rpm);
        }
        return new CheckResult(false, "Двигатель работает: " + rpm + " RPM ✗ (требуется заглушить)", rpm);
    }

    public static CheckResult checkTPS(int tpsPercent, int maxTPS) {
        if (tpsPercent <= maxTPS) {
            return new CheckResult(true, "Положение ДЗ: " + tpsPercent + "% ✓", tpsPercent);
        }
        return new CheckResult(false, "Положение ДЗ: " + tpsPercent + "% ✗ (требуется < " + maxTPS + "%)", tpsPercent);
    }

    public static CheckResult checkNoCriticalErrors(String dtcResponse) {
        if (dtcResponse == null || dtcResponse.isEmpty()) {
            return new CheckResult(false, "Не удалось прочитать ошибки", 0);
        }
        if (dtcResponse.contains("430000") || dtcResponse.contains("NO DATA")) {
            return new CheckResult(true, "Критических ошибок нет ✓", 0);
        }
        String hex = dtcResponse.replaceAll("\\s+", "").toUpperCase();
        int idx = hex.indexOf("43");
        if (idx >= 0) {
            String hex2 = hex.substring(idx + 2);
            if (hex2.length() >= 4 && !hex2.substring(0, 4).equals("0000")) {
                return new CheckResult(false, "Обнаружены ошибки: " + dtcResponse + " ⚠", 1);
            }
        }
        return new CheckResult(true, "Критических ошибок нет ✓", 0);
    }
}
