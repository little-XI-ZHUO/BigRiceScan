package com.bigricescan.model;

/** 风险级别。顺序即展示顺序：数值越小越严重。 */
public enum Severity {
    CRITICAL("严重"),
    HIGH("高危"),
    MEDIUM("中危"),
    LOW("低危"),
    INFO("信息");

    private final String label;

    Severity(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** 按中文名反查，认不出来归到「信息」。 */
    public static Severity of(String label) {
        if (label != null) {
            for (Severity s : values()) {
                if (s.label.equals(label)) {
                    return s;
                }
            }
        }
        return INFO;
    }
}
