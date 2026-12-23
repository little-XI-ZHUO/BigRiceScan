package com.bigricescan.model;

/** 一条风险。severity 用 {@link Severity}。 */
public final class RiskItem {
    private final Severity severity;
    private final String type;
    private final String title;
    private final String url;
    private final String account;
    private final String password;
    private final String evidence;
    private final String advice;

    public RiskItem(String severity, String type, String title, String url, String account, String password,
                    String evidence, String advice) {
        this(Severity.of(severity), type, title, url, account, password, evidence, advice);
    }

    public RiskItem(Severity severity, String type, String title, String url, String account, String password,
                    String evidence, String advice) {
        this.severity = severity == null ? Severity.INFO : severity;
        this.type = nullToEmpty(type);
        this.title = nullToEmpty(title);
        this.url = nullToEmpty(url);
        this.account = nullToEmpty(account);
        this.password = nullToEmpty(password);
        this.evidence = nullToEmpty(evidence);
        this.advice = nullToEmpty(advice);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    public Severity severity() {
        return severity;
    }

    /** 中文级别名，导出 CSV 用。 */
    public String severityLabel() {
        return severity.label();
    }

    public String type() {
        return type;
    }

    public String title() {
        return title;
    }

    public String url() {
        return url;
    }

    public String account() {
        return account;
    }

    public String password() {
        return password;
    }

    public String evidence() {
        return evidence;
    }

    public String advice() {
        return advice;
    }

    /** 「风险」列里的短标签，例如 `[高危] Druid 监控未授权`。 */
    public String label() {
        return "[" + severity.label() + "] " + title;
    }

    /** 写进「响应」列的多行证据。 */
    public String detail() {
        StringBuilder b = new StringBuilder();
        b.append(label()).append('\n');
        b.append("    入口: ").append(url).append('\n');
        if (!account.isEmpty() || !password.isEmpty()) {
            b.append("    账号口令: ").append(account).append(" / ")
                    .append(password.isEmpty() ? "(空)" : password).append('\n');
        }
        b.append("    证据: ").append(evidence).append('\n');
        b.append("    建议: ").append(advice);
        return b.toString();
    }
}
