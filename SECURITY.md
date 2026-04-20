# Security Policy

## Supported Versions

| Version | Supported |
|---------|-----------|
| 1.x     | Yes       |

## Scope

`jruntime-inspector` is a **runtime instrumentation library** that runs entirely within your JVM process. It does not open network connections, read external configuration, or access the file system except when you explicitly call `MetricReport.writeToFile()`.

### Potential Security Concerns

- **Path traversal via `writeToFile()`**: The path passed to `MetricReport.writeToFile(String path)` is used directly to write a file. Applications are responsible for validating or sanitising user-controlled paths before passing them to this method.
- **Sensitive data in metric names or tags**: Metric names and tags are written to the report as-is. Avoid including secrets, PII, or other sensitive information in names or tag values.
- **Dependency vulnerabilities**: The core library has zero runtime dependencies (JDK only), minimising the attack surface.

## Reporting a Vulnerability

**Do not open a public GitHub issue for security vulnerabilities.**

Please report security issues via one of the following channels:

1. **GitHub Security Advisories**: [Report a vulnerability](https://github.com/aocdev/jruntime-inspector/security/advisories/new)
2. **Email**: Contact the maintainer through the GitHub profile at [https://github.com/aocdev](https://github.com/aocdev)

When reporting, please include:

- A clear description of the vulnerability
- Steps to reproduce
- Potential impact assessment
- A suggested fix (if available)

## Response Timeline

| Action | Target |
|--------|--------|
| Acknowledgement | 48 hours |
| Resolution plan | 7 days |
| Patch release | As soon as possible |

## Disclosure Policy

Once a fix is available, we will:
1. Release a patch version
2. Publish a GitHub Security Advisory
3. Credit the reporter (unless they prefer to remain anonymous)
