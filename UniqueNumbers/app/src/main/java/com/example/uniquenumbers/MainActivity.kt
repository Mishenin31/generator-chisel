package com.example.uniquenumbers

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * Главный экран приложения «Генератор уникальных чисел».
 *
 * Считывает параметры (количество, минимум, максимум), вызывает
 * [UniqueNumberGenerator] и отображает результат либо сообщение об ошибке.
 */
class MainActivity : AppCompatActivity() {

    private val generator = UniqueNumberGenerator()

    private lateinit var countField: EditText
    private lateinit var minField: EditText
    private lateinit var maxField: EditText
    private lateinit var generateButton: Button
    private lateinit var resultText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        generateButton.setOnClickListener { onGenerateClicked() }
    }

    /** Связывает поля класса с элементами разметки. */
    private fun bindViews() {
        countField = findViewById(R.id.countField)
        minField = findViewById(R.id.minField)
        maxField = findViewById(R.id.maxField)
        generateButton = findViewById(R.id.generateButton)
        resultText = findViewById(R.id.resultText)
    }

    /** Обработчик нажатия кнопки «Сгенерировать». */
    private fun onGenerateClicked() {
        val count = parseInt(countField)
        val min = parseInt(minField)
        val max = parseInt(maxField)

        if (count == null || min == null || max == null) {
            showResult(getString(R.string.error_invalid_input))
            return
        }

        val result = generator.generate(count, min, max)
        if (result.success) {
            showResult(formatNumbers(result.numbers))
        } else {
            showResult(result.error)
        }
    }

    /**
     * Считывает целое число из поля ввода.
     *
     * @return число или null, если поле пустое либо содержит не число
     */
    private fun parseInt(field: EditText): Int? =
        field.text.toString().trim().toIntOrNull()

    /** Форматирует список чисел для вывода на экран. */
    private fun formatNumbers(numbers: List<Int>): String {
        val header = getString(R.string.result_header, numbers.size)
        return header + "\n" + numbers.joinToString(separator = NUMBER_SEPARATOR)
    }

    /** Выводит текст в область результата. */
    private fun showResult(message: String) {
        resultText.text = message
    }

    companion object {
        /** Разделитель чисел при выводе. */
        private const val NUMBER_SEPARATOR = ", "
    }
}
