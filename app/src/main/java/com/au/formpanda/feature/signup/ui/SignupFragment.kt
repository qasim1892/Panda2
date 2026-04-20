/*
 * Copyright (c) 2024 Qasim Abbasi
 */
package com.au.formpanda.feature.signup.ui

import android.os.Bundle
import android.text.Editable
import android.util.Log
import android.view.View
import android.view.View.FOCUS_LEFT
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.widget.AppCompatSpinner
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.au.formpanda.BuildConfig
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.custemviews.AsteriskPasswordTransformation
import com.au.formpanda.custemviews.MultiTextWatcher
import com.au.formpanda.databinding.FragmentSignupBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getCheckedState
import com.au.formpanda.extensions.getDeviceName
import com.au.formpanda.extensions.getStringValue
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.handleDeviceId
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.isValidEmail
import com.au.formpanda.extensions.isValidNumber
import com.au.formpanda.extensions.isValidPassword
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.notNull
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.openActivity
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.scrollToView
import com.au.formpanda.extensions.seImageResource
import com.au.formpanda.extensions.setCapSentences
import com.au.formpanda.extensions.setEditTextValue
import com.au.formpanda.extensions.setEnabledState
import com.au.formpanda.extensions.setHtmlTextWithLinks
import com.au.formpanda.extensions.setLabelWithAsterisk
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setSafeTextWithErrorClear
import com.au.formpanda.extensions.setViewsEnabled
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showBottomMessage
import com.au.formpanda.extensions.showBottomSheetFragment
import com.au.formpanda.extensions.showCustomDialog
import com.au.formpanda.extensions.showDialogFragment
import com.au.formpanda.extensions.toAddressDetails
import com.au.formpanda.extensions.validate
import com.au.formpanda.extensions.validateSpinner
import com.au.formpanda.extensions.visible
import com.au.formpanda.extensions.withInternetCheck
import com.au.formpanda.feature.linkeddevices.ui.ActiveDevicesBottomSheet
import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequestForApple
import com.au.formpanda.feature.login.presentation.model.ConnectedDevicesInfo
import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.ui.OtpDialogFragment
import com.au.formpanda.feature.signup.data.model.ElectricianDataRequest
import com.au.formpanda.feature.signup.data.model.SaveElectricianRequest
import com.au.formpanda.feature.signup.data.model.SignupRequest
import com.au.formpanda.feature.signup.presentation.SignupViewmodel
import com.au.formpanda.feature.signup.presentation.model.AddressDetails
import com.au.formpanda.feature.signup.presentation.model.ELicenseState
import com.au.formpanda.feature.signup.presentation.model.ElectricianStatesLicense
import com.au.formpanda.feature.signup.presentation.model.GetElectricianResponse
import com.au.formpanda.feature.signup.presentation.model.Item
import com.au.formpanda.feature.signup.presentation.model.SignupState
import com.au.formpanda.feature.signup.presentation.model.StateId
import com.au.formpanda.feature.signup.ui.adapter.PlaceAdapter
import com.au.formpanda.feature.signup.ui.adapter.SpinnerAdapter
import com.au.formpanda.feature.signup.ui.viewholder.LicenseItemViewHolder
import com.au.formpanda.feature.starter.ui.StarterActivity
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.OnDialogClickListener
import com.au.formpanda.interfaces.OtpDialogClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.DataUtil
import com.au.formpanda.utils.DataUtil.getStateList
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.OTP_EMAIL
import com.au.formpanda.utils.Keys.OTP_NUMBER
import com.au.formpanda.utils.OutlookAuthHelper
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.Utils.parsePhoneNumber
import com.au.formpanda.utils.enums.DeviceRoute
import com.au.formpanda.utils.enums.EmailOtpType
import com.au.formpanda.utils.enums.LoginEnums
import com.au.formpanda.utils.enums.OtpRequestType
import com.au.formpanda.utils.enums.SmsOtpType
import com.au.formpanda.utils.enums.StatusCodesEnum
import com.google.android.gms.common.api.ApiException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.AutocompleteSessionToken
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.OAuthCredential
import com.google.firebase.auth.OAuthProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SignupFragment : BaseFragment<FragmentSignupBinding>(R.layout.fragment_signup),
    OnClickListener, OtpDialogClickListener, OnDialogClickListener {

    private val signupViewmodel: SignupViewmodel by viewModels()
    private val args: SignupFragmentArgs by navArgs()
    private lateinit var placesClient: PlacesClient
    private lateinit var placeAdapter: PlaceAdapter
    private val places = ArrayList<AddressDetails>()
    var onBackPressedCallback: OnBackPressedCallback? = null
    private lateinit var holder: LicenseItemViewHolder
    private var apiKey: String = ""
    private lateinit var signupState: SignupState
    private val termsUrl = BuildConfig.DELCARATION_URL + Utils.TERMS_CONDITIONS
    private val privacyUrl = BuildConfig.DELCARATION_URL + Utils.PRIVACY_POLICY
    private var userId = 0
    private var passedUserEmail = ""
    private lateinit var credentialManager: CredentialManager
    private lateinit var authHelper: OutlookAuthHelper
    private var email: String? = ""
    private var isAuthorizedPartnerLogin: Boolean? = false
    private var isSocialSignup: Boolean? = false
    private lateinit var auth: FirebaseAuth
    private var isActiveDeviceLogout = false

    override fun init() {
        setupGoogleKey()
        signupState = SignupState()
        credentialManager = CredentialManager.create(requireContext())
        authHelper = OutlookAuthHelper(context = requireContext())
        auth = FirebaseAuth.getInstance()
        signupState.isSignup = args.isSignup.safeUnwrap()
        passedUserEmail = args.email.safeUnwrap()
        isSocialSignup = args.isSocialSignup.safeUnwrap()
        signupState.isAuthorizedPartnerLogin = passedUserEmail.safeUnwrap().isNotEmpty()
        if (signupState.isAuthorizedPartnerLogin) {
            userId = args.userId.safeUnwrap()
        } else {
            lifecycleScope.launch(signupViewmodel.coroutineContextProvider.io) {
                userId = signupViewmodel.getUserId()
            }
        }
        backPress()
    }

    override fun onBind() {
        signupOrProfile(isSignup = signupState.isSignup)
        initViews()

    }

    private fun initViews() {
        val listener = this
        requireActivity().window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        binding?.apply {
            clickListener = listener
            userFields.clickListener = listener
            accountTypeFields.lifecycleOwner = listener
            userFields.etFirstName.setCapSentences()
            userFields.etLastName.setCapSentences()
            accountTypeFields.clickListener = listener
            layoutHeader.clickListener = listener
            setBackButton(isAuthorizedPartnerLogin = signupState.isAuthorizedPartnerLogin)
            searchAddressVisibility(isVisible = false)
            acceptTerms.setHtmlTextWithLinks(
                htmlTextRes = R.string.accept_terms_and_policy, termsUrl, privacyUrl
            ) { url ->
                navigate(SignupFragmentDirections.actionSignupFragmentToWebViewDialogFragment(url = url))
            }
            userFields.etPassword.transformationMethod = AsteriskPasswordTransformation()
            userFields.etConfirmPassword.transformationMethod = AsteriskPasswordTransformation()
            placeAdapter = PlaceAdapter(itemClick = { address ->
                with(userFields) {
                    etLocation.setSafeTextWithErrorClear(value = address.address)
                    etUnitNum.setSafeTextWithErrorClear(address.unitNumber)
                    etStreetNum.setSafeTextWithErrorClear(address.streetNumber)
                    etStreetName.setSafeTextWithErrorClear(address.streetName)
                    spinnerUnitType.setSelection(0)
                    setStreetTypeSpinnerSelection(streetType = address.streetType.safeUnwrap())
                    etTown.setSafeTextWithErrorClear(address.town, textInputLayoutTown)
                    etState.setSafeTextWithErrorClear(address.state, textInputLayoutState)
                    etPostCode.setSafeTextWithErrorClear(
                        address.postalCode, textInputLayoutPostCode
                    )
                    Utils.hideKeyboard(context = requireContext(), view = etLocation)
                }

                searchAddressVisibility(isVisible = false)
                signupState.isSearchEnable = false
            })

            userFields.adapter = placeAdapter
            userFields.spinnerStreetType.notNull {
                setupSpinner(it, DataUtil.getStreetTypes())
            }
            userFields.spinnerUnitType.notNull {
                setupSpinner(it, DataUtil.getUnitTypes())
            }
            userFields.spinnerCountryCode.notNull {
                setupSpinner(
                    it, DataUtil.getCountryCodes()
                )
            }
            userFields.etEmail.setText("")
        }
    }

    private fun setBackButton(isAuthorizedPartnerLogin: Boolean) {
        binding?.apply {
            if (isAuthorizedPartnerLogin) {
                layoutHeader.imgBackButton.seImageResource(R.drawable.ic_logout_white)
                layoutHeader.imgBackButton.visible()
            } else {
                layoutHeader.imgBackButton.seImageResource(R.drawable.ic_back_circle)
                layoutHeader.imgBackButton.visible()
            }
        }
    }

    private fun setupGoogleKey() {
        apiKey = signupViewmodel.getGoogleApiKey()
        if (apiKey.isEmpty()) {
            apiKey = BuildConfig.GOOGLE_KEY
        }
        if (!Places.isInitialized()) {
            Places.initialize(requireContext().applicationContext, apiKey)
        }
        placesClient = Places.createClient(requireContext())
    }

    override fun setupObservers() {
        observe(signupViewmodel.loginResponseState, ::loginResponse)
        observe(signupViewmodel.signupResponseState, ::signupResponse)
        observe(signupViewmodel.requestOtpResponseState, ::requestOtpResponse)
        observe(signupViewmodel.getElectricianResponseState, ::getElectricianResponse)
        observe(signupViewmodel.saveElectricianResponseState, ::saveElectricianResponse)
        observe(
            signupViewmodel.getElectricianExistingDataResponseState,
            ::getElectricianExistingResponse
        )
        observe(signupViewmodel.logoutResponseState, ::logoutResponse)
    }

    private fun setupSpinner(spinner: AppCompatSpinner, items: List<Item>) {
        binding?.userFields?.apply {
            val adapter = SpinnerAdapter(
                requireContext(), items
            )
            adapter.setDropDownViewResource(R.layout.signup_spinner_item)
            spinner.adapter = adapter
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>, view: View?, position: Int, id: Long
                ) {
                    val selectedItem = items[position].id
                    val selectedItemName = items[position].name

                    when (spinner.id) {
                        R.id.spinnerStreetType -> {
                            handleStreetSpinner(id = selectedItem, name = selectedItemName)

                        }

                        R.id.spinnerUnitType -> {
                            handleUnitTypeSpinner(id = selectedItem, name = selectedItemName)

                        }

                        R.id.spinnerCountryCode -> {
                            handleCountryCodeSpinner(selectedCode = selectedItemName)

                        }

                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>) = Unit
            }
        }
    }

    private fun handleCountryCodeSpinner(selectedCode: String) {
        signupState.selectedCountryCode = selectedCode
        binding?.userFields?.let { layoutItem ->
            signupViewmodel.existingCountryCode.notNull {
                if (signupViewmodel.existingCountryCode != signupState.selectedCountryCode) {
                    signupViewmodel.isSignupNumVerify = false
                    val text = layoutItem.etPhoneNumber.text.toString()
                    layoutItem.etPhoneNumber.setSafeText(text)
                    layoutItem.etPhoneNumber.requestFocus(FOCUS_LEFT)
                    val start = layoutItem.etPhoneNumber.text?.length
                    layoutItem.etPhoneNumber.text?.replace(0, start.safeUnwrap(), text)
                } else {
                    signupViewmodel.isSignupNumVerify = true
                    layoutItem.btnSendCodeOnNumber.invisible()
                    layoutItem.ivVerifiedTickNumber.visible()
                    layoutItem.etPhoneNumber.error = null
                }
            }
        }
    }

    private fun handleUnitTypeSpinner(id: Int, name: String) {
        signupState.unitTypeId = id
        signupState.unitType = name
    }

    private fun handleStreetSpinner(id: Int, name: String) {
        signupState.streetTypeId = id
        signupState.streetType = name
    }

    private fun validateConfirmPassword() {
        val confirmPassword = binding?.userFields?.etConfirmPassword?.getStringValue()
        if (confirmPassword != signupState.enteredPassword) {
            binding?.userFields?.TextFieldConfirmPassword?.error =
                getString(R.string.passwords_do_not_match)
            signupState.isValidPassword = false
        } else if (signupState.enteredPassword.isValidPassword()) {
            binding?.userFields?.TextFieldConfirmPassword?.error = null
            binding?.userFields?.TextFieldPassword?.error = null
            signupState.isValidPassword = true
        } else {
            binding?.userFields?.TextFieldConfirmPassword?.error = null
        }
    }

    private fun setStreetTypeSpinnerSelection(streetType: String) {
        val position =
            DataUtil.getStreetTypes().indexOfFirst { it.name.equals(streetType, ignoreCase = true) }
        if (position >= 0) {
            binding?.userFields?.spinnerStreetType?.setSelection(position)
        }
    }

    private fun signupOrProfile(isSignup: Boolean) {
        binding?.apply {
            if (isSignup) {
                socialLoginContainer.visible()
                gmailLogin.setIcon(
                    ContextCompat.getDrawable(
                        requireContext(), R.drawable.ic_g_oo_gole
                    )
                )
                outlookLogin.setIcon(
                    ContextCompat.getDrawable(
                        requireContext(), R.drawable.outlook_icon
                    )
                )
                appleLogin.setIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_apple))
                gmailLogin.setSafeText(getString(R.string.continue_with_google))
                outlookLogin.setSafeText(getString(R.string.continue_with_outlook))
                appleLogin.setSafeText(getString(R.string.continue_with_apple))
                outlookLogin.iconTint = null
                gmailLogin.iconTint = null
                layoutOr.tvText.setSafeText(getString(R.string.or_register_with))
                tvUserDetails.gone()
                tvPleaseProvide.gone()

                btnSignup.setSafeText(getString(R.string.signup))
                userFields.llAddressFields.gone()
                accountTypeFields.llAccountTypeFields.gone()
                userFields.tvMobileNumber.gone()
                userFields.rlNumber.gone()
                signupState.otpSmsOtpType = SmsOtpType.SIGNUP
                signupState.otpEmailType = EmailOtpType.SIGNUP
                registerTextWatchers()

                registerPasswordTextWatcher()
                setupCheckboxListeners()
                setEmailStatus(status = signupViewmodel.isSignupEmailVerify, message = null)
                setNumberStatus(status = signupViewmodel.isSignupNumVerify, message = null)
            } else {
                tvUserDetails.visible()
                tvPleaseProvide.visible()
                showProgressBar()
                getElectricianApiCall(userId = userId)
                if (signupViewmodel.isProfileVerified() || signupViewmodel.isProfilePending()) {
                    profileStatus(
                        title = getString(R.string.you_can_view_your_details_here),
                        isEnabled = false,
                        saveButtonVisible = View.GONE
                    )
                } else {
                    registerTextWatchers()
                    setupCheckboxListeners()
                    profileStatus(
                        title = getString(R.string.you_can_edit_your_details_here),
                        isEnabled = true,
                        saveButtonVisible = View.VISIBLE
                    )
                    signupState.otpSmsOtpType = SmsOtpType.UPDATE_MOBILE_NO
                    signupState.otpEmailType = EmailOtpType.UPDATE_EMAIL
                    btnSignup.setSafeText(getString(R.string.save))
                    btnSignup.setEnabledState(
                        isEnabled = true,
                        enabledColorResId = R.color.primary,
                        disabledColorResId = R.color.disabled_grey
                    )
                }
            }
        }
    }

    private fun profileStatus(
        title: String, isEnabled: Boolean, saveButtonVisible: Int
    ) {
        binding?.apply {
            enableAddressFields(enable = isEnabled)
            tvPleaseProvide.text = title
            userFields.apply {
                setViewsEnabled(
                    isEnabled = isEnabled,
                    etPhoneNumber,
                    etEmail,
                    etLocation,
                    etFirstName,
                    etLastName,
                    accountTypeFields.etAsoLicense,
                    accountTypeFields.addIcon
                )
                setViewsEnabled(
                    isEnabled = false, etEmail
                )
                tvPassword.gone()
                TextFieldPassword.gone()
                tvConfirmPassword.gone()
                TextFieldConfirmPassword.gone()
                llTermsAndConditions.gone()
                tvLogin.gone()
                btnSendCodeOnEmail.invisible()
                btnSendCodeOnNumber.invisible()
                ivVerifiedTickEmail.visible()
                ivVerifiedTickNumber.visible()
                btnSignup.visibility = saveButtonVisible
                accountTypeFields.addIcon.visibility = saveButtonVisible
                accountTypeFields.llAccountTypeFields.visible()
            }
        }
    }

    private fun registerTextWatchers() {
        binding?.userFields?.apply {
            etPhoneNumber.let { numberTextWatcher.registerEditText(it) }
            etEmail.let { emailTextWatcher.registerEditText(it) }
            etLocation.let { placesTextWatcher.registerEditText(it) }
        }
    }

    private fun registerPasswordTextWatcher() {
        binding?.userFields?.apply {
            etPassword.let { passwordTextWatcher.registerEditText(it) }
            etConfirmPassword.let { confirmPasswordTextWatcher.registerEditText(it) }
        }
    }

    private fun setEmailStatus(
        status: Boolean, message: String? = null
    ) {
        binding?.userFields?.apply {
            if (status) {
                btnSendCodeOnEmail.invisible()
                ivVerifiedTickEmail.visible()
            } else {
                btnSendCodeOnEmail.visible()
                ivVerifiedTickEmail.invisible()
            }
            etEmail.error = message
            signupViewmodel.isSignupEmailVerify = status
        }
    }

    private fun setNumberStatus(status: Boolean, message: String? = null) {
        binding?.userFields?.apply {
            signupViewmodel.isSignupNumVerify = status
            etPhoneNumber.error = message
            if (status) {
                btnSendCodeOnNumber.invisible()
                ivVerifiedTickNumber.visible()
            } else {
                btnSendCodeOnNumber.visible()
                ivVerifiedTickNumber.invisible()
            }
        }
    }

    private fun setupCheckboxListeners() {
        binding?.apply {
            userFields.checkBoxPVD.setOnCheckedChangeListener { _, isChecked ->
                handleCheckboxChanges()
                if (!isChecked && !userFields.checkBoxSWH.isChecked) {
                    userFields.checkBoxSWH.isChecked = true
                }
            }

            userFields.checkBoxSWH.setOnCheckedChangeListener { _, isChecked ->
                handleCheckboxChanges()
                if (!isChecked && !userFields.checkBoxPVD.isChecked) {
                    userFields.checkBoxPVD.isChecked = true

                }
            }
        }
    }

    private val emailTextWatcher = MultiTextWatcher().setCallback(callback = object :
        MultiTextWatcher.TextWatcherWithInstance {
        override fun onTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, before: Int, count: Int
        ) {
            binding?.apply {
                val enteredEmail = s.safeToString()
                when {
                    enteredEmail.isEmpty() -> {
                        setEmailStatus(
                            status = false,
                            message = getString(R.string.please_enter_email),
                        )
                    }

                    enteredEmail.isValidEmail().not() -> {
                        setEmailStatus(
                            status = false,
                            message = getString(R.string.invalid_email),

                            )
                    }

                    (signupState.isSignup && enteredEmail != signupViewmodel.enteredEmailForSignup) || (!signupState.isSignup && enteredEmail != signupState.electricianExistingEmail) -> {
                        setEmailStatus(
                            status = false,
                            message = getString(R.string.updated_email_must_verified),
                        )
                    }

                    else -> {
                        setEmailStatus(status = true, message = null)
                    }
                }
            }
        }

        override fun beforeTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, count: Int, after: Int
        ) = Unit

        override fun afterTextChanged(editText: EditText?, editable: Editable?) = Unit
    })
    private val placesTextWatcher = MultiTextWatcher().setCallback(callback = object :
        MultiTextWatcher.TextWatcherWithInstance {
        override fun onTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, before: Int, count: Int
        ) {
            val inputText = s.safeToString()
            if (inputText.isNotEmpty() && inputText.length > 2 && apiKey.isNotEmpty()) {
                debounce {
                    if (signupState.isSearchEnable) {
                        searchAddressVisibility(isVisible = true)
                        searchPlaces(inputText)
                        binding?.userFields?.TextFieldLocation?.error = null
                    }
                    signupState.isSearchEnable = true
                }

            } else if (inputText.isNotEmpty()) {
                debounce {
                    setAddressFieldsEmpty()
                    searchAddressVisibility(isVisible = false)
                }
            }

        }

        override fun beforeTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, count: Int, after: Int
        ) = Unit

        override fun afterTextChanged(editText: EditText?, editable: Editable?) = Unit
    })
    private val licenseTextWatcher = MultiTextWatcher().setCallback(callback = object :
        MultiTextWatcher.TextWatcherWithInstance {
        override fun onTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, before: Int, count: Int
        ) {
            val license = s.safeToString()
            if (license.isNotEmpty()) {
                val selectedStateName = holder.spinnerState.selectedItem as String
                val selectedState =
                    selectedStateName.let { name -> getStateList().firstOrNull { it.name == name } }
                if (selectedState != null) {
                    signupState.selectedStateItems.removeAll { it.stateId == selectedState.id }
                    signupState.selectedStateItems.add(
                        ElectricianStatesLicense(
                            stateId = selectedState.id.safeUnwrap(), licenseNumber = license
                        )
                    )
                }
            }
        }

        override fun beforeTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, count: Int, after: Int
        ) = Unit

        override fun afterTextChanged(editText: EditText?, editable: Editable?) = Unit
    })

    private fun setAddressFieldsEmpty() {
        with(receiver = binding?.userFields!!) {
            etUnitNum.setSafeTextWithErrorClear(value = "")
            etStreetNum.setSafeTextWithErrorClear(value = "")
            etStreetName.setSafeTextWithErrorClear(value = "")
            spinnerStreetType.setSelection(0)
            spinnerUnitType.setSelection(0)
            etTown.setSafeTextWithErrorClear(value = "", textInputLayout = textInputLayoutTown)
            etState.setSafeTextWithErrorClear(value = "", textInputLayout = textInputLayoutState)
            etPostCode.setSafeTextWithErrorClear(
                value = "", textInputLayout = textInputLayoutPostCode
            )
        }
    }

    private fun clearAllFieldsForExistingElectrician() {
        signupViewmodel.isSignupEmailVerify = true
        signupViewmodel.isSignupNumVerify = false
        setEmailStatus(status = signupViewmodel.isSignupEmailVerify, message = null)
        setNumberStatus(status = signupViewmodel.isSignupNumVerify, message = null)
        setAddressFieldsEmpty()
        with(receiver = binding?.userFields!!) {
            etEmail.setSafeTextWithErrorClear(value = "")
            etPhoneNumber.setSafeTextWithErrorClear(value = "")
            etFirstName.setSafeTextWithErrorClear(value = "")
            etLastName.setSafeTextWithErrorClear(value = "")
            etPassword.setSafeTextWithErrorClear(value = "")
            etConfirmPassword.setSafeTextWithErrorClear(value = "")
        }
        with(receiver = binding?.accountTypeFields!!) {
            etAsoLicense.setSafeTextWithErrorClear(value = "")
            addLicenseItemView(
                selectedItem = signupState.availableItems.firstOrNull(), licenseNumber = ""
            )
        }
    }

    private val numberTextWatcher = MultiTextWatcher().setCallback(callback = object :
        MultiTextWatcher.TextWatcherWithInstance {
        override fun onTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, before: Int, count: Int
        ) {
            binding?.apply {
                val enteredNumber = s.safeToString()
                when {
                    enteredNumber.isEmpty() -> {
                        setNumberStatus(
                            status = false, message = getString(R.string.please_enter_number)
                        )
                    }

                    enteredNumber.length < 9 -> {
                        setNumberStatus(
                            status = false,
                            message = getString(R.string.number_must_be_at_least_10_digits)
                        )
                    }

                    !enteredNumber.isValidNumber() -> {
                        setNumberStatus(
                            status = false, message = getString(R.string.invalid_mobile)
                        )
                    }

                    (signupState.isSignup && enteredNumber != signupViewmodel.enteredNumberForSignup || signupViewmodel.existingCountryCode != signupState.selectedCountryCode) || (!signupState.isSignup && enteredNumber != signupState.electricianExistingNumber) -> {
                        setNumberStatus(
                            status = false,
                            message = getString(R.string.updated_number_must_verified)
                        )
                    }

                    else -> {
                        setNumberStatus(
                            status = true, message = null
                        )
                    }
                }
            }
        }

        override fun beforeTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, count: Int, after: Int
        ) = Unit

        override fun afterTextChanged(editText: EditText?, editable: Editable?) = Unit
    })
    private val passwordTextWatcher = MultiTextWatcher().setCallback(callback = object :
        MultiTextWatcher.TextWatcherWithInstance {
        override fun onTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, before: Int, count: Int
        ) {
            val password = s.safeToString()
            if (password.isEmpty()) {
                binding?.userFields?.TextFieldPassword?.error =
                    getString(R.string.please_enter_password)
                signupState.isValidPassword = false
            } else if (!password.isValidPassword()) {
                binding?.userFields?.TextFieldPassword?.error = getString(R.string.password_error)
                signupState.isValidPassword = false
            } else {
                binding?.userFields?.TextFieldPassword?.error = null
                signupState.isValidPassword = true
            }

            signupState.enteredPassword = password
            validateConfirmPassword()
        }

        override fun beforeTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, count: Int, after: Int
        ) = Unit

        override fun afterTextChanged(editText: EditText?, editable: Editable?) = Unit
    })
    private val confirmPasswordTextWatcher = MultiTextWatcher().setCallback(callback = object :
        MultiTextWatcher.TextWatcherWithInstance {
        override fun onTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, before: Int, count: Int
        ) {
            validateConfirmPassword()
        }

        override fun beforeTextChanged(
            editText: EditText?, s: CharSequence?, start: Int, count: Int, after: Int
        ) = Unit

        override fun afterTextChanged(editText: EditText?, editable: Editable?) = Unit
    })

    private fun searchPlaces(query: String) {
        val token = AutocompleteSessionToken.newInstance()
        val request =
            FindAutocompletePredictionsRequest.builder().setQuery(query).setSessionToken(token)
                .setCountries("AU") // Filter results to Australia
                .build()

        placesClient.findAutocompletePredictions(request).addOnSuccessListener { response ->
            if (response.autocompletePredictions.isEmpty()) {
                searchAddressVisibility(isVisible = false)
                updatePlaceAdapter(emptyList())
            } else {
                val newPlaces = mutableListOf<AddressDetails>()
                for (prediction in response.autocompletePredictions) {
                    val attributedPrimaryText = prediction.getPrimaryText(null).toString()
                    val attributedFullText = prediction.getSecondaryText(null).toString()
                    getPlaceDetails(
                        placeId = prediction.placeId,
                        attributedPrimaryText = attributedPrimaryText,
                        attributedFullText = attributedFullText,
                        newPlaces = newPlaces
                    )
                }
            }
        }.addOnFailureListener { exception ->
            if (exception is ApiException) {
                Log.e(TAG, "${exception.statusCode}")
            }
        }
    }

    private fun getPlaceDetails(
        placeId: String,
        attributedPrimaryText: String,
        attributedFullText: String,
        newPlaces: MutableList<AddressDetails>
    ) {
        val placeFields = listOf(
            Place.Field.ID, Place.Field.ADDRESS_COMPONENTS
        )
        val request = FetchPlaceRequest.builder(placeId, placeFields).build()
        placesClient.fetchPlace(request).addOnSuccessListener { response ->
            val place = response.place
            val addressDetails = place.addressComponents?.asList().toAddressDetails()
            addressDetails.attributedPrimaryText = attributedPrimaryText
            addressDetails.attributedFullText = attributedFullText
            newPlaces.add(addressDetails)
            updatePlaceAdapter(newPlaces = newPlaces)
        }.addOnFailureListener { exception ->
            if (exception is ApiException) {
                exception.printStackTrace()
            }
        }
    }

    private fun updatePlaceAdapter(newPlaces: List<AddressDetails>) {
        places.clear()
        places.addAll(newPlaces)
        placeAdapter.setItems(places)
    }

    private fun navigateToLogin() {
        navigate(
            SignupFragmentDirections.actionSignupFragmentToLoginFragment(),
            popUpTo = R.id.signupFragment,
            inclusive = true
        )
    }

    private fun navigateToEditProfile() {
        navigate(
            SignupFragmentDirections.actionSignupFragmentSelf(
                isSocialSignup = true,
                isSignup = false,
                userId = userId.safeUnwrap(),
                email = email.safeUnwrap()
            ), popUpTo = R.id.signupFragment, inclusive = true
        )
    }

    private fun navigateToStarter() {
        navigate(SignupFragmentDirections.actionSignupFragmentToStarter())
    }

    private fun navigateToProfile() {
        requireContext().openActivity(StarterActivity::class.java)
        activity?.finish()
    }

    private fun handleCheckboxChanges() {
        binding?.apply {
            val isPVDChecked = userFields.checkBoxPVD.isChecked
            val isSWHChecked = userFields.checkBoxSWH.isChecked

            when {
                isPVDChecked && isSWHChecked -> {
                    accountTypeFields.llAccountTypeFields.visible()
                    accountTypeFields.tvAsoLicense.visible()
                    accountTypeFields.etAsoLicense.visible()
                    accountTypeFields.tvElectrical.visible()
                    accountTypeFields.addIcon.visible()
                }

                isPVDChecked -> {
                    accountTypeFields.llAccountTypeFields.visible()
                    accountTypeFields.tvAsoLicense.visible()
                    accountTypeFields.etAsoLicense.visible()
                    accountTypeFields.tvElectrical.visible()
                    accountTypeFields.containerItems.visible()
                    accountTypeFields.addIcon.visible()
                    accountTypeFields.llAccountTypeFields.visible()
                }

                isSWHChecked -> {
                    accountTypeFields.llAccountTypeFields.visible()
                    accountTypeFields.tvAsoLicense.gone()
                    accountTypeFields.etAsoLicense.gone()
                }
            }
        }
    }

    private fun showOtpDialog(
        tag: String,
        recipientNumber: String,
        recipientEmail: String,
        otpEmailType: EmailOtpType?,
        otpSmsOtpType: SmsOtpType?
    ) {
        val otpDialog = OtpDialogFragment()
        otpDialog.isCancelable = false
        val bundle = Bundle()
        bundle.putString(Keys.OTP_TAG, tag)
        bundle.putString(OTP_NUMBER, recipientNumber)
        bundle.putString(OTP_EMAIL, recipientEmail)
        childFragmentManager.showDialogFragment(
            dialogFragment = otpDialog, tag = tag, bundle = bundle, configureDialog = {
                otpDialog.setClickListener(this)
                otpDialog.setEmailOtpType(emailOtpType = otpEmailType)
                otpDialog.setSmsOtpType(smsOtpType = otpSmsOtpType)
            })

    }

    private fun getElectricianApiCall(userId: Int) {
        signupViewmodel.getElectrician(
            userId = userId
        )
    }

    private fun saveElectricianApiCall(
        userId: Int, saveElectricianRequest: SaveElectricianRequest
    ) {
        signupViewmodel.saveElectrician(
            userId = userId, saveElectricianRequest = saveElectricianRequest

        )
    }

    private fun signupApiCall(signupRequest: SignupRequest) {
        signupViewmodel.signup(
            signupRequest
        )
    }

    private fun requestOtpApi(
        recipientNumber: String,
        email: String,
        otpRequestType: OtpRequestType,
        emailOtpType: EmailOtpType?,
        smsOtpType: SmsOtpType?
    ) {
        signupViewmodel.requestOtp(
            viewModelScope = signupViewmodel.viewModelScope,
            apiCallJobs = signupViewmodel.apiCallJobs,
            requestOtpModel = RequestOtpModel(
                email = email,
                emailOtpType = emailOtpType?.intValue,
                mobileNo = recipientNumber,
                smsOtpType = smsOtpType?.intValue,
                connectingDeviceInfo = ConnectingDeviceInfo(
                    deviceID = requireContext().getAndroidId(),
                    deviceName = requireContext().getDeviceName()
                ),
                otpRequestType = otpRequestType.intValue
            )
        )
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun loginResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit

            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<LoginResponse>> { response ->
                    if (!response.isSucceeded) {
                        hideProgressBar()
                        return@cast
                    }

                    val loginResponse = response.data
                    email = loginResponse?.userClaims?.email
                    userId = loginResponse?.userClaims?.userId.safeUnwrap()
                    signupState.recipientNumber = loginResponse?.userClaims?.mobile.safeUnwrap()
                    signupViewmodel.setAccessToken(loginResponse?.token.safeUnwrap())

                    when (response.statusCode) {
                        LoginEnums.SHOULD_SHOW_POPUP.value -> {
                            isAuthorizedPartnerLogin = true
                            requireContext().showCustomDialog(
                                title = getString(R.string.alert),
                                message = response.message,
                                iconResId = R.drawable.ic_warning,
                                positiveText = getString(R.string.yes),
                                negativeText = getString(R.string.no),
                                positiveAction = {
                                    delayedAction {
                                        hideProgressBar()
                                        navigateToEditProfile()
                                    }
                                },
                                negativeAction = {
                                    logoutApiCall(
                                        deviceId = requireContext().getAndroidId(),
                                        isActiveDeviceLogout = false,
                                        allDeviceLogout = true
                                    )
                                },
                                isCancelable = false,
                                onDismiss = {})
                        }

                        LoginEnums.SHOULD_NOT_SHOW_POPUP.value -> {
                            isAuthorizedPartnerLogin = true
                            delayedAction {
                                hideProgressBar()
                                navigateToEditProfile()
                            }
                        }

                        else -> {
                            isAuthorizedPartnerLogin = false
                            setDeviceAction(loginResponse?.connectedDevicesInfo)
                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
            }
        }
    }

    private fun signupResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit

            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<LoginResponse>> { response ->
                    hideProgressBar()

                    if (!response.isSucceeded) {
                        alertDialog(
                            title = getString(R.string.error),
                            message = response.message.safeUnwrap()
                        ) {}
                        return@cast
                    }

                    val loginResponse = response.data
                    email = loginResponse?.userClaims?.email
                    userId = loginResponse?.userClaims?.userId.safeUnwrap()
                    signupState.recipientNumber = loginResponse?.userClaims?.mobile.safeUnwrap()
                    signupViewmodel.setAccessToken(loginResponse?.token.safeUnwrap())

                    when (response.statusCode) {
                        LoginEnums.SHOULD_SHOW_POPUP.value -> {
                            isAuthorizedPartnerLogin = false
                            alertDialog(
                                title = getString(R.string.success),
                                message = response.message,
                                icon = R.drawable.ic_success_dialog
                            ) {
                                delayedAction { navigateToProfile() }
                            }
                        }

                        LoginEnums.SHOULD_NOT_SHOW_POPUP.value -> {
                            isAuthorizedPartnerLogin = false
                            delayedAction { navigateToEditProfile() }
                        }

                        else -> {
                            email = binding?.userFields?.etEmail?.getStringValue()
                            signupViewmodel.setUserEmail(email.safeUnwrap())

                            alertDialog(
                                title = getString(R.string.success),
                                message = response.message,
                                icon = R.drawable.ic_success_dialog
                            ) {
                                delayedAction { navigateToProfile() }
                            }
                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    message = fetchState.error.message.safeUnwrap()
                ) {}
            }
        }
    }


    private fun getElectricianResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    val electricianData = response.data.safeCast<GetElectricianResponse>()
                    if (response.isSucceeded) {
                        populateElectricianUI(
                            electricianData = electricianData,
                            setLicenseList = true,
                            isNewElectrician = true
                        )
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap()
                ) {

                }

            }
        }
    }

    private fun getElectricianExistingResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    val isSuccess = response.statusCode == StatusCodesEnum.SUCCESS_200.value
                    val electricianData = response.data.safeCast<GetElectricianResponse>()

                    when {
                        isSuccess && electricianData?.email != null -> {
                            clearAllFieldsForExistingElectrician()
                            setExistingElectricianData(electricianData)
                        }

                        isSuccess -> {
                            // Optional: Handle successful response without data
                            enableFields()
                            setLicenseState()
                        }

                        else -> {
                            requireContext().showCustomDialog(
                                title = getString(R.string.alert),
                                message = response.message.safeUnwrap(),
                                iconResId = R.drawable.ic_alert,
                                positiveText = getString(R.string.ok),
                                negativeText = "",
                                positiveAction = {
                                    navigateToLogin()
                                },
                                negativeAction = {})
                        }
                    }
                }

            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap()
                ) {
                    navigateToStarter()
                }
            }
        }
    }

    private fun saveElectricianResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        binding?.userFields?.TextFieldLocation?.clearFocus()
                        alertDialog(
                            title = getString(R.string.success), getString(
                                R.string.profile_updated_successfully
                            ), icon = R.drawable.ic_success_dialog
                        ) {
                            if (!signupState.isAuthorizedPartnerLogin) {
                                onBackPressedCallback?.handleOnBackPressed()
                            } else {
                                signupViewmodel.setUserEmail(email = signupState.electricianExistingEmail)
                                navigateToProfile()
                            }
                        }
                    } else {
                        alertDialog(
                            title = getString(R.string.error),
                            response.message.safeUnwrap()
                        ) {

                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap()
                ) {

                }

            }
        }
    }

    private fun requestOtpResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        hideProgressBar()
                        when (signupState.mTag) {
                            Keys.OTP_EMAIL_TAG -> {
                                showOtpDialog(
                                    tag = Keys.OTP_EMAIL_TAG,
                                    recipientEmail = signupState.recipientEmail,
                                    recipientNumber = "",
                                    otpSmsOtpType = null,
                                    otpEmailType = signupState.otpEmailType
                                )

                            }

                            Keys.OTP_SMS_TAG -> {
                                showOtpDialog(
                                    tag = Keys.OTP_SMS_TAG,
                                    recipientNumber = signupState.recipientNumber,
                                    recipientEmail = signupState.recipientEmail,
                                    otpSmsOtpType = signupState.otpSmsOtpType,
                                    otpEmailType = null
                                )
                            }

                            else -> {
                                showOtpDialog(
                                    tag = Keys.SOCIAL_SIGNUP_OTP_SMS_TAG,
                                    recipientNumber = signupState.recipientNumber,
                                    recipientEmail = email.safeUnwrap(),
                                    otpSmsOtpType = signupState.otpSmsOtpType,
                                    otpEmailType = null
                                )
                            }
                        }

                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap()
                ) {

                }

            }
        }
    }

    private fun logoutResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        hideProgressBar()
                        when (isActiveDeviceLogout) {
                            true -> {
                                requestOtpApi(
                                    recipientNumber = signupState.recipientNumber,
                                    email = "",
                                    otpRequestType = OtpRequestType.MOBILE,
                                    smsOtpType = signupState.otpSmsOtpType,
                                    emailOtpType = null
                                )
                            }

                            false -> {
                                findNavController().popBackStack()
                            }
                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    fetchState.error.message.safeUnwrap()
                ) {

                }

            }
        }
    }

    private fun setStateSpinner(spinner: Spinner, selectedItem: StateId?) {
        val adapterItems = getStateList().map { it.name }.toMutableList()

        if (selectedItem != null) {
            adapterItems.remove(selectedItem.name)
            adapterItems.add(0, selectedItem.name)
        }

        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, adapterItems)
        adapter.setDropDownViewResource(R.layout.spinner_item)
        spinner.adapter = adapter
        spinner.setSelection(0)
    }

    private fun addLicenseItemView(selectedItem: StateId?, licenseNumber: String?) {
        val containerItems = binding!!.accountTypeFields.containerItems
        val newItemView =
            layoutInflater.inflate(R.layout.layout_electrical_license, containerItems, false)
        holder = LicenseItemViewHolder(view = newItemView)
        disableELicenseState(holder = holder)
        setStateSpinner(spinner = holder.spinnerState, selectedItem)
        holder.edtLicense.setSafeText(text = licenseNumber)
        selectedItem?.let {
            if (!signupState.usedItems.contains(it)) {
                signupState.availableItems.remove(it)
                signupState.usedItems.add(it)
            }
        }

        setupRemoveButton(holder, newItemView, containerItems)
        setupSpinnerListener(holder)
        setupEditTextListener(holder)
        containerItems.addView(newItemView)
        if (signupState.availableItems.size == 1) {
            binding?.accountTypeFields?.addIcon?.gone()
        }
        updateRemoveIconVisibility(containerItems)
    }

    private fun disableELicenseState(holder: LicenseItemViewHolder) {
        if (signupViewmodel.isProfileVerified() || signupViewmodel.isProfilePending()) {
            holder.apply {
                setViewsEnabled(
                    isEnabled = false, spinnerState, edtLicense, removeButton
                )
            }

        }
    }

    private fun setupRemoveButton(
        holder: LicenseItemViewHolder, newItemView: View, containerItems: ViewGroup
    ) {
        holder.removeButton.setOnClickListener {
            val currentSelectedItemName = holder.spinnerState.selectedItem?.toString()
            val selectedState =
                currentSelectedItemName?.let { name -> getStateList().firstOrNull { it.name == name } }

            if (selectedState != null) {
                signupState.availableItems.add(selectedState)
                signupState.usedItems.remove(selectedState)
                signupState.selectedStateItems.removeAll { it.stateId == selectedState.id }
            }

            containerItems.removeView(newItemView)
            updateAllLicenseSpinners()

            if (signupState.availableItems.isNotEmpty()) {
                binding?.accountTypeFields?.addIcon?.visible()
            }

            updateRemoveIconVisibility(containerItems)
        }
    }

    private fun setupEditTextListener(holder: LicenseItemViewHolder) {
        licenseTextWatcher.registerEditText(holder.edtLicense)
    }

    private fun setupSpinnerListener(holder: LicenseItemViewHolder) {
        holder.spinnerState.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            var previousSelection: StateId? = null

            override fun onItemSelected(
                parent: AdapterView<*>, view: View?, position: Int, id: Long
            ) {
                val selectedStateName = parent.getItemAtPosition(position).toString()
                val selectedState = getStateList().firstOrNull { it.name == selectedStateName }
                val license = holder.edtLicense.getStringValue()
                if (license.isEmpty()) {

                    holder.edtLicense.error = getString(R.string.please_enter_license_number)
                }
                previousSelection?.let {
                    signupState.availableItems.add(it)
                    signupState.usedItems.remove(it)
                    signupState.selectedStateItems.removeAll { item -> item.stateId == it.id }
                }

                if (!signupState.usedItems.contains(selectedState)) {
                    signupState.availableItems.remove(selectedState)
                    signupState.usedItems.add(selectedState!!)
                }

                signupState.selectedStateItems.removeAll { it.stateId == selectedState?.id }
                signupState.selectedStateItems.add(
                    ElectricianStatesLicense(
                        stateId = selectedState?.id.safeUnwrap(),
                        licenseNumber = license.safeUnwrap()
                    )
                )
                previousSelection = selectedState
                debounce { updateAllLicenseSpinners() }
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
    }

    private fun updateAllLicenseSpinners() {
        val containerItems = binding?.accountTypeFields?.containerItems
        val usedItemNames = signupState.usedItems.map { it.name }.toMutableSet()

        for (i in 0 until containerItems?.childCount.safeUnwrap()) {
            val itemView = containerItems?.getChildAt(i)
            val holder = LicenseItemViewHolder(itemView)
            val currentSelection = holder.spinnerState.selectedItem?.toString()
            val adapterItems =
                getStateList().filter { it.name !in usedItemNames || it.name == currentSelection }
                    .map { it.name }.toMutableList()
            if (currentSelection != null && !adapterItems.contains(currentSelection)) {
                adapterItems.add(0, currentSelection)
            }
            val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, adapterItems)
            adapter.setDropDownViewResource(R.layout.spinner_item)
            holder.spinnerState.adapter = adapter
            if (currentSelection != null && adapterItems.contains(currentSelection)) {
                holder.spinnerState.setSelection(adapterItems.indexOf(currentSelection))
            } else {
                holder.spinnerState.setSelection(0)
            }

            val selectedState = getStateList().firstOrNull { it.name == currentSelection }
            if (selectedState != null) {
                val license = holder.edtLicense.getStringValue()
                signupState.selectedStateItems.removeAll { it.stateId == selectedState.id }
                signupState.selectedStateItems.add(
                    ElectricianStatesLicense(
                        selectedState.id.safeUnwrap(), license.safeUnwrap()
                    )
                )
            }
        }
    }

    private fun setLicenseState() {
        binding?.accountTypeFields?.apply {
            if (signupState.availableItems.isEmpty()) return

            addLicenseItemView(
                selectedItem = signupState.availableItems.firstOrNull(), licenseNumber = ""
            )
        }
    }

    private fun debounce(block: () -> Unit) {
        signupState.debounceJob?.cancel()
        signupState.debounceJob = CoroutineScope(Dispatchers.Main).launch {
            delay(500)
            block.invoke()
        }
    }

    private fun updateRemoveIconVisibility(containerItems: ViewGroup) {
        for (i in 0 until containerItems.childCount) {
            val itemView = containerItems.getChildAt(i)
            val removeButton = itemView.findViewById<ImageView>(R.id.remove_icon)
            removeButton.visibility = if (containerItems.childCount > 1) View.VISIBLE else View.GONE
        }
    }

    private fun initializeELicenseStateSpinners(stateResponse: List<ELicenseState>) {
        val selectedItems = mapStateResponseToInternalModel(response = stateResponse)
        signupState.availableItems = getStateList().toMutableList()
        signupState.usedItems.clear()
        signupState.selectedStateItems.clear()
        selectedItems.forEach { license ->
            val selectedItem = getStateList().firstOrNull { it.id == license.stateId }
            selectedItem?.let {
                signupState.availableItems.remove(it)
                signupState.usedItems.add(it)
                signupState.selectedStateItems.add(license)
            }
        }

        // Populate spinners with the initial data
        binding?.accountTypeFields?.containerItems?.removeAllViews()

        selectedItems.forEach { licenseItem ->
            addLicenseItemView(
                selectedItem = getStateList().firstOrNull { it.id.safeUnwrap() == licenseItem.stateId.safeUnwrap() },
                licenseNumber = licenseItem.licenseNumber
            )
        }
    }

    private fun getElectricalState(electricalStateList: List<ELicenseState>) {
        initializeELicenseStateSpinners(stateResponse = electricalStateList)
    }

    private fun mapStateResponseToInternalModel(response: List<ELicenseState>): List<ElectricianStatesLicense> {
        return response.map {
            ElectricianStatesLicense(
                licenseNumber = it.licenseNumber ?: "", stateId = it.stateId?.id ?: 0
            )
        }
    }

    private fun setExistingElectricianData(electricianData: GetElectricianResponse?) {
        populateElectricianUI(
            electricianData = electricianData, setLicenseList = false, isNewElectrician = false
        )
    }

    private fun populateElectricianUI(
        electricianData: GetElectricianResponse?,
        setLicenseList: Boolean = true,
        isNewElectrician: Boolean = true
    ) {
        electricianData?.let {
            binding?.apply {
                val fullPhoneNumber = electricianData.mobileNo.safeUnwrap()
                val (countryCode, phoneNumber) = parsePhoneNumber(fullPhoneNumber)
                signupViewmodel.setUserName(electricianData.fullName)
                signupViewmodel.isSignupEmailVerify = true
                signupViewmodel.isSignupNumVerify = isNewElectrician
                signupViewmodel.existingCountryCode = countryCode
                signupState.electricianExistingNumber = phoneNumber
                signupState.unitNumber = electricianData.unitNumber.safeUnwrap()
                signupState.electricianExistingEmail = electricianData.email.safeUnwrap()
                setSpinnerResponse(
                    countryCode = countryCode.safeUnwrap(),
                    unitTypeId = electricianData.unitTypeId.safeUnwrap(),
                    streetTypeId = electricianData.streetTypeId.safeUnwrap()
                )

                userFields.apply {
                    etFirstName.setText(electricianData.firstName)
                    etLastName.setText(electricianData.lastName)
                    etPhoneNumber.setText(signupState.electricianExistingNumber)
                    etEmail.setText(signupState.electricianExistingEmail)
                    etLocation.setText(electricianData.address)
                    etUnitNum.setText(signupState.unitNumber)
                    etStreetName.setText(electricianData.streetName)
                    etStreetNum.setText(electricianData.streetNumber)
                    etTown.setSafeText(electricianData.town)
                    etState.setSafeText(electricianData.state)
                    etPostCode.setSafeText(electricianData.postCode)
                    if (electricianData.isPhotoVoltaic == false && electricianData.isSWH == false) {
                        checkBoxPVD.isChecked = true
                        checkBoxSWH.isChecked = true
                    } else {
                        checkBoxPVD.isChecked = electricianData.isPhotoVoltaic.safeUnwrap()
                        checkBoxSWH.isChecked = electricianData.isSWH.safeUnwrap()
                    }
                }

                accountTypeFields.etAsoLicense.setSafeText(electricianData.asoLicenseNumber)

                val electricalStateList =
                    if (setLicenseList && electricianData.electricianStatesLicense.safeUnwrap()
                            .isNotEmpty()
                    ) {
                        electricianData.electricianStatesLicense.safeUnwrap()
                    } else {
                        listOf(
                            ELicenseState(
                                licenseNumber = electricianData.electricalLicenseNumber,
                                stateId = StateId(id = 0, name = "")
                            )
                        )
                    }
                getElectricalState(electricalStateList)
                if (!isNewElectrician) {
                    enableFields()
                }
            }
        }
    }

    private fun enableFields() {
        if (signupState.isAuthorizedPartnerLogin) {
            signupViewmodel.isSignupEmailVerify = true
            signupViewmodel.isSignupNumVerify = true
            setEmailStatus(status = signupViewmodel.isSignupEmailVerify, message = null)
            setNumberStatus(status = signupViewmodel.isSignupNumVerify, message = null)
            binding?.apply {
                userFields.tvPassword.gone()
                userFields.TextFieldPassword.gone()
                userFields.tvConfirmPassword.gone()
                userFields.TextFieldConfirmPassword.gone()
            }
            with(binding?.userFields!!) {
                setViewsEnabled(
                    isEnabled = true,
                    etPhoneNumber,
                    etFirstName,
                    etLastName,
                    etLocation,
                    etUnitNum,
                    etStreetName,
                    etStreetNum,
                    etTown,
                    etState,
                    etPostCode,
                    binding?.accountTypeFields!!.etAsoLicense
                )
            }
        }
        if (signupState.isSocialSignup) {
            signupViewmodel.isSignupEmailVerify = true
            signupViewmodel.isSignupNumVerify = false
            setEmailStatus(status = signupViewmodel.isSignupEmailVerify, message = null)
            setNumberStatus(status = signupViewmodel.isSignupNumVerify, message = null)
            binding?.apply {
                userFields.tvPassword.gone()
                userFields.TextFieldPassword.gone()
                userFields.tvConfirmPassword.gone()
                userFields.TextFieldConfirmPassword.gone()
            }
            with(binding?.userFields!!) {
                setViewsEnabled(
                    isEnabled = true,
                    etPhoneNumber,
                    etFirstName,
                    etLastName,
                    etLocation,
                    etUnitNum,
                    etStreetName,
                    etStreetNum,
                    etTown,
                    etState,
                    etPostCode,
                    binding?.accountTypeFields!!.etAsoLicense
                )
            }
        } else {
            with(binding?.userFields!!) {
                setViewsEnabled(
                    isEnabled = true,
                    TextFieldPassword,
                    etPhoneNumber,
                    etFirstName,
                    etLastName,
                    etConfirmPassword,
                    etLocation,
                    etUnitNum,
                    etStreetName,
                    etStreetNum,
                    etTown,
                    etState,
                    etPostCode,
                    binding?.accountTypeFields!!.etAsoLicense
                )
            }
        }
    }

    private fun setSpinnerResponse(
        countryCode: String, unitTypeId: Int?, streetTypeId: Int?
    ) {
        val codePosition = DataUtil.getCountryCodes().indexOf(Item(name = countryCode, id = 0))
        val streetTypePosition = DataUtil.getStreetTypes().indexOfFirst { it.id == streetTypeId }
        val unitTypePosition = DataUtil.getUnitTypes().indexOfFirst { it.id == unitTypeId }
        signupState.unitTypeId = unitTypeId.safeUnwrap()
        signupState.streetTypeId = streetTypeId.safeUnwrap()
        binding?.userFields?.apply {
            if (codePosition != -1) {
                spinnerCountryCode.setSelection(codePosition.safeUnwrap())
            }
            spinnerUnitType.setSelection(unitTypePosition)
            spinnerStreetType.setSelection(streetTypePosition)
        }
    }

    private fun searchAddressVisibility(isVisible: Boolean) {
        binding?.apply {
            when (isVisible) {
                true -> {
                    userFields.recyclerviewLoc.visible()
                }

                false -> {
                    userFields.recyclerviewLoc.gone()
                }
            }
        }
    }

    private fun logoutApiCall(
        deviceId: String, isActiveDeviceLogout: Boolean, allDeviceLogout: Boolean
    ) {
        this.isActiveDeviceLogout = isActiveDeviceLogout
        signupViewmodel.logout(
            viewModelScope = signupViewmodel.viewModelScope,
            apiCallJobs = signupViewmodel.apiCallJobs,
            logoutRequest = LogoutRequest(
                deviceIdToLogout = deviceId, allDeviceLogout = allDeviceLogout
            ),
        )
    }

    private fun launchGmailLogin() {
        val googleIdOption = GetGoogleIdOption.Builder().setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.client_id)).setAutoSelectEnabled(true).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
        lifecycleScope.launch {
            try {
                val result =
                    credentialManager.getCredential(context = requireActivity(), request = request)
                handleGmailSignIn(result = result)
            } catch (ex: Exception) {
                logCrashlytics(
                    throwable = ex,
                    tag = "launchGmailLogin",
                    message = "launchGmailLogin failed in SignupFragment ${ex.localizedMessage}"
                )
            }
        }
    }

    private fun handleGmailSignIn(result: GetCredentialResponse) {
        val credential = result.credential
        if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
            showProgressBar()
            signupViewmodel.loginGmail(
                viewModelScope = signupViewmodel.viewModelScope,
                apiCallJobs = signupViewmodel.apiCallJobs,
                socialLoginRequest = SocialLoginRequest(
                    token = googleCredential.idToken,
                    userTypeId = Keys.ELECTRICIAN_ID,
                    connectingDeviceInfo = ConnectingDeviceInfo(
                        deviceID = requireContext().getAndroidId(),
                        deviceName = requireContext().getDeviceName(),
                    )
                )
            )
        } else {
            Log.w(TAG, "Unexpected credential type")
        }
    }

    private fun launchAppleLogin() {
        val provider = OAuthProvider.newBuilder("apple.com")
        provider.scopes = listOf("email", "name")

        val pending = auth.pendingAuthResult
        if (pending != null) {
            pending.addOnSuccessListener { handleAppleLogin(it) }
                .addOnFailureListener { e -> Log.e("AppleSignIn", "Pending auth failed", e) }
        } else {
            auth.startActivityForSignInWithProvider(requireActivity(), provider.build())
                .addOnSuccessListener { handleAppleLogin(it) }
                .addOnFailureListener { e -> Log.e("AppleSignIn", "Apple login failed", e) }
        }
    }


    private fun handleAppleLogin(authResult: AuthResult) {
        val credential = authResult.credential.safeCast<OAuthCredential>()
        val idToken = credential?.idToken
        val additionalInfo = authResult.additionalUserInfo
        val profile = additionalInfo?.profile
        val firstName = profile?.get("given_name") as? String
        val lastName = profile?.get("family_name") as? String
        showProgressBar()
        signupViewmodel.loginApple(
            viewModelScope = signupViewmodel.viewModelScope,
            apiCallJobs = signupViewmodel.apiCallJobs,
            socialLoginRequestForApple = SocialLoginRequestForApple(
                token = idToken,
                userTypeId = Keys.ELECTRICIAN_ID,
                firstName = firstName.safeUnwrap(),
                lastName = lastName.safeUnwrap(),
                connectingDeviceInfo = ConnectingDeviceInfo(
                    deviceID = requireContext().getAndroidId(),
                    deviceName = requireContext().getDeviceName(),
                )
            )
        )
    }

    private fun setDeviceAction(deviceAction: ConnectedDevicesInfo?) {
        if (deviceAction != null) {
            val deviceAction = deviceAction.action
            when (deviceAction) {
                DeviceRoute.DASHBOARD.intValue -> {
                    navigationToDashboard()
                }

                DeviceRoute.CONNECTED_DEVICES.intValue -> {
                    delayedAction(block = {
                        navigateToConnectedDevices()
                    })
                }

                DeviceRoute.VERIFY_DEVICE.intValue -> {
                    delayedAction(block = {
                        sendCodeOnNum(
                            inputNumber = signupState.recipientNumber,
                            mTag = Keys.SOCIAL_SIGNUP_OTP_SMS_TAG
                        )
                    })
                }

            }
        } else {
            hideProgressBar()
        }
    }

    private fun signInWithOutlook() {
        authHelper.signIn(activity = requireActivity()) { result, error ->
            when {
                result != null -> {
                    val idToken = result.account.idToken.safeUnwrap()
                    showProgressBar()
                    signupViewmodel.loginOutlook(
                        viewModelScope = signupViewmodel.viewModelScope,
                        apiCallJobs = signupViewmodel.apiCallJobs,
                        socialLoginRequest = SocialLoginRequest(
                            token = idToken,
                            userTypeId = Keys.ELECTRICIAN_ID,
                            connectingDeviceInfo = ConnectingDeviceInfo(
                                deviceID = requireContext().getAndroidId(),
                                deviceName = requireContext().getDeviceName(),
                            )
                        )
                    )
                }

                error != null -> {
                    hideProgressBar()
                    Log.d(TAG, error.message ?: "Authentication failed")
                }

                else -> {
                    hideProgressBar()
                    Log.d(TAG, "Sign in canceled")
                }
            }
        }
    }

    private fun navigationToDashboard() {
        hideProgressBar()
        signupViewmodel.setUserEmail(email = email.safeUnwrap())
        delayedAction(block = {
            requireContext().openActivity(StarterActivity::class.java)
            activity?.finish()
        })
    }

    private fun delayedAction(block: () -> Unit) {
        delayOnLifecycle(
            delayInMs = 1000L,
            coroutineContext = signupViewmodel.coroutineContextProvider.main,
            block = block
        )
    }

    private fun navigateToConnectedDevices() {
        hideProgressBar()
        val activeDialogFragment = ActiveDevicesBottomSheet()
        childFragmentManager.showBottomSheetFragment(
            bottomSheetFragment = activeDialogFragment,
            tag = getString(R.string.active_devices),
            configureBottomSheet = {
                activeDialogFragment.setClickListener(this)
            })
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.add_icon -> {
                setLicenseState()
            }

            R.id.imgBackButton -> {
                onBackPressedCallback?.handleOnBackPressed()
            }

            R.id.ivCheck -> {
                acceptTermsConds()
            }

            R.id.btnSendCodeOnNumber -> {
                sendCodeOnNum()
            }

            R.id.btnSendCodeOnEmail -> {
                sendCodeOnEmail()
            }

            R.id.tv_Login -> {
                navigateToLogin()
            }

            R.id.etLocation -> {
                binding?.userFields?.recyclerviewLoc?.gone()
            }

            R.id.btnSignup -> {
                signupOrProfileUpdate(view = view)
            }

            R.id.gmail_login -> {
                withInternetCheck {
                    launchGmailLogin()
                }
            }

            R.id.outlook_login -> {
                withInternetCheck {
                    signInWithOutlook()
                }
            }

            R.id.apple_login -> {
                withInternetCheck {
                    launchAppleLogin()
                }
            }
        }
    }

    private fun signupOrProfileUpdate(view: View) {
        binding?.apply {
            signupState.isSearchEnable = false
            var isValid = true
            val email = userFields.etEmail.getStringValue()
            val firstName = userFields.etFirstName.getStringValue()
            val lastName = userFields.etLastName.getStringValue()
            val password = userFields.etPassword.getStringValue()
            val location = userFields.etLocation.getStringValue()
            val unitNum = userFields.etUnitNum.getStringValue()
            val streetNum = userFields.etStreetNum.getStringValue()
            val streetName = userFields.etStreetName.getStringValue()
            val town = userFields.etTown.text.safeToString()
            val mobileNo = userFields.etPhoneNumber.getStringValue()
            val postCode = userFields.etPostCode.text.safeToString()
            val state = userFields.etState.text.safeToString()
            val isPhotoVoltaic = userFields.checkBoxPVD.getCheckedState()
            val isSWH = userFields.checkBoxSWH.getCheckedState()
            val asoLicenseNumber = accountTypeFields.etAsoLicense.getStringValue()

            //val isTermAccepted = signupState.agree
            fun validateFields(): Boolean {
                var firstInvalidView: View? = null
                fun recordInvalid(view: View) {
                    if (firstInvalidView == null) firstInvalidView = view
                }
                if (!userFields.etFirstName.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_first_name)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etFirstName)
                }

                if (!userFields.etLastName.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_last_name)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etLastName)
                }

                if (signupState.isSignup && !signupState.isAuthorizedPartnerLogin) {
                    if (!userFields.TextFieldPassword.validate(
                            { it.isNotEmpty() }, getString(R.string.please_enter_password)
                        )
                    ) {
                        isValid = false
                        recordInvalid(userFields.TextFieldPassword)
                    }

                    if (!userFields.etPhoneNumber.validate(
                            { it == signupViewmodel.enteredNumberForSignup },
                            getString(R.string.updated_number_must_verified)
                        )
                    ) {
                        isValid = false
                        recordInvalid(userFields.etPhoneNumber)
                        userFields.btnSendCodeOnNumber.visible()
                        userFields.ivVerifiedTickNumber.invisible()
                    }

                    if (!userFields.etEmail.validate(
                            { it == signupViewmodel.enteredEmailForSignup },
                            getString(R.string.updated_email_must_verified)
                        )
                    ) {
                        isValid = false
                        recordInvalid(userFields.etEmail)
                        userFields.btnSendCodeOnEmail.visible()
                        userFields.ivVerifiedTickEmail.invisible()
                    }
                }

                if (!userFields.etEmail.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_email)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etEmail)
                }
                if (!userFields.etEmail.validate(
                        { it.isValidEmail() }, getString(R.string.invalid_email)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etEmail)
                }

                if (!userFields.etPhoneNumber.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_number)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etPhoneNumber)
                }
                if (!userFields.etPhoneNumber.validate(
                        { it.length >= 9 }, getString(R.string.number_must_be_at_least_10_digits)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etPhoneNumber)
                }

                if (!userFields.TextFieldLocation.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_address)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.TextFieldLocation)
                }

                if (!userFields.etStreetName.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_street_name)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etStreetName)
                }

                if (userFields.etPostCode.text?.isNotEmpty() != true) {
                    userFields.textInputLayoutPostCode.error =
                        getString(R.string.please_enter_post_code)
                    recordInvalid(userFields.textInputLayoutPostCode)
                    isValid = false
                } else {
                    userFields.textInputLayoutPostCode.error = null
                }

                if (userFields.etTown.text?.isNotEmpty() != true) {
                    userFields.textInputLayoutTown.error = getString(R.string.please_enter_town)
                    recordInvalid(userFields.textInputLayoutTown)
                    isValid = false
                } else {
                    userFields.textInputLayoutTown.error = null
                }

                if (!signupState.selectedStateItems.all { it.licenseNumber.isNotEmpty() }) {
                    isValid = false
                }

                if (signupState.usedItems.any { it.id == 0 }) {
                    alertDialog(
                        title = resources.getString(R.string.error),
                        message = resources.getString(R.string.select_state)
                    ) {}
                    isValid = false
                }

                if (!userFields.spinnerStreetType.validateSpinner(errorText = getString(R.string.please_select_street_type))) {
                    isValid = false
                    recordInvalid(userFields.spinnerStreetType)
                }

                if (userFields.etState.text?.isNotEmpty() != true) {
                    userFields.textInputLayoutState.error = getString(R.string.please_select_state)
                    recordInvalid(userFields.textInputLayoutState)
                    isValid = false
                } else {
                    userFields.textInputLayoutState.error = null
                }

                if (!userFields.checkBoxPVD.getCheckedState() && !userFields.checkBoxSWH.getCheckedState()) {
                    view.showBottomMessage(
                        message = getString(R.string.pvd_and_swh_both_not_selected),
                        textColor = R.color.red
                    )
                    isValid = false
                }

                if (userFields.checkBoxPVD.getCheckedState()) {
                    if (!accountTypeFields.etAsoLicense.validate(
                            { it.isNotEmpty() && it.length >= 8 },
                            getString(R.string.please_enter_aso)
                        )
                    ) {
                        isValid = false
                        recordInvalid(accountTypeFields.etAsoLicense)
                    }
                }

                val unitNum = userFields.etUnitNum.getStringValue()
                val streetNum = userFields.etStreetNum.getStringValue()
                val isUnitNumEntered = unitNum.isNotEmpty()
                val isStreetNumEntered = streetNum.isNotEmpty()
                val isUnitTypeValid = userFields.spinnerUnitType.validateSpinner(
                    errorText = getString(R.string.please_select_unit_type), required = false
                )

                val isStreetNumValid = when {
                    // Case 1: Both unit number and unit type entered → street number optional
                    isUnitNumEntered && isUnitTypeValid -> {
                        userFields.etStreetNum.error = null
                        userFields.tvStreetNum.setSafeText(getString(R.string.street_number_title))
                        true
                    }

                    // Case 2: Only street number entered, unit fields empty → VALID
                    isStreetNumEntered && !isUnitNumEntered && !isUnitTypeValid -> {
                        userFields.etUnitNum.error = null
                        userFields.tvUnitNum.setSafeText(getString(R.string.unit_no))
                        userFields.tvStreetNum.setLabelWithAsterisk(getString(R.string.street_number_title))
                        true
                    }

                    // Case 3: Street number + (only unit num or only unit type) → INVALID
                    isStreetNumEntered && (isUnitNumEntered xor isUnitTypeValid) -> {
                        userFields.etStreetNum.error = null
                        userFields.tvUnitNum.setLabelWithAsterisk(getString(R.string.unit_no))
                        userFields.tvUnitType.setLabelWithAsterisk(getString(R.string.unit_type))

                        if (!isUnitNumEntered) {
                            if (!userFields.etUnitNum.validate(
                                    validator = { it.isNotEmpty() },
                                    errorMessage = getString(R.string.please_enter_unit_num),
                                    scrollView = scrollView
                                )
                            ) recordInvalid(userFields.etUnitNum)
                        }
                        if (!isUnitTypeValid) {
                            if (!userFields.spinnerUnitType.validateSpinner(
                                    errorText = getString(R.string.please_select_unit_type),
                                    required = true
                                )
                            ) recordInvalid(userFields.spinnerUnitType)
                        }
                        false
                    }

                    // Case 4: Unit number entered but missing type → INVALID
                    isUnitNumEntered && !isUnitTypeValid -> {
                        if (!userFields.spinnerUnitType.validateSpinner(
                                errorText = getString(R.string.please_select_unit_type),
                                required = true
                            )
                        ) recordInvalid(userFields.spinnerUnitType)

                        userFields.tvUnitType.setLabelWithAsterisk(getString(R.string.unit_type))
                        false
                    }

                    // Case 5: Unit type selected but missing number → INVALID
                    !isUnitNumEntered && isUnitTypeValid -> {
                        userFields.tvUnitType.setLabelWithAsterisk(getString(R.string.unit_type))
                        userFields.tvUnitNum.setLabelWithAsterisk(getString(R.string.unit_no))

                        if (!userFields.etUnitNum.validate(
                                validator = { it.isNotEmpty() },
                                errorMessage = getString(R.string.please_enter_unit_num),
                                scrollView = scrollView
                            )
                        ) recordInvalid(userFields.etUnitNum)

                        false
                    }

                    // Case 6: All empty → street number REQUIRED
                    else -> {
                        userFields.tvStreetNum.setLabelWithAsterisk(getString(R.string.street_number_title))

                        val valid = userFields.etStreetNum.validate(
                            validator = { it.isNotEmpty() },
                            errorMessage = getString(R.string.please_enter_street_num),
                            scrollView = scrollView
                        )
                        if (!valid) recordInvalid(userFields.etStreetNum)
                        valid
                    }
                }
                isValid = isValid && isStreetNumValid

                // Final scroll to first invalid field
                firstInvalidView?.let { scrollView.scrollToView(it) }

                return isValid
            }

            fun validateSignupFields(): Boolean {
                var isValid = true
                var firstInvalidView: View? = null

                fun recordInvalid(view: View) {
                    if (firstInvalidView == null) firstInvalidView = view
                }

                if (!userFields.etFirstName.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_first_name)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etFirstName)
                }

                if (!userFields.etLastName.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_last_name)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etLastName)
                }

                if (!userFields.etEmail.validate(
                        { it.isNotEmpty() }, getString(R.string.please_enter_email)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etEmail)
                }

                if (!userFields.etEmail.validate(
                        { it.isValidEmail() }, getString(R.string.invalid_email)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.etEmail)
                }

                if (!userFields.TextFieldPassword.validate(
                        { it.isNotEmpty() && it.isValidPassword() },
                        getString(R.string.password_error)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.TextFieldPassword)
                }

                if (!userFields.TextFieldConfirmPassword.validate(
                        { it.isNotEmpty() && it == userFields.TextFieldPassword.editText?.text.toString() },
                        getString(R.string.passwords_do_not_match)
                    )
                ) {
                    isValid = false
                    recordInvalid(userFields.TextFieldConfirmPassword)
                }

                firstInvalidView?.let { scrollView.scrollToView(it) }

                return isValid
            }
            when {
                signupState.isSignup && validateSignupFields() && signupState.isValidPassword && signupViewmodel.isSignupEmailVerify -> {

                    showProgressBar()
                    signupApiCall(
                        signupRequest = SignupRequest(
                            email = email,
                            firstName = firstName,
                            lastName = lastName,
                            password = password,
                            isNew = true,
                            connectingDeviceInfo = ConnectingDeviceInfo(
                                deviceID = requireContext().getAndroidId(),
                                deviceName = requireContext().getDeviceName()
                            )
                        )
                    )
                }

                !signupState.isSignup && validateFields() && signupViewmodel.isSignupEmailVerify && signupViewmodel.isSignupNumVerify -> {
                    showProgressBar()
                    saveElectricianApiCall(
                        userId = userId, saveElectricianRequest = SaveElectricianRequest(
                            email = email,
                            firstName = firstName,
                            lastName = lastName,
                            mobileNo = "${signupState.selectedCountryCode}$mobileNo",
                            address = location,
                            isPhotoVoltaic = isPhotoVoltaic,
                            isSWH = isSWH,
                            asoLicenseNumber = asoLicenseNumber,
                            electricianStatesLicense = signupState.selectedStateItems,
                            postCode = postCode,
                            town = town,
                            streetNumber = streetNum,
                            state = state,
                            unitNumber = unitNum,
                            unitType = signupState.unitType,
                            streetType = signupState.streetType,
                            unitTypeId = signupState.unitTypeId,
                            streetName = streetName,
                            streetTypeId = signupState.streetTypeId,
                        )
                    )
                }

                signupState.isSignup && !signupViewmodel.isSignupEmailVerify -> {
                    binding?.userFields?.etPhoneNumber?.showBottomMessage(
                        getString(R.string.email_or_number)
                    )
                }

                !signupState.isSignup && (!signupViewmodel.isSignupNumVerify || !signupViewmodel.isSignupEmailVerify) -> {
                    binding?.userFields?.etPhoneNumber?.showBottomMessage(
                        getString(R.string.email_or_number)
                    )
                }
            }
        }
    }

    private fun acceptTermsConds() {
        if (!signupState.agree) {
            signupState.agree = true
            binding?.ivCheck?.setImageResource(R.drawable.checked_radio_button)
            binding?.btnSignup?.setEnabledState(
                isEnabled = true,
                enabledColorResId = R.color.primary,
                disabledColorResId = R.color.disabled_grey
            )
        } else {
            signupState.agree = false
            binding?.ivCheck?.setImageResource(R.drawable.unchecked_radio_btn)
            binding?.btnSignup?.setEnabledState(
                isEnabled = false,
                enabledColorResId = R.color.primary,
                disabledColorResId = R.color.disabled_grey
            )
        }
    }

    private fun sendCodeOnEmail() {
        binding?.apply {
            signupState.mTag = Keys.OTP_EMAIL_TAG
            val email = userFields.etEmail.getStringValue()
            signupState.recipientEmail = email
            signupViewmodel.enteredEmailForSignup = email
            when {
                email.isEmpty() -> userFields.etEmail.setEditTextValue(
                    email, getString(R.string.please_enter_email)
                )

                email.isValidEmail().not() -> userFields.etEmail.setEditTextValue(
                    email, getString(R.string.invalid_email)
                )

                else -> {
                    showProgressBar()
                    requestOtpApi(
                        email = signupState.recipientEmail,
                        recipientNumber = "",
                        otpRequestType = OtpRequestType.EMAIL,
                        smsOtpType = null,
                        emailOtpType = signupState.otpEmailType
                    )
                }

            }

        }
    }

    private fun sendCodeOnNum(inputNumber: String? = null, mTag: String? = null) {
        binding?.apply {
            if (mTag.isNullOrEmpty()) {
                signupState.mTag = Keys.OTP_SMS_TAG
            } else {
                signupState.mTag = Keys.SOCIAL_SIGNUP_OTP_SMS_TAG
            }

            val isFromParam = !inputNumber.isNullOrBlank()
            val finalNumber = inputNumber?.trim().orEmpty().ifEmpty {
                userFields.etPhoneNumber.getStringValue()
            }
            signupViewmodel.enteredNumberForSignup = finalNumber
            signupState.recipientEmail = ""

            when {
                finalNumber.isEmpty() -> userFields.etPhoneNumber.setEditTextValue(
                    finalNumber, getString(R.string.please_enter_number)
                )

                !isFromParam && finalNumber.isValidNumber().not() -> {
                    userFields.etPhoneNumber.error = getString(R.string.invalid_mobile)
                }

                else -> {
                    if (signupState.mTag == Keys.OTP_SMS_TAG) {
                        showProgressBar()
                    }

                    signupState.recipientNumber = if (isFromParam) {
                        finalNumber
                    } else {
                        "${signupState.selectedCountryCode}$finalNumber"
                    }
                    requestOtpApi(
                        recipientNumber = signupState.recipientNumber,
                        email = email.safeUnwrap(),
                        otpRequestType = OtpRequestType.MOBILE,
                        smsOtpType = signupState.otpSmsOtpType,
                        emailOtpType = null
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        hideProgressBar()
    }

    private fun enableAddressFields(enable: Boolean) {
        binding?.userFields?.apply {
            setViewsEnabled(
                isEnabled = enable,
                TextFieldPassword,
                TextFieldConfirmPassword,
                TextFieldLocation,
                TextFieldUnitNum,
                spinnerUnitType,
                TextFieldStreetNum,
                TextFieldStreetName,
                spinnerStreetType,
                etTown,
                etState,
                etPostCode,
                spinnerCountryCode,
                checkBoxPVD,
                checkBoxSWH
            )
        }
    }

    override fun onOtpDialogClick(tag: String) {
        hideProgressBar()
        binding?.apply {
            when (tag) {
                Keys.OTP_SMS_TAG -> {
                    signupViewmodel.existingCountryCode =
                        signupState.selectedCountryCode.safeUnwrap()
                    userFields.ivVerifiedTickNumber.visible()
                    userFields.btnSendCodeOnNumber.invisible()
                    signupViewmodel.isSignupNumVerify = true
                    userFields.etPhoneNumber.error = null
                }

                Keys.OTP_EMAIL_TAG -> {
                    userFields.ivVerifiedTickEmail.visible()
                    userFields.btnSendCodeOnEmail.invisible()
                    signupViewmodel.isSignupEmailVerify = true
                    userFields.etEmail.error = null
                    //get existing data if exists
                    showProgressBar()
                    signupViewmodel.getElectricianExistingData(
                        electricianDataRequest = ElectricianDataRequest(
                            email = signupState.recipientEmail
                        )
                    )
                }

                Keys.SOCIAL_SIGNUP_OTP_SMS_TAG -> {
                    navigationToDashboard()
                }
            }
        }
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            if (signupState.isSignup && signupState.recipientEmail.isNotEmpty()) {
                requireContext().showCustomDialog(
                    title = getString(R.string.alert),
                    message = getString(R.string.are_you_sure_you_want_to_go_back),
                    iconResId = R.drawable.ic_alert,
                    positiveText = getString(R.string.yes),
                    negativeText = getString(R.string.no),
                    positiveAction = {
                        findNavController().popBackStack()
                    },
                    negativeAction = {})
            } else if (signupState.isAuthorizedPartnerLogin) {
                showProgressBar()
                logoutApiCall(
                    deviceId = requireContext().getAndroidId(),
                    isActiveDeviceLogout = false,
                    allDeviceLogout = true
                )
            } else {
                findNavController().popBackStack()
            }
        }
    }

    override fun onDialogClick(deviceId: String) {
        requireContext().handleDeviceId(
            deviceIdToCheck = deviceId,
            logoutAction = { },
            nonLogoutAction = {
                logoutApiCall(
                    deviceId = deviceId, isActiveDeviceLogout = true, allDeviceLogout = false
                )
                signupViewmodel.logout(
                    viewModelScope = signupViewmodel.viewModelScope,
                    apiCallJobs = signupViewmodel.apiCallJobs,
                    logoutRequest = LogoutRequest(
                        deviceIdToLogout = deviceId, allDeviceLogout = false
                    ),
                )
            })
    }
}
