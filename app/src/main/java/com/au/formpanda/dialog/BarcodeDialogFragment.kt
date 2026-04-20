package com.au.formpanda.dialog

import android.content.DialogInterface
import android.view.View
import android.view.WindowManager
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.databinding.FragmentBarcodeDialogBinding
import com.au.formpanda.extensions.getStringValue
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setGoneOrVisible
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.interfaces.ManuallyEnterBarcodeDialogInterface
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import java.io.File

class BarcodeDialogFragment :
    BaseDialogFragment<FragmentBarcodeDialogBinding>(R.layout.fragment_barcode_dialog),
    ManuallyEnterBarcodeDialogInterface, OnClickListener {

    private var barcodeText: String? = ""
    private var barcodeImage: String? = ""
    private var manuallyEnterBarcodeDialogInterface: ManuallyEnterBarcodeDialogInterface? = null
    private var onDismissCallback: (() -> Unit)? = null
    private var isGallery = false

    override fun onStart() {
        super.onStart()
        dialog?.window?.setBackgroundDrawableResource(R.drawable.dialog_inset_bg)
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT
        )
        isCancelable = false
    }
    override fun init() {
        getArgument()
    }

    fun setOnDismissCallback(callback: () -> Unit) {
        onDismissCallback = callback
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        onDismissCallback?.invoke()
    }

    fun setClickListener(listener: ManuallyEnterBarcodeDialogInterface?) {
        manuallyEnterBarcodeDialogInterface = listener
    }

    private fun getArgument() {
        val mArgument = requireArguments()
        barcodeText = mArgument.getString(Keys.SCAN_BARCODE)
        barcodeImage = mArgument.getString(Keys.SCAN_IMAGE)
        isGallery = mArgument.getBoolean(Keys.IS_UPLOAD_GALLERY)
    }

    override fun onBind() {
        val imageFile = File(barcodeImage.safeUnwrap())
        binding?.apply {
            clickListener = this@BarcodeDialogFragment
            image = imageFile
            tvPleaseTryScanning.setGoneOrVisible(condition = isGallery)
            if (isGallery) {
                tvTitle.setSafeText(getString(R.string.upload_serial_number))
                icInvalidBarcode.gone()
            }
            etSerialNumber.setSafeText(barcodeText)
            etSerialNumber.setSelection(etSerialNumber.getStringValue().length)
            etSerialNumber.requestFocus()
            layoutButtons.clickListener = this@BarcodeDialogFragment
            layoutButtons.btnSave.setSafeText(getString(R.string.submit_manually))
        }
    }

    override fun setupObservers() = Unit

    override fun onClick(view: View) {
        when (view.id) {
            R.id.close -> {
                dismiss()
            }

            R.id.btn_cancel -> {
                dismiss()
            }

            R.id.btn_save -> {
                val inputBarcodeText = binding?.etSerialNumber?.getStringValue()
                if (inputBarcodeText.isNullOrEmpty()) {
                    binding?.etSerialNumber?.error = getString(R.string.please_enter_serial_number)
                } else {
                    binding?.etSerialNumber?.error = ""
                    submitManually(
                        barcodeText = inputBarcodeText, barcodeImage = barcodeImage.safeUnwrap()
                    )
                }

            }
        }
    }

    override fun submitManually(barcodeText: String, barcodeImage: String) {
        manuallyEnterBarcodeDialogInterface?.submitManually(
            barcodeText = barcodeText, barcodeImage = barcodeImage
        )
        dialog?.dismiss()
    }
}