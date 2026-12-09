package service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * 계산식 문자열을 계산한다. 문법 규칙 하나가 메서드 하나:
 *   expr   = term   (('+' | '-') term)*      덧셈/뺄셈
 *   term   = factor (('*' | '/') factor)*    곱셈/나눗셈 (expr 보다 먼저 묶이므로 우선순위가 높음)
 *   factor = ('+' | '-') factor | '(' expr ')' | 숫자
 */
public class Calculator {
    private final String s;
    private int pos; // 읽는 위치. 그래서 계산마다 새 인스턴스를 만든다 (공유하면 동시 요청에서 꼬임)

    private Calculator(String s) { this.s = s; }

    /**
     * @throws IllegalArgumentException 잘못된 식
     * @throws ArithmeticException      0으로 나누기
     */
    public static BigDecimal evaluate(String expression) {
        Calculator c = new Calculator(expression);
        BigDecimal result = c.expr();
        if (!c.end()) throw new IllegalArgumentException("잘못된 식: " + expression);
        return result.setScale(10, RoundingMode.HALF_UP); // DB 컬럼 DECIMAL(30, 10)
    }

    private BigDecimal expr() {
        BigDecimal v = term();
        while (true) {
            if (eat('+')) v = v.add(term());
            else if (eat('-')) v = v.subtract(term());
            else return v;
        }
    }

    private BigDecimal term() {
        BigDecimal v = factor();
        while (true) {
            if (eat('×')) v = v.multiply(factor());
            // 1÷3×3 이 0.9999999999 가 되지 않게 중간은 34자리, 최종 결과만 소수 10자리로 반올림
            else if (eat('÷')) v = v.divide(factor(), MathContext.DECIMAL128);
            else return v;
        }
    }

    private BigDecimal factor() {
        if (eat('-')) return factor().negate(); // 부호: 숫자가 올 자리에 나온 - 는 여기로 온다
        if (eat('+')) return factor();
        if (eat('(')) {
            BigDecimal v = expr();
            if (!eat(')')) throw new IllegalArgumentException("괄호가 닫히지 않았습니다: " + s);
            return v;
        }
        // 숫자: 숫자/점이 끝날 때까지 읽어서 한 번에 변환. 빈 문자열, "1.2.3" 은 NumberFormatException
        end();
        int start = pos;
        while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
        return new BigDecimal(s.substring(start, pos));
    }

    // 공백을 건너뛰고 다음 글자가 c 면 소비
    private boolean eat(char c) {
        if (!end() && s.charAt(pos) == c) { pos++; return true; }
        return false;
    }

    // 공백을 건너뛰고 끝에 도달했는지
    private boolean end() {
        while (pos < s.length() && s.charAt(pos) == ' ') pos++;
        return pos == s.length();
    }
}
