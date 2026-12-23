package com.webfinder.portscan;

import com.webfinder.portscan.MyHostnameVerifier;
import com.webfinder.portscan.Utils.DbUtils;
import com.webfinder.portscan.model.Row;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.Charset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javax.net.ssl.SSLContext;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.StatusLine;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.ssl.TrustAllStrategy;
import org.apache.http.entity.ContentType;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContexts;
import org.apache.http.util.Args;
import org.apache.http.util.ByteArrayBuffer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class ScanThread
extends Task<String> {
    private TreeItem<String> treeitemip;
    private Integer port;
    private ObservableList<Row> items;
    private Integer to;
    private Label id_status;
    private TreeItem<String> treeItem;

    public ScanThread(TreeItem<String> treeitem, Integer port, ObservableList<Row> items, Integer to, Label id_status, TreeItem<String> treeItem) {
        this.treeitemip = treeitem;
        this.port = port;
        this.items = items;
        this.to = to;
        this.id_status = id_status;
        this.treeItem = treeItem;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected String call() throws Exception {
        Socket s = new Socket();
        String ip = (String)this.treeitemip.getValue();
        final String address = ip + ":" + this.port;
        Platform.runLater((Runnable)new Runnable(){

            @Override
            public void run() {
                ScanThread.this.id_status.setText(address);
            }
        });
        String banner = null;
        String realIp = null;
        try {
            InetSocketAddress inetSocketAddress = new InetSocketAddress(ip, (int)this.port);
            realIp = inetSocketAddress.getAddress().getHostAddress();
            s.connect(inetSocketAddress, this.to);
            s.setSoTimeout(this.to);
        }
        catch (IOException var47) {
            return null;
        }
        ByteArrayBuffer buffer = new ByteArrayBuffer(4096);
        try {
            int l;
            InputStream instream = s.getInputStream();
            byte[] tmp = new byte[1024];
            for (int i = 4; i > 0 && (l = instream.read(tmp)) != -1; --i) {
                buffer.append(tmp, 0, l);
            }
            s.close();
        }
        catch (Exception instream) {
            // empty catch block
        }
        banner = new String(buffer.toByteArray());
        SSLContext sslContext = SSLContexts.custom().loadTrustMaterial(TrustAllStrategy.INSTANCE).build();
        MyHostnameVerifier hostnameVerifier = new MyHostnameVerifier();
        CloseableHttpClient client = HttpClients.custom().setSSLContext(sslContext).setSSLHostnameVerifier(hostnameVerifier).build();
        HttpResponse response = null;
        Boolean isSSL = false;
        Boolean Shiro = false;
        try {
            HttpGet httpGet = new HttpGet("https://" + (this.port == 443 ? ip : address));
            RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(this.to).setConnectionRequestTimeout(this.to).setSocketTimeout(this.to).setRedirectsEnabled(true).build();
            httpGet.setConfig(requestConfig);
            httpGet.setHeader("Cookie", "rememberMe=1");
            response = client.execute(httpGet);
            isSSL = true;
        }
        catch (Exception var46) {
            try {
                HttpGet httpGet = new HttpGet("http://" + (this.port == 80 ? ip : address));
                RequestConfig requestConfig = RequestConfig.custom().setConnectTimeout(this.to).setConnectionRequestTimeout(this.to).setSocketTimeout(this.to).setRedirectsEnabled(true).build();
                httpGet.setConfig(requestConfig);
                httpGet.setHeader("Cookie", "rememberMe=1");
                response = client.execute(httpGet);
                isSSL = false;
            }
            catch (Exception httpGet) {
                // empty catch block
            }
        }
        String serverHeader = null;
        long contentLength = -1L;
        int statusCode = 0;
        String title = null;
        if (response != null) {
            Header[] headers;
            StringBuilder sbresponse = new StringBuilder();
            StatusLine statusLine = response.getStatusLine();
            sbresponse.append(statusLine.toString()).append("\\n");
            Header[] var20 = headers = response.getAllHeaders();
            int var21 = headers.length;
            for (int var22 = 0; var22 < var21; ++var22) {
                Header header = var20[var22];
                sbresponse.append(header.getName() + ":" + header.getValue() + "\\n");
                if (!header.getName().equals("Server")) continue;
                serverHeader = header.getValue();
            }
            banner = sbresponse.toString();
            int bannerShiro = banner.indexOf("rememberMe");
            if (bannerShiro != -1) {
                Shiro = true;
            }
            HttpEntity entity = response.getEntity();
            contentLength = entity.getContentLength();
            statusCode = statusLine.getStatusCode();
            byte[] resp = ScanThread.toByteArray(entity.getContent(), (int)contentLength);
            Charset charset = null;
            try {
                ContentType contentType = ContentType.get(entity);
                if (contentType != null) {
                    charset = contentType.getCharset();
                }
            }
            catch (Exception contentType) {
                // empty catch block
            }
            if (charset == null) {
                charset = Charset.forName("utf-8");
            }
            try {
                String strResp = new String(resp, charset);
                Document doc = Jsoup.parse(strResp);
                title = doc.getElementsByTag("title").text();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
        client.close();
        final TreeItem childItem = new TreeItem((Object)(ip + ":" + this.port));
        Platform.runLater((Runnable)new Runnable(){

            @Override
            public void run() {
                ScanThread.this.treeitemip.getChildren().add(childItem);
            }
        });
        Platform.runLater((Runnable)new Runnable(){

            @Override
            public void run() {
                if (!ScanThread.this.treeItem.getChildren().contains(ScanThread.this.treeitemip)) {
                    ScanThread.this.treeItem.getChildren().add(ScanThread.this.treeitemip);
                }
            }
        });
        try {
            final Row row = new Row(address, Shiro, isSSL, serverHeader, title, statusCode, contentLength, banner, realIp);
            Platform.runLater((Runnable)new Runnable(){

                @Override
                public void run() {
                    ScanThread.this.items.add(row);
                }
            });
        }
        catch (Exception var42) {
            var42.printStackTrace();
        }
        String sql = "INSERT INTO PUBLIC.webfinderplus(ADDRESS,SHIRO,SSL,SERVER,TITLE,STATUSCODE,CONTENTLENGTH,RESPONSE,REALIP)VALUES(?, ?, ?, ?, ?, ?, ?,?,?);";
        System.out.println("Insert data : " + sql);
        Connection conn = DbUtils.getConnection();
        try {
            PreparedStatement presm = conn.prepareStatement(sql);
            presm.setString(1, address);
            presm.setBoolean(2, Shiro);
            presm.setBoolean(3, isSSL);
            presm.setString(4, serverHeader);
            presm.setString(5, title);
            presm.setInt(6, statusCode);
            presm.setLong(7, contentLength);
            presm.setString(8, banner);
            presm.setString(9, realIp);
            presm.executeUpdate();
        }
        catch (SQLException var40) {
            var40.printStackTrace();
        }
        finally {
            try {
                conn.close();
            }
            catch (SQLException var39) {
                var39.printStackTrace();
            }
        }
        return null;
    }

    public static byte[] toByteArray(InputStream instream, int contentlenth) throws IOException {
        int l;
        if (instream == null) {
            return null;
        }
        Args.check(contentlenth <= Integer.MAX_VALUE, "HTTP entity too large to be buffered in memory");
        if (contentlenth < 0) {
            contentlenth = 4096;
        }
        ByteArrayBuffer buffer = new ByteArrayBuffer(contentlenth);
        byte[] tmp = new byte[4096];
        while ((l = instream.read(tmp)) != -1) {
            buffer.append(tmp, 0, l);
        }
        return buffer.toByteArray();
    }

    private static boolean isSslTlsHandshake(byte[] bytes) {
        if (bytes.length < 3) {
            throw new IllegalArgumentException("The parameter bytes must have at least 3 bytes.");
        }
        return bytes[0] == 22 && (bytes[1] >= 3 || bytes[1] == 0 && bytes[2] == 2);
    }
}

