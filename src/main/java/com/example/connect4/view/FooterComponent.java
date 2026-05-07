package com.example.connect4.view;

import com.example.connect4.html.CssLoader;
import com.example.connect4.html.HtmlComponent;
import com.example.connect4.html.tags.*;

public class FooterComponent implements HtmlComponent {

    @Override
    public Tag render() {
        return new Footer().withClass("site-footer")
                .text("Connect Four — built with Spring Boot");
    }

    @Override
    public String css() {
        return CssLoader.load("/css/footer.css");
    }
}
