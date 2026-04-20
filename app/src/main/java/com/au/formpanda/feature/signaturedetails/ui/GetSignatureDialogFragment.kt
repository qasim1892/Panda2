package com.au.formpanda.feature.signaturedetails.ui

import android.view.View
import android.view.WindowManager
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.databinding.FragmentGetSignatureDialogBinding
import com.au.formpanda.databinding.LayoutSendSignatureBinding
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.interfaces.ISendSignatureListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys.EMAIL
import com.au.formpanda.utils.Keys.JOB_ID
import com.au.formpanda.utils.Keys.LABEL
import com.au.formpanda.utils.Keys.MOBILE_NUM
import com.au.formpanda.utils.Keys.NAME
import com.au.formpanda.utils.Keys.SIGNATURE_TYPE_ID
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GetSignatureDialogFragment :
    BaseDialogFragment<FragmentGetSignatureDialogBinding>(R.layout.fragment_get_signature_dialog),
    OnClickListener {

    private var iSendSignatureListener: ISendSignatureListener? = null
    private var jobId: Int = 0
    private var signatureTypeId: Int = 0
    private var sendTo: Int = 1 //byDefault email
    private var email: String = ""
    private var mobileNum: String = ""
    private var label: String = ""
    private var fullName: String = ""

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

    override fun onBind() {
        binding?.apply {
            clickListener = this@GetSignatureDialogFragment
            name = fullName

            layoutEmail.rbEmailSms.isChecked = true

            tvEmailSms.setSafeText(getString(R.string.email_to, email))
            tvTitle.setSafeText(getString(R.string.get_signature_name, label))

            layoutEmail.setup(
                drawable = R.drawable.ic_mail_sign,
                typeLabel = getString(R.string.mail),
                onClick = { clickOnMail() })

            layoutSms.setup(
                drawable = R.drawable.ic_sms,
                typeLabel = getString(R.string.sms),
                onClick = { clickOnSms() })
        }
    }

    override fun setupObservers() = Unit

    fun setClickListener(listener: ISendSignatureListener?) {
        iSendSignatureListener = listener
    }

    private fun getArgument() {
        val mArgument = requireArguments()
        fullName = mArgument.getString(NAME, "")
        label = mArgument.getString(LABEL, "")
        mobileNum = mArgument.getString(MOBILE_NUM, "")
        email = mArgument.getString(EMAIL, "")
        jobId = mArgument.getInt(JOB_ID)
        signatureTypeId = mArgument.getInt(SIGNATURE_TYPE_ID)
    }

    private fun LayoutSendSignatureBinding.setup(
        drawable: Int, typeLabel: String, onClick: () -> Unit
    ) {
        imvIcon.setImageResource(drawable)
        typeName = typeLabel
        rootLayout.setOnClickListener { onClick() }
        rbEmailSms.setOnClickListener { onClick() }
    }

    private fun clickOnMail() {
        binding?.apply {
            layoutSms.rbEmailSms.isChecked = false
            layoutEmail.rbEmailSms.isChecked = true
            sendTo = 1 //for email send type is 1
            tvEmailSms.setSafeText(getString(R.string.email_to, email))
        }
    }

    private fun clickOnSms() {
        binding?.apply {
            layoutEmail.rbEmailSms.isChecked = false
            layoutSms.rbEmailSms.isChecked = true
            sendTo = 2 //for mobile send type is 2
            tvEmailSms.setSafeText(getString(R.string.sms_to, mobileNum))
        }
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.btn_send -> {
                iSendSignatureListener?.sendSignature(
                    signatureTypeId = signatureTypeId, jobId = jobId, sendTo = sendTo
                )
                dialog?.dismiss()
            }

            R.id.close -> {
                dialog?.dismiss()
            }
        }
    }

}

