# Ethelred Util

Various general utility classes I've accumulated over the years.

![Java CI with Gradle](https://github.com/edward3h/ethelred_util/workflows/Java%20CI%20with%20Gradle/badge.svg)

## Modules

### Common
General purpose pure Java classes.

`org.ethelred.util:common:3.2`

[![javadoc](https://javadoc.io/badge2/org.ethelred.util/common/javadoc.svg)](https://javadoc.io/doc/org.ethelred.util/common)

### Picocli
Integrate environment variables with your Picocli options via `EnvironmentDefaultValueProvider`.

`org.ethelred.util:picocli:3.2`

[![javadoc](https://javadoc.io/badge2/org.ethelred.util/picocli/javadoc.svg)](https://javadoc.io/doc/org.ethelred.util/picocli)

### EDHL
Edward's Dumb HTML Library: generate HTML from Java.

`org.ethelred.util:edhl:3.2`

Since 3.2, text content is escaped: markup passed as a string is shown as text.

[![javadoc](https://javadoc.io/badge2/org.ethelred.util/edhl/javadoc.svg)](https://javadoc.io/doc/org.ethelred.util/edhl)

Text content and attribute values are HTML-escaped. Markup in a string is shown as text. The content of `script` and `style` elements cannot be escaped, so content which could end the element early is rejected. This does not make untrusted input safe to run as script or to apply as style.

The tag methods are generated from `edhl/src/main/resources/tags`, which lists the current (not obsolete) HTML elements from [W3C webref](https://github.com/w3c/webref). To refresh the list, run the following and review the diff.

```
./gradlew :edhl:updateTags
```

## Publishing

Because I can never remember the command.

```
./publish.sh
```

Three steps are required (publish locally → zip → release to Maven Central Portal), so a script is provided.

## Documentation

The [Javadoc site](https://edward3h.github.io/ethelred_util/) is deployed when a `v*` tag is pushed. The `Deploy docs to pages` workflow can also be run manually.
