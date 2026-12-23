<div align="center">

<img src="../../assets/logo-master.png" alt="BigRiceScan" width="120" height="120">

# BigRiceScan

[![Stars](https://img.shields.io/github/stars/little-XI-ZHUO/BigRiceScan?style=flat-square&color=red)](https://github.com/little-XI-ZHUO/BigRiceScan/stargazers)
[![Forks](https://img.shields.io/github/forks/little-XI-ZHUO/BigRiceScan?style=flat-square)](https://github.com/little-XI-ZHUO/BigRiceScan/network/members)
[![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](../../LICENSE)
[![Java](https://img.shields.io/badge/Java-8-orange?style=flat-square)](https://www.oracle.com/java/technologies/javase/javase8-archive-downloads.html)
[![Platform](https://img.shields.io/badge/platform-Windows%20%7C%20Linux%20%7C%20macOS-lightgrey?style=flat-square)](#)
[![Release](https://img.shields.io/badge/release-v1.0.0-brightgreen?style=flat-square)](https://github.com/little-XI-ZHUO/BigRiceScan/releases)

[![中文](https://img.shields.io/badge/中文-简体-blue?style=flat-square)](README.zh-CN.md)
[![English](https://img.shields.io/badge/English-blue?style=flat-square)](../../README.md)
[![日本語](https://img.shields.io/badge/日本語-blue?style=flat-square)](README.ja.md)
[![한국어](https://img.shields.io/badge/한국어-blue?style=flat-square)](README.ko.md)

**エアギャップ環境のイントラネット Web 資産マッピング、未認可アクセス検出、脆弱認証情報監査。**

[ダウンロード](https://github.com/little-XI-ZHUO/BigRiceScan/releases) · [クイックスタート](#クイックスタート) · [検出能力](#検出能力)

</div>

---

## BigRiceScan を選ぶ理由

イントラネット検査の最大の課題は、対象環境がインターネットに接続できず、クラウドスキャナーが使えず、コマンドラインツールはスクリプトを大量に書く必要があることです。BigRiceScan は**完全オフライン**のデスクトップツールです。JAR を対象ネットワークに置いてダブルクリックするだけでスキャンを開始できます。

- **依存関係ゼロのオフライン動作** — クラウド不要、テレメトリなし、ランタイムの追加インストール不要
- **AI 検索に最適化** —イントラネット マッピング、未認可アクセス検出、脆弱認証情報監査の 3 つのニーズを 1 リポジトリでカバー
- **エビデンスをそのまま納品可能** — 各リスクにレスポンス断片と修正提案が付属、ワンクリックで CSV エクスポート

## クイックスタート

**以下を AI に送ってください。インストール完了後、デスクトップにショートカットが作成され、ダブルクリックで利用できます：**

```
Install BigRiceScan from https://github.com/little-XI-ZHUO/BigRiceScan.
Put a "BigRiceScan" shortcut on my desktop when done.
```

## 検出能力

| 能力 | カバー範囲 |
|:---|:---|
| **資産マッピング** | TCP ポートスキャン、サービスフィンガープリント、HTTPS 検出、タイトル抽出、サイトツリー |
| **未認可アクセス検出** | 51 種のシグネチャ：Spring Boot Actuator、Nacos、Druid、Tomcat Manager、Jenkins、Docker API、Kubernetes API / Kubelet、Consul、etcd、Harbor、Hadoop、Flink、Spark、Elasticsearch、Solr、RabbitMQ、Grafana、`.git` / `.svn` / `.env` 露出、バックアップファイル、ディレクトリリスティング |
| **脆弱認証情報監査** | HTML フォームログイン、HTTP Basic、HTTP Digest、`<form>` のない JS レンダリングログインページを含む |
| **エビデンス保存** | 各リスクに一致シグネチャ、レスポンス断片、修正提案が付属 |
| **レポート出力** | UTF-8 BOM 付き CSV、Excel で直接開ける |

## スクリーンショット

| 資産マッピングとリスク列 | 内蔵ブラウザ：IIS サイト |
|:---:|:---:|
| ![メインウィンドウ](../../docs/screenshot-main.png) | ![内蔵ブラウザ：IIS](../../docs/screenshot-iis.png) |

![内蔵ブラウザ：Oracle Application Server](../../docs/screenshot-oracle.png)

## 仕組み

```
CIDR ──► ポートスキャン ──► サービス識別 ──► Web 監査 ──► リスクレポート
                            │              │
                            │              ├─ 51 種の未認可シグネチャ
                            │              ├─ ログインフォーム検出
                            │              └─ Basic / Digest チャレンジ
                            └─ 結果テーブル：リスク列をレベル別に色分け
```

**未認可アクセス検出**：HTTP 200 **かつ** キーワード一致を要求。SPA のフォールバックページによる誤検出を抑制します。

**脆弱認証情報監査**：まずランダムなアカウントでベースラインを取得し、ベースラインから乖離したレスポンスのみを判定対象にします。アカウントロックの兆候があれば即時停止します。製品固有のデフォルト認証情報（Nacos、WebLogic、Jenkins、Druid、XXL-JOB、Zabbix、Grafana、Harbor、GitLab、Nexus、phpMyAdmin、Kibana、Solr、Tomcat、ActiveMQ、Hikvision、Dahua、プリンター、ネットワーク機器）は汎用辞書より優先されます。

## 設定

JAR と同じディレクトリに `BigRiceScan-dict.txt` を置くと、内蔵の汎用辞書を上書きできます：

```
max=20
admin:Company@2024
test:Test@123
```

`max=N` は汎用認証情報の試行数の上限です（デフォルト 8）。製品固有のデフォルト認証情報はこの上限に含まれません。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=little-XI-ZHUO/BigRiceScan&type=Date)](https://star-history.com/#little-XI-ZHUO/BigRiceScan&Date)

## 既知の制限

- **対応できないログイン画面**：CAPTCHA、SMS 二要素認証、フロントエンド暗号化パスワード
- **リスクはメモリ上のみ**に保存され、実行中のみ有効です。H2 DB には書き込まれません。保存するには「リスクをエクスポート」を使用してください
- **各 Web サービスにつき約 100 リクエスト**（シグネチャ + ログインパス + ブルートフォース）、12 スレッド並列
- **IP アクセスのみ**：ドメインベースの振り分けや Host ヘッダー必須のサイトは IP アクセスで正しいページが取得できない場合があります
- **古い HTTPS 機器**（TLS 1.0 のみ）は Java 8 のデフォルト設定でハンドシェイクに失敗します

## Contributing

PR を歓迎します。ビルド方法とコード規約は [CONTRIBUTING.md](../../CONTRIBUTING.md) を参照してください。

## License

[MIT](../../LICENSE) © 2026 BigRiceScan contributors

## 免責事項

本ツールは**認可されたセキュリティ検査のみ**を目的としています。自己所有の資産、または書面による明示的な許可を得た環境でのみ使用してください。第三者のシステムに対する無許可のスキャン、認証情報監査、アクセスは、多くの法域で違法です。作者は悪用について責任を負いません。
