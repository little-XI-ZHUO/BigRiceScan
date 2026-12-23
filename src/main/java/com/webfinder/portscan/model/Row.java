package com.webfinder.portscan.model;

import java.io.Serializable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.LongProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Row
implements Serializable {
    private static final long serialVersionUID = 1L;
    private StringProperty address;
    private BooleanProperty Shiro;
    private BooleanProperty ssl;
    private StringProperty server;
    private StringProperty title;
    private IntegerProperty statuscode;
    private LongProperty contentLength;
    private StringProperty response;
    private StringProperty realIp;

    public Row(String address, Boolean Shiro, Boolean ssl, String server, String title, Integer statuscode, Long contentLength, String response, String realIp) {
        this.address = new SimpleStringProperty(address);
        this.Shiro = new SimpleBooleanProperty(Shiro.booleanValue());
        this.ssl = new SimpleBooleanProperty(ssl.booleanValue());
        this.server = new SimpleStringProperty(server);
        this.title = new SimpleStringProperty(title);
        this.statuscode = new SimpleIntegerProperty(statuscode.intValue());
        this.contentLength = new SimpleLongProperty(contentLength.longValue());
        this.response = new SimpleStringProperty(response);
        this.realIp = new SimpleStringProperty(realIp);
    }

    public StringProperty addressProperty() {
        return this.address;
    }

    public BooleanProperty ShiroProperty() {
        return this.Shiro;
    }

    public BooleanProperty sslProperty() {
        return this.ssl;
    }

    public StringProperty serverProperty() {
        return this.server;
    }

    public StringProperty titleProperty() {
        return this.title;
    }

    public IntegerProperty statuscodeProperty() {
        return this.statuscode;
    }

    public LongProperty contentLengthProperty() {
        return this.contentLength;
    }

    public StringProperty responseProperty() {
        return this.response;
    }

    public StringProperty realIpProperty() {
        return this.realIp;
    }
}

