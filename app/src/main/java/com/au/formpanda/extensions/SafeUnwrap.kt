package com.au.formpanda.extensions


fun Double?.safeUnwrap(def: Double = 0.0): Double {
    return this ?: def
}

fun Long?.safeUnwrap(def: Long = 0L): Long {
    return this ?: def
}

fun Float?.safeUnwrap(def: Float = 0f): Float {
    return this ?: def
}

fun String?.safeUnwrap(def: String = ""): String {
    return this ?: def
}

fun Int?.safeUnwrap(def: Int = 0): Int {
    return this ?: def
}

fun Boolean?.safeUnwrap(def: Boolean = false): Boolean {
    return this ?: def
}

fun <T> List<T>?.safeUnwrap(def: List<T> = listOf()): List<T> {
    return this ?: def
}

fun <T> ArrayList<T>?.safeUnwrap(def: ArrayList<T> = arrayListOf()): ArrayList<T> {
    return this ?: def
}

fun String?.safeToInt(defaultValue: Int = 0): Int {
    return this?.toIntOrNull() ?: defaultValue
}
fun Float?.toSafeInt(default: Int = 0): Int {
    return this?.toInt() ?: default
}
fun Double?.safeToInt(defaultValue: Int = 0): Int {
    return this?.toInt() ?: defaultValue
}

fun Int?.toStringOrEmpty(): String {
    return this?.toString() ?: ""
}

fun Double?.roundToOneDecimalPlace(): Double {
    if (this == null) return 0.0
    return kotlin.math.round(this * 10) / 100.0
}
fun String?.isInvalidBase64(): Boolean {
    return this.isNullOrEmpty()
}
