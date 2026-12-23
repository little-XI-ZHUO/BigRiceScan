package com.webfinder.portscan.model;

import java.io.Serializable;

public class RowSerializable
implements Serializable {
    private static final long serialVersionUID = 1L;
    private String address;
    private Boolean Shiro;
    private Boolean ssl;
    private String server;
    private String title;
    private Integer statuscode;
    private Long contentLength;
    private String response;
    private String realIp;

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getShiro() {
        return this.Shiro;
    }

    public void setShiro(Boolean Shiro) {
        this.Shiro = Shiro;
    }

    public Boolean getSsl() {
        return this.ssl;
    }

    public void setSsl(Boolean ssl) {
        this.ssl = ssl;
    }

    public String getServer() {
        return this.server;
    }

    public void setServer(String server) {
        this.server = server;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getStatuscode() {
        return this.statuscode;
    }

    public void setStatuscode(Integer statuscode) {
        this.statuscode = statuscode;
    }

    public Long getContentLength() {
        return this.contentLength;
    }

    public void setContentLength(Long contentLength) {
        this.contentLength = contentLength;
    }

    public String getResponse() {
        return this.response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public String getRealIp() {
        return this.realIp;
    }

    public void setRealIp(String realIp) {
        this.realIp = realIp;
    }

    public static long getSerialversionuid() {
        return 1L;
    }
}

