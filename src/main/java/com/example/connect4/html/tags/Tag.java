package com.example.connect4.html.tags;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class Tag {

    public static final String defaultIndent = "  ";

    private static final AtomicInteger CLASS_COUNTER = new AtomicInteger();

    public final String tagName;
    public final Map<String, String> attributes = new LinkedHashMap<>();
    public final Map<String, String> cssProperties = new LinkedHashMap<>();
    public final List<String> userClasses = new ArrayList<>();
    public final List<Tag> children = new ArrayList<>();
    private String generatedClass;

    protected Tag(String tagName) {
        this.tagName = tagName.toLowerCase(Locale.ROOT);
    }

    public Tag attr(String name, String value) {
        attributes.put(name, value);
        return this;
    }

    public Tag id(String id)               { return attr("id", id); }
    public Tag href(String href)           { return attr("href", href); }
    public Tag src(String src)             { return attr("src", src); }
    public Tag alt(String alt)             { return attr("alt", alt); }
    public Tag type(String type)           { return attr("type", type); }
    public Tag name(String name)           { return attr("name", name); }
    public Tag value(String value)         { return attr("value", value); }
    public Tag placeholder(String ph)      { return attr("placeholder", ph); }
    public Tag data(String key, String val) { return attr("data-" + key, val); }

    public Tag withClass(String className) {
        userClasses.add(className);
        return this;
    }

    public Tag style(String property, String value) {
        cssProperties.put(property, value);
        return this;
    }

    public Tag add(Tag... tags) {
        Collections.addAll(children, tags);
        return this;
    }

    public Tag text(String text) {
        children.add(new StringTag(text));
        return this;
    }

    public void collectCssRules(Map<String, Map<String, String>> rules) {
        if (!cssProperties.isEmpty()) {
            if (generatedClass == null) {
                generatedClass = "cls-" + CLASS_COUNTER.incrementAndGet();
            }
            rules.put("." + generatedClass, Map.copyOf(cssProperties));
        }
        for (Tag child : children) {
            child.collectCssRules(rules);
        }
    }

    public void render(StringBuilder sb) {
        render(sb, defaultIndent);
    }

    protected abstract void render(StringBuilder sb, String indent);

    protected void composeOpenTag(StringBuilder sb, String indent) {
        sb.append(indent).append('<').append(tagName);
        composeAttributesAndClasses(sb);
        sb.append(">\n");
    }

    protected void composeVoidTag(StringBuilder sb, String indent) {
        sb.append(indent).append('<').append(tagName);
        composeAttributesAndClasses(sb);
        sb.append(" />\n");
    }

    protected void composeAttributesAndClasses(StringBuilder sb) {
        List<String> allClasses = new ArrayList<>(userClasses);
        if (generatedClass != null) allClasses.add(generatedClass);
        if (!allClasses.isEmpty()) {
            sb.append(" class=\"").append(String.join(" ", allClasses)).append('"');
        }
        attributes.forEach((k, v) ->
                sb.append(' ').append(k).append("=\"").append(escapeAttr(v)).append('"'));
    }

    protected static String escapeAttr(String s) {
        return s.replace("&", "&amp;").replace("\"", "&quot;");
    }

    protected static String escapeText(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
