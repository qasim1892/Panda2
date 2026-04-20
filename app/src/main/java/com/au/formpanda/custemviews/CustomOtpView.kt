package com.au.formpanda.custemviews

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.constraintlayout.widget.ConstraintLayout
import com.au.formpanda.R
import com.au.formpanda.interfaces.OTPListener

class CustomOtpView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val editTexts: List<EditText>
    var otpListener: OTPListener? = null

    init {
        inflate(context, R.layout.custom_otp_view, this)
        editTexts = listOf(
            findViewById(R.id.editText1),
            findViewById(R.id.editText2),
            findViewById(R.id.editText3),
            findViewById(R.id.editText4),
            findViewById(R.id.editText5),
            findViewById(R.id.editText6)
        )

        setupTextWatchers()
    }

    fun shouldShowKeyboard() {
        showKeyboard(editText = editTexts[0])
    }

    private fun showKeyboard(editText: EditText) {
        editText.requestFocus()
        editText.postDelayed({
            val inputMethodManager =
                editText.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            inputMethodManager.showSoftInput(editText, 0)
        }, 200)
    }

    private fun setupTextWatchers() {
        for (i in editTexts.indices) {
            val nextEditText = editTexts.getOrNull(i + 1)
            val previousEditText = editTexts.getOrNull(i - 1)
            setTextWatcher(
                currentEditText = editTexts[i],
                nextEditText = nextEditText,
                previousEditText = previousEditText
            )
        }
    }

    fun showSuccess() {
        editTexts.forEach { it.setBackgroundResource(R.drawable.bg_otp_box_success) }
    }

    fun showError() {
        editTexts.forEach { it.setBackgroundResource(R.drawable.bg_otp_box_error) }
    }

    private fun setTextWatcher(
        currentEditText: EditText, nextEditText: EditText?, previousEditText: EditText?
    ) {
        currentEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                if (count > after) {
                    otpListener?.onBackspacePressed((s?.length ?: 0) - 1)
                    if (s?.length!! >= 0) {
                        previousEditText?.requestFocus()
                    }
                }
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                otpListener?.onInteractionListener()
                if (s?.length == 1) {
                    nextEditText?.requestFocus()
                }
                if (getOtp().length == editTexts.size) {
                    otpListener?.onOTPComplete(getOtp())
                }
            }
        })
    }

    fun getOtp(): String {
        return editTexts.joinToString(separator = "") { it.text.toString() }
    }

    fun resetOtpView() {
        editTexts.forEach { it.text.clear() }
        editTexts.first().requestFocus()
    }
}
