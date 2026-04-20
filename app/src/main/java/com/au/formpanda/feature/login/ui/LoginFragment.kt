/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.feature.login.ui

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentLoginBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getDeviceName
import com.au.formpanda.extensions.getStringValue
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.handleDeviceId
import com.au.formpanda.extensions.invisible
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.isValidEmail
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.openActivity
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showBottomSheetFragment
import com.au.formpanda.extensions.showCustomDialog
import com.au.formpanda.extensions.showDialogFragment
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.extensions.visible
import com.au.formpanda.extensions.withInternetCheck
import com.au.formpanda.feature.linkeddevices.ui.ActiveDevicesBottomSheet
import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.login.data.model.LoginRequest
import com.au.formpanda.feature.login.data.model.LogoutRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequest
import com.au.formpanda.feature.login.data.model.SocialLoginRequestForApple
import com.au.formpanda.feature.login.presentation.LoginViewmodel
import com.au.formpanda.feature.login.presentation.model.ConnectedDevicesInfo
import com.au.formpanda.feature.login.presentation.model.LoginResponse
import com.au.formpanda.feature.otp.data.model.RequestOtpModel
import com.au.formpanda.feature.otp.ui.OtpDialogFragment
import com.au.formpanda.feature.starter.ui.StarterActivity
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.OnDialogClickListener
import com.au.formpanda.interfaces.OtpDialogClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.OTP_AUTHORIZED
import com.au.formpanda.utils.Keys.OTP_EMAIL
import com.au.formpanda.utils.Keys.OTP_NUMBER
import com.au.formpanda.utils.OutlookAuthHelper
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.enums.DeviceRoute
import com.au.formpanda.utils.enums.LoginEnums
import com.au.formpanda.utils.enums.OtpRequestType
import com.au.formpanda.utils.enums.SmsOtpType
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.OAuthCredential
import com.google.firebase.auth.OAuthProvider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException


