package com.example.connect4.html.tags;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TagRenderTest {

    private static String render(Tag tag) {
        var sb = new StringBuilder();
        tag.render(sb);
        return sb.toString();
    }

    // ─── Void elements ────────────────────────────────────────────────────────

    @Test
    void voidTag_input_rendersSelfClosing() {
        assertEquals("  <input />\n", render(new Input()));
    }

    @Test
    void voidTag_br_rendersSelfClosing() {
        assertEquals("  <br />\n", render(new Br()));
    }

    @Test
    void voidTag_withAttribute_attributeAppearsBeforeSelfClose() {
        assertEquals("  <input type=\"text\" />\n", render(new Input().type("text")));
    }

    @Test
    void voidTag_withClass_classAppearsBeforeSelfClose() {
        assertEquals("  <input class=\"field\" />\n", render(new Input().withClass("field")));
    }

    // ─── Normal elements ──────────────────────────────────────────────────────

    @Test
    void normalTag_emptyDiv_rendersOpenAndCloseTag() {
        assertEquals("  <div>\n  </div>\n", render(new Div()));
    }

    @Test
    void normalTag_p_rendersCorrectTagName() {
        assertEquals("  <p>\n  </p>\n", render(new P()));
    }

    @Test
    void normalTag_h2_rendersCorrectTagName() {
        assertEquals("  <h2>\n  </h2>\n", render(new H(2)));
    }

    @Test
    void normalTag_h_usesLevelInTagName() {
        for (int level = 1; level <= 6; level++) {
            assertTrue(render(new H(level)).contains("<h" + level + ">"), "level=" + level);
        }
    }

    // ─── Classes ─────────────────────────────────────────────────────────────

    @Test
    void withClass_singleClass_appearsInClassAttribute() {
        assertTrue(render(new Div().withClass("foo")).contains("class=\"foo\""));
    }

    @Test
    void withClass_multipleClasses_joinedBySpace() {
        assertTrue(render(new Div().withClass("foo").withClass("bar")).contains("class=\"foo bar\""));
    }

    // ─── Attributes ──────────────────────────────────────────────────────────

    @Test
    void id_appearsAsIdAttribute() {
        assertTrue(render(new Div().id("main")).contains("id=\"main\""));
    }

    @Test
    void href_appearsAsHrefAttribute() {
        assertTrue(render(new A().href("/home")).contains("href=\"/home\""));
    }

    @Test
    void multipleAttributes_allAppearInOutput() {
        String html = render(new Input().type("number").id("qty").name("qty"));
        assertTrue(html.contains("type=\"number\""));
        assertTrue(html.contains("id=\"qty\""));
        assertTrue(html.contains("name=\"qty\""));
    }

    // ─── Escaping ─────────────────────────────────────────────────────────────

    @Test
    void attrValue_ampersand_isEscaped() {
        assertTrue(render(new A().href("a&b")).contains("href=\"a&amp;b\""));
    }

    @Test
    void attrValue_doubleQuote_isEscaped() {
        assertTrue(render(new A().href("a\"b")).contains("href=\"a&quot;b\""));
    }

    @Test
    void textContent_ltGtAmpersand_areEscaped() {
        String html = render(new P().text("<b>a&b</b>"));
        assertTrue(html.contains("&lt;b&gt;a&amp;b&lt;/b&gt;"));
    }

    // ─── Nesting ─────────────────────────────────────────────────────────────

    @Test
    void nestedChild_isIndentedOneLevel() {
        String html = render(new Div().add(new P()));
        assertEquals("  <div>\n    <p>\n    </p>\n  </div>\n", html);
    }

    @Test
    void deeplyNested_indentGrowsWithEachLevel() {
        String html = render(new Div().add(new P().add(new Span())));
        assertTrue(html.contains("      <span>"));
    }

    @Test
    void twoChildren_renderInOrder() {
        String html = render(new Div().add(new Span(), new P()));
        int spanPos = html.indexOf("<span>");
        int pPos    = html.indexOf("<p>");
        assertTrue(spanPos < pPos);
    }

    // ─── Text content ─────────────────────────────────────────────────────────

    @Test
    void textChild_appearsInsideTag() {
        assertTrue(render(new P().text("Hello")).contains("Hello"));
    }

    @Test
    void textChild_openTagComesBeforeText() {
        String html = render(new P().text("Hi"));
        assertTrue(html.indexOf("<p>") < html.indexOf("Hi"));
    }

    @Test
    void textChild_closingTagComesAfterText() {
        String html = render(new P().text("Hi"));
        assertTrue(html.indexOf("Hi") < html.indexOf("</p>"));
    }

    // ─── CSS / collectCssRules ────────────────────────────────────────────────

    @Test
    void style_collectCssRules_addsOneRule() {
        Tag tag = new Div().style("color", "red");
        Map<String, Map<String, String>> rules = new LinkedHashMap<>();
        tag.collectCssRules(rules);
        assertEquals(1, rules.size());
    }

    @Test
    void style_collectCssRules_ruleKeyStartsWithDot() {
        Tag tag = new Div().style("color", "red");
        Map<String, Map<String, String>> rules = new LinkedHashMap<>();
        tag.collectCssRules(rules);
        assertTrue(rules.keySet().iterator().next().startsWith("."));
    }

    @Test
    void style_afterCollect_generatedClassAppearsInRenderedHtml() {
        Tag tag = new Div().style("color", "red");
        Map<String, Map<String, String>> rules = new LinkedHashMap<>();
        tag.collectCssRules(rules);
        String generatedClass = rules.keySet().iterator().next().substring(1); // strip "."
        assertTrue(render(tag).contains("class=\"" + generatedClass + "\""));
    }

    @Test
    void style_collectCssRules_propagatesToChildren() {
        Tag child = new P().style("font-size", "1rem");
        Tag parent = new Div().add(child);
        Map<String, Map<String, String>> rules = new LinkedHashMap<>();
        parent.collectCssRules(rules);
        assertEquals(1, rules.size());
    }
}
