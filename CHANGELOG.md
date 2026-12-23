# Changelog

All notable changes to this project are documented in this file. The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2026-11-27

### Added

- Port scanning and service fingerprinting for intranet web assets.
- Unauthorized-access detection with 51 signatures covering Spring Boot Actuator, Nacos, Druid, Tomcat Manager, Jenkins, Docker API, Kubernetes, Consul, etcd, Harbor, Hadoop, Flink, Spark, Elasticsearch, Solr, RabbitMQ, Grafana, and source-control or backup file exposure.
- Weak-credential auditing for HTML form login, HTTP Basic, and HTTP Digest, including JS-rendered login pages without a `<form>` element.
- Product-specific default credential lists for Nacos, WebLogic, Jenkins, Druid, XXL-JOB, Zabbix, Grafana, Harbor, GitLab, Nexus, phpMyAdmin, Kibana, Solr, Tomcat, ActiveMQ, Hikvision, Dahua, printers, and network equipment.
- Risk column with severity colouring, per-row evidence in the response panel, and CSV export.
- Status bar progress with scan and audit phase tracking.
- Built-in browser for rendering login pages.
- External dictionary override via `BigRiceScan-dict.txt`.

[1.0.0]: https://github.com/little-XI-ZHUO/BigRiceScan/releases/tag/v1.0.0