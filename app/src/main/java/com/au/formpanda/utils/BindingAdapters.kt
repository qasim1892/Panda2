/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.utils

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.text.Html
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.util.Base64
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatTextView
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.net.toUri
import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.custemviews.CustomOtpView
import com.au.formpanda.extensions.getColorCompat
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.isBase64Image
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.chat.ui.ChatAdapter
import com.au.formpanda.feature.home.ui.adapter.JobsAdapter
import com.au.formpanda.feature.home.ui.adapter.NavigationMenuAdapter
import com.au.formpanda.feature.joboverview.ui.adapter.BatteryAdapter
import com.au.formpanda.feature.joboverview.ui.adapter.BrandAdapter
import com.au.formpanda.feature.joboverview.ui.adapter.InverterAdapter
import com.au.formpanda.feature.joboverview.ui.adapter.SolarAdapter
import com.au.formpanda.feature.linkeddevices.ui.ActiveDevicesAdapter
import com.au.formpanda.feature.notification.ui.NotificationAdapter
import com.au.formpanda.feature.profile.ui.ProfileAdapter
import com.au.formpanda.feature.reqsbarcode.ui.adapter.ReqsBarcodeAdapter
import com.au.formpanda.feature.reqsbarcodephoto.ui.adapter.ReqsBarcodePhotoAdapter
import com.au.formpanda.feature.reqsphotos.ui.adapter.ReqsPhotosAdapter
import com.au.formpanda.feature.resources.ui.ResourceAdapter
import com.au.formpanda.feature.signaturedetails.ui.adapter.SignatureDetailsAdapter
import com.au.formpanda.feature.signup.ui.adapter.PlaceAdapter
import com.au.formpanda.utils.enums.JobStatusKeys
import com.bumptech.glide.Glide
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File


object BindingAdapters {
    @JvmStatic
    @BindingAdapter("loadImageResource")
    fun loadImageResource(imageView: ImageView, image: Int) {
        imageView.setImageResource(image)
    }

    @JvmStatic
    @BindingAdapter("loadImageFile")
    fun loadImageFile(imageView: ImageView, file: File?) {
        val placeholder = R.drawable.ic_placeholder
        if (file != null && file.exists()) {
            Glide.with(imageView.context).load(file).placeholder(placeholder).error(placeholder)
                .into(imageView)
        } else {
            imageView.setImageResource(placeholder)
        }
    }

    @JvmStatic
    @BindingAdapter("setLinearVerticalAdapter")
    fun <T> setLinearVerticalAdapter(recyclerView: RecyclerView, adapter: T) {
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager =
            LinearLayoutManager(recyclerView.context, LinearLayoutManager.VERTICAL, false)
        when (adapter) {
            is JobsAdapter -> recyclerView.adapter = adapter
            is ProfileAdapter -> recyclerView.adapter = adapter
            is ResourceAdapter -> recyclerView.adapter = adapter
            is ChatAdapter -> recyclerView.adapter = adapter
            is NotificationAdapter -> recyclerView.adapter = adapter
            is ActiveDevicesAdapter -> recyclerView.adapter = adapter
            is NavigationMenuAdapter -> recyclerView.adapter = adapter
            is ReqsBarcodeAdapter -> recyclerView.adapter = adapter
            is SignatureDetailsAdapter -> recyclerView.adapter = adapter
            is PlaceAdapter -> recyclerView.adapter = adapter
            else -> throw UnsupportedOperationException("Adapter not found in setLinearVerticalAdapter method of BindingAdapters")
        }
    }

    @JvmStatic
    @BindingAdapter("setLinearHorizontalAdapter")
    fun <T> setLinearHorizontalAdapter(recyclerView: RecyclerView, adapter: T) {
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager =
            LinearLayoutManager(recyclerView.context, LinearLayoutManager.HORIZONTAL, false)
        when (adapter) {
            is SolarAdapter -> recyclerView.adapter = adapter
            is InverterAdapter -> recyclerView.adapter = adapter
            is BatteryAdapter -> recyclerView.adapter = adapter
            is BrandAdapter -> recyclerView.adapter = adapter
            else -> throw UnsupportedOperationException("Adapter not found in setLinearHorizontalAdapter method of BindingAdapters")
        }
    }

    @JvmStatic
    @BindingAdapter("setGridSpan3Adapter")
    fun <T> setGridSpan3Adapter(recyclerView: RecyclerView, adapter: T) {
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = GridLayoutManager(recyclerView.context, 3)
        when (adapter) {
            is ReqsPhotosAdapter -> recyclerView.adapter = adapter
            is ReqsBarcodePhotoAdapter -> recyclerView.adapter = adapter
            else -> throw UnsupportedOperationException("Adapter not found in setGridSpan2Adapter method of BindingAdapters")
        }
    }

    @JvmStatic
    @BindingAdapter("setError")
    fun setError(editText: EditText, error: MutableLiveData<String>) {
        editText.error = error.value
    }

