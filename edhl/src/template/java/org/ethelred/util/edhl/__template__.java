/* (C) 2026 */
package org.ethelred.util.edhl;

import java.util.List;

/** Factory methods for HTML elements. */
public class __template__ {
    private __template__() {}

    /**
     * Creates a text node.
     *
     * @param text the text content
     * @return the new text node
     */
    public static Text text(String text) {
        return new Text(text);
    }

    /**
     * Creates an element with any tag name.
     *
     * @param name the tag name
     * @param children the child elements
     * @return the new element
     */
    public static Element tag(String name, Element... children) {
        return new Element(name, List.of(children));
    }

    /**
     * Creates an element with any tag name.
     *
     * @param name the tag name
     * @param children the child elements
     * @return the new element
     */
    public static Element tag(String name, List<Element> children) {
        return new Element(name, children);
    }

    /**
     * Creates a void element with any tag name.
     *
     * @param name the tag name
     * @return the new element
     */
    public static Element voidTag(String name) {
        return new Element(name, true);
    }

    // start template tagnames
    /**
     * Creates a {@code <__tagname__>} element.
     *
     * @param children the child elements
     * @return the new element
     */
    public static Element __tagname__(Element... children) {
        return new Element("__tagname__", List.of(children));
    }

    /**
     * Creates a {@code <__tagname__>} element.
     *
     * @param children the child elements
     * @return the new element
     */
    public static Element __tagname__(List<Element> children) {
        return new Element("__tagname__", children);
    }

    /**
     * Creates a {@code <__tagname__>} element containing text.
     *
     * @param text the text content
     * @return the new element
     */
    public static Element __tagname__(String text) {
        return new Element("__tagname__", List.of(text(text)));
    }

    // end template tagnames

    // start template voidtagnames
    /**
     * Creates a void {@code <__tagname__>} element.
     *
     * @return the new element
     */
    public static Element __tagname__() {
        return new Element("__tagname__", true);
    }

    // end template voidtagnames
}
