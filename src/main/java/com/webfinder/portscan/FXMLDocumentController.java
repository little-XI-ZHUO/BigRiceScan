package com.webfinder.portscan;

import com.webfinder.portscan.ScanTask;
import com.webfinder.portscan.ScanTaskDefault;
import com.webfinder.portscan.ScanTaskIpPort;
import com.webfinder.portscan.Utils.DbUtils;
import com.webfinder.portscan.Utils.IpUtils;
import com.webfinder.portscan.Utils.MyCookieStore;
import com.webfinder.portscan.model.Row;
import com.webfinder.portscan.model.RowSerializable;
import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Field;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.URI;
import java.net.URL;
import java.net.UnknownHostException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Collection;
import java.util.LinkedList;
import java.util.ResourceBundle;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.Callback;

public class FXMLDocumentController
implements Initializable {
    @FXML
    private Button id_newscan;
    @FXML
    private Button id_stop;
    @FXML
    private Button id_shrink;
    @FXML
    private TextField id_url;
    @FXML
    private TextField id_urlsuffix;
    @FXML
    private Button id_open;
    @FXML
    private Hyperlink id_help;
    @FXML
    private Label id_status;
    @FXML
    private TreeView<String> id_treeview;
    @FXML
    private TableView<Row> id_tableview;
    @FXML
    private TableColumn<?, ?> id_coladdress;
    @FXML
    private TableColumn<?, ?> id_colShiro;
    @FXML
    private TableColumn<?, ?> id_colssl;
    @FXML
    private TableColumn<?, ?> id_colserver;
    @FXML
    private TableColumn<?, ?> id_coltitle;
    @FXML
    private TableColumn<?, ?> id_colstatuscode;
    @FXML
    private TableColumn<?, ?> id_colresponse;
    @FXML
    private TableColumn<?, ?> is_colcontentlength;
    @FXML
    private TableColumn<?, ?> id_colRealIp;
    @FXML
    private AnchorPane id_browserpane;
    @FXML
    private TextArea id_notepad;
    @FXML
    private TextArea id_serverinfo;
    @FXML
    private MenuItem id_expand;
    @FXML
    private MenuItem id_collapse;
    @FXML
    private MenuItem id_sendh;
    @FXML
    private MenuItem id_sendhp;
    @FXML
    private MenuItem id_sendhhp;
    @FXML
    private MenuItem id_sendallh;
    @FXML
    private MenuItem id_sendallhp;
    @FXML
    private MenuItem id_sendallhhp;
    @FXML
    private MenuItem id_openbrowser;
    @FXML
    private MenuItem id_exporttxt;
    @FXML
    private MenuItem id_sendhttp;
    @FXML
    private MenuItem id_sendhttps;
    @FXML
    private MenuItem id_exportdata;
    @FXML
    private MenuItem id_importdata;
    @FXML
    private MenuItem id_deleteitems;
    @FXML
    private MenuItem id_cleartableview;
    @FXML
    private CheckBox id_autodeleteempty;
    @FXML
    private MenuItem id_refresh;
    private WebView id_webview;
    private ExecutorService threadPool;
    private TreeItem<String> treeItem;
    private LinkedList<ScanTask> taskList = new LinkedList();
    public static Integer taskCount;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void initialize(URL url, ResourceBundle rb) {
        MyCookieStore myCookieStore = new MyCookieStore();
        CookieManager manager = new CookieManager(myCookieStore, null);
        CookieHandler.setDefault(manager);
        this.id_tableview.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        taskCount = new Integer(0);
        this.treeItem = new TreeItem((Object)"+");
        this.id_treeview.setRoot(this.treeItem);
        this.id_tableview.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        this.id_coladdress.setCellValueFactory((Callback)new PropertyValueFactory("address"));
        this.id_colShiro.setCellValueFactory((Callback)new PropertyValueFactory("Shiro"));
        this.id_colssl.setCellValueFactory((Callback)new PropertyValueFactory("ssl"));
        this.id_colserver.setCellValueFactory((Callback)new PropertyValueFactory("server"));
        this.id_coltitle.setCellValueFactory((Callback)new PropertyValueFactory("title"));
        this.id_colstatuscode.setCellValueFactory((Callback)new PropertyValueFactory("statuscode"));
        this.is_colcontentlength.setCellValueFactory((Callback)new PropertyValueFactory("contentLength"));
        this.id_colresponse.setCellValueFactory((Callback)new PropertyValueFactory("response"));
        this.id_colRealIp.setCellValueFactory((Callback)new PropertyValueFactory("realIp"));
        DbUtils.init();
        String sql1 = "DROP TABLE  IF EXISTS PUBLIC.webfinderplus;";
        String sql2 = "CREATE TABLE PUBLIC.webfinderplus(ADDRESS VARCHAR(100),SHIRO BOOLEAN,SSL BOOLEAN,SERVER VARCHAR(200),TITLE VARCHAR(200),STATUSCODE INTEGER,CONTENTLENGTH BIGINT,RESPONSE VARCHAR(20000),REALIP VARCHAR(200));";
        Connection conn = DbUtils.getConnection();
        try {
            conn.createStatement().execute(sql1);
            conn.createStatement().execute(sql2);
        }
        catch (SQLException var17) {
            var17.printStackTrace();
        }
        finally {
            try {
                conn.close();
            }
            catch (SQLException var16) {
                var16.printStackTrace();
            }
        }
        this.id_webview = new WebView();
        this.id_browserpane.getChildren().add(this.id_webview);
        AnchorPane.setLeftAnchor((Node)this.id_webview, (Double)0.0);
        AnchorPane.setRightAnchor((Node)this.id_webview, (Double)0.0);
        AnchorPane.setTopAnchor((Node)this.id_webview, (Double)0.0);
        AnchorPane.setBottomAnchor((Node)this.id_webview, (Double)0.0);
        WebEngine eng = this.id_webview.getEngine();
        eng.locationProperty().addListener((ChangeListener)new ChangeListener<String>(){

            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                FXMLDocumentController.this.id_url.setText(newValue);
            }
        });
    }

    @FXML
    private void newscan(ActionEvent event) {
        final Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        BorderPane borderPane = new BorderPane();
        Scene scene = new Scene((Parent)borderPane, 900.0, 500.0);
        stage.setScene(scene);
        stage.setTitle("New Scan");
        stage.sizeToScene();
        borderPane.setPadding(new Insets(2.0, 2.0, 2.0, 2.0));
        borderPane.autosize();
        HBox hboxTop = new HBox();
        hboxTop.setPadding(new Insets(2.0, 2.0, 2.0, 2.0));
        hboxTop.setSpacing(3.0);
        Label lable = new Label("Input Ip List \t\t");
        final CheckBox checkBox = new CheckBox("ip:port");
        hboxTop.getChildren().add(lable);
        hboxTop.getChildren().add(checkBox);
        final TextArea textArea = new TextArea((String)null);
        textArea.setPrefWidth(790.0);
        textArea.setPrefHeight(340.0);
        textArea.setMaxWidth(-1.0);
        textArea.setPromptText("192.168.1.1\r\n192.168.1.1/24\r\n192.168.1-20\r\n");
        HBox hboxBottom = new HBox();
        hboxBottom.setPadding(new Insets(3.0, 3.0, 3.0, 3.0));
        hboxBottom.setSpacing(3.0);
        Button buttonStart = new Button("start");
        Button buttonCancel = new Button("cancel");
        ObservableList ports = FXCollections.observableArrayList(new String[]{"100+\u7aef\u53e3", "1000+\u7aef\u53e3", "\u5168\u7aef\u53e3"});
        final ComboBox portsInput = new ComboBox();
        portsInput.setItems(ports);
        portsInput.setEditable(true);
        portsInput.setPromptText("Input Ports");
        portsInput.setPrefWidth(600.0);
        HBox.setHgrow((Node)portsInput, (Priority)Priority.ALWAYS);
        ObservableList threads = FXCollections.observableArrayList(new Integer[]{1, 5, 10, 20, 30, 50, 80, 100, 150, 200, 300, 500, 800, 1000, 1500, 2000});
        final ComboBox threadsInput = new ComboBox();
        threadsInput.setItems(threads);
        threadsInput.setEditable(false);
        threadsInput.setPromptText("threads");
        ObservableList timeput = FXCollections.observableArrayList(new Integer[]{800, 1000, 1500, 2000, 3000, 5000});
        final ComboBox timeputInput = new ComboBox();
        timeputInput.setItems(timeput);
        timeputInput.setEditable(false);
        timeputInput.setPromptText("time(ms)");
        hboxBottom.getChildren().addAll(new Node[]{portsInput, timeputInput, threadsInput, buttonStart, buttonCancel});
        borderPane.setTop((Node)hboxTop);
        borderPane.setCenter((Node)textArea);
        borderPane.setBottom((Node)hboxBottom);
        checkBox.setOnAction((EventHandler)new EventHandler<ActionEvent>(){

            public void handle(ActionEvent event) {
                if (checkBox.isSelected()) {
                    portsInput.setDisable(true);
                    textArea.setPromptText("192.168.1.1:80\r\n192.168.1.1:443\r\n192.168.1.2:8080\r\n");
                } else {
                    portsInput.setDisable(false);
                    textArea.setPromptText("192.168.1.1\r\n192.168.1.1/24\r\n192.168.1.1-20\r\n");
                }
            }
        });
        buttonStart.setOnAction((EventHandler)new EventHandler<ActionEvent>(){

            public void handle(ActionEvent event) {
                if (checkBox.isSelected()) {
                    Integer to;
                    String[] ipArray;
                    String strIps = textArea.getText();
                    LinkedList<String> ips = new LinkedList<String>();
                    String[] var5 = ipArray = strIps.split("\n");
                    int var6 = ipArray.length;
                    for (int var7 = 0; var7 < var6; ++var7) {
                        String ipPortStr = var5[var7];
                        if (ips.contains(ipPortStr.trim())) continue;
                        ips.add(ipPortStr.trim());
                    }
                    Integer threads = (Integer)threadsInput.getValue();
                    if (threads == null) {
                        threads = 100;
                    }
                    if (FXMLDocumentController.this.threadPool == null) {
                        FXMLDocumentController.this.threadPool = Executors.newFixedThreadPool(threads);
                    }
                    if ((to = (Integer)timeputInput.getValue()) == null) {
                        to = 3000;
                    }
                    Integer tox = taskCount;
                    taskCount = taskCount + 1;
                    ScanTaskIpPort scanTask = new ScanTaskIpPort(ips, null, (TreeItem<String>)FXMLDocumentController.this.treeItem, FXMLDocumentController.this.threadPool, taskCount, (TableView<Row>)FXMLDocumentController.this.id_tableview, to, FXMLDocumentController.this.id_status, FXMLDocumentController.this.id_autodeleteempty);
                    FXMLDocumentController.this.taskList.add(scanTask);
                    new Thread((Runnable)(scanTask)).start();
                    FXMLDocumentController.this.id_status.setText("scanning...");
                    stage.close();
                    final Timer timer = new Timer("timer");
                    TimerTask timerTask = new TimerTask(){

                        @Override
                        public void run() {
                            ThreadPoolExecutor tpf = (ThreadPoolExecutor)FXMLDocumentController.this.threadPool;
                            Integer count = tpf.getQueue().size();
                            System.out.println(taskCount);
                            if (taskCount == 0 && count == 0) {
                                timer.cancel();
                                Platform.runLater((Runnable)new Runnable(){

                                    @Override
                                    public void run() {
                                        FXMLDocumentController.this.id_status.setText("complete");
                                    }
                                });
                            }
                        }
                    };
                    timer.schedule(timerTask, 0L, 3000L);
                } else {
                    Integer tox;
                    String strPorts;
                    String strIps = textArea.getText();
                    LinkedList<String> ips = new LinkedList();
                    if (strIps != null) {
                        try {
                            ips = IpUtils.stringToIps(strIps);
                        }
                        catch (UnknownHostException var11) {
                            var11.printStackTrace();
                        }
                    }
                    if ((strPorts = portsInput.getEditor().getText()).equals("\u5168\u7aef\u53e3")) {
                        strPorts = "1-65535";
                    } else if (strPorts.equals("100+\u7aef\u53e3")) {
                        strPorts = "9043,9060,8080,80,443,5560,5500,7001,7002,4848,9000,10000,19000,1900,10080,5631,5632,4899,5800,5900,9090,2003,800,8000,9000,8088,8098,9044,8081,7080,18000,51000,52000,5631,5632,8443,3000,85,8500,18080,8008,2900,3900,10001,5555,8009,55555,29003,21,22,23,8001,3306,1433,1521,8099,2601,2604,9494,9495,8888,1910,6788,888,6789,1494,22345,20300,8082,8083,8084,8085,8086,8087,9200,1000,6666,8090,30088,51000,9443,9999,51000,873,7161,11211,6379,27017,27018,5335,50030,50070";
                    } else if (strPorts.equals("")) {
                        strPorts = "9043,9060,8080,80,443,5560,5500,7001,7002,4848,9000,10000,19000,1900,10080,5631,5632,4899,5800,5900,9090,2003,800,8000,9000,8088,8098,9044,8081,7080,18000,51000,52000,5631,5632,8443,3000,85,8500,18080,8008,2900,3900,10001,5555,8009,55555,29003,21,22,23,8001,3306,1433,1521,8099,2601,2604,9494,9495,8888,1910,6788,888,6789,1494,22345,20300,8082,8083,8084,8085,8086,8087,9200,1000,6666,8090,30088,51000,9443,9999,51000,873,7161,11211,6379,27017,27018,5335,50030,50070";
                    } else if (strPorts.equals("1000+\u7aef\u53e3")) {
                        strPorts = "1,1000,10000,10001,10003,10005,10008,10030,10035,10050,10051,10080,10098,1010,10162,102,10202,10203,1022,1023,1024,10243,1025,10250,10255,1026,1027,1030,10332,10333,1035,104,1042,10443,105,10554,10616,10628,1080,109,1090,1098,1099,11,110,11000,11001,1103,11099,111,11211,11234,1128,1129,113,11300,11310,11333,11371,1158,1177,119,1194,11965,1199,1200,12000,1201,121,1211,1212,1214,12174,1220,12203,12221,123,12300,1234,12345,12397,12401,1241,1248,1260,1290,12999,13,1300,1302,1311,1314,13364,1344,135,13500,1352,13579,136,13666,137,13720,13722,138,13838,139,1400,14000,14147,14265,143,1433,14330,1434,1435,1440,1443,14443,14534,1471,1494,15,15000,1503,1505,1515,15200,1521,1524,1530,1533,1554,1581,1582,1588,16000,16010,16030,1604,161,1610,16102,162,1645,16922,16923,16992,16993,17,17000,1701,17185,1720,17200,1723,1741,175,1755,1777,179,17988,18000,18001,18080,18081,18086,1811,1812,18245,18246,18264,1830,1863,1880,1883,18881,19,1900,19000,1901,1910,1911,19150,19300,1935,1947,1962,1967,19810,19888,199,1991,1993,19999,20,2000,20000,2001,20010,2002,2003,20031,20034,2010,20101,20111,20171,2020,2022,20222,2030,20300,20332,2049,2051,2052,2053,20547,2055,2064,2077,2080,2082,2083,2086,2087,20880,2094,2095,2096,21,2100,2103,211,2121,2123,2152,2154,2160,2181,2199,22,2207,22105,222,2222,22222,2223,22335,22345,2252,23,23023,2306,2323,2332,23424,23472,2362,2375,2376,2379,23791,2380,2381,23943,2396,2401,2404,2406,2424,2425,2427,2443,2455,2480,25,25000,2501,25010,25025,25105,2525,2533,25565,2598,26,2600,26000,2601,2604,26122,26214,2628,2638,264,26470,27000,27015,27016,27017,27018,2715,27888,280,28017,28080,2809,28222,2869,28784,2900,29003,2947,2967,29876,29999,30,3000,30000,30001,3001,3002,3005,30088,30310,30311,30312,30313,3037,3050,3052,3057,30718,3075,3097,31,31001,31099,311,3128,31337,32,3200,3217,32400,3260,3273,32764,32768,32770,32771,32773,3280,3283,3288,32913,3299,3306,3307,3310,3311,3312,3333,33338,3337,3352,3372,3388,3389,33890,3390,3391,34205,3443,34443,34567,34599,3460,3478,34962,34963,34964,3500,3520,3522,3523,3524,3525,3528,3531,3541,3542,36,3628,3632,3671,3689,3690,37,3702,37215,3749,37718,37777,3780,3784,3790,38,38080,3817,38292,384,389,3900,391,4000,40000,40001,40007,402,4022,4040,4050,4063,4064,407,4070,41025,41080,41523,4155,41795,42,427,42873,43,4300,4322,4369,44158,443,4430,4433,44334,444,4440,4443,4444,4445,445,446,44818,449,4500,4505,4506,45230,45554,4567,465,4659,4660,4664,4679,46823,46824,47001,47002,4711,4712,4730,47808,4782,4786,4800,4840,4842,4848,4880,48899,4899,49,4911,49151,49152,49153,49154,49155,4949,500,5000,50000,50001,50002,50003,50004,5001,50013,5002,5003,50030,5004,5005,50050,5006,50060,5007,50070,50075,5008,5009,50090,5010,50100,50111,502,503,5038,5040,505,5050,50500,50501,50502,50503,50504,5051,5060,5061,5080,5084,5093,5094,5095,51,51000,51106,5111,512,513,514,515,5168,520,52000,5222,523,52302,524,5247,5250,5258,5269,5280,52869,53,5335,5351,5353,5355,5357,540,5400,5405,5427,5432,5433,5443,548,5498,5500,5520,5521,554,55442,5550,5554,5555,55553,55555,5560,5577,5580,5598,5601,5631,5632,564,5666,5672,5673,5678,5683,57772,5800,5801,5802,5814,5820,587,5900,5901,5902,5903,59110,5920,5938,5984,5985,5986,6000,60001,6001,60010,6002,6003,60030,6004,6005,6006,6007,6008,6009,6010,60443,6050,6060,6068,6070,6080,6082,6101,6103,6106,6112,61613,61616,617,620,62078,623,62514,626,6262,631,6346,636,6363,6379,6405,6443,646,64738,6488,6502,6504,6542,6544,65535,6560,6565,6581,6588,6590,6600,666,6660,6661,6664,6665,6666,6667,6668,6669,6697,6699,67,6780,6782,6788,6789,6881,689,69,6905,6969,6988,6998,7,70,7000,7001,7002,7003,7004,7005,7007,7010,7014,7021,705,7070,7071,7077,7080,7100,7144,7145,7161,7170,7171,7180,7181,7187,7199,7210,7272,7288,7401,7402,7443,7474,7479,7493,7510,7537,7547,7548,7579,7580,7634,7657,7676,7700,771,777,7770,7776,7777,7778,7779,7780,7787,7788,7800,7801,783,7879,789,79,7902,7911,80,800,8000,8001,8002,8003,8004,8005,8006,8007,8008,8009,801,8010,8014,8020,8023,8025,8028,8030,8040,8058,8060,8069,808,8080,8081,8082,8083,8084,8085,8086,8087,8088,8089,8090,8091,8092,8093,8094,8095,8096,8097,8098,8099,81,8111,8112,8118,8123,8125,8126,8129,8138,8139,8140,8159,8161,8180,8181,8182,8194,82,8200,8205,8222,8291,83,8300,8303,8332,8333,8334,8351,8377,8378,8388,84,8400,8443,8444,8480,85,8500,8503,8529,853,8545,8546,8554,86,8649,8686,87,873,876,8765,88,880,8800,8812,8834,888,8880,8881,8882,8883,8884,8885,8886,8887,8888,8889,8890,8899,89,8901,8902,8903,898,8983,8999,9,900,9000,9001,9002,9003,9004,9005,9006,9007,9008,9009,901,9010,902,9030,9042,9043,9044,9050,9051,9060,9080,9081,9083,9084,9090,9091,9099,910,9100,9111,912,9151,9152,9191,9200,921,9292,9295,9300,9306,9333,9334,9390,9391,9418,9443,9444,9446,9494,9495,9527,9530,9595,9600,9653,9668,9700,9711,98,9801,9809,9810,9811,9812,9813,9814,9815,9855,9864,9869,9870,9876,990,992,993,994,9943,9944,995,998,9981,999,9997,9999";
                    }
                    LinkedList<Integer> ports = IpUtils.stringToPorts(strPorts);
                    Integer to = (Integer)threadsInput.getValue();
                    if (to == null) {
                        to = 100;
                    }
                    if (FXMLDocumentController.this.threadPool == null) {
                        FXMLDocumentController.this.threadPool = Executors.newFixedThreadPool(to);
                    }
                    if ((tox = (Integer)timeputInput.getValue()) == null) {
                        tox = 3000;
                    }
                    Integer var19 = taskCount;
                    taskCount = taskCount + 1;
                    ScanTaskDefault scanTaskDefault = new ScanTaskDefault(ips, ports, (TreeItem<String>)FXMLDocumentController.this.treeItem, FXMLDocumentController.this.threadPool, taskCount, (TableView<Row>)FXMLDocumentController.this.id_tableview, tox, FXMLDocumentController.this.id_status, FXMLDocumentController.this.id_autodeleteempty);
                    FXMLDocumentController.this.taskList.add(scanTaskDefault);
                    new Thread((Runnable)(scanTaskDefault)).start();
                    FXMLDocumentController.this.id_status.setText("scanning...");
                    stage.close();
                    final Timer timerx = new Timer("timer");
                    TimerTask timerTaskx = new TimerTask(){

                        @Override
                        public void run() {
                            ThreadPoolExecutor tpf = (ThreadPoolExecutor)FXMLDocumentController.this.threadPool;
                            Integer count = tpf.getQueue().size();
                            System.out.println(taskCount);
                            if (taskCount == 0 && count == 0) {
                                timerx.cancel();
                                Platform.runLater((Runnable)new Runnable(){

                                    @Override
                                    public void run() {
                                        FXMLDocumentController.this.id_status.setText("complete");
                                    }
                                });
                            }
                        }
                    };
                    timerx.schedule(timerTaskx, 0L, 3000L);
                }
            }
        });
        buttonCancel.setOnAction((EventHandler)new EventHandler<ActionEvent>(){

            public void handle(ActionEvent event) {
                stage.close();
            }
        });
        stage.centerOnScreen();
        stage.showAndWait();
    }

    @FXML
    private void stop(ActionEvent event) {
        this.id_status.setText("stopping...");
        for (ScanTask scanTask : this.taskList) {
            scanTask.setStop(true);
        }
        ThreadPoolExecutor tpf = (ThreadPoolExecutor)this.threadPool;
        if (tpf != null) {
            tpf.getQueue().clear();
        }
        this.id_status.setText("stopped");
    }

    @FXML
    private void shrink(ActionEvent event) {
        ArrayList<TreeItem<String>> items = new ArrayList<TreeItem<String>>();
        try {
            ObservableList<TreeItem<String>> childs = this.treeItem.getChildren();
            for (TreeItem<String> i : childs) {
                if (!i.isLeaf()) continue;
                items.add(i);
            }
            for (TreeItem i : items) {
                i.getParent().getChildren().remove(i);
            }
        }
        catch (Exception var6) {
            var6.printStackTrace();
        }
    }

    @FXML
    private void openurl(ActionEvent event) {
        String url = this.id_url.getText();
        url = url.startsWith("http") ? url : "http://" + url;
        this.id_webview.getEngine().load(url);
    }

    @FXML
    private void clearnotepad(ActionEvent event) {
        this.id_notepad.clear();
    }

    @FXML
    private void help(ActionEvent event) {
        if (Desktop.isDesktopSupported()) {
            try {
                URI uri = URI.create("https://github.com/little-XI-ZHUO/BigRiceScan");
                Desktop dp = Desktop.getDesktop();
                if (dp.isSupported(Desktop.Action.BROWSE)) {
                    dp.browse(uri);
                }
            }
            catch (NullPointerException nullPointerException) {
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @FXML
    private void treeviewClicked(MouseEvent event) {
        TreeItem treeitem = (TreeItem)this.id_treeview.getSelectionModel().getSelectedItem();
        if (treeitem != null) {
            String address = (String)treeitem.getValue();
            this.id_webview.getEngine().load("http://" + address);
            TreeItem ti = (TreeItem)this.id_treeview.getSelectionModel().getSelectedItem();
            if (ti != null) {
                String url = (String)ti.getValue();
                ResultSet rs = null;
                PreparedStatement presm = null;
                Connection conn = DbUtils.getConnection();
                try {
                    String sql;
                    if (url.equals("+")) {
                        sql = "select * from PUBLIC.webfinderplus";
                        presm = conn.prepareStatement(sql);
                    } else if (ti.isLeaf()) {
                        sql = "select * from PUBLIC.webfinderplus where ADDRESS=?";
                        presm = conn.prepareStatement(sql);
                        presm.setString(1, url);
                    } else {
                        sql = "select * from PUBLIC.webfinderplus where ADDRESS like ?";
                        presm = conn.prepareStatement(sql);
                        String str = url + "%";
                        presm.setString(1, str);
                    }
                    rs = presm.executeQuery();
                    this.id_tableview.getItems().clear();
                    while (rs.next()) {
                        Row x = new Row(rs.getString(1), rs.getBoolean(2), rs.getBoolean(3), rs.getString(4), rs.getString(5), rs.getInt(6), rs.getLong(7), rs.getString(8), rs.getString(9));
                        this.id_tableview.getItems().add(x);
                        if (!ti.isLeaf()) continue;
                        if (rs.getBoolean(2)) {
                            this.id_webview.getEngine().load("https://" + rs.getString(1));
                            continue;
                        }
                        this.id_webview.getEngine().load("http://" + rs.getString(1));
                    }
                }
                catch (SQLException var19) {
                    var19.printStackTrace();
                }
                finally {
                    try {
                        if (rs != null) {
                            rs.close();
                        }
                        presm.close();
                        conn.close();
                    }
                    catch (SQLException var18) {
                        var18.printStackTrace();
                    }
                }
                this.id_tableview.refresh();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @FXML
    private void search(ActionEvent event) {
        String keyword = this.id_url.getText();
        ResultSet rs = null;
        PreparedStatement presm = null;
        Connection conn = DbUtils.getConnection();
        try {
            String sql = "select * from PUBLIC.webfinderplus where RESPONSE like ?";
            presm = conn.prepareStatement(sql);
            String str = "%" + keyword + "%";
            presm.setString(1, str);
            rs = presm.executeQuery();
            this.id_tableview.getItems().clear();
            while (rs.next()) {
                Row x = new Row(rs.getString(1), rs.getBoolean(2), rs.getBoolean(3), rs.getString(4), rs.getString(5), rs.getInt(6), rs.getLong(7), rs.getString(8), rs.getString(9));
                this.id_tableview.getItems().add(x);
            }
        }
        catch (SQLException var17) {
            var17.printStackTrace();
        }
        finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                presm.close();
                conn.close();
            }
            catch (SQLException var16) {
                var16.printStackTrace();
            }
        }
        this.id_tableview.refresh();
    }

    @FXML
    private void tableviewClicked(MouseEvent event) {
        Row row = (Row)this.id_tableview.getSelectionModel().getSelectedItem();
        if (row != null) {
            String banner = row.responseProperty().getValueSafe().replace("\\n", "\n");
            this.id_serverinfo.setText(banner);
            if (!banner.startsWith("HTTP")) {
                String address = row.addressProperty().getValue();
                this.id_url.setText("tcp://" + address);
                this.id_webview.getEngine().loadContent(banner);
            } else {
                Boolean isSSL = row.sslProperty().getValue();
                String address = row.addressProperty().getValue();
                String urlsuffix = this.id_urlsuffix.getText();
                String url = isSSL != false ? "https://" + address + "/" + urlsuffix : "http://" + address + "/" + urlsuffix;
                this.id_url.setText(url);
                this.id_webview.getEngine().load(url);
            }
        }
    }

    @FXML
    private void clear(ActionEvent event) {
        TreeItem ti = (TreeItem)this.id_treeview.getSelectionModel().getSelectedItem();
        if (ti != null && !ti.isLeaf()) {
            ti.getChildren().clear();
        }
    }

    @FXML
    private void expandALL(ActionEvent event) {
        this.treeItem.setExpanded(true);
        ObservableList<TreeItem<String>> childs = this.treeItem.getChildren();
        for (TreeItem<String> item : childs) {
            if (item.isLeaf()) continue;
            item.setExpanded(true);
        }
    }

    @FXML
    private void collapseALL(ActionEvent event) {
        this.treeItem.setExpanded(false);
        ObservableList<TreeItem<String>> childs = this.treeItem.getChildren();
        for (TreeItem<String> item : childs) {
            if (item.isLeaf()) continue;
            item.setExpanded(false);
        }
    }

    @FXML
    private void sendHp(ActionEvent event) {
        TreeItem ti = (TreeItem)this.id_treeview.getSelectionModel().getSelectedItem();
        if (ti != null && ti.isLeaf()) {
            String tiUrl = (String)ti.getValue();
            this.id_notepad.appendText(tiUrl + "\r\n");
        }
    }

    @FXML
    private void sendHhp(ActionEvent event) {
        TreeItem ti = (TreeItem)this.id_treeview.getSelectionModel().getSelectedItem();
        if (ti != null && ti.isLeaf()) {
            String tiUrl = (String)ti.getValue();
            this.id_notepad.appendText("http://" + tiUrl + "\r\n");
        }
    }

    @FXML
    private void sendH(ActionEvent event) {
        TreeItem ti = (TreeItem)this.id_treeview.getSelectionModel().getSelectedItem();
        if (ti != null && ti.isLeaf()) {
            String tiUrl = (String)ti.getValue();
            this.id_notepad.appendText(tiUrl.split(":")[0] + "\r\n");
        }
    }

    @FXML
    private void sendAllH(ActionEvent event) {
        ObservableList<TreeItem<String>> childs = this.treeItem.getChildren();
        for (TreeItem<String> item : childs) {
            if (item.isLeaf()) continue;
            this.id_notepad.appendText((String)item.getValue() + "\r\n");
        }
    }
    @FXML
    private void sendAllHhp(ActionEvent event) {
        ObservableList<TreeItem<String>> childs = this.treeItem.getChildren();
        Iterator<TreeItem<String>> var3 = childs.iterator();
        TreeItem<String> item;
        ObservableList<TreeItem<String>> childst;
        Iterator<TreeItem<String>> var6;
        TreeItem<String> itemt;
        String tiUrl;
        block0: while (true) {
            if (!var3.hasNext()) {
                return;
            }
            item = (TreeItem)var3.next();
            if (item.isLeaf()) continue;
            childst = item.getChildren();
            var6 = childst.iterator();
            while (true) {
                if (!var6.hasNext()) {
                    continue block0;
                }
                itemt = (TreeItem)var6.next();
                if (itemt == null) continue;
                tiUrl = (String)itemt.getValue();
                this.id_notepad.appendText("http://" + tiUrl + "\r\n");
            }
        }
    }
    @FXML
    private void sendAllHp(ActionEvent event) {
        ObservableList<TreeItem<String>> childs = this.treeItem.getChildren();
        Iterator<TreeItem<String>> var3 = childs.iterator();
        TreeItem<String> item;
        ObservableList<TreeItem<String>> childst;
        Iterator<TreeItem<String>> var6;
        TreeItem<String> itemt;
        String tiUrl;
        block0: while (true) {
            if (!var3.hasNext()) {
                return;
            }
            item = (TreeItem)var3.next();
            if (item.isLeaf()) continue;
            childst = item.getChildren();
            var6 = childst.iterator();
            while (true) {
                if (!var6.hasNext()) {
                    continue block0;
                }
                itemt = (TreeItem)var6.next();
                if (itemt == null) continue;
                tiUrl = (String)itemt.getValue();
                this.id_notepad.appendText(tiUrl + "\r\n");
            }
        }
    }

    @FXML
    private void cleartableview(ActionEvent event) {
        this.id_tableview.getItems().clear();
    }

    @FXML
    private void openbrowser(ActionEvent event) {
        if (Desktop.isDesktopSupported()) {
            Row row = (Row)this.id_tableview.getSelectionModel().getSelectedItem();
            if (row == null) {
                return;
            }
            BooleanProperty isssl = row.sslProperty();
            StringProperty address = row.addressProperty();
            String schema = isssl.getValue() != false ? "https://" : "http://";
            String urlsuffix = this.id_urlsuffix.getText();
            String url = schema + address.getValueSafe() + "/" + urlsuffix;
            try {
                URI uri = URI.create(url);
                Desktop dp = Desktop.getDesktop();
                if (dp.isSupported(Desktop.Action.BROWSE)) {
                    dp.browse(uri);
                }
            }
            catch (IllegalArgumentException var23) {
                try {
                    Class<URI> clazz = URI.class;
                    Field path = clazz.getDeclaredField("path");
                    Field schemeSpecificPart = clazz.getDeclaredField("schemeSpecificPart");
                    Field string = clazz.getDeclaredField("string");
                    path.setAccessible(true);
                    schemeSpecificPart.setAccessible(true);
                    string.setAccessible(true);
                    int i = url.indexOf("//");
                    String strSchemeSpecificPart = url.substring(i);
                    String s = strSchemeSpecificPart.substring(2);
                    int j = s.indexOf("/");
                    String strpath = s.substring(j);
                    String scheme = url.substring(0, i + 2);
                    String host = s.substring(0, j);
                    host = host.trim();
                    URI uri = URI.create(scheme + host);
                    path.set(uri, strpath);
                    schemeSpecificPart.set(uri, strSchemeSpecificPart);
                    string.set(uri, url);
                    Desktop dp = Desktop.getDesktop();
                    if (dp.isSupported(Desktop.Action.BROWSE)) {
                        dp.browse(uri);
                    }
                }
                catch (Exception exception) {}
            }
            catch (NullPointerException nullPointerException) {
            }
            catch (IOException iOException) {
                // empty catch block
            }
        }
    }

    @FXML
    private void exporttxt(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter[]{new FileChooser.ExtensionFilter("Text Files", new String[]{"*.txt"})});
        File selectedFile = fileChooser.showSaveDialog((Window)null);
        if (selectedFile != null) {
            FileWriter fw = null;
            try {
                fw = new FileWriter(selectedFile);
            }
            catch (IOException var12) {
                var12.printStackTrace();
            }
            BufferedWriter bw = new BufferedWriter(fw);
            ObservableList<Row> items = this.id_tableview.getItems();
            for (Row row : items) {
                try {
                    bw.write(row.addressProperty().getValueSafe() + "\t" + row.ShiroProperty().getValue() + "\t" + row.sslProperty().getValue() + "\t" + row.serverProperty().getValueSafe() + "\t" + row.titleProperty().getValueSafe() + "\t" + row.statuscodeProperty().getValue() + "\t" + row.contentLengthProperty().getValue() + "\t" + row.responseProperty().getValueSafe().replace("\n", "\\n").replace("\r", "\\r"));
                    bw.write("\r\n");
                }
                catch (IOException var11) {
                    var11.printStackTrace();
                }
            }
            try {
                bw.close();
                fw.close();
            }
            catch (IOException var10) {
                var10.printStackTrace();
            }
        }
    }

    @FXML
    private void sendhttp(ActionEvent event) {
        ObservableList<Row> items = this.id_tableview.getItems();
        StringBuilder sb = new StringBuilder();
        for (Row row : items) {
            if (!row.responseProperty().getValueSafe().startsWith("HTTP/1.") || row.sslProperty().getValue().booleanValue()) continue;
            sb.append("http://" + row.addressProperty().getValueSafe() + "\n");
        }
        this.id_notepad.appendText(sb.toString());
    }

    @FXML
    private void sendhttps(ActionEvent event) {
        ObservableList<Row> items = this.id_tableview.getItems();
        StringBuilder sb = new StringBuilder();
        for (Row row : items) {
            if (!row.responseProperty().getValueSafe().startsWith("HTTP/1") || !row.sslProperty().getValue().booleanValue()) continue;
            sb.append("https://" + row.addressProperty().getValueSafe() + "\n");
        }
        this.id_notepad.appendText(sb.toString());
    }

    @FXML
    private void sendalladdress(ActionEvent event) {
        ObservableList<Row> items = this.id_tableview.getItems();
        StringBuilder sb = new StringBuilder();
        for (Row row : items) {
            sb.append(row.addressProperty().getValueSafe() + "\n");
        }
        this.id_notepad.appendText(sb.toString());
    }

    @FXML
    private void sendselectedaddress(ActionEvent event) {
        ObservableList<Row> items = this.id_tableview.getSelectionModel().getSelectedItems();
        StringBuilder sb = new StringBuilder();
        for (Row row : items) {
            sb.append(row.addressProperty().getValueSafe() + "\n");
        }
        this.id_notepad.appendText(sb.toString());
    }

    @FXML
    private void sendtotelnet(ActionEvent event) {
        Row item = (Row)this.id_tableview.getSelectionModel().getSelectedItem();
        if (item != null) {
            String address = item.addressProperty().getValueSafe();
            String[] ipandport = address.split(":");
            try {
                String cmd = "cmd /k start cmd /k telnet " + ipandport[0] + " " + ipandport[1];
                Runtime.getRuntime().exec(cmd);
            }
            catch (IOException var6) {
                var6.printStackTrace();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @FXML
    private void cleardatabase(ActionEvent event) {
        Connection conn = DbUtils.getConnection();
        try {
            conn.createStatement().execute("delete from PUBLIC.webfinderplus");
        }
        catch (SQLException var12) {
            var12.printStackTrace();
        }
        finally {
            try {
                conn.close();
            }
            catch (SQLException var11) {
                var11.printStackTrace();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @FXML
    private void exportdata(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("export data");
        File file = fc.showSaveDialog((Window)null);
        if (file != null) {
            FileOutputStream fos = null;
            ObjectOutputStream oos = null;
            try {
                fos = new FileOutputStream(file);
                oos = new ObjectOutputStream(fos);
                ObservableList<Row> items = this.id_tableview.getItems();
                for (Row row : items) {
                    RowSerializable rrs = new RowSerializable();
                    rrs.setAddress(row.addressProperty().getValueSafe());
                    rrs.setShiro(row.ShiroProperty().getValue());
                    rrs.setSsl(row.sslProperty().getValue());
                    rrs.setServer(row.serverProperty().getValueSafe());
                    rrs.setTitle(row.titleProperty().getValueSafe());
                    rrs.setStatuscode(row.statuscodeProperty().getValue());
                    rrs.setContentLength(row.contentLengthProperty().getValue());
                    rrs.setResponse(row.responseProperty().getValueSafe());
                    rrs.setRealIp(row.realIpProperty().getValueSafe());
                    oos.writeObject(rrs);
                }
                oos.writeObject(null);
            }
            catch (Exception var18) {
                var18.printStackTrace();
            }
            finally {
                try {
                    if (oos != null) {
                        oos.close();
                    }
                    if (fos != null) {
                        fos.close();
                    }
                }
                catch (IOException var17) {
                    System.out.println("export exception!");
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @FXML
    private void importdata(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("import data");
        File file = fc.showOpenDialog((Window)null);
        if (file != null) {
            FileInputStream fis = null;
            ObjectInputStream ois = null;
            try {
                fis = new FileInputStream(file);
                ois = new ObjectInputStream(fis);
                ObservableList<Row> items = this.id_tableview.getItems();
                items.clear();
                Row rr = null;
                RowSerializable rrs = null;
                while ((rrs = (RowSerializable)ois.readObject()) != null) {
                    System.out.println(rrs);
                    rr = new Row(rrs.getAddress(), rrs.getShiro(), rrs.getSsl(), rrs.getServer(), rrs.getTitle(), rrs.getStatuscode(), rrs.getContentLength(), rrs.getResponse(), rrs.getRealIp());
                    items.add(rr);
                }
            }
            catch (Exception var17) {
                var17.printStackTrace();
            }
            finally {
                try {
                    if (ois != null) {
                        ois.close();
                    }
                    if (fis != null) {
                        fis.close();
                    }
                }
                catch (IOException var16) {
                    System.out.println("import exception");
                }
            }
        }
    }

    @FXML
    private void deleteitems(ActionEvent event) {
        ObservableList<Row> items = this.id_tableview.getSelectionModel().getSelectedItems();
        this.id_tableview.getItems().removeAll((Collection)items);
        this.id_tableview.refresh();
    }

    @FXML
    private void refresh(ActionEvent event) {
        this.id_tableview.refresh();
        this.id_treeview.refresh();
    }
}

