/* (C) 2026 */
package org.ethelred.util.edhl;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * A text node.
 * <p>The text is HTML-escaped on output, except within {@code script} and {@code style} elements: see
 * {@link Element}.</p>
 */
public class Text extends Element {
    private final String text;

    /**
     * Creates a text node.
     *
     * @param text the text content
     */
    public Text(String text) {
        super("", false);
        this.text = text;
    }

    @Override
    public void accept(Appendable appendable) {
        try {
            appendable.append(text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    String content() {
        return text;
    }

    /**
     * Creates a text node for each string.
     *
     * @param text the text contents
     * @return the text nodes, in the same order
     */
    public static Text[] textArray(String... text) {
        var result = new Text[text.length];
        for (int i = 0; i < text.length; i++) {
            result[i] = new Text(text[i]);
        }
        return result;
    }
}
