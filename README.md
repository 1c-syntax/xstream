Java CI: [![Java CI](https://github.com/1c-syntax/xstream/workflows/Java%20CI/badge.svg)](https://github.com/1c-syntax/xstream/actions?query=workflow%3A%22Java+CI%22)

- - - -
# XStream
_Java to XML Serialization, and back again_

> **Fork notice.** This repository is a fork of [x-stream/xstream](https://github.com/x-stream/xstream)
> maintained by [1c-syntax](https://github.com/1c-syntax). It carries security fixes
> (CVE-2026-154293, CVE-2026-154294) and a minimal modernization to Java 21.
> Fork modifications by [theshadowco (Valery Maximov)](https://github.com/theshadowco);
> XStream itself is authored by the XStream Committers.
> The fork is published on Maven Central as `io.github.1c-syntax:xstream`.

## Binaries
All binary artifacts are bundled in the -bin archive.  It includes
the XStream jars and any other library used at build time, or
optional runtime extras.  MXParser is recommend for use as it will
greatly improve the performance of XStream.

## Documentation
Documentation can be found at [GitHub](http://x-stream.github.io).  This
includes:
* [Introduction](http://x-stream.github.io) and [Tutorials](http://x-stream.github.io/tutorial.html)
* [JavaDoc](http://x-stream.github.io/javadoc/index.html)
* [Change History](http://x-stream.github.io/changes.html)
* [Frequently Asked Questions](http://x-stream.github.io/faq.html)
* [Security](http://x-stream.github.io/security.html)

## Source
The complete source for XStream is bundled in the -src archive.  This includes:
* Main API [xstream/src/java]
* Unit Tests [xstream/src/test]
* Maven Build Files [pom.xml]
* Hibernate Module [xstream-hibernate]
* Website [xstream-distribution]

