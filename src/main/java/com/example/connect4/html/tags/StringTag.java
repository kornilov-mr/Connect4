package com.example.connect4.html.tags;

public class StringTag extends Tag{

    public final String text;

    protected StringTag(String text) {
        super("no Tag");
        this.text = text;
    }

    @Override
    protected void render(StringBuilder sb, String indent) {
        sb.append(escapeText(text));
    }
}