@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding>(R.layout.fragment_login), OnClickListener,
    OnDialogClickListener, OtpDialogClickListener {

    private val loginViewmodel: LoginViewmodel by viewModels()
    private var email: String? = ""
    private var userId: Int? = 0
    private var isAuthorizedPartnerLogin: Boolean? = false
    var onBackPressedCallback: OnBackPressedCallback? = null
    private var mobileNUm: String? = ""
    private lateinit var credentialManager: CredentialManager
    private lateinit var auth: FirebaseAuth
    private var gmailCredentialJob: Job? = null
    private lateinit var authHelper: OutlookAuthHelper

    override fun init() {
        authHelper = OutlookAuthHelper(context = requireContext())
        auth = FirebaseAuth.getInstance()
        credentialManager = CredentialManager.create(requireContext().applicationContext)
        backPress()
    }

    override fun onBind() {
        binding?.apply {
            clickListener = this@LoginFragment
            layoutHeader.imgBackButton.gone()
            gmailLogin.setIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_g_oo_gole))
            outlookLogin.setIcon(
                ContextCompat.getDrawable(
                    requireContext(), R.drawable.outlook_icon
                )
            )
            appleLogin.setIcon(ContextCompat.getDrawable(requireContext(), R.drawable.ic_apple))
            outlookLogin.iconTint = null
            gmailLogin.iconTint = null
            setErrorMessage(message = "")
        }
    }

    private fun loginApiCall(
        email: String, password: String, connectingDeviceInfo: ConnectingDeviceInfo
    ) {
        loginViewmodel.login(
            loginRequest = LoginRequest(
                email = email, password = password, connectingDeviceInfo = connectingDeviceInfo
            )
        )
    }

    override fun setupObservers() {
        observe(loginViewmodel.loginResponseState, ::loginResponse)
        observe(loginViewmodel.requestOtpResponseState, ::requestOtpResponse)
        observe(loginViewmodel.logoutResponseState, ::logoutResponse)
    }

    private fun loginResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit

            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<LoginResponse>> { response ->
                    if (!response.isSucceeded) {
                        hideProgressBar()
                        setErrorMessage(response.message)
                        return@cast
                    }

                    val loginResponse = response.data.safeCast<LoginResponse>()
                    email = loginResponse?.userClaims?.email
                    userId = loginResponse?.userClaims?.userId
                    mobileNUm = loginResponse?.userClaims?.mobile
                    loginViewmodel.setAccessToken(loginResponse?.token.safeUnwrap())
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
                                    hideProgressBar()
                                    delayedAction {
                                        navigate(
                                            LoginFragmentDirections.actionLoginFragmentToSignupFragment(
                                                isSocialSignup = false,
                                                isSignup = false,
                                                email = email.safeUnwrap(),
                                                userId = userId.safeUnwrap()
                                            )
                                        )
                                    }
                                },
                                negativeAction = { logoutApiCall() },
                                isCancelable = false,
                                onDismiss = {})
                        }

                        LoginEnums.SHOULD_NOT_SHOW_POPUP.value -> {
                            isAuthorizedPartnerLogin = true
                            hideProgressBar()
                            delayedAction {
                                navigate(
                                    LoginFragmentDirections.actionLoginFragmentToSignupFragment(
                                        isSocialSignup = false,
                                        isSignup = false,
                                        email = email.safeUnwrap(),
                                        userId = userId.safeUnwrap()
                                    )
                                )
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
                setErrorMessage(fetchState.error.message)
            }
        }
    }

    private fun logoutApiCall() {
        loginViewmodel.logout(
            viewModelScope = loginViewmodel.viewModelScope,
            apiCallJobs = loginViewmodel.apiCallJobs,
            logoutRequest = LogoutRequest(
                deviceIdToLogout = requireContext().getAndroidId(), allDeviceLogout = true
            ),
        )
    }

    private fun setErrorMessage(message: String?) {
        if (message.isNullOrEmpty()) {
            binding?.tvErrorMessage?.invisible()
        } else {
            binding?.tvErrorMessage?.setSafeText(message)
            binding?.tvErrorMessage?.visible()
        }
    }

    private fun requestOtpResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        showOtpDialog()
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
                        if (isAuthorizedPartnerLogin == true) {
                            hideProgressBar()
                        } else {
                            requestOtpApi(mobileNum = mobileNUm)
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

    private fun showOtpDialog() {
        hideProgressBar()
        val otpDialog = OtpDialogFragment()
        otpDialog.isCancelable = false
        val bundle = Bundle()
        bundle.putString(Keys.OTP_TAG, tag)
        bundle.putString(OTP_NUMBER, mobileNUm)
        bundle.putString(OTP_EMAIL, email)
        bundle.putBoolean(OTP_AUTHORIZED, true)
        childFragmentManager.showDialogFragment(
            dialogFragment = otpDialog, tag = Keys.OTP_SMS_TAG, bundle = bundle, configureDialog = {
                otpDialog.setClickListener(this)
                otpDialog.setEmailOtpType(emailOtpType = null)
                otpDialog.setSmsOtpType(smsOtpType = SmsOtpType.VERIFY_DEVICE)
            })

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
                        requestOtpApi(mobileNum = mobileNUm)
                    })
                }

            }
        } else {
            hideProgressBar()
        }
    }

    private fun delayedAction(block: () -> Unit) {
        delayOnLifecycle(
            delayInMs = 1000L,
            coroutineContext = loginViewmodel.coroutineContextProvider.main,
            block = block
        )
    }

    private fun requestOtpApi(mobileNum: String?) {
        loginViewmodel.requestOtpAuthorized(
            viewModelScope = loginViewmodel.viewModelScope,
            apiCallJobs = loginViewmodel.apiCallJobs,
            requestOtpModel = RequestOtpModel(
                email = email,
                deviceId = requireContext().getAndroidId(),
                emailOtpType = null,
                mobileNo = mobileNum,
                smsOtpType = SmsOtpType.VERIFY_DEVICE.intValue,
                otpRequestType = OtpRequestType.MOBILE.intValue,
                connectingDeviceInfo = ConnectingDeviceInfo(
                    deviceID = requireContext().getAndroidId(),
                    deviceName = requireContext().getDeviceName()
                )
            )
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

    override fun onDialogClick(deviceId: String) {
        requireContext().handleDeviceId(
            deviceIdToCheck = deviceId,
            logoutAction = { },
            nonLogoutAction = {
                loginViewmodel.logout(
                    viewModelScope = loginViewmodel.viewModelScope,
                    apiCallJobs = loginViewmodel.apiCallJobs,
                    logoutRequest = LogoutRequest(
                        deviceIdToLogout = deviceId, allDeviceLogout = false
                    ),
                )
            })
    }

    override fun onOtpDialogClick(tag: String) {
        navigationToDashboard()
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun navigationToDashboard() {
        hideProgressBar()
        loginViewmodel.setUserEmail(email = email.safeUnwrap())
        delayedAction(block = {
            requireContext().openActivity(StarterActivity::class.java)
            activity?.finish()
        })
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.tvRegister -> {
                navigate(
                    LoginFragmentDirections.actionLoginFragmentToSignupFragment(
                        isSocialSignup = false, isSignup = true, email = ""
                    )
                )
            }

            R.id.btnSignin -> {
                binding?.apply {
                    setErrorMessage(message = "")
                    val email = etEmail.getStringValue().trim()
                    val password = etPassword.getStringValue()
                    when {
                        email.isEmpty() -> {
                            setErrorMessage(message = getString(R.string.please_enter_email))
                        }

                        email.isValidEmail().not() -> {
                            setErrorMessage(message = getString(R.string.invalid_email))
                        }

                        password.isEmpty() -> {
                            setErrorMessage(message = getString(R.string.please_enter_password))
                        }

                        else -> {
                            Utils.hideKeyboard(requireContext(), binding?.btnSignin?.rootView!!)
                            showProgressBar()
                            loginApiCall(
                                email = email,
                                password = password,
                                connectingDeviceInfo = ConnectingDeviceInfo(
                                    deviceID = requireContext().getAndroidId(),
                                    deviceName = requireContext().getDeviceName()
                                )
                            )
                        }
                    }
                }
            }

            R.id.tvForgotPassword -> {
                navigate(
                    LoginFragmentDirections.actionLoginFragmentToForgotPasswordFragment()
                )

            }

            R.id.outlook_login -> {
                setErrorMessage(message = "")
                withInternetCheck {
                    signInWithOutlook()
                }
            }

            R.id.gmail_login -> {
                withInternetCheck {
                    launchGmailLogin()
                }
                setErrorMessage(message = "")
            }

            R.id.apple_login -> {
                withInternetCheck {
                    launchAppleLogin()
                }
                setErrorMessage(message = "")
            }

        }
    }

    private fun signInWithOutlook() {
        authHelper.signIn(activity = requireActivity()) { result, error ->
            when {
                result != null -> {
                    val idToken = result.account.idToken.safeUnwrap()

                    showProgressBar()
                    loginViewmodel.loginOutlook(
                        viewModelScope = loginViewmodel.viewModelScope,
                        apiCallJobs = loginViewmodel.apiCallJobs,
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

    private fun handleGmailSignIn(result: GetCredentialResponse) {
        val credential = result.credential
        if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
            showProgressBar()
            loginViewmodel.loginGmail(
                viewModelScope = loginViewmodel.viewModelScope,
                apiCallJobs = loginViewmodel.apiCallJobs,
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


    private fun launchGmailLogin() {
        gmailCredentialJob?.cancel()
        val googleIdOption = GetGoogleIdOption.Builder().setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.client_id)).setAutoSelectEnabled(true).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(googleIdOption).build()
        val safeActivity = activity
        if (safeActivity == null || safeActivity.isDestroyed || safeActivity.isFinishing) {
            return
        }
        gmailCredentialJob = viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result =
                    credentialManager.getCredential(context = safeActivity, request = request)
                handleGmailSignIn(result = result)
            } catch (ex: CancellationException) {
                logCrashlytics(
                    throwable = ex,
                    tag = "launchGmailLogin",
                    message = "Launching gmail login failed"
                )
            } catch (ex: Exception) {
                logCrashlytics(
                    throwable = ex,
                    tag = "launchGmailLogin",
                    message = "Launching gmail login failed"
                )
            }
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
            loginViewmodel.loginApple(
                viewModelScope = loginViewmodel.viewModelScope,
                apiCallJobs = loginViewmodel.apiCallJobs,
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

        private fun backPress() {
            onBackPressedCallback = setupOnBackPressedCallback {
                findNavController().popBackStack()
            }
        }
    override fun onDestroyView() {
        gmailCredentialJob?.cancel()
        gmailCredentialJob = null
        super.onDestroyView()
    }
    }


