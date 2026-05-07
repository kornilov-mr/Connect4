package com.example.connect4.html.tags;

public class Hr extends Tag {

    public Hr() {
        super("hr");
    }

    @Override
    public void render(StringBuilder sb, String indent) {
        composeVoidTag(sb, indent);
    }
}
