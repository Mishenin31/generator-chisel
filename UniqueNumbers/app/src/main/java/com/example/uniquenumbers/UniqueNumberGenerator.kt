package com.example.uniquenumbers

import kotlin.random.Random

/**
 * Результат запроса на генерацию уникальных чисел.
 *
 * @property success признак успешного выполнения
 * @property numbers сгенерированные числа (валидны при success == true)
 * @property error   текст ошибки (валиден при success == false)
 */
data class GenerationResult(
    val success: Boolean,
    val numbers: List<Int> = emptyList(),
    val error: String = ""
)

/**
 * Класс, реализующий генерацию заданного количества уникальных случайных
 * чисел в указанном диапазоне.
 *
 * Уникальность обеспечивается с помощью [HashSet]: проверка наличия числа и
 * его добавление выполняются за константное время O(1), без перебора всех
 * ранее сгенерированных значений.
 *
 * Для плотных запросов (когда требуется значительная доля всех чисел
 * диапазона) применяется перемешивание полного набора значений — это
 * гарантирует линейное время и отсутствие повторных «промахов», характерных
 * для случайной выборки при высокой плотности заполнения.
 */
class UniqueNumberGenerator(private val random: Random = Random.Default) {

    /**
     * Проверяет корректность параметров и генерирует уникальные числа.
     *
     * @param count количество чисел для генерации
     * @param min   минимальное значение диапазона (включительно)
     * @param max   максимальное значение диапазона (включительно)
     * @return [GenerationResult] с числами или описанием ошибки
     */
    fun generate(count: Int, min: Int, max: Int): GenerationResult {
        val validationError = validate(count, min, max)
        if (validationError != null) {
            return GenerationResult(success = false, error = validationError)
        }

        val numbers = generateNumbers(count, min, max)
        return GenerationResult(success = true, numbers = numbers)
    }

    /**
     * Проверяет корректность входных параметров.
     *
     * @return текст ошибки или null, если параметры корректны
     */
    private fun validate(count: Int, min: Int, max: Int): String? {
        if (count < MIN_COUNT || count > MAX_COUNT) {
            return "Количество чисел должно быть от $MIN_COUNT до $MAX_COUNT"
        }
        if (min > max) {
            return "Минимальное значение не может быть больше максимального"
        }
        val rangeSize = rangeSize(min, max)
        if (rangeSize < count) {
            return "В диапазоне [$min; $max] недостаточно чисел: " +
                "доступно $rangeSize, требуется $count"
        }
        return null
    }

    /**
     * Возвращает количество целых чисел в диапазоне [min; max] включительно.
     * Вычисление выполняется в Long во избежание переполнения Int.
     */
    private fun rangeSize(min: Int, max: Int): Long =
        max.toLong() - min.toLong() + RANGE_INCLUSIVE_OFFSET

    /**
     * Выбирает стратегию генерации в зависимости от плотности запроса и
     * возвращает список уникальных чисел.
     */
    private fun generateNumbers(count: Int, min: Int, max: Int): List<Int> {
        val rangeSize = rangeSize(min, max)
        val isDense = count.toDouble() >= rangeSize * DENSITY_THRESHOLD
        return if (isDense) {
            generateByShuffle(count, min, max)
        } else {
            generateBySampling(count, min, max)
        }
    }

    /**
     * Стратегия для разреженных запросов: случайная выборка с проверкой
     * уникальности через [HashSet] за O(1) на элемент.
     */
    private fun generateBySampling(count: Int, min: Int, max: Int): List<Int> {
        val seen = HashSet<Int>(expectedCapacity(count))
        val result = ArrayList<Int>(count)
        while (result.size < count) {
            val candidate = random.nextInt(min, max + RANGE_INCLUSIVE_OFFSET.toInt())
            // add() возвращает false, если число уже присутствует — повтор отбрасывается.
            if (seen.add(candidate)) {
                result.add(candidate)
            }
        }
        return result
    }

    /**
     * Стратегия для плотных запросов: формируется полный набор чисел
     * диапазона, перемешивается (Фишер—Йетс) и берётся первые count чисел.
     */
    private fun generateByShuffle(count: Int, min: Int, max: Int): List<Int> {
        val pool = ArrayList<Int>(rangeSize(min, max).toInt())
        for (value in min..max) {
            pool.add(value)
        }
        pool.shuffle(random)
        return pool.subList(FIRST_INDEX, count).toList()
    }

    /**
     * Вычисляет начальную ёмкость HashSet с учётом коэффициента загрузки,
     * чтобы избежать рехеширования в процессе наполнения.
     */
    private fun expectedCapacity(count: Int): Int =
        (count / HASH_LOAD_FACTOR).toInt() + CAPACITY_PADDING

    companion object {
        /** Минимально допустимое количество чисел. */
        const val MIN_COUNT = 1

        /** Максимально допустимое количество чисел. */
        const val MAX_COUNT = 10_000

        /** Индекс первого элемента. */
        private const val FIRST_INDEX = 0

        /** Поправка для включения правой границы диапазона. */
        private const val RANGE_INCLUSIVE_OFFSET = 1L

        /**
         * Доля заполнения диапазона, при которой выгоднее перемешивание,
         * а не случайная выборка (0.5 = 50 %).
         */
        private const val DENSITY_THRESHOLD = 0.5

        /** Стандартный коэффициент загрузки HashSet. */
        private const val HASH_LOAD_FACTOR = 0.75

        /** Запас ёмкости HashSet. */
        private const val CAPACITY_PADDING = 1
    }
}
