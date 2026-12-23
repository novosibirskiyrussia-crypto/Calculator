package dev.dart.calculator.ui

import dev.dart.calculator.data.Lang
import dev.dart.calculator.logic.CalcError

data class Strings(
    val settings: String, val theme: String, val auto: String, val light: String, val dark: String,
    val dynamic: String, val accent: String, val language: String, val angle: String,
    val deg: String, val rad: String, val glass: String, val glassHint: String,
    val nothingTheme: String, val nothingHint: String,
    val tabCalculator: String, val tabSettings: String, val tabAbout: String,
    val license: String, val author: String, val channel: String, val sourceCode: String,
    val licenseTapHint: String, val version: String,
    val errSyntax: String, val errZero: String, val errDomain: String, val errOverflow: String,
    val about: String,
    val history: String, val clearHistory: String, val historyEmpty: String
)

private val EN = Strings(
    "Settings", "Theme", "Auto", "Light", "Dark", "Material You", "Accent", "Language", "Angle unit",
    "DEG", "RAD", "Liquid Glass", "Translucent panels over a blurred background",
    "Nothing Design", "Monochrome black & white theme",
    "Calculator", "Settings", "About",
    "License", "Author", "Channel", "Source code",
    "Tap to see the logo", "Version",
    "Invalid expression", "Division by zero", "Out of domain", "Number too large",
    "Material Calculator · GPL 3.0",
    "History", "Clear", "No calculations yet"
)
private val RU = Strings(
    "Настройки", "Тема", "Авто", "Светлая", "Тёмная", "Material You", "Акцент", "Язык", "Углы",
    "Град", "Рад", "Liquid Glass", "Полупрозрачные панели поверх размытого фона",
    "Nothing Design", "Монохромная чёрно-белая тема",
    "Калькулятор", "Настройки", "О калькуляторе",
    "Лицензия", "Автор", "Канал", "Исходный код",
    "Нажми, чтобы увидеть логотип", "Версия",
    "Ошибка выражения", "Деление на ноль", "Вне области определения", "Слишком большое число",
    "Material Calculator · GPL 3.0",
    "История", "Очистить", "Пока нет вычислений"
)
private val UK = Strings(
    "Налаштування", "Тема", "Авто", "Світла", "Темна", "Material You", "Акцент", "Мова", "Кути",
    "Град", "Рад", "Liquid Glass", "Напівпрозорі панелі поверх розмитого фона",
    "Nothing Design", "Монохромна чорно-біла тема",
    "Калькулятор", "Налаштування", "Про калькулятор",
    "Ліцензія", "Автор", "Канал", "Вихідний код",
    "Натисни, щоб побачити логотип", "Версія",
    "Помилка виразу", "Ділення на нуль", "Поза областю визначення", "Занадто велике число",
    "Material Calculator · GPL 3.0",
    "Історія", "Очистити", "Обчислень поки немає"
)

fun stringsFor(lang: Lang): Strings = when (lang) {
    Lang.EN -> EN; Lang.RU -> RU; Lang.UK -> UK
}

fun errorText(e: CalcError, l: Strings): String = when (e) {
    CalcError.SYNTAX, CalcError.EMPTY -> l.errSyntax
    CalcError.DIV_ZERO -> l.errZero
    CalcError.DOMAIN -> l.errDomain
    CalcError.OVERFLOW -> l.errOverflow
}
