package service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CalculatorTest {
    private static void check(String expression, String expected) {
        BigDecimal actual = Calculator.evaluate(expression);
        assertEquals(0, new BigDecimal(expected).compareTo(actual), expression + " = " + actual);
    }

    @Test
    void calculates() {
        check("1+2", "3");
        check("1+2×3", "7");          // 우선순위
        check("(1+2)×3", "9");        // 괄호
        check("2×(3+(4-1))÷3", "4");  // 중첩 괄호
        check("10-2-3", "5");         // 왼쪽부터
        check("8÷2÷2", "2");
        check("0.1+0.2", "0.3");      // 소수
        check("12.5 × 2", "25");      // 여러 자리 숫자, 공백
        check("1÷3", "0.3333333333");
        check("1÷3×3", "1");
    }

    @Test
    void signs() {
        check("-3", "-3");
        check("-3+5", "2");
        check("2×-3", "-6");
        check("2--3", "5");
        check("-(1+2)", "-3");
        check("(-2)×(-3)", "6");
        check("+5", "5");
    }

    @Test
    void rejectsInvalid() {
        for (String bad : new String[]{"", "1+", "×2", "1 2", "(1+2", "1+2)", "()", "2(3)", "1.2.3", "1+2=", "abc", "1+2*3", "8/2"}) {
            assertThrows(IllegalArgumentException.class, () -> Calculator.evaluate(bad), bad);
        }
        assertThrows(ArithmeticException.class, () -> Calculator.evaluate("1÷0"));
        assertThrows(ArithmeticException.class, () -> Calculator.evaluate("1÷(2-2)"));
    }
}
