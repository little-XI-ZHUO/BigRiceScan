package com.webfinder.portscan.Utils;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

public class JarUtils {
    public static String getJarPath() {
        File file = JarUtils.getFile();
        return file == null ? null : file.getAbsolutePath();
    }

    public static String getJarDir() {
        File file = JarUtils.getFile();
        return file == null ? null : JarUtils.getFile().getParent();
    }

    public static String getJarName() {
        File file = JarUtils.getFile();
        return file == null ? null : JarUtils.getFile().getName();
    }

    private static File getFile() {
        String path = JarUtils.class.getProtectionDomain().getCodeSource().getLocation().getFile();
        try {
            path = URLDecoder.decode(path, "UTF-8");
        }
        catch (UnsupportedEncodingException var2) {
            return null;
        }
        return new File(path);
    }
}

