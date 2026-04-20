/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.extensions

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.provider.Settings
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.URLSpan
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import com.au.formpanda.R
import com.au.formpanda.utils.Utils.DATE_FORMAT_WITH_SECONDS
import com.au.formpanda.utils.Utils.DISPLAY_DATE_FORMAT
import com.au.formpanda.utils.Utils.INPUT_DATE_FORMAT
import java.io.File
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

fun Uri?.toStringValue(): String {
    return this.toString()
}

fun EditText.setSafeText(text: String?) {
    this.setText(text.orEmpty())
}

fun TextView.setSafeText(text: String?) {
    this.text = text.orEmpty()
}

fun String.ignoreCase(): String {
    return this.lowercase(Locale.getDefault())
}

fun String.isValidEmail(): Boolean {
    val emailRegex = Regex("^[A-Z0-9a-z._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")
    return emailRegex.matches(this)
}

fun String.isValidNumber(): Boolean {
    val numberRegex = Regex("^4\\d{8}\$")
    return numberRegex.matches(this)
}

fun String.isValidPassword(): Boolean {
    val passwordRegex =
        Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*#?&])[A-Za-z\\d@\$!%*#?&]{8,}\$")
    return passwordRegex.matches(this)
}

fun EditText.getStringValue(): String {
    return this.text.toString().safeUnwrap()
}

fun String.isYearLessThan1900(inputPattern: String): Boolean {
    return try {
        val inputFormat = SimpleDateFormat(inputPattern, Locale.getDefault())
        inputFormat.isLenient = false
        val parsedDate = inputFormat.parse(this)

        val calendar = Calendar.getInstance().apply { time = parsedDate!! }
        calendar.get(Calendar.YEAR) < 1900
    } catch (_: ParseException) {
        true
    }
}

fun String.parseInputDateToCustomFormat(
    inputPattern: String = INPUT_DATE_FORMAT, outputPattern: String
): String {
    val locale = Locale.ENGLISH
    val inputFormat = SimpleDateFormat(inputPattern, locale)
    val outputFormat = SimpleDateFormat(outputPattern, locale)
    outputFormat.isLenient = false

    val date: Date?
    var str: String? = null
    try {
        date = inputFormat.parse(this)
        str = date?.let { outputFormat.format(it) }
    } catch (e: ParseException) {
        e.printStackTrace()
    }
    return str.safeUnwrap()
}

