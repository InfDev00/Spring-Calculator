package model.dto;

import java.time.LocalDateTime;

public class CalcDto {
    int id;
    String expression;
    LocalDateTime createdAt;

    public CalcDto() {}

    public CalcDto(String expression) {
        this.expression = expression;
    }

    public int getId() {
        return id;
    }

    public String getExpression() {
        return expression;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
