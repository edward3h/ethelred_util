package org.ethelred.util.edhl

import spock.lang.Specification
import static org.ethelred.util.edhl.Html.*;

class HtmlTest extends Specification {
    def "Hello World page renders as expected"() {
        when:
        def page = html(head(title("Hello world")), body(h1("Hello world")))

        then:
        page.toString() == "<html><head><title>Hello world</title></head><body><h1>Hello world</h1></body></html>"
    }

    def "attribute values are HTML-escaped"() {
        when:
        def element = div("content").attr("title", 'a "quote" & <tag>')

        then:
        element.toString() == '<div title="a &quot;quote&quot; &amp; &lt;tag&gt;">content</div>'
    }

    def "list, table and void elements from the generated tag list render"() {
        expect:
        ul(li("one")).toString() == "<ul><li>one</li></ul>"
        table(tr(td("cell"))).toString() == "<table><tr><td>cell</td></tr></table>"
        meta().attr("charset", "utf-8").toString() == '<meta charset="utf-8">'
        wbr().toString() == "<wbr>"
    }

    def "text content is HTML-escaped"() {
        expect:
        element.toString() == expected

        where:
        element                       | expected
        p("<b> & </b>")               | "<p>&lt;b&gt; &amp; &lt;/b&gt;</p>"
        p(text('"quoted"'))           | '<p>"quoted"</p>'
        title("</title>")             | "<title>&lt;/title&gt;</title>"
        textarea("&amp;")             | "<textarea>&amp;amp;</textarea>"
        div(Text.textArray("<", ">")) | "<div>&lt;&gt;</div>"
    }

    def "script and style content is written unchanged"() {
        expect:
        script("if (a < b && c > d) {}").toString() == "<script>if (a < b && c > d) {}</script>"
        style("a > b::after { content: '&' }").toString() == "<style>a > b::after { content: '&' }</style>"
    }

    def "content which would break out of script or style is rejected"() {
        when:
        element.toString()

        then:
        thrown(IllegalArgumentException)

        where:
        element << [
            script("</script>"),
            script("x = '</SCRIPT '"),
            script("<!-- x"),
            script("x = '<script>'"),
            script(text("</scr"), text("ipt>")),
            style("</Style>"),
            tag("SCRIPT", text("</script>")),
            script(p("element child")),
        ]
    }

    def "style allows text which only matters in scripts"() {
        expect:
        style("/* <!-- <script> </script> */").toString() == "<style>/* <!-- <script> </script> */</style>"
    }
}