@SuppressLint("HardwareIds")
fun Context.getAndroidId(): String {
    return try {
        Settings.Secure.getString(this.contentResolver, Settings.Secure.ANDROID_ID)
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}

fun Context.getDeviceName(): String {
    return try {
        Settings.Global.getString(contentResolver, "device_name")
    } catch (e: Exception) {
        e.printStackTrace()
        ""
    }
}

fun String.isBase64Image(): Boolean {
    val base64ImagePattern =
        Regex("^(data:image/(jpeg|png|gif|webp);base64,|/9j|iVBORw0KGgo|R0lGODlh|UklGR|AAABAAE)")
    return base64ImagePattern.containsMatchIn(this)
}


fun String.isHttpUrl(): Boolean {
    return this.startsWith("http://") || this.startsWith("https://")
}

fun CharSequence?.safeToString(): String {
    return this?.toString() ?: ""
}

fun Double?.safeToString(): String {
    return this?.toString() ?: ""
}

fun String.getFileExtension(): String {
    return this.substringAfterLast('.', "")
}

fun String.isImage(): Boolean {
    return this.equals("jpg", ignoreCase = true) || this.equals(
        "jpeg", ignoreCase = true
    ) || this.equals("png", ignoreCase = true) || this.equals(
        "gif", ignoreCase = true
    ) || this.equals("bmp", ignoreCase = true)
}

fun Context.getFormattedString(text: Int, formattedTxt: Int): String {
    return String.format(getString(text), getString(formattedTxt))
}

fun String?.formatToDisplayDate(na: String? = ""): String {
    val formattedDate = this?.parseInputDateToCustomFormat(outputPattern = DISPLAY_DATE_FORMAT)
    return if (formattedDate.isNullOrEmpty() || formattedDate.isYearLessThan1900(DISPLAY_DATE_FORMAT)) {
        na.safeUnwrap()
    } else {
        formattedDate
    }
}

fun String.toDate(format: String): Date {
    val sdf = SimpleDateFormat(format, Locale.getDefault())
    return sdf.parse(this) ?: Date()
}

fun String.stringToMilliseconds(pattern: String, zoneId: TimeZone = TimeZone.getDefault()): Long? {
    return try {
        val formatter = SimpleDateFormat(pattern, Locale.getDefault())
        formatter.timeZone = zoneId
        val date = formatter.parse(this)
        date?.time
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun String.Companion.identifier(): String {
    return UUID.randomUUID().toString()
}

fun TextView.setHtmlTextWithLinks(
    @StringRes htmlTextRes: Int,
    vararg formatUrls: String,
    @ColorRes linkColorRes: Int = R.color.link_color,
    onLinkClick: (String) -> Unit = {}
) {
    val formattedText = context.getString(htmlTextRes, *formatUrls)
    val spanned = HtmlCompat.fromHtml(formattedText, HtmlCompat.FROM_HTML_MODE_LEGACY)
    val spannableString = SpannableString(spanned)
    val linkColor = ContextCompat.getColor(context, linkColorRes)

    spannableString.getSpans(0, spannableString.length, URLSpan::class.java).forEach { urlSpan ->
        val start = spannableString.getSpanStart(urlSpan)
        val end = spannableString.getSpanEnd(urlSpan)
        val flags = spannableString.getSpanFlags(urlSpan)
        val url = urlSpan.url

        spannableString.removeSpan(urlSpan)
        spannableString.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                onLinkClick(url)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.color = linkColor
                ds.isUnderlineText = true
            }
        }, start, end, flags)
    }

    text = spannableString
    movementMethod = LinkMovementMethod.getInstance()
}


fun String.toLocalTimeFromUtc(
    inputFormat: String = INPUT_DATE_FORMAT,
    outputFormat: String = DATE_FORMAT_WITH_SECONDS,
    locale: Locale = Locale.ENGLISH
): String {
    return try {
        val utcFormat = SimpleDateFormat(inputFormat, locale).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

        val localFormat = SimpleDateFormat(outputFormat, locale).apply {
            timeZone = TimeZone.getDefault()
        }

        val date = utcFormat.parse(this)
        date?.let { localFormat.format(it) } ?: ""
    } catch (_: Exception) {
        ""
    }
}
fun Context.getFileFromUri(uri: Uri): File? {
    // If it's a file URI, directly return the file
    if (uri.scheme == "file") {
        return File(uri.path ?: return null)
    }

    // If it's a content URI, try to copy to cache and return
    return try {
        val fileName = getFileName(uri) ?: return null
        val inputStream = contentResolver.openInputStream(uri) ?: return null
        val tempFile = File(cacheDir, fileName)
        tempFile.outputStream().use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        tempFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun Context.getFileName(uri: Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            if (it.moveToFirst()) {
                val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    result = it.getString(nameIndex)
                }
            }
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/')
        if (cut != null && cut != -1) {
            result = result.substring(cut + 1)
        }
    }
    return result
}

fun ByteArray.decodeSmart(): String {
    return try {
        val utf8 = String(this, Charsets.UTF_8)
        if (utf8.contains('\uFFFD')) {
            // Contains replacement char (�) → invalid UTF-8, fallback
            String(this, Charsets.ISO_8859_1)
        } else {
            utf8
        }
    } catch (_: Exception) {
        String(this, Charsets.ISO_8859_1)
    }
}

fun splitBase64IntoParts(base64: String, chunkSize: Int = base64.length / 3): Triple<String, String, String> {
    val part1 = base64.take(chunkSize)
    val part2 = base64.substring(chunkSize, chunkSize * 2)
    val part3 = base64.substring(chunkSize * 2)
    return Triple(part1, part2, part3)
}

fun mergeBase64Parts(part1: String?, part2: String?, part3: String?): String {
    return listOfNotNull(part1, part2, part3).joinToString("")
}