    @JvmStatic
    @BindingAdapter(
        value = ["loadFilePreview", "placeholder", "photoUrl"], requireAll = false
    )
    fun loadFilePreview(
        imageView: ImageView, filePath: String?, placeholder: Int?=null, photoUrl: String?
    ) {
        val placeHolderResId = placeholder.safeUnwrap()

        val source = when {
            !filePath.isNullOrEmpty() -> filePath
            !photoUrl.isNullOrEmpty() -> photoUrl
            else -> null
        }

        if (source.isNullOrEmpty()) {
            imageView.setImageResource(placeHolderResId)
            return
        }

        if (source.isBase64Image()) {
            loadBase64Image(imageView, source, R.drawable.ic_placeholder)
            return
        }

        if (source.startsWith("http", true) && !source.endsWith(".pdf", true)) {
            Glide.with(imageView.context).load(source).placeholder(R.drawable.ic_placeholder)
                .error(placeHolderResId).fitCenter().into(imageView)
            return
        }

        if (source.endsWith(".pdf", true) || File(source).extension.equals("pdf", true)) {
            loadPdfThumbnail(imageView, source)
            return
        }


        Glide.with(imageView.context).load(source).placeholder(placeHolderResId)
            .error(placeHolderResId).fitCenter().into(imageView)
    }

    private fun loadBase64Image(imageView: ImageView, base64: String, placeholder: Int) {
        try {
            val decodedBytes = Base64.decode(base64, Base64.DEFAULT)
            Glide.with(imageView.context).asBitmap().load(decodedBytes).placeholder(placeholder)
                .error(placeholder).fitCenter().into(imageView)
        } catch (_: Exception) {
            imageView.setImageResource(placeholder)
        }
    }

