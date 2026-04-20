/*
* Copyright (c) Qasim Abbasi 2023.
*/
package com.au.formpanda.extensions

import android.Manifest
import android.animation.ObjectAnimator
import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Point
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.os.Parcelable
import android.text.Editable
import android.text.Html
import android.text.InputType
import android.text.Spannable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.ImageSpan
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.au.formpanda.R
import com.au.formpanda.feature.signup.presentation.model.AddressDetails
import com.au.formpanda.utils.DataUtil
import com.google.android.libraries.places.api.model.AddressComponent
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.CoroutineContext

fun <T> Context.openActivity(it: Class<T>, extras: Bundle.() -> Unit = {}) {
    val intent = Intent(this, it)
    intent.putExtras(Bundle().apply(extras))
    startActivity(intent)
}

fun Context.hasCameraPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this, Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

fun TextView.setTextAsHtml(data: String) {
    text = Html.fromHtml(
        data, HtmlCompat.FROM_HTML_MODE_LEGACY
    )
}

fun View.visible() {
    this.visibility = View.VISIBLE
}

fun View.isVisible(): Boolean {
    return this.visibility == View.VISIBLE
}

fun View.invisible() {
    this.visibility = View.INVISIBLE
}

fun View.gone() {
    this.visibility = View.GONE
}

fun <T> T?.notNull(f: (it: T) -> Unit) {
    if (this != null) f(this)
}

fun <T> T?.isNull(f: () -> Unit) {
    if (this == null) f()
}

inline fun <reified T> Any.cast(crossinline block: (T) -> Unit) {
    (this as? T).notNull {
        block(it)
    }
}

inline fun <reified T> Any?.safeCast(): T? = this as? T

inline fun <reified T> Any.cast(crossinline block: (T) -> Unit, crossinline nullBlock: () -> Unit) {
    (this as? T).notNull {
        block(it)
    }
    (this as? T).isNull {
        nullBlock()
    }
}

fun TextView.textColor(context: Context, color: Int) {
    this.setTextColor(ContextCompat.getColor(context, color))
}

fun Context.showToast(toastMessage: CharSequence?) = Toast.makeText(
    this, toastMessage, Toast.LENGTH_SHORT
).show()


fun <T : Activity> Activity.clearAndNavigateToActivity(destinationActivity: Class<T>) {
    val intent = Intent(this, destinationActivity)
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    startActivity(intent)
    finish()
}

