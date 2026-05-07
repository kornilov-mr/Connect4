package com.example.connect4.view;

import com.example.connect4.html.CssLoader;
import com.example.connect4.html.HtmlComponent;
import com.example.connect4.html.tags.*;

public class HeaderComponent implements HtmlComponent {

    private final String title;
    private final String turnLabel;

    public HeaderComponent(String title, String turnLabel) {
        this.title = title;
        this.turnLabel = turnLabel;
    }

    @Override
    public Tag render() {
        return new Header().withClass("header")
                .add(
                        new H(1).withClass("header-title").text(title),
                        new Span().withClass("turn-badge").text(turnLabel)
                );
    }

    @Override
    public String css() {
        return CssLoader.load("/css/header.css");
    }
}
