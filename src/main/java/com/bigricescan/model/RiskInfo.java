package com.bigricescan.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 一个 Web 服务上的全部风险。
 * 不可变视图：检测线程只管 {@link #add}，UI 线程读取，两边用同一把锁。
 */
public final class RiskInfo {
    private final String address;
    private final List<RiskItem> items = new ArrayList<RiskItem>();

    public RiskInfo(String address) {
        this.address = address;
    }

    public String address() {
        return address;
    }

    public void add(RiskItem item) {
        if (item != null) {
            synchronized (items) {
                items.add(item);
            }
        }
    }

    /** 当前快照，按严重度排序。 */
    public List<RiskItem> items() {
        List<RiskItem> copy;
        synchronized (items) {
            copy = new ArrayList<RiskItem>(items);
        }
        Collections.sort(copy, Comparator.comparingInt(i -> i.severity().ordinal()));
        return copy;
    }

    public boolean isEmpty() {
        synchronized (items) {
            return items.isEmpty();
        }
    }

    /** 「风险」列的一行文字。 */
    public String summary() {
        StringBuilder b = new StringBuilder();
        for (RiskItem it : items()) {
            if (b.length() > 0) {
                b.append('；');
            }
            b.append(it.label());
        }
        return b.toString();
    }

    /** 追加到「响应」列末尾的完整证据。 */
    public String detail() {
        StringBuilder b = new StringBuilder();
        for (RiskItem it : items()) {
            if (b.length() > 0) {
                b.append('\n');
            }
            b.append(it.detail());
        }
        return b.toString();
    }
}
