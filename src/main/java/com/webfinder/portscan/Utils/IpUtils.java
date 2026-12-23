package com.webfinder.portscan.Utils;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.LinkedList;
import sun.net.util.IPAddressUtil;

public class IpUtils {
    public static LinkedList<String> stringToIps(String str) throws UnknownHostException {
        String[] strIps;
        LinkedList<String> ips = new LinkedList<String>();
        String[] var3 = strIps = str.split("\n");
        int var4 = strIps.length;
        for (int var5 = 0; var5 < var4; ++var5) {
            String[] iph;
            String stringa = var3[var5];
            String string = stringa.trim();
            if (IPAddressUtil.isIPv4LiteralAddress(string)) {
                ips.add(string);
                continue;
            }
            if (string.lastIndexOf("-") != -1) {
                iph = string.split("-");
                if (!IPAddressUtil.isIPv4LiteralAddress(iph[0])) continue;
                String x = iph[0];
                String[] ipx = x.split("\\.");
                Integer start = null;
                Integer end = null;
                if (ipx.length < 4) {
                    ips.add(string);
                    continue;
                }
                try {
                    start = Integer.parseInt(ipx[3]);
                    end = Integer.parseInt(iph[1]);
                }
                catch (NumberFormatException var16) {
                    ips.add(string);
                    var16.printStackTrace();
                    continue;
                }
                while (start <= end) {
                    String ip = ipx[0] + "." + ipx[1] + "." + ipx[2] + "." + start.toString();
                    ips.add(ip);
                    start = start + 1;
                }
                continue;
            }
            if (string.lastIndexOf("/") != -1) {
                Integer mask;
                iph = string.split("/");
                if (!IPAddressUtil.isIPv4LiteralAddress(iph[0]) || (mask = Integer.valueOf(Integer.parseInt(iph[1]))) > 32 || mask < 1) continue;
                ips.addAll(IpUtils.maskToIps(iph[0], mask));
                continue;
            }
            if (string.equals("")) continue;
            ips.add(string);
        }
        return ips;
    }

    public static LinkedList<String> maskToIps(String ip, Integer m) throws UnknownHostException {
        LinkedList<String> i = new LinkedList<String>();
        InetAddress inetAddress = InetAddress.getByName(ip);
        int address = inetAddress.hashCode();
        Integer n = 32 - m;
        int startIp = address & -1 << n;
        int endIp = address | -1 >>> m;
        ++startIp;
        --endIp;
        while (startIp <= endIp) {
            byte[] startaddr = IpUtils.getAddress(startIp);
            InetAddress from = InetAddress.getByAddress(startaddr);
            String fromIp = from.getHostAddress();
            i.add(fromIp);
            ++startIp;
        }
        return i;
    }

    public static byte[] getAddress(int intIp) {
        byte[] addr = new byte[]{(byte)(intIp >>> 24 & 0xFF), (byte)(intIp >>> 16 & 0xFF), (byte)(intIp >>> 8 & 0xFF), (byte)(intIp & 0xFF)};
        return addr;
    }

    public static LinkedList<Integer> stringToPorts(String str) {
        String[] ports = str.split(",");
        LinkedList<Integer> portList = new LinkedList<Integer>();
        String[] var3 = ports;
        int var4 = ports.length;
        for (int var5 = 0; var5 < var4; ++var5) {
            String stringa = var3[var5];
            String string = stringa.trim();
            if (string.lastIndexOf("-") != -1) {
                String[] strPorts = string.split("-");
                Integer startPort = Integer.parseInt(strPorts[0]);
                Integer endPort = Integer.parseInt(strPorts[1]);
                while (startPort <= endPort) {
                    if (startPort < 0 || startPort > 65535) continue;
                    portList.add(startPort);
                    startPort = startPort + 1;
                }
                continue;
            }
            Integer port = Integer.parseInt(string);
            if (port < 0 || port > 65535) continue;
            portList.add(port);
        }
        return portList;
    }
}

