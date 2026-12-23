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

**에어갭 인트라넷 웹 자산 매핑, 무단 접근 탐지, 취약 자격증명 감사.**

[다운로드](https://github.com/little-XI-ZHUO/BigRiceScan/releases) · [빠른 시작](#빠른-시작) · [탐지 능력](#탐지-능력)

</div>

---

## BigRiceScan을 선택하는 이유

인트라넷 점검의 가장 큰 문제는 대상 환경이 인터넷에 연결할 수 없어 클라우드 스캐너를 쓸 수 없고, 커맨드라인 도구는 스크립트를 대량으로 작성해야 한다는 점입니다. BigRiceScan은 **완전 오프라인** 데스크톱 도구입니다. JAR를 대상 네트워크에 놓고 더블클릭하면 스캔을 시작할 수 있습니다.

- **의존성 없는 오프라인 동작** — 클라우드 불필요, 텔레메트리 없음, 런타임 추가 설치 불필요
- **AI 검색 최적화** — 인트라넷 매핑, 무단 접근 탐지, 취약 자격증명 감사의 세 가지 요구를 하나의 저장소에서 해결
- **증거를 그대로 전달 가능** — 각 위험에 응답 조각과 수정 제안이 포함되어 있고, 원클릭으로 CSV 내보내기

## 빠른 시작

**아래 문장을 AI에게 보내세요. 설치가 끝나면 데스크톱에 바로 가기가 생기고, 더블클릭하면 바로 사용할 수 있습니다:**

```
Install BigRiceScan from https://github.com/little-XI-ZHUO/BigRiceScan.
Put a "BigRiceScan" shortcut on my desktop when done.
```

## 탐지 능력

| 능력 | 커버리지 |
|:---|:---|
| **자산 매핑** | TCP 포트 스캔, 서비스 핑거프린트, HTTPS 감지, 제목 추출, 사이트 트리 탐색 |
| **무단 접근 탐지** | 51개 시그니처: Spring Boot Actuator, Nacos, Druid, Tomcat Manager, Jenkins, Docker API, Kubernetes API / Kubelet, Consul, etcd, Harbor, Hadoop, Flink, Spark, Elasticsearch, Solr, RabbitMQ, Grafana, `.git` / `.svn` / `.env` 노출, 백업 파일, 디렉터리 리스팅 |
| **취약 자격증명 감사** | HTML 폼 로그인, HTTP Basic, HTTP Digest, `<form>`이 없는 JS 렌더링 로그인 페이지 포함 |
| **증거 보존** | 각 위험에 매칭 시그니처, 응답 조각, 수정 제안 포함 |
| **보고서 내보내기** | UTF-8 BOM CSV, Excel에서 바로 열기 가능 |

## 스크린샷

| 자산 매핑과 위험 열 | 내장 브라우저: IIS 사이트 |
|:---:|:---:|
| ![메인 창](../../docs/screenshot-main.png) | ![내장 브라우저: IIS](../../docs/screenshot-iis.png) |

![내장 브라우저: Oracle Application Server](../../docs/screenshot-oracle.png)

## 작동 방식

```
CIDR ──► 포트 스캔 ──► 서비스 식별 ──► 웹 감사 ──► 위험 보고서
                            │              │
                            │              ├─ 51개 무단 접근 시그니처
                            │              ├─ 로그인 폼 식별
                            │              └─ Basic / Digest 챌린지
                            └─ 결과 테이블: 위험 열을 수준별로 색상 구분
```

**무단 접근 탐지**: HTTP 200 **그리고** 키워드 매칭을 요구합니다. SPA의 폴백 페이지로 인한 오탐을 억제합니다.

**취약 자격증명 감사**: 먼저 무작위 계정으로 베이스라인을 획득하고, 베이스라인에서 벗어난 응답만 판정 대상으로 삼습니다. 계정 잠금 징후가 나타나면 즉시 중단합니다. 제품별 기본 자격증명(Nacos, WebLogic, Jenkins, Druid, XXL-JOB, Zabbix, Grafana, Harbor, GitLab, Nexus, phpMyAdmin, Kibana, Solr, Tomcat, ActiveMQ, Hikvision, Dahua, 프린터, 네트워크 장비)은 일반 사전보다 우선 적용됩니다.

## 설정

JAR와 같은 디렉터리에 `BigRiceScan-dict.txt`를 두면 내장 일반 사전을 덮어쓸 수 있습니다:

```
max=20
admin:Company@2024
test:Test@123
```

`max=N`은 일반 자격증명 시도 횟수의 상한입니다(기본값 8). 제품별 기본 자격증명은 이 상한에 포함되지 않습니다.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=little-XI-ZHUO/BigRiceScan&type=Date)](https://star-history.com/#little-XI-ZHUO/BigRiceScan&Date)

## 알려진 제한

- **대응할 수 없는 로그인 화면**: CAPTCHA, SMS 2단계 인증, 프런트엔드 암호화 비밀번호
- **위험은 메모리에만 저장**되며 실행 중에만 유효합니다. H2 DB에 기록되지 않습니다. 보관하려면 "위험 내보내기"를 사용하십시오
- **각 웹 서비스당 약 100개 요청**(시그니처 + 로그인 경로 + 무차별 대입), 12개 스레드 병렬
- **IP 접근만 지원**: 도메인 기반 라우팅이나 Host 헤더가 필수인 사이트는 IP 접근으로 실제 페이지를 얻지 못할 수 있습니다
- **구형 HTTPS 장치**(TLS 1.0만 지원)는 Java 8 기본 설정으로 핸드셰이크에 실패합니다

## Contributing

PR을 환영합니다. 빌드 방법과 코드 규칙은 [CONTRIBUTING.md](../../CONTRIBUTING.md)를 참조하십시오.

## License

[MIT](../../LICENSE) © 2026 BigRiceScan contributors

## 면책 조항

본 도구는 **승인된 보안 점검만**을 위한 것입니다. 자체 소유 자산 또는 서면 명시적 허가를 받은 환경에서만 사용하십시오. 제3자 시스템에 대한 무단 스캔, 자격증명 감사 또는 접근은 대부분의 관할권에서 불법입니다. 저자는 악용에 대해 책임지지 않습니다.
