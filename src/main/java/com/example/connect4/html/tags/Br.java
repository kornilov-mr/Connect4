package com.example.connect4.html.tags;

public class Br extends Tag {

    public Br() {
        super("br");
    }

    @Override
    public void render(StringBuilder sb, String indent) {
        composeVoidTag(sb, indent);
    }
}
