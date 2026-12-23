package com.webfinder.portscan;

import com.webfinder.portscan.FXMLDocumentController;
import com.webfinder.portscan.ScanTask;
import com.webfinder.portscan.ScanThread;
import com.webfinder.portscan.model.Row;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeItem;

public class ScanTaskIpPort
extends Task<String>
implements ScanTask {
    private LinkedList<String> ips;
    private LinkedList<Integer> ports;
    private TreeItem<String> treeItem;
    private ExecutorService threadPool;
    private boolean isStop = false;
    private Integer threadCount;
    private TableView<Row> tableView;
    private Integer to;
    private Label id_status;
    private CheckBox id_autodeleteempty;

    public boolean isStop() {
        return this.isStop;
    }

    @Override
    public void setStop(boolean isStop) {
        this.isStop = isStop;
    }

    public ScanTaskIpPort(LinkedList<String> ips, LinkedList<Integer> ports, TreeItem<String> treeItem, ExecutorService threadPool, Integer threadCount, TableView<Row> tableView, Integer to, Label id_status, CheckBox id_autodeleteempty) {
        this.ips = ips;
        this.ports = ports;
        this.treeItem = treeItem;
        this.threadPool = threadPool;
        this.threadCount = threadCount;
        this.tableView = tableView;
        this.to = to;
        this.id_status = id_status;
        this.id_autodeleteempty = id_autodeleteempty;
    }

    protected String call() throws Exception {
        Iterator var1 = this.ips.iterator();
        while (true) {
            int portInt;
            String[] array;
            if (!var1.hasNext()) {
                Thread.sleep(3000L);
                Integer var10 = FXMLDocumentController.taskCount;
                FXMLDocumentController.taskCount = FXMLDocumentController.taskCount - 1;
                return null;
            }
            String string = (String)var1.next();
            TreeItem treeitemIp = new TreeItem();
            if (!this.id_autodeleteempty.isSelected()) {
                final TreeItem finalTreeitemIp = treeitemIp;
                Platform.runLater((Runnable)new Runnable(){

                    @Override
                    public void run() {
                        ScanTaskIpPort.this.treeItem.getChildren().add(finalTreeitemIp);
                    }
                });
            }
            if ((array = string.split(":")).length != 2) continue;
            treeitemIp.setValue(array[0]);
            String port = array[1];
            boolean var6 = false;
            try {
                portInt = Integer.parseInt(port);
            }
            catch (NumberFormatException var9) {
                System.out.println(string + "\tport is not int!");
                continue;
            }
            if (this.isStop) {
                Integer var12 = FXMLDocumentController.taskCount;
                FXMLDocumentController.taskCount = FXMLDocumentController.taskCount - 1;
                return null;
            }
            ThreadPoolExecutor tpf = (ThreadPoolExecutor)this.threadPool;
            Integer count = tpf.getQueue().size();
            if (count > 10000) {
                Thread.sleep(2000L);
            }
            this.threadPool.execute((Runnable)(new ScanThread((TreeItem<String>)treeitemIp, portInt, (ObservableList<Row>)this.tableView.getItems(), this.to, this.id_status, this.treeItem)));
        }
    }
}

