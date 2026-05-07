package com.example.connect4.html;

import com.example.connect4.html.tags.Tag;

public interface HtmlComponent {
    Tag render();
    default String css() { return ""; }
}
