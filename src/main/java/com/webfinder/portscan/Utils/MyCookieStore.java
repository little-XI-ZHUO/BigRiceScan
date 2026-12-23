package com.webfinder.portscan.Utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.CookieStore;
import java.net.HttpCookie;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class MyCookieStore
implements CookieStore {
    private List<HttpCookie> cookieJar = null;
    private Map<String, List<HttpCookie>> domainIndex = null;
    private Map<URI, List<HttpCookie>> uriIndex = null;
    private ReentrantLock lock = null;
    boolean init = true;
    String cookiePath = System.getProperty("user.home") + File.separator + "portscanWebview.cookies";

    public MyCookieStore() {
        this.cookieJar = new ArrayList<HttpCookie>();
        this.domainIndex = new HashMap<String, List<HttpCookie>>();
        this.uriIndex = new HashMap<URI, List<HttpCookie>>();
        this.lock = new ReentrantLock(false);
        this.initLocalCookies();
        this.init = false;
    }

    @Override
    public void add(URI uri, HttpCookie cookie) {
        if (cookie == null) {
            throw new NullPointerException("cookie is null");
        }
        this.lock.lock();
        try {
            this.cookieJar.remove(cookie);
            if (cookie.getMaxAge() != 0L) {
                this.cookieJar.add(cookie);
                if (cookie.getDomain() != null) {
                    this.addIndex(this.domainIndex, cookie.getDomain(), cookie);
                }
                if (uri != null) {
                    this.addIndex(this.uriIndex, this.getEffectiveURI(uri), cookie);
                }
            }
        }
        finally {
            this.lock.unlock();
        }
        if (!this.init) {
            this.saveToLocalCookies();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public List<HttpCookie> get(URI uri) {
        if (uri == null) {
            throw new NullPointerException("uri is null");
        }
        ArrayList<HttpCookie> cookies = new ArrayList<HttpCookie>();
        boolean secureLink = "https".equalsIgnoreCase(uri.getScheme());
        this.lock.lock();
        try {
            this.getInternal1(cookies, this.domainIndex, uri.getHost(), secureLink);
            this.getInternal2(cookies, this.uriIndex, this.getEffectiveURI(uri), secureLink);
        }
        finally {
            this.lock.unlock();
        }
        for (HttpCookie cookie : cookies) {
            boolean var6 = cookie.hasExpired();
        }
        return cookies;
    }

    @Override
    public List<HttpCookie> getCookies() {
        List<HttpCookie> rt;
        this.lock.lock();
        try {
            Iterator<HttpCookie> it = this.cookieJar.iterator();
            while (it.hasNext()) {
                if (!it.next().hasExpired()) continue;
                it.remove();
            }
        }
        finally {
            rt = Collections.unmodifiableList(this.cookieJar);
            this.lock.unlock();
        }
        return rt;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public List<URI> getURIs() {
        ArrayList<URI> uris = new ArrayList<URI>();
        this.lock.lock();
        try {
            Iterator<URI> it = this.uriIndex.keySet().iterator();
            while (it.hasNext()) {
                URI uri = it.next();
                List<HttpCookie> cookies = this.uriIndex.get(uri);
                if (cookies != null && cookies.size() != 0) continue;
                it.remove();
            }
        }
        finally {
            uris.addAll(this.uriIndex.keySet());
            this.lock.unlock();
        }
        return uris;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public boolean remove(URI uri, HttpCookie ck) {
        if (ck == null) {
            throw new NullPointerException("cookie is null");
        }
        boolean modified = false;
        this.lock.lock();
        try {
            modified = this.cookieJar.remove(ck);
        }
        finally {
            this.lock.unlock();
        }
        return modified;
    }

    @Override
    public boolean removeAll() {
        boolean var1;
        this.lock.lock();
        try {
            if (!this.cookieJar.isEmpty()) {
                this.cookieJar.clear();
                this.domainIndex.clear();
                this.uriIndex.clear();
                boolean bl = true;
                return bl;
            }
            var1 = false;
        }
        finally {
            this.lock.unlock();
        }
        return var1;
    }

    private boolean netscapeDomainMatches(String domain, String host) {
        if (domain != null && host != null) {
            boolean isLocalDomain = ".local".equalsIgnoreCase(domain);
            int embeddedDotInDomain = domain.indexOf(46);
            if (embeddedDotInDomain == 0) {
                embeddedDotInDomain = domain.indexOf(46, 1);
            }
            if (!(isLocalDomain || embeddedDotInDomain != -1 && embeddedDotInDomain != domain.length() - 1)) {
                return false;
            }
            int firstDotInHost = host.indexOf(46);
            if (firstDotInHost == -1 && isLocalDomain) {
                return true;
            }
            int domainLength = domain.length();
            int lengthDiff = host.length() - domainLength;
            if (lengthDiff == 0) {
                return host.equalsIgnoreCase(domain);
            }
            if (lengthDiff > 0) {
                host.substring(0, lengthDiff);
                String D = host.substring(lengthDiff);
                return D.equalsIgnoreCase(domain);
            }
            if (lengthDiff != -1) {
                return false;
            }
            return domain.charAt(0) == '.' && host.equalsIgnoreCase(domain.substring(1));
        }
        return false;
    }

    private void getInternal1(List<HttpCookie> cookies, Map<String, List<HttpCookie>> cookieIndex, String host, boolean secureLink) {
        ArrayList<HttpCookie> toRemove = new ArrayList<HttpCookie>();
        block0: for (Map.Entry<String, List<HttpCookie>> entry : cookieIndex.entrySet()) {
            String domain = entry.getKey();
            List<HttpCookie> lst = entry.getValue();
            Iterator<HttpCookie> var10 = lst.iterator();
            while (true) {
                HttpCookie c2;
                if (!var10.hasNext()) {
                    for (HttpCookie rm : toRemove) {
                        lst.remove(rm);
                        this.cookieJar.remove(rm);
                    }
                    toRemove.clear();
                    continue block0;
                }
                c2 = var10.next();
                if ((c2.getVersion() != 0 || !this.netscapeDomainMatches(domain, host)) && (c2.getVersion() != 1 || !HttpCookie.domainMatches(domain, host))) continue;
                if (this.cookieJar.indexOf(c2) != -1) {
                    if (c2.hasExpired()) {
                        toRemove.add(c2);
                        continue;
                    }
                } else {
                    toRemove.add(c2);
                    continue;
                }
                if (!secureLink && c2.getSecure() || cookies.contains(c2)) continue;
                cookies.add(c2);
            }
        }
    }
    private <T> void getInternal2(List<HttpCookie> cookies, Map<T, List<HttpCookie>> cookieIndex, Comparable<T> comparator, boolean secureLink) {
        Iterator<T> var5 = cookieIndex.keySet().iterator();
        List<HttpCookie> indexedCookies;
        block0: while (true) {
            if (!var5.hasNext()) {
                return;
            }
            T index = var5.next();
            if (comparator.compareTo(index) != 0 || (indexedCookies = cookieIndex.get(index)) == null) continue;
            Iterator<HttpCookie> it = indexedCookies.iterator();
            while (true) {
                if (!it.hasNext()) {
                    continue block0;
                }
                HttpCookie ck = it.next();
                if (this.cookieJar.indexOf(ck) != -1) {
                    if (ck.hasExpired()) {
                        it.remove();
                        this.cookieJar.remove(ck);
                        continue;
                    }
                } else {
                    it.remove();
                    continue;
                }
                if (!secureLink && ck.getSecure() || cookies.contains(ck)) continue;
                cookies.add(ck);
            }
        }
    }

    protected <T> void addIndex(Map<T, List<HttpCookie>> indexStore, T index, HttpCookie cookie) {
        if (index != null) {
            List<HttpCookie> cookies = indexStore.get(index);
            if (cookies != null) {
                cookies.remove(cookie);
                cookies.add(cookie);
            } else {
                cookies = new ArrayList<HttpCookie>();
                cookies.add(cookie);
                indexStore.put(index, cookies);
            }
        }
    }

    private URI getEffectiveURI(URI uri) {
        URI effectiveURI = null;
        try {
            effectiveURI = new URI("http", uri.getHost(), null, null, null);
        }
        catch (URISyntaxException var4) {
            effectiveURI = uri;
        }
        return effectiveURI;
    }

    private void initLocalCookies() {
        try {
            List<String> lines = Files.readAllLines(Paths.get(this.cookiePath, new String[0]));
            Iterator<String> var2 = lines.iterator();
            while (true) {
                if (!var2.hasNext()) {
                    return;
                }
                String s = var2.next();
                JSONObject jo = JSON.parseObject(s);
                if (jo == null) continue;
                Boolean discard = null;
                String path = null;
                Integer maxAge = null;
                String domain = null;
                String name = null;
                Boolean httpOnly = null;
                Boolean secure = null;
                String value = null;
                Integer version = null;
                try {
                    discard = (Boolean)jo.get("discard");
                    path = (String)jo.get("path");
                    maxAge = (Integer)jo.get("maxAge");
                    domain = (String)jo.get("domain");
                    name = (String)jo.get("name");
                    httpOnly = (Boolean)jo.get("httpOnly");
                    secure = (Boolean)jo.get("secure");
                    value = (String)jo.get("value");
                    version = (Integer)jo.get("version");
                }
                catch (Exception var18) {
                    continue;
                }
                HttpCookie httpCookie = new HttpCookie(name, value);
                httpCookie.setDiscard(discard);
                httpCookie.setDomain(domain);
                httpCookie.setHttpOnly(httpOnly);
                httpCookie.setSecure(secure);
                httpCookie.setPath(path);
                httpCookie.setMaxAge(maxAge.intValue());
                httpCookie.setVersion(version);
                String url = secure != false ? "https://" + domain + path : "http://" + domain + path;
                try {
                    this.add(new URI(url), httpCookie);
                }
                catch (URISyntaxException var17) {
                    var17.printStackTrace();
                }
            }
        }
        catch (NoSuchFileException var19) {
            System.out.println("/Users/webfinder/portscanWebview.cookies not found !");
        }
        catch (IOException var20) {
            var20.printStackTrace();
        }
    }

    private void saveToLocalCookies() {
        try {
            File file = new File(this.cookiePath);
            FileWriter fileWriter = new FileWriter(file, false);
            for (HttpCookie httpCookie : this.cookieJar) {
                String jsonString = JSON.toJSONString(httpCookie);
                try {
                    fileWriter.write(jsonString + "\r\n");
                    fileWriter.flush();
                }
                catch (IOException var7) {
                    var7.printStackTrace();
                }
            }
        }
        catch (IOException var8) {
            var8.printStackTrace();
        }
    }
}

