package com.au.formpanda.feature.signup.ui.viewholder

import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import com.au.formpanda.R

class LicenseItemViewHolder(view: View?) {
    val spinnerState: Spinner = view!!.findViewById(R.id.spinner)
    val removeButton: ImageView = view!!.findViewById(R.id.remove_icon)
    val edtLicense: EditText = view!!.findViewById(R.id.et_electrical_license)
}