    private fun loadPdfThumbnail(imageView: ImageView, source: String) {
        val context = imageView.context

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val file = if (source.startsWith("http", true)) {
                    // Download into temp file
                    val url = java.net.URL(source)
                    val tempFile = File.createTempFile("pdf_preview", ".pdf", context.cacheDir)
                    tempFile.outputStream().use { it.write(url.readBytes()) }
                    tempFile
                } else {
                    File(source)
                }

                val bitmap = renderPdfFirstPage(file)

                imageView.post {
                    if (bitmap != null) imageView.setImageBitmap(bitmap)
                    else imageView.setImageResource(R.drawable.ic_pdf_icon)
                }

            } catch (_: Exception) {
                imageView.post { imageView.setImageResource(R.drawable.ic_pdf_icon) }
            }
        }
    }
    @JvmStatic
    @BindingAdapter("signatureBackground")
    fun View.setSignatureBackground(image: String?) {
        background = if (!image.isNullOrEmpty()) {
            ContextCompat.getDrawable(context, R.drawable.bg_white_light_dark)
        } else {
            null
        }
    }
    /** Helper: Render first page of PDF file as Bitmap */
    private fun renderPdfFirstPage(file: File): Bitmap? {
        return try {
            val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(descriptor)
            val page = renderer.openPage(0)
            val bitmap = createBitmap(page.width, page.height)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            renderer.close()
            descriptor.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    @JvmStatic
    @BindingAdapter("loadSignatureImage")
    fun ImageView.loadSignatureImage(signatureImage: String?) {
        if (signatureImage.isNullOrEmpty()) {
            setBackgroundResource(0) //
            setImageDrawable(null)
            return
        }

        setBackgroundResource(R.drawable.draw_signature_bg)

        Glide.with(this.context).load(signatureImage).placeholder(R.drawable.loading).into(this)
    }

    @JvmStatic
    @BindingAdapter("setRecyclerViewLayoutManager")
    fun setRecyclerViewLayoutManager(recyclerView: RecyclerView, isTablet: Boolean) {
        val layoutManager = if (isTablet) {
            GridLayoutManager(recyclerView.context, 7)
        } else {
            LinearLayoutManager(recyclerView.context, LinearLayoutManager.HORIZONTAL, false)
        }
        recyclerView.layoutManager = layoutManager
    }

    @JvmStatic
    @BindingAdapter("loadDrawable")
    fun loadDrawable(imageView: ImageView, drawableResId: Int) {
        Glide.with(imageView.context).load(drawableResId).into(imageView)
    }

    @JvmStatic
    @BindingAdapter("android:htmlText")
    fun setHtmlTextValue(textView: TextView, htmlText: String?) {
        if (htmlText == null) return

        val result: Spanned = Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY)
        textView.text = result
        textView.movementMethod = LinkMovementMethod.getInstance()
        textView.linksClickable = true
        textView.setLinkTextColor(textView.context.getColorCompat(color = R.color.link_color))
    }

    @JvmStatic
    @BindingAdapter("android:setDrawable")
    fun setImageDrawable(view: ImageView, drawable: Drawable?) {
        view.setImageDrawable(drawable)
    }

    @BindingAdapter("textColor")
    fun setTextColor(textView: TextView, colorResId: Int) {
        textView.setTextColor(ContextCompat.getColor(textView.context, colorResId))
    }

    @JvmStatic
    @BindingAdapter("android:textviewVisibilityInvisible")
    fun setImageViewVisibilityInvisible(textView: TextView, text: String?) {
        if (text.isNullOrEmpty()) {
            textView.invisible()
        } else {
            textView.visible()
        }
    }
    @JvmStatic
    @BindingAdapter("android:textviewVisibilityGone")
    fun setImageViewVisibilityGone(textView: TextView, text: String?) {
        if (text.isNullOrEmpty()) {
            textView.gone()
        } else {
            textView.visible()
        }
    }

    @JvmStatic
    @BindingAdapter("android:imageviewVisibility")
    fun setImageViewVisibility(imageView: ImageView, text: String?) {
        if (text.isNullOrEmpty()) {
            imageView.gone()
        } else {
            imageView.visible()
        }
    }


    @JvmStatic
    @BindingAdapter("app:versionText")
    fun setVersionText(view: AppCompatTextView, version: String) {
        view.setSafeText("V$version")
    }

    @JvmStatic
    @BindingAdapter("onCheckedChanged")
    fun SwitchCompat.setOnCheckedChanged(listener: ((Boolean) -> Unit)?) {
        setOnCheckedChangeListener { _, isChecked ->
            listener?.invoke(isChecked)
        }
    }

    @JvmStatic
    @BindingAdapter("setText")
    fun setText(view: TextView, value: Int?) {
        view.setSafeText(value.toStringOrEmpty())
    }

    @JvmStatic
    @BindingAdapter("android:backgroundTint")
    fun setBackgroundTint(view: View, color: Int?) {
        color?.let {
            view.backgroundTintList = ColorStateList.valueOf(color)
        }
    }

    @JvmStatic
    @BindingAdapter("jobStatusId", "newColor", "finalisedColor", "isDatInQueueColor")
    fun setJobStatusDrawable(
        textView: TextView,
        visitId: Int?,
        newColor: Int?,
        finalisedColor: Int?,
        isDatInQueueColor: Boolean?,
    ) {
        if (!isDatInQueueColor.safeUnwrap()) {
            textView.setTextColor(ContextCompat.getColor(textView.context, R.color.orange))
            return
        }
        val color = when (visitId) {
            JobStatusKeys.NEW.value -> {
                newColor
            }

            JobStatusKeys.FINALISED.value -> {
                finalisedColor

            }

            else -> null
        }
        textView.setTextColor(color.safeUnwrap())

    }

    @JvmStatic
    @BindingAdapter("openEmailIntent")
    fun View.openEmailIntent(emailAddress: String?) {
        emailAddress?.let {
            setOnClickListener {
                if (emailAddress.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(emailAddress.trim())
                        .matches()
                ) {
                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                        data = "mailto:$emailAddress".toUri()
                        putExtra(Intent.EXTRA_SUBJECT, "")
                        putExtra(Intent.EXTRA_TEXT, "")
                    }
                    try {
                        context.startActivity(Intent.createChooser(emailIntent, "Send email via"))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else {
                    Toast.makeText(context, "Email address is invalid or empty", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }

    @JvmStatic
    @BindingAdapter("openDialPad")
    fun View.openDialPad(phoneNumber: String?) {
        phoneNumber?.let {
            setOnClickListener {
                if (phoneNumber.isNotBlank()) {
                    val dialIntent =
                        Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phoneNumber.trim(), null))
                    if (dialIntent.resolveActivity(context.packageManager) != null) {
                        try {
                            context.startActivity(dialIntent)
                        } catch (exception: SecurityException) {
                            logCrashlytics(
                                throwable = exception,
                                tag = "openDialPad",
                                message = "openDialPad failed"
                            )
                        }
                    } else {
                        Toast.makeText(context, "No dialer app found", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    @JvmStatic
    @BindingAdapter("openGoogleMapsForNavigation")
    fun View.openGoogleMapsForNavigation(destinationAddress: String?) {
        destinationAddress?.let { address ->
            setOnClickListener {
                val gmmIntentUri = "google.navigation:q=$address".toUri()
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                    setPackage("com.google.android.apps.maps")
                }
                if (mapIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(mapIntent)
                } else {
                    Toast.makeText(context, "Google Maps is not installed", Toast.LENGTH_SHORT)
                        .show()
                }
                mapIntent.setPackage("com.google.android.apps.maps")
                context.startActivity(mapIntent)
            }
        }
    }

    @JvmStatic
    @BindingAdapter("showKeyboard")
    fun CustomOtpView.showKeyboard(shouldShow: Boolean) {
        if (shouldShow) {
            this.shouldShowKeyboard()
        }
    }
}