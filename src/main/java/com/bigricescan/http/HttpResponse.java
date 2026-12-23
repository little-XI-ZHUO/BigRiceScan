package com.bigricescan.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** 一次 HTTP 响应。status == 0 表示连接失败或超时。 */
public final class HttpResponse {
    public static final int FAILED = 0;
    public static final int MAX_REDIRECTS = 4;
    public static final int MAX_BODY = 256 * 1024;

    private int status;
    private String body = "";
    private String location = "";
    private String contentType = "";
    private String wwwAuth = "";
    private String server = "";
    private String finalUrl = "";
    private long contentLength = -1;
    private boolean setCookie;
    private final Map<String, String> headers = new LinkedHashMap<String, String>();

    public int status() {
        return status;
    }

    public void status(int status) {
        this.status = status;
    }

    public String body() {
        return body == null ? "" : body;
    }

    public void body(String body) {
        this.body = body == null ? "" : body;
    }

    public String location() {
        return location == null ? "" : location;
    }

    public void location(String location) {
        this.location = location == null ? "" : location;
    }

    public String contentType() {
        return contentType == null ? "" : contentType;
    }

    public void contentType(String contentType) {
        this.contentType = contentType == null ? "" : contentType;
    }

    public String wwwAuth() {
        return wwwAuth == null ? "" : wwwAuth;
    }

    public void wwwAuth(String wwwAuth) {
        this.wwwAuth = wwwAuth == null ? "" : wwwAuth;
    }

    public String server() {
        return server == null ? "" : server;
    }

    public void server(String server) {
        this.server = server == null ? "" : server;
    }

    public String finalUrl() {
        return finalUrl == null ? "" : finalUrl;
    }

    public void finalUrl(String finalUrl) {
        this.finalUrl = finalUrl == null ? "" : finalUrl;
    }

    public long contentLength() {
        return contentLength;
    }

    public void contentLength(long contentLength) {
        this.contentLength = contentLength;
    }

    public boolean setCookie() {
        return setCookie;
    }

    public void setCookie(boolean setCookie) {
        this.setCookie = setCookie;
    }

    /** 只读响应头视图（小写 key，多值用 CRLF 连接）。 */
    public Map<String, String> headers() {
        return Collections.unmodifiableMap(headers);
    }

    public void header(String name, String value) {
        String key = name == null ? "" : name.toLowerCase();
        String val = value == null ? "" : value;
        if (key.isEmpty()) {
            return;
        }
        String old = headers.get(key);
        headers.put(key, old == null ? val : old + "\r\n" + val);
    }

    public boolean ok() {
        return status >= 200 && status < 300;
    }

    public boolean redirect() {
    return status >= 300 && status < 400;
    }

    public boolean clientError() {
        return status >= 400 && status < 500;
    }

    @Override
    public String toString() {
        return "HTTP " + status + " " + finalUrl;
    }
}