inline fun <reified T : Parcelable> Intent.parcelable(key: String): T? = when {
    SDK_INT >= 33 -> getParcelableExtra(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelableExtra(key) as? T
}

inline fun <reified T : Parcelable> Bundle.parcelable(key: String): T? = when {
    SDK_INT >= 33 -> getParcelable(key, T::class.java)
    else -> @Suppress("DEPRECATION") getParcelable(key) as? T
}

fun LifecycleOwner.delayOnLifecycle(
    delayInMs: Long, coroutineContext: CoroutineContext, block: () -> Unit
): Job = lifecycleScope.launch(coroutineContext) {
    delay(delayInMs)
    if (isActive) {
        block()
    } else {
        cancel()
    }
}

internal fun Context.getDrawableCompat(@DrawableRes drawable: Int): Drawable =
    requireNotNull(ContextCompat.getDrawable(this, drawable))

internal fun Context.getColorCompat(@ColorRes color: Int) = ContextCompat.getColor(this, color)
internal fun TextView.setTextColorRes(@ColorRes color: Int) =
    setTextColor(context.getColorCompat(color))

@RequiresApi(Build.VERSION_CODES.O)
fun DayOfWeek.displayText(uppercase: Boolean = false): String {
    return getDisplayName(TextStyle.SHORT, Locale.ENGLISH).let { value ->
        if (uppercase) value.uppercase(Locale.ENGLISH) else value
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun YearMonth.displayText(short: Boolean = false): String {
    return "${this.month.displayText(short = short)} ${this.year}"
}

@RequiresApi(Build.VERSION_CODES.O)
fun Month.displayText(short: Boolean = true): String {
    val style = if (short) TextStyle.SHORT else TextStyle.FULL
    return getDisplayName(style, Locale.ENGLISH)
}

@RequiresApi(Build.VERSION_CODES.R)
fun Context?.getScreenWidth(): Int {
    this?.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val display = this.display
    val size = Point()
    display.getSize(size)
    return size.x
}

@RequiresApi(Build.VERSION_CODES.R)
fun View.setCustomWidthPercentage(screenWidth: Int, percentage: Double) {
    val itemWidth = (screenWidth / percentage).toInt()
    val lp = layoutParams
    lp.width = itemWidth
    layoutParams = lp
}

fun ImageView.rotateOnClick() {
    rotateView(this)
}

private fun rotateView(view: View) {
    val rotation = ObjectAnimator.ofFloat(view, "rotation", 0f, 360f)
    rotation.duration = 1000
    rotation.interpolator = AccelerateDecelerateInterpolator()
    rotation.start()
}

fun EditText.setEditTextValue(value: String?, errorMessage: String? = null) {
    setText(value)
    error = errorMessage
}

fun ImageView.seImageResource(resourceId: Int) {
    this.setImageResource(resourceId)
}

fun EditText.limitLines(maxLines: Int) {
    this.addTextChangedListener(object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

        override fun afterTextChanged(s: Editable?) {
            s?.let {
                val lines = it.split("\n")
                if (lines.size > maxLines) {
                    val newText = StringBuilder()
                    for (i in 0 until maxLines) {
                        newText.append(lines[i])
                        if (i < maxLines - 1) {
                            newText.append("\n")
                        }
                    }
                    setText(newText.safeToString())
                    setSelection(newText.length)
                }
            }
        }
    })
}

fun Context.shareTexts(urls: List<String>) {
    val concatenatedUrls = urls.joinToString(separator = "\n")
    val intent = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, concatenatedUrls)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    this.startActivity(Intent.createChooser(intent, "Share links via"))
}


fun TextView.setHintWithImage(context: Context, drawableRes: Int, hintText: String = "") {
    val drawable: Drawable? = ContextCompat.getDrawable(context, drawableRes)
    drawable?.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
    val spannableString = SpannableString("  $hintText")
    val imageSpan = ImageSpan(drawable!!, ImageSpan.ALIGN_BOTTOM)
    spannableString.setSpan(imageSpan, 0, 1, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
    this.hint = spannableString
}

fun TextView.setTextOrImageHint(context: Context, text: String, drawableRes: Int) {
    if (text.isNotEmpty()) {
        this.text = text
    } else {
        setHintWithImage(context = context, drawableRes = drawableRes)
    }
}


fun View.showBottomMessage(message: String, textColor: Int? = R.color.white) {
    val snackBar = Snackbar.make(this, message, Snackbar.LENGTH_LONG)
        .setBackgroundTint(ContextCompat.getColor(context, R.color.black)).setDuration(1000)
        .setMaxInlineActionWidth(3000).setMaxInlineActionWidth(3000)
    textColor?.let {
        snackBar.setTextColor(ContextCompat.getColor(context, it))
    }
    snackBar.show()
}


fun CheckBox.getCheckedState(): Boolean {
    return this.isChecked
}

fun EditText.validate(
    validator: (String) -> Boolean, errorMessage: String
): Boolean {
    return if (!validator(this.getStringValue())) {
        this.error = errorMessage
        false
    } else {
        this.error = null
        true
    }
}

fun TextView.validate(
    validator: (String) -> Boolean, errorMessage: String, scrollView: ScrollView
): Boolean {
    return if (!validator(this.text.safeToString())) {
        this.error = errorMessage
        scrollView.scrollToView(this)
        false
    } else {
        this.error = null
        true
    }
}

fun ScrollView.scrollToView(targetView: View) {
    post {
        try {
            val targetRect = Rect()
            targetView.getDrawingRect(targetRect)
            offsetDescendantRectToMyCoords(targetView, targetRect)
            smoothScrollTo(0, targetRect.top - 100)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

fun TextInputLayout.validate(
    validator: (String) -> Boolean, errorMessage: String
): Boolean {
    val editText = this.editText ?: return false
    return if (!validator(editText.getStringValue())) {
        this.error = errorMessage
        false
    } else {
        this.error = null
        true
    }
}

fun Button.setEnabledState(isEnabled: Boolean, enabledColorResId: Int, disabledColorResId: Int) {
    val colorResId = if (isEnabled) enabledColorResId else disabledColorResId
    val color = ContextCompat.getColor(context, colorResId)
    setBackgroundColor(color)
    this.isEnabled = isEnabled
    this.isClickable = isEnabled
}

fun Spinner.validateSpinner(
    errorText: String?, required: Boolean = true // <-- show error message is optional
): Boolean {
    val selectedView = this.selectedView as? LinearLayout
    val textView: TextView? = selectedView?.findViewById(R.id.CntName)

    return if (this.selectedItemPosition == 0) {
        if (required) {
            textView?.error = errorText.safeUnwrap()
        } else {
            textView?.error = null
        }
        false
    } else {
        textView?.error = null
        true
    }
}


fun EditText.setCapSentences() {
    this.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
}

fun TextView.setTypefaceStyle(isBold: Boolean) {
    this.setTypeface(null, if (isBold) Typeface.BOLD else Typeface.NORMAL)
}

inline fun Context.handleDeviceId(
    deviceIdToCheck: String, logoutAction: () -> Unit, nonLogoutAction: () -> Unit
) {
    if (deviceIdToCheck == this.getAndroidId()) {
        logoutAction()
    } else {
        nonLogoutAction()
    }
}

fun Int?.toMilliseconds(fromUnit: TimeUnit = TimeUnit.MINUTES): Long? {
    return this?.let { fromUnit.toMillis(it.toLong()) }
}

fun List<AddressComponent>?.toAddressDetails(): AddressDetails {
    val addressDetails = AddressDetails()
    this?.forEach { component ->
        when {
            "street_number" in component.types -> addressDetails.streetNumber = component.name

            "route" in component.types -> {
                val (streetName, streetType) = extractStreetNameAndType(component.name)
                addressDetails.streetName = streetName
                addressDetails.streetType = streetType
            }

            "sublocality_level_1" in component.types || "locality" in component.types -> addressDetails.town =
                component.shortName

            "administrative_area_level_1" in component.types -> addressDetails.state =
                component.shortName

            "postal_code" in component.types -> addressDetails.postalCode = component.name

            "subpremise" in component.types -> addressDetails.unitNumber = component.name

            "country" in component.types -> addressDetails.country = component.name

        }

    }
    return addressDetails
}

private fun extractStreetNameAndType(route: String): Pair<String, String?> {
    val streetTypes = DataUtil.getStreetTypes()
    val routeParts = route.split(" ")
    val streetType = routeParts.find { part ->
        streetTypes.any { it.name.equals(part, ignoreCase = true) }
    }
    val streetName =
        routeParts.filterNot { it.equals(streetType, ignoreCase = true) }.joinToString(" ")
    return Pair(streetName.trim(), streetType)
}

fun ComponentActivity.onBackPressed(
    owner: LifecycleOwner = this, enabled: Boolean = true, callback: () -> Unit
) {
    this.onBackPressedDispatcher.addCallback(owner, object : OnBackPressedCallback(enabled) {
        override fun handleOnBackPressed() {
            callback()
        }
    })
}
