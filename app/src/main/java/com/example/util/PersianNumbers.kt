package com.example.util

private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun Int.toPersianDigits(): String = toString().toPersianDigits()

fun String.toPersianDigits(): String {
  val sb = StringBuilder(length)
  for (ch in this) {
    when (ch) {
      in '0'..'9' -> sb.append(persianDigits[ch - '0'])
      else -> sb.append(ch)
    }
  }
  return sb.toString()
}

fun String.normalizeDigits(): String {
  val sb = StringBuilder(length)
  for (ch in this) {
    when (ch) {
      in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
      in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
      '−' -> sb.append('-')
      ',', '٬', ' ' -> Unit
      else -> sb.append(ch)
    }
  }
  return sb.toString()
}

fun parseScoreInput(raw: String): Int? {
  val normalized = raw.trim().normalizeDigits()
  if (normalized.isEmpty()) return null
  return normalized.toIntOrNull()
}

fun formatSignedPersian(value: Int): String {
  return if (value < 0) {
    "−${(-value).toPersianDigits()}"
  } else {
    value.toPersianDigits()
  }
}
