/* (C) 2026 */
package org.ethelred.util.edhl;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/**
 * An HTML element, with attributes and child elements.
 * <p>Attribute values and text content are escaped on output. Attributes are written in no particular order.</p>
 * <p>The content of {@code script} and {@code style} elements cannot be escaped, so it is written unchanged.
 * Writing the element throws {@link IllegalArgumentException} if it has child elements other than text, or if the
 * content contains a sequence which could change where the element ends: {@code </style} in a style, or
 * {@code </script}, {@code <script} or {@code <!--} in a script, in any letter case.</p>
 */
public class Element implements Consumer<Appendable> {
    final String name;
    private final Map<String, String> attributes = new HashMap<>();
    private final List<Element> children;
    private final boolean isVoid;

    /**
     * Creates an element with no children.
     *
     * @param name the tag name
     * @param isVoid whether this is a void element, which has no closing tag
     */
    public Element(String name, boolean isVoid) {
        this(name, List.of(), isVoid);
    }

    /**
     * Creates a non-void element.
     *
     * @param name the tag name
     * @param children the child elements
     */
    public Element(String name, List<Element> children) {
        this(name, children, false);
    }

    private Element(String name, List<Element> children, boolean isVoid) {
        this.name = name;
        this.children = children;
        this.isVoid = isVoid;
    }

    /**
     * Adds CSS classes, keeping any already set.
     *
     * @param names the class names
     * @return this element
     */
    public Element classes(String... names) {
        attributes.merge("class", String.join(" ", names), (a, b) -> a + " " + b);
        return this;
    }

    /**
     * Sets an attribute, replacing any existing value.
     *
     * @param name the attribute name, written as given
     * @param value the attribute value
     * @return this element
     */
    public Element attr(String name, String value) {
        attributes.put(name, value);
        return this;
    }

    @Override
    public void accept(Appendable appendable) {
        // checked before anything of this element is written
        var rawContent = rawTextContent();
        try {
            appendable.append('<').append(name);
            attributes.forEach((key, value) -> {
                try {
                    appendable.append(String.format(" %s=\"%s\"", key, escapeAttributeValue(value)));
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
            appendable.append('>');
            if (rawContent == null) {
                children.forEach(element -> element.accept(appendable));
            } else {
                appendable.append(rawContent);
            }
            if (!isVoid) {
                appendable.append("</").append(name).append('>');
            }

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // the content of a script or style element, or null for any other element
    private @Nullable String rawTextContent() {
        var forbidden = switch (name.toLowerCase(Locale.ROOT)) {
            case "script" -> List.of("</script", "<script", "<!--");
            case "style" -> List.of("</style");
            default -> null;
        };
        if (forbidden == null) {
            return null;
        }
        var content = new StringBuilder();
        for (var child : children) {
            if (!(child instanceof Text text)) {
                throw new IllegalArgumentException("A " + name + " element may only contain text");
            }
            content.append(text.content());
        }
        // checked as a whole, because a sequence may be split between text nodes
        var lowerCase = content.toString().toLowerCase(Locale.ROOT);
        for (var sequence : forbidden) {
            if (lowerCase.contains(sequence)) {
                throw new IllegalArgumentException("Content of a " + name + " element must not contain " + sequence);
            }
        }
        return content.toString();
    }

    @Override
    public String toString() {
        var writer = new StringWriter();
        accept(writer);
        return writer.toString();
    }

    /**
     * Writes this element as HTML, then flushes the writer. The writer is not closed.
     *
     * @param writer the destination
     */
    public void writeTo(Writer writer) {
        accept(writer);
        try {
            writer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Writes this element as HTML in the default charset, then flushes. The stream is not closed.
     *
     * @param outputStream the destination
     */
    public void writeTo(OutputStream outputStream) {
        writeTo(new OutputStreamWriter(outputStream));
    }

    private static String escapeAttributeValue(String value) {
        return value.replace("&", "&amp;")
                .replace("\"", "&quot;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
