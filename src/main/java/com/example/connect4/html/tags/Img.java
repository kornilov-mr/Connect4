package com.example.connect4.html.tags;

public class Img extends Tag {

    public Img() {
        super("img");
    }

    @Override
    public void render(StringBuilder sb, String indent) {
        composeVoidTag(sb, indent);
    }
}
