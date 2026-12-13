package com.hoverh2.obd;

import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class FirmwareDatabase {

    public static class FirmwareInfo {
        public String carModel;
        public String engine;
        public String header;
        public String initCommands;
        public String notes;
        public String protocol;
        public String responseAddress;
        public String version;
        public String year;

        public FirmwareInfo(String version, String carModel, String engine, String year, String protocol, String header, String responseAddress, String initCommands, String notes) {
            this.version = version;
            this.carModel = carModel;
            this.engine = engine;
            this.year = year;
            this.protocol = protocol;
            this.header = header;
            this.responseAddress = responseAddress;
            this.initCommands = initCommands;
            this.notes = notes;
        }
    }

    public static List<FirmwareInfo> getAllFirmwares() {
        List<FirmwareInfo> firmwares = new ArrayList<>();
        firmwares.add(new FirmwareInfo("MT20U2_001", "Great Wall Hover H2/H3", "4G69 2.4L", "2005-2010", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133\n3E00 (keep-alive)", "Стандартная прошивка для Hover H2/H3 с двигателем 4G69"));
        firmwares.add(new FirmwareInfo("MT20U2_002", "Great Wall Hover H5", "4G69 2.4L", "2010-2015", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133\n3E00 (keep-alive)", "Обновленная прошивка для Hover H5"));
        firmwares.add(new FirmwareInfo("MT20U2_003", "Great Wall Wingle 3/5", "4G69 2.4L", "2008-2015", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для пикапов Wingle"));
        firmwares.add(new FirmwareInfo("MT20U2_004", "Chery Tiggo", "4G64 2.4L", "2005-2012", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для Chery Tiggo с двигателем Mitsubishi 4G64"));
        firmwares.add(new FirmwareInfo("MT20U2_005", "BYD F3/F6", "4G69 2.4L", "2005-2012", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для BYD F3/F6"));
        firmwares.add(new FirmwareInfo("MT20U2_006", "Geely MK/MK Cross", "4G15 1.5L", "2006-2012", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для Geely MK с двигателем 4G15"));
        firmwares.add(new FirmwareInfo("MT20U2_007", "Lifan Breez 620", "4G18 1.6L", "2005-2010", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для Lifan Breez"));
        firmwares.add(new FirmwareInfo("MT20U2_008", "Zotye 5008/2008", "4G13 1.3L", "2007-2012", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для Zotye с двигателем 4G13"));
        firmwares.add(new FirmwareInfo("MT20U2_009", "Great Wall Deer", "4G64 2.4L", "2000-2008", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Старая прошивка для пикапа Deer"));
        firmwares.add(new FirmwareInfo("MT20U2_010", "Great Wall Safe", "4G64 2.4L", "2003-2010", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для внедорожника Safe"));
        firmwares.add(new FirmwareInfo("MT20U_001", "Great Wall Hover H3 (старый)", "4G64 2.4L", "2003-2007", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Старая версия MT20U для ранних Hover H3"));
        firmwares.add(new FirmwareInfo("MT20U_002", "Chery Cowin", "4G64 2.4L", "2003-2008", "KWP2000 5baud (ATSP3)", "33 51 01", "51 33", "ATSP3\nATSH335101\nATCRA5133", "Прошивка для Chery Cowin"));
        return firmwares;
    }

    public static FirmwareInfo detectFirmware(String swVersion, String hwVersion, String calid) {
        if (swVersion == null || swVersion.isEmpty()) {
            return null;
        }
        String sw = swVersion.toUpperCase();
        for (FirmwareInfo fw : getAllFirmwares()) {
            if (sw.contains(fw.version.toUpperCase())) {
                return fw;
            }
        }
        if (!sw.contains("HOVER") && !sw.contains("GW")) {
            return null;
        }
        return getAllFirmwares().get(0);
    }

    public static String getRecommendation(String swVersion, String hwVersion, String calid) {
        FirmwareInfo detected = detectFirmware(swVersion, hwVersion, calid);
        if (detected != null) {
            return "Обнаружена прошивка: " + detected.version + "\nАвтомобиль: " + detected.carModel + "\nДвигатель: " + detected.engine + "\nГод: " + detected.year + "\n\nРекомендуемые строки инициализации:\n" + detected.initCommands;
        }
        return "Версия прошивки: " + swVersion + "\n\nНе удалось автоматически определить прошивку.\nРекомендуется использовать стандартные строки для MT20U2:\nATSP3\nATSH335101\nATCRA5133\n3E00 (keep-alive)";
    }
}
