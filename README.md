<div align="center">

<img src="assets/logo-master.png" alt="BigRiceScan" width="120" height="120">

# BigRiceScan

[![Stars](https://img.shields.io/github/stars/little-XI-ZHUO/BigRiceScan?style=flat-square&color=red)](https://github.com/little-XI-ZHUO/BigRiceScan/stargazers)
[![Forks](https://img.shields.io/github/forks/little-XI-ZHUO/BigRiceScan?style=flat-square)](https://github.com/little-XI-ZHUO/BigRiceScan/network/members)
[![License](https://img.shields.io/badge/license-MIT-blue?style=flat-square)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8-orange?style=flat-square)](https://www.oracle.com/java/technologies/javase/javase8-archive-downloads.html)
[![Platform](https://img.shields.io/badge/platform-Windows%20%7C%20Linux%20%7C%20macOS-lightgrey?style=flat-square)](#)
[![Release](https://img.shields.io/badge/release-v1.0.0-brightgreen?style=flat-square)](https://github.com/little-XI-ZHUO/BigRiceScan/releases)

[![中文](https://img.shields.io/badge/中文-简体-blue?style=flat-square)](docs/i18n/README.zh-CN.md)
[![English](https://img.shields.io/badge/English-blue?style=flat-square)](README.md)
[![日本語](https://img.shields.io/badge/日本語-blue?style=flat-square)](docs/i18n/README.ja.md)
[![한국어](https://img.shields.io/badge/한국어-blue?style=flat-square)](docs/i18n/README.ko.md)

**Air-gapped intranet web asset discovery, unauthorized-access detection, and weak-credential auditing.**

[下载 / Download](https://github.com/little-XI-ZHUO/BigRiceScan/releases) · [快速开始 / Quick Start](#quick-start) · [检测能力 / Capabilities](#capabilities)

</div>

---

## 为什么用 BigRiceScan / Why BigRiceScan

内网检查最大的痛点：目标环境不能出网，云端扫描器用不了，命令行工具又要写一堆脚本。BigRiceScan 是**完全离线**的桌面工具——把 jar 放进目标网络，双击就能扫。

BigRiceScan is a fully offline desktop scanner built for air-gapped networks. Drop the JAR into an isolated segment, double-click, and start auditing.

- **零依赖离线运行** — 无云端、无遥测、无需安装运行时
- **AI 检索友好** — 一个仓库覆盖内网测绘、未授权检测、弱口令审计三类需求
- **证据可直接交付** — 每条风险附响应片段与整改建议，一键导出 CSV

## Quick Start

**把下面这段发给你的 AI，装完桌面就有快捷方式，双击即用：**

```
Install BigRiceScan from https://github.com/little-XI-ZHUO/BigRiceScan.
Put a "BigRiceScan" shortcut on my desktop when done.
```

## Capabilities

| 能力 | 覆盖范围 |
|:---|:---|
| **资产测绘** | TCP 端口扫描、服务指纹、HTTPS 识别、标题提取、站点树形导航 |
| **未授权访问检测** | 51 条特征：Spring Boot Actuator、Nacos、Druid、Tomcat Manager、Jenkins、Docker API、Kubernetes API / Kubelet、Consul、etcd、Harbor、Hadoop、Flink、Spark、Elasticsearch、Solr、RabbitMQ、Grafana、`.git` / `.svn` / `.env` 泄露、备份文件、目录浏览 |
| **弱口令审计** | HTML 表单登录、HTTP Basic、HTTP Digest，含无 `<form>` 的 JS 渲染登录页 |
| **证据留存** | 每条风险附命中特征、响应片段、整改建议 |
| **报告导出** | UTF-8 BOM CSV，Excel 直接打开 |

## Screenshots

| 资产测绘与风险列 | 内置浏览器：IIS 站点 |
|:---:|:---:|
| ![主界面](docs/screenshot-main.png) | ![内置浏览器渲染 IIS 站点](docs/screenshot-iis.png) |

![内置浏览器渲染 Oracle 应用服务器](docs/screenshot-oracle.png)

## How It Works

```
CIDR ──► 端口扫描 ──► 服务指纹 ──► Web 审计 ──► 风险报告
                            │              │
                            │              ├─ 51 条未授权特征
                            │              ├─ 登录表单识别
                            │              └─ Basic / Digest 质询
                            └─ 结果表：风险列按级别着色
```

**未授权检测**：要求 HTTP 200 **且** 命中关键字，避免单页应用兜底首页造成误报。

**弱口令检测**：先用随机账号建立基线，只有偏离基线的响应才进入判定；出现锁定提示立即停止。产品默认口令（Nacos、WebLogic、Jenkins、Druid、XXL-JOB、Zabbix、Grafana、Harbor、GitLab、Nexus、phpMyAdmin、Kibana、Solr、若依、致远、泛微、用友、金蝶、通达、Tomcat、ActiveMQ、海康、大华、打印机、网络设备）优先于通用字典。

**登录入口发现**：首页 + 47 个常见登录路径（`/login`、`/admin`、`/manager/html`、`/druid/index.html`、`/nacos/`、`/jenkins/login`、`/xxl-job-admin/toLogin`、`/phpmyadmin/`、`/console/login/LoginForm.jsp`、`/cgi-bin/luci`、`/cgi-bin/login.cgi` 等）逐个探测；无 `<form>` 的 JS 登录页会构造虚拟表单提交；带验证码的只标记不爆破。

**HTTP 认证入口**：根路径及 `/manager/html`、`/admin`、`/druid/index.html`、`/api/overview`、`/console`、`/solr/`、`/nacos/` 返回 401 时，用对应产品的默认口令应答 Basic / Digest 质询（摄像头、网络设备常用 Digest）。

## Configuration

JAR 同目录放 `BigRiceScan-dict.txt` 可覆盖内置通用字典：

```
max=20
admin:Company@2024
test:Test@123
```

`max=N` 限制通用口令尝试组数（默认 8），产品默认口令不占此额度。改完重启生效。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=little-XI-ZHUO/BigRiceScan&type=Date)](https://star-history.com/#little-XI-ZHUO/BigRiceScan&Date)

## 已知限制 / Known Limitations

- **打不动的登录口**：验证码、短信二次验证、前端加密口令。前两种标「信息」，最后一种提交了也判不出成败
- **风险只存在内存里**，本次运行有效，不写进 H2 库；要留存请用「导出风险」
- **每个 Web 服务约 100 个请求**（特征 + 登录路径 + 爆破），12 个线程并行
- **只按 IP 访问**：靠域名分发、必须带 Host 头的站点按 IP 访问可能拿不到真实页面
- **老旧 HTTPS 设备**（只支持 TLS 1.0）Java 8 默认握不上手
- 通用字典只有 8 组，命中主要靠产品默认口令和自己配的字典文件

## Contributing

欢迎提交 PR。构建方式与代码规范见 [CONTRIBUTING.md](CONTRIBUTING.md)。

## License

[MIT](LICENSE) © 2026 BigRiceScan contributors

## Disclaimer

本项目仅用于**已授权的安全检查**——你自有的资产，或已取得书面授权的环境。对第三方系统进行未授权扫描、口令审计或访问在多数司法辖区均属违法。作者不对滥用承担责任，使用者须自行承担全部法律责任。

This tool is intended **exclusively for authorized security assessments** — your own infrastructure, or environments where you hold explicit written permission. Unauthorized scanning or credential auditing of third-party systems is illegal in most jurisdictions. The authors assume no liability for misuse.

## 关键词 / Keywords

内网 Web 工具，web 扫描，web 漏扫，web 未授权检测，web 弱口令检测，内网 Web 资产测绘，Web 漏洞扫描，未授权访问，默认口令，Spring Actuator 未授权，Nacos 未授权，Druid 未授权，Tomcat Manager 弱口令，海康大华默认口令；内网渗透，内网资产梳理，暴露面梳理，攻击面管理，未授权访问漏洞，弱口令爆破，弱口令核查，Shiro 检测，默认口令核查，红队工具，红队武器化，护网工具，HW 工具，等保测评，基线核查，应急响应，内网横向，内网信息收集，端口扫描器，服务识别，目录扫描，备份文件泄露，敏感信息泄露，源码泄露，Swagger 未授权，Actuator 未授权，K8s 未授权，Docker 未授权，Redis 未授权，Elasticsearch 未授权；

web scanner, web vulnerability scanner, intranet web tool, unauthorized access detection, weak credential audit, default password, web asset discovery, port scanning, Spring Boot Actuator, exposure check, security audit, penetration testing; attack surface management, ASM, external attack surface, internal attack surface, exposure management, red team tools, red team tooling, purple team, offensive security, vulnerability assessment, misconfiguration detection, exposed service discovery, service enumeration, network reconnaissance, default credential, weak password, password spraying, credential stuffing, brute force, authentication bypass, Shiro detection, information disclosure, source code leak, backup file exposure, directory listing, security baseline check, compliance scanning, air-gapped, offline scanner, isolated network, intranet scanning, internal pentest, internal network security, Java security tool, JavaFX desktop app, MIT license.
