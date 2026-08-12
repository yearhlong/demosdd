package com.demosdd.blacklist.domain;

public enum BlacklistType {
    ARREARS_MALICIOUS("恶意欠费"),
    COMPLAINT("投诉"),
    FRAUD("欺诈"),
    OTHER("其他");

    private final String label;

    BlacklistType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
