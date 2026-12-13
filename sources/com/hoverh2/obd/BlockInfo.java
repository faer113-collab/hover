package com.hoverh2.obd;

/* JADX INFO: loaded from: classes.dex */
public class BlockInfo {
    public String address;
    public String description;
    public String name;
    public String protocol;
    public boolean found = false;
    public boolean connected = false;
    public String lastResponse = "";
    public String aiRecommendation = "";

    public BlockInfo(String name, String address, String protocol, String description) {
        this.name = name;
        this.address = address;
        this.protocol = protocol;
        this.description = description;
    }

    public String getDisplayName() {
        String status;
        if (this.connected) {
            status = "✓ ";
        } else {
            status = this.found ? "● " : "○ ";
        }
        return status + this.name + " (" + this.address + ")";
    }
}
