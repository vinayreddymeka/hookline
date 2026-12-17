# ADR-0001: Maven and Java 25

**Status:** accepted, 16 Dec 2026

## Context
Hookline will be six services that share some types.
They need one build, one set of library versions and one Java version.

## Decision
One Maven repo: a parent `pom.xml`, with one module per service plus `hookline-domain`.
Java 25, because it's the current long-term support (LTS) release.
Spring Boot's parent picks the library versions.

## Consequences
One command builds everything, and a shared type changes in one place.
A Spring Boot upgrade reaches every service at once, so it can't be done one service at a time.
Gradle builds can be faster, but Maven is what most enterprise Java teams use.
