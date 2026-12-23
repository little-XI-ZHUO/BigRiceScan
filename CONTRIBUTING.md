# Contributing to BigRiceScan

Thanks for your interest in improving BigRiceScan.

## Development Setup

| Requirement | Version |
|:---|:---|
| JDK | 8 (must bundle JavaFX — Oracle JDK or GraalJDK 8) |
| Python | 3.6+ (build script only, no third-party packages) |
| OS | Windows / Linux / macOS |

Verify your environment:

```bash
javac -version    # expect 1.8.0_x
python --version  # expect 3.x
```

## Build

```bash
python -I tools/build.py
```

The script compiles every Java source under `src/main/java`, packages them with the bundled runtime libraries, and assembles a ready-to-run `dist/` folder. It fails if any bundled library entry is modified or missing.

Optional flags:

- `--base <path>` — use an alternative base JAR
- `--skip-dist` — build the JAR without assembling the launcher folder

## Project Layout

```
src/main/java/
├── com/bigricescan/     application code
│   ├── Launch.java      JAR entry point
│   ├── WebApp.java      JavaFX bootstrap, icons, window
│   ├── Boot.java        risk column, toolbar, status bar, CSV export
│   ├── WebAudit.java    per-target audit pipeline
│   ├── Rules.java       signatures, login paths, dictionaries
│   ├── Form.java        login form parsing (jsoup)
│   ├── Http.java        HTTP client (Apache HttpClient 4.5)
│   ├── Progress.java    status bar progress
│   └── model/           RiskItem, RiskInfo, Severity
└── com/webfinder/       port scanner core
```

## Code Style

- Java 8 syntax only — no `var`, no records, no text blocks.
- No new runtime dependencies. Everything must compile against the bundled libraries.
- Keep the audit pipeline read-only: no file writes, no command execution, no exploitation.
- Stop immediately on lockout signals. Never weaken this guard.

## Submitting Changes

1. Fork the repository and create a feature branch.
2. Make your changes with a clear commit message.
3. Run `python -I tools/build.py` and confirm it succeeds.
4. Open a pull request describing what changed and why.

## Reporting Issues

Include the version, OS, target type, and the relevant log lines. Do not include credentials, target IPs, or response bodies containing sensitive data.

## License

By contributing, you agree that your contributions will be licensed under the MIT License.