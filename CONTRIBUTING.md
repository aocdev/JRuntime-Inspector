# Contributing to jruntime-inspector

Thank you for your interest in contributing! This document covers everything you need to get started.

## Code of Conduct

By participating in this project you agree to abide by our [Code of Conduct](CODE_OF_CONDUCT.md).

---

## How to Contribute

### Reporting Bugs

Before opening a bug report, please search existing [issues](https://github.com/aocdev/jruntime-inspector/issues) to avoid duplicates.

When filing a bug, include:

- **jruntime-inspector version**
- **Java version** (`java -version`)
- **Framework / runtime** (Spring Boot, Quarkus, plain Java, etc.)
- **Minimal reproduction** (code snippet or unit test)
- **Expected behaviour** vs **actual behaviour**
- **Full stack trace** (if applicable)

### Suggesting Features

Feature requests are tracked in [GitHub Discussions](https://github.com/aocdev/jruntime-inspector/discussions). Open a discussion describing:

- The use case you are trying to solve
- Your proposed API / output format
- Alternatives you have considered

### Submitting Code

1. Fork the repository
2. Create a feature branch (see [Branching Strategy](#branching-strategy))
3. Implement your changes with tests
4. Open a Pull Request against `main`

---

## Development Setup

### Prerequisites

| Tool | Version |
|------|---------|
| Java | 21+     |
| Maven | 3.8+   |
| Git  | any     |

### Building the Project

```bash
# Clone your fork
git clone https://github.com/<your-user>/jruntime-inspector.git
cd jruntime-inspector

# Build all modules
mvn verify

# Run the example demo
mvn install
mvn -pl metrics-example exec:java
```

### Running Tests

```bash
# All tests
mvn test

# Single module
mvn test -pl metrics-core

# Single test class
mvn test -pl metrics-core -Dtest=MetricsTest
```

### Project Structure

```
jruntime-inspector/
├── metrics-core/       # Library — zero external dependencies
│   └── src/
│       ├── main/java/org/aocdev/
│       │   ├── Metrics.java          # Public API
│       │   ├── MetricNode.java       # Execution tree node
│       │   ├── MetricContext.java    # ThreadLocal state
│       │   ├── MetricScope.java      # AutoCloseable handle
│       │   ├── MetricsConfig.java    # Configuration builder
│       │   ├── MetricReport.java     # Report output
│       │   └── reporter/
│       │       ├── MetricsReporter.java   # Reporter interface
│       │       └── MarkdownReporter.java  # Markdown implementation
│       └── test/java/org/aocdev/
│           ├── MetricNodeTest.java
│           ├── MetricsTest.java
│           └── MarkdownReporterTest.java
└── metrics-example/    # Demo application (not published)
```

---

## Branching Strategy

This project follows [GitHub Flow](https://docs.github.com/en/get-started/quickstart/github-flow).

| Branch prefix | Purpose |
|---------------|---------|
| `feature/<name>` | New features |
| `fix/<name>`     | Bug fixes |
| `docs/<name>`    | Documentation changes |
| `refactor/<name>` | Refactoring (no behaviour change) |
| `test/<name>`    | Test improvements |

---

## Commit Convention

This project follows [Conventional Commits v1.0.0](https://www.conventionalcommits.org/).

```
<type>(<scope>): <short description>

[optional body]

[optional footer]
```

### Types

| Type | Description |
|------|-------------|
| `feat` | New feature |
| `fix` | Bug fix |
| `docs` | Documentation only |
| `test` | Adding or updating tests |
| `refactor` | Code change with no feature or fix |
| `perf` | Performance improvement |
| `chore` | Build or tooling changes |

### Scopes

| Scope | Description |
|-------|-------------|
| `core` | `metrics-core` module |
| `example` | `metrics-example` module |
| `reporter` | Reporting subsystem |
| `api` | Public `Metrics` API |
| `config` | `MetricsConfig` |
| `ci` | GitHub Actions workflows |

### Examples

```
feat(api): add Supplier overload to Metrics.measure()
fix(reporter): skip nodes below threshold in hotspot list
docs(core): improve Javadoc on MetricScope
test(core): add concurrency test for ThreadLocal isolation
```

---

## Versioning

This project follows [Semantic Versioning 2.0.0](https://semver.org/).

| Change | Version bump |
|--------|-------------|
| Breaking API change | MAJOR |
| New backwards-compatible feature | MINOR |
| Bug fix | PATCH |

---

## Pull Request Process

### PR Checklist

- [ ] Code compiles with `mvn verify`
- [ ] All existing tests pass
- [ ] New behaviour is covered by tests
- [ ] Javadoc updated for any new public API
- [ ] Commit messages follow Conventional Commits
- [ ] No external dependencies added to `metrics-core`

### Review Criteria

- **Correctness**: behaviour matches specification and tests
- **Thread safety**: any shared state uses ThreadLocal or is immutable
- **Zero dependencies**: `metrics-core` must compile with JDK only
- **API ergonomics**: new API is consistent with existing style
- **Performance**: no unnecessary allocations in the hot path

---

## Architecture Guidelines

### Core Invariants

1. `metrics-core` must have **zero external runtime dependencies** — JDK only.
2. Each thread owns its own `MetricContext` via `ThreadLocal`. Never share contexts across threads directly.
3. `MetricNode` is write-once after `finish()` is called — do not mutate nodes after they are closed.
4. The `MetricsReporter` interface is the extension point for new output formats. New reporters belong in `metrics-core` or a separate `metrics-extensions` module (future).

### Adding a New Reporter

1. Implement `MetricsReporter` in `org.aocdev.reporter`
2. Add tests in `metrics-core/src/test`
3. Document the output format in the class Javadoc

---

## Getting Help

- **GitHub Discussions**: [https://github.com/aocdev/jruntime-inspector/discussions](https://github.com/aocdev/jruntime-inspector/discussions)
- **GitHub Issues**: [https://github.com/aocdev/jruntime-inspector/issues](https://github.com/aocdev/jruntime-inspector/issues)
