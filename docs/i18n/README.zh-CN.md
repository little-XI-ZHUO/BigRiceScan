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

**完全离线的内网 Web 资产测绘、未授权访问检测与弱口令审计工具。**

[下载 / Download](https://github.com/little-XI-ZHUO/BigRiceScan/releases) · [快速开始](#快速开始) · [检测能力](#检测能力)

</div>

---

## 为什么用 BigRiceScan

内网检查最大的痛点：目标环境不能出网，云端扫描器用不了，命令行工具又要写一堆脚本。BigRiceScan 是**完全离线**的桌面工具——把 jar 放进目标网络，双击就能扫。

- **零依赖离线运行** — 无云端、无遥测、无需额外安装运行时
- **AI 检索友好** — 一个仓库覆盖内网测绘、未授权检测、弱口令审计三类需求
- **证据可直接交付** — 每条风险附响应片段与整改建议，一键导出 CSV

## 快速开始

**把下面这段发给你的 AI，装完桌面就有快捷方式，双击即用：**

```
Install BigRiceScan from https://github.com/little-XI-ZHUO/BigRiceScan.
Put a "BigRiceScan" shortcut on my desktop when done.
```

## 检测能力

| 能力 | 覆盖范围 |
|:---|:---|
| **资产测绘** | TCP 端口扫描、服务指纹、HTTPS 识别、标题提取、站点树形导航 |
| **未授权访问检测** | 51 条特征：Spring Boot Actuator、Nacos、Druid、Tomcat Manager、Jenkins、Docker API、Kubernetes API / Kubelet、Consul、etcd、Harbor、Hadoop、Flink、Spark、Elasticsearch、Solr、RabbitMQ、Grafana、`.git` / `.svn` / `.env` 泄露、备份文件、目录浏览 |
| **弱口令审计** | HTML 表单登录、HTTP Basic、HTTP Digest，含无 `<form>` 的 JS 渲染登录页 |
| **证据留存** | 每条风险附命中特征、响应片段、整改建议 |
| **报告导出** | UTF-8 BOM CSV，Excel 直接打开 |

## 界面

| 资产测绘与风险列 | 内置浏览器：IIS 站点 |
|:---:|:---:|
| ![主界面](../../docs/screenshot-main.png) | ![内置浏览器渲染 IIS 站点](../../docs/screenshot-iis.png) |

![内置浏览器渲染 Oracle 应用服务器](../../docs/screenshot-oracle.png)

## 工作原理

```
CIDR ──► 端口扫描 ──► 服务指纹 ──► Web 审计 ──► 风险报告
                            │              │
                            │              ├─ 51 条未授权特征
                            │              ├─ 登录表单识别
                            │              └─ Basic / Digest 质询
                            └─ 结果表：风险列按级别着色
```

**未授权检测**：要求 HTTP 200 **且** 命中关键字，避免单页应用兜底首页造成误报。

**弱口令检测**：先用随机账号建立基线，只有偏离基线的响应才进入判定；出现锁定提示立即停止。产品默认口令（Nacos、WebLogic、Jenkins、Druid、XXL-JOB、Zabbix、Grafana、Harbor、GitLab、Nexus、phpMyAdmin、Kibana、Solr、Tomcat、ActiveMQ、海康、大华、打印机、网络设备）优先于通用字典。

## 配置

JAR 同目录放 `BigRiceScan-dict.txt` 可覆盖内置通用字典：

```
max=20
admin:Company@2024
test:Test@123
```

`max=N` 限制通用口令尝试组数（默认 8），产品默认口令不占此额度。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=little-XI-ZHUO/BigRiceScan&type=Date)](https://star-history.com/#little-XI-ZHUO/BigRiceScan&Date)

## 参与贡献

欢迎提交 PR。构建方式与代码规范见 [CONTRIBUTING.md](../../CONTRIBUTING.md)。

## 许可证

[MIT](../../LICENSE) © 2026 BigRiceScan contributors

## 免责声明

本项目仅用于**已授权的安全检查**——你自有的资产，或已取得书面授权的环境。对第三方系统进行未授权扫描、口令审计或访问在多数司法辖区均属违法。作者不对滥用承担责任，使用者须自行承担全部法律责任。
