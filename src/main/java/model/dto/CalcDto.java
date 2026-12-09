package model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CalcDto {
    int id;
    String expression;
    BigDecimal result;
    LocalDateTime createdAt;

    public CalcDto() {}

    public CalcDto(String expression, BigDecimal result) {
        this.expression = expression;
        this.result = result;
    }

    public int getId() {
        return id;
    }

    public String getExpression() {
        return expression;
    }
    public BigDecimal getResult() {
        return result;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
