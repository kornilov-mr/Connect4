package com.example.connect4.html.tags;

public class Figcaption extends Tag {

    public Figcaption() {
        super("figcaption");
    }

    @Override
    public void render(StringBuilder sb, String indent) {
        composeOpenTag(sb, indent);
        String childIndent = indent + defaultIndent;
        for (Tag c : children) {
            c.render(sb, childIndent);
        }
        sb.append(indent).append("</").append(tagName).append(">\n");
    }
}
