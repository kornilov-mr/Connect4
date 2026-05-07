package com.example.connect4.html;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class CssLoader {

    private CssLoader() {}

    public static String load(String classpathResource) {
        try (InputStream in = CssLoader.class.getResourceAsStream(classpathResource)) {
            if (in == null) return "";
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return "";
        }
    }
}
