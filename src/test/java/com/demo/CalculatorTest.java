package com.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class CalculatorTest {
    private final Calculator calc = new Calculator();

    @Test void addWorks()      { assertEquals(5, calc.add(2, 3)); }
    @Test void subtractWorks() { assertEquals(1, calc.subtract(3, 2)); }
    @Test void multiplyWorks() { assertEquals(12, calc.multiply(3, 4)); }
    @Test void divideWorks()   { assertEquals(4, calc.divide(12, 3)); }

    @Test
    void divideByZeroFails() {
        assertThrows(IllegalArgumentException.class, () -> calc.divide(1, 0));
    }
}