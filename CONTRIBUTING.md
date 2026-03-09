# Contributing to JUDO Tatami

## Development Environment

Make sure your development environment meets these requirements:

- **Java 21** JDK (Zulu distribution recommended)
- **Maven 3.9.4+** (or use the included `./mvnw` wrapper)
- See the parent project's [CONTRIBUTING guide](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) for full environment setup details.

## Project Structure

This is a multi-module Maven project. All modules are activated via the `-P modules` profile. The project uses Eclipse Epsilon for model transformations, OSGi for modular deployment, and a custom workflow engine for orchestrating the transformation pipeline.

For a detailed module overview, see the [README](README.md).

## Build Commands

### Run full build

```sh
./mvnw clean install -P modules
```

### Run tests only

```sh
./mvnw clean test -P modules
```

### Run a single module's tests

```sh
./mvnw test -P modules -pl judo-tatami-esm2psm
```

### Run a specific test class

```sh
./mvnw test -P modules -pl judo-tatami-esm2psm -Dtest=Esm2PsmTypeTest
```

## Submitting an Issue

Before submitting an issue, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-tatami/issues) — your problem may already be resolved.

When reporting a bug, include:

- Output of `java -version` and `mvn -version`
- Relevant `pom.xml` or `.flattened-pom.xml`
- A minimal reproduction case that demonstrates the failure

A minimal reproduction lets us quickly confirm and fix bugs. We will request one if not provided.

File new issues using the [issue form](https://github.com/BlackBeltTechnology/judo-tatami/issues/new/choose).

## Submitting a Pull Request

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the project and submit pull requests from your fork.

> **Important:** Every commit must reference a JIRA ticket number (e.g., `JNG-xxx`). There is no commit without a ticket number.
