package com.example.connect4.html.tags;

public class Input extends Tag {

    public Input() {
        super("input");
    }

    @Override
    public void render(StringBuilder sb, String indent) {
        composeVoidTag(sb, indent);
    }
}
