package com.example.connect4.html;

import com.example.connect4.html.tags.Tag;

import java.util.*;

public class HtmlDocument {

    private final String title;
    private final String lang;
    private final List<Tag> body = new ArrayList<>();
    private final List<String> rawCss = new ArrayList<>();
    private final List<String[]> headMeta = new ArrayList<>();

    private HtmlDocument(String title, String lang) {
        this.title = title;
        this.lang = lang;
    }

    public static HtmlDocument of(String title)              { return new HtmlDocument(title, "en"); }
    public static HtmlDocument of(String title, String lang) { return new HtmlDocument(title, lang); }

    public HtmlDocument meta(String name, String content) {
        headMeta.add(new String[]{name, content});
        return this;
    }

    public HtmlDocument add(Tag... tags) {
        Collections.addAll(body, tags);
        return this;
    }

    public HtmlDocument add(HtmlComponent... components) {
        for (HtmlComponent c : components) {
            body.add(c.render());
            String css = c.css().strip();
            if (!css.isEmpty()) rawCss.add(css);
        }
        return this;
    }

    public String toCss() {
        return buildCss(collectGeneratedRules());
    }

    public String toHtml() {
        Map<String, Map<String, String>> generated = collectGeneratedRules();
        StringBuilder sb = new StringBuilder();
        appendDoctype(sb);
        appendHead(sb, null, generated);
        appendBody(sb);
        return sb.append("</html>\n").toString();
    }


    private Map<String, Map<String, String>> collectGeneratedRules() {
        Map<String, Map<String, String>> rules = new LinkedHashMap<>();
        body.forEach(tag -> tag.collectCssRules(rules));
        return rules;
    }

    private String buildCss(Map<String, Map<String, String>> generated) {
        StringBuilder sb = new StringBuilder();
        rawCss.forEach(css -> sb.append(css).append("\n\n"));
        if (!generated.isEmpty()) sb.append(renderGeneratedRules(generated));
        return sb.toString();
    }

    private void appendDoctype(StringBuilder sb) {
        sb.append("<!DOCTYPE html>\n")
          .append("<html lang=\"").append(lang).append("\">\n");
    }

    private void appendHead(StringBuilder sb, String cssHref, Map<String, Map<String, String>> generated) {
        sb.append("<head>\n")
          .append("  <meta charset=\"UTF-8\" />\n")
          .append("  <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\" />\n");

        headMeta.forEach(m ->
                sb.append("  <meta name=\"").append(m[0])
                  .append("\" content=\"").append(m[1]).append("\" />\n"));

        sb.append("  <title>").append(escapeText(title)).append("</title>\n");

        boolean hasCss = !rawCss.isEmpty() || !generated.isEmpty();
        if (hasCss) {
            if (cssHref != null) {
                sb.append("  <link rel=\"stylesheet\" href=\"").append(cssHref).append("\" />\n");
            } else {
                sb.append("  <style>\n");
                buildCss(generated).lines()
                        .forEach(line -> sb.append("    ").append(line).append('\n'));
                sb.append("  </style>\n");
            }
        }
        sb.append("</head>\n");
    }

    private void appendBody(StringBuilder sb) {
        sb.append("<body>\n");
        body.forEach(tag -> tag.render(sb));
        sb.append("</body>\n");
    }

    private static String renderGeneratedRules(Map<String, Map<String, String>> rules) {
        StringBuilder sb = new StringBuilder();
        rules.forEach((selector, props) -> {
            sb.append(selector).append(" {\n");
            props.forEach((prop, val) -> sb.append("  ").append(prop).append(": ").append(val).append(";\n"));
            sb.append("}\n");
        });
        return sb.toString();
    }

    private static String escapeText(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
