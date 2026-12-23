package com.webfinder.portscan;

import com.webfinder.portscan.FXMLDocumentController;
import com.webfinder.portscan.ScanTask;
import com.webfinder.portscan.ScanThread;
import com.webfinder.portscan.model.Row;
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

public class ScanTaskDefault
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

    public ScanTaskDefault(LinkedList<String> ips, LinkedList<Integer> ports, TreeItem<String> treeItem, ExecutorService threadPool, Integer threadCount, TableView<Row> tableView, Integer to, Label id_status, CheckBox id_autodeleteempty) {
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
        for (String string : this.ips) {
            final TreeItem treeitemIp = new TreeItem(string);
            if (!this.id_autodeleteempty.isSelected()) {
                Platform.runLater((Runnable)new Runnable(){

                    @Override
                    public void run() {
                        ScanTaskDefault.this.treeItem.getChildren().add(treeitemIp);
                    }
                });
            }
            for (Integer port : this.ports) {
                if (this.isStop) {
                    Integer var9 = FXMLDocumentController.taskCount;
                    FXMLDocumentController.taskCount = FXMLDocumentController.taskCount - 1;
                    return null;
                }
                ThreadPoolExecutor tpf = (ThreadPoolExecutor)this.threadPool;
                Integer count = tpf.getQueue().size();
                if (count > 10000) {
                    Thread.sleep(2000L);
                }
                this.threadPool.execute((Runnable)(new ScanThread((TreeItem<String>)treeitemIp, port, (ObservableList<Row>)this.tableView.getItems(), this.to, this.id_status, this.treeItem)));
            }
        }
        Thread.sleep(3000L);
        Integer var8 = FXMLDocumentController.taskCount;
        FXMLDocumentController.taskCount = FXMLDocumentController.taskCount - 1;
        return null;
    }
}

