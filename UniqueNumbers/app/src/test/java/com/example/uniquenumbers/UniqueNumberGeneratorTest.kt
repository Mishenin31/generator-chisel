package com.example.uniquenumbers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Юнит-тесты для [UniqueNumberGenerator].
 */
class UniqueNumberGeneratorTest {

    private val generator = UniqueNumberGenerator()

    @Test
    fun `генерация корректного количества чисел`() {
        val result = generator.generate(100, 1, 10000)
        assertTrue(result.success)
        assertEquals(100, result.numbers.size)
    }

    @Test
    fun `все сгенерированные числа уникальны`() {
        val result = generator.generate(5000, 1, 10000)
        assertTrue(result.success)
        assertEquals(result.numbers.size, result.numbers.toSet().size)
    }

    @Test
    fun `все числа попадают в заданный диапазон`() {
        val result = generator.generate(1000, 50, 150)
        assertTrue(result.success)
        result.numbers.forEach { assertTrue(it in 50..150) }
    }

    @Test
    fun `плотный диапазон - заполнение всего пространства`() {
        // Требуется ровно столько чисел, сколько их в диапазоне.
        val result = generator.generate(10, 1, 10)
        assertTrue(result.success)
        assertEquals((1..10).toSet(), result.numbers.toSet())
    }

    @Test
    fun `ошибка - диапазон меньше количества`() {
        // От 5 до 10 это 6 чисел, а запрошено 40.
        val result = generator.generate(40, 5, 10)
        assertFalse(result.success)
        assertTrue(result.error.isNotEmpty())
    }

    @Test
    fun `ошибка - минимум больше максимума`() {
        val result = generator.generate(5, 100, 10)
        assertFalse(result.success)
        assertTrue(result.error.isNotEmpty())
    }

    @Test
    fun `ошибка - количество меньше минимального`() {
        val result = generator.generate(0, 1, 100)
        assertFalse(result.success)
    }

    @Test
    fun `ошибка - количество больше максимального`() {
        val result = generator.generate(10001, 1, 100000)
        assertFalse(result.success)
    }

    @Test
    fun `генерация максимального количества работает`() {
        val result = generator.generate(10000, 1, 10000)
        assertTrue(result.success)
        assertEquals(10000, result.numbers.size)
        assertEquals(result.numbers.size, result.numbers.toSet().size)
    }

    @Test
    fun `отрицательный диапазон обрабатывается корректно`() {
        val result = generator.generate(50, -100, -1)
        assertTrue(result.success)
        assertEquals(50, result.numbers.size)
        result.numbers.forEach { assertTrue(it in -100..-1) }
    }

    @Test
    fun `граничный случай - одно число в диапазоне из одного значения`() {
        val result = generator.generate(1, 7, 7)
        assertTrue(result.success)
        assertEquals(listOf(7), result.numbers)
    }
}
