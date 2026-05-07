package com.example.connect4.view;

import com.example.connect4.html.CssLoader;
import com.example.connect4.html.HtmlComponent;
import com.example.connect4.html.tags.*;

public class ConfigComponent implements HtmlComponent {

    private final int fieldWidth;
    private final int fieldHeight;
    private final int winLength;

    public ConfigComponent(int fieldWidth, int fieldHeight, int winLength) {
        this.fieldWidth = fieldWidth;
        this.fieldHeight = fieldHeight;
        this.winLength = winLength;
    }

    @Override
    public Tag render() {
        return new Main().withClass("config-wrapper")
                .add(
                        new Section().withClass("config-section")
                                .add(
                                        new H(2).withClass("config-title").text("Game Configuration"),
                                        new P().withClass("config-subtitle")
                                                .text("Adjust board dimensions and the number of pieces needed to win."),
                                        new Form()
                                                .attr("action", "/config")
                                                .attr("method", "post")
                                                .withClass("config-form")
                                                .add(
                                                        formGroup(
                                                                "Field Width", "fieldWidth",
                                                                fieldWidth, 4, 20,
                                                                "Number of columns (4 – 20)"
                                                        ),
                                                        formGroup(
                                                                "Field Height", "fieldHeight",
                                                                fieldHeight, 4, 20,
                                                                "Number of rows (4 – 20)"
                                                        ),
                                                        formGroup(
                                                                "Win Length", "winLength",
                                                                winLength, 2, 10,
                                                                "Consecutive pieces needed to win (2 – 10)"
                                                        ),
                                                        new Div().withClass("form-actions")
                                                                .add(
                                                                        new A().href("/game").withClass("btn").withClass("btn-secondary")
                                                                                .text("Back to Game"),
                                                                        new Button().type("submit").withClass("btn").withClass("btn-primary")
                                                                                .text("Start Game")
                                                                )
                                                )
                                )
                );
    }

    private Tag formGroup(String label, String fieldId, int value, int min, int max, String hint) {
        return new Div().withClass("form-group")
                .add(
                        new Label()
                                .attr("for", fieldId)
                                .withClass("form-label")
                                .text(label),
                        new Input()
                                .type("number")
                                .id(fieldId)
                                .name(fieldId)
                                .value(String.valueOf(value))
                                .attr("min", String.valueOf(min))
                                .attr("max", String.valueOf(max))
                                .attr("required", "")
                                .withClass("form-input"),
                        new Span().withClass("form-hint").text(hint)
                );
    }

    @Override
    public String css() {
        return CssLoader.load("/css/config.css");
    }
}
