/*
 * Copyright (c) Qasim Abbasi 2024.
 */


package com.au.formpanda.feature.profile.ui

import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentProfileBinding
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getDeviceName
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.navigate
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.seImageResource
import com.au.formpanda.extensions.setBackgroundTint
import com.au.formpanda.extensions.setOnResultListener
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showCustomDialog
import com.au.formpanda.extensions.visible
import com.au.formpanda.extensions.withInternetCheck
import com.au.formpanda.feature.login.data.model.ConnectingDeviceInfo
import com.au.formpanda.feature.main.MainActivity
import com.au.formpanda.feature.profile.data.model.UpdateStatusRequest
import com.au.formpanda.feature.profile.presentation.ProfileViewModel
import com.au.formpanda.feature.profile.presentation.model.ProfileModel
import com.au.formpanda.feature.profile.presentation.model.ProfileResponse
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.ITEM_UPDATE
import com.au.formpanda.utils.Keys.PROFILE_ITEM
import com.au.formpanda.utils.Utils
import com.au.formpanda.utils.enums.LoginEnums
import com.au.formpanda.utils.enums.NavigationKeys
import com.au.formpanda.utils.enums.ProfileKeys
import com.au.formpanda.utils.enums.ProfileStatus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class ProfileFragment : BaseFragment<FragmentProfileBinding>(R.layout.fragment_profile),
    SwipeRefreshLayout.OnRefreshListener, OnClickListener {

    private val profileList: ArrayList<ProfileModel> = ArrayList()
    private lateinit var profileAdapter: ProfileAdapter
    private val profileViewModel: ProfileViewModel by viewModels()
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private var profileStatus = ""
    private var isHome: Boolean = false
    private var isTermsAccepted = false
    private var isPVD = false
    private var isSWH = true
    private var userId: Int = 0
    private var userStatus: Int = 0
    private var isAllowedRedirection: Boolean = false
    private val args: ProfileFragmentArgs by navArgs()
    private lateinit var mContext: MainActivity
    private var isSubmitProfile: Boolean? = null

    override fun init() {
        mContext = (activity as MainActivity)
        isHome = args.isHome.safeUnwrap()
        setAdapterListener()
    }

    private fun setAdapterListener() {
        profileAdapter = ProfileAdapter { position ->
            val profileKey = profileList[position].profileKeys.intValue
            when (profileKey) {
                ProfileKeys.PROFILE_TO_SIGNATURE.intValue -> {
                    if (profileViewModel.getProfileSignature().isNotEmpty()) {
                        if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                            navigate(
                                ProfileFragmentDirections.actionProfileFragmentToSignatureDialogFragment()
                            )
                        } else {
                            requestPermissions()
                        }
                    } else {
                        if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                            navigate(
                                ProfileFragmentDirections.actionProfileFragmentToSignatureFragment(
                                    isProfile = true, mobileNumber = ""
                                )
                            )
                        } else {
                            requestPermissions()
                        }
                    }
                }

                ProfileKeys.PROFILE_TO_SELFIE.intValue -> {
                    if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                        navigate(ProfileFragmentDirections.actionProfileFragmentToTakeSelfiephoneFragment())
                    } else {
                        requestPermissions()
                    }
                }

                ProfileKeys.PROFILE_TO_DRIVING_LICENSE.intValue -> {
                    if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                        navigate(
                            ProfileFragmentDirections.actionProfileFragmentToLicenseFragment(
                                licenseId = ProfileKeys.PROFILE_TO_DRIVING_LICENSE.intValue
                            )
                        )
                    } else {
                        requestPermissions()
                    }

                }

                ProfileKeys.PROFILE_TO_ASO.intValue -> {
                    if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                        navigate(
                            ProfileFragmentDirections.actionProfileFragmentToLicenseFragment(
                                licenseId = ProfileKeys.PROFILE_TO_ASO.intValue
                            )
                        )
                    } else {
                        requestPermissions()
                    }

                }

                ProfileKeys.PROFILE_TO_ELECTRICAL.intValue -> {
                    if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                        navigate(
                            ProfileFragmentDirections.actionProfileFragmentToLicenseFragment(
                                licenseId = ProfileKeys.PROFILE_TO_ELECTRICAL.intValue
                            )
                        )
                    } else {
                        requestPermissions()
                    }

                }

                ProfileKeys.PROFILE_TO_TERMS_CONDITIONS.intValue -> {
                    if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
                        navigate(
                            ProfileFragmentDirections.actionProfileFragmentToTermsAndConditionFragment(
                                isAccepted = isTermsAccepted
                            )
                        )
                    } else {
                        requestPermissions()
                    }
                }
            }
        }
    }

    private fun fetchData() {
        getProfile()
    }

    override fun onBind() {
        startShimmer()
        lifecycleScope.launch(profileViewModel.coroutineContextProvider.io) {
            userId = profileViewModel.getUserId()
            userStatus = profileViewModel.getProfileStatusId()
            isAllowedRedirection = profileViewModel.isUserStatusRedirectionAllowed()
            fetchData()
        }
        initViews()
        setUploadItemResult()
    }

    private fun initViews() {
        val listener = this
        binding?.apply {
            adapter = profileAdapter
            layoutHeader.clickListener = listener
            clickListener = listener
            profileSwipeRefresh.setOnRefreshListener(listener)
            layoutHeader.profilePlaceholder = R.drawable.profile_placeholder
            layoutHeader.profileImage = profileViewModel.getSelfieImage()
            //setBackButton(isHome = isHome)
        }
        backPressDispatcher()
    }

    override fun setupObservers() {
        observe(profileViewModel.profileResponseState, ::profileResponse)
        observe(profileViewModel.updateStatusResponseState, ::updateProfileResponse)
        observe(profileViewModel.getStatusResponseState, ::getStatusResponse)
    }

    override fun onResume() {
        super.onResume()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun profileResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                if (fetchState.data != null) {
                    stopShimmer()
                    fetchState.data.cast<ProfileResponse> { response ->
                        setProfileData(profileData = response)
                    }
                }
            }

            is FetchState.Failure -> {
                stopShimmer()
                hideProgressBar()
                alertDialog(
                    title = getString(R.string.error),
                    message = fetchState.error.message.safeUnwrap()
                ) {}
            }
        }
    }

    private fun updateProfileResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                hideProgressBar()
                fetchState.data?.cast<SuccessResponse<String>> { response ->
                    if (response.isSucceeded) {
                        profileViewModel.getUserStatus(userId = userId)
                        alertDialog(
                            title = getString(R.string.success),
                            message = response.message,
                            icon = R.drawable.ic_success_dialog
                        ) {
                            navigateToHome()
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

    private fun getStatusResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<Any>> { response ->
                    if (response.isSucceeded) {
                        if (response.statusCode == LoginEnums.SHOULD_SHOW_POPUP.value) {
                            requireContext().showCustomDialog(
                                title = getString(R.string.alert),
                                message = response.message,
                                iconResId = R.drawable.ic_warning,
                                positiveText = getString(R.string.ok),
                                negativeText = getString(R.string.cancel),
                                positiveAction = {
                                    navigateToEditProfile()
                                },
                                negativeAction = { hideProgressBar() },
                                isCancelable = false,
                                onDismiss = {})
                        } else {
                            isSubmitProfile = response.data.safeCast<Boolean>()
                        }
                    }
                }
            }

            is FetchState.Failure -> {
                hideProgressBar()
                stopShimmer()
            }
        }
        profileViewModel.getProfile(
            isRefresh = true
        )
    }

    private fun getProfile() {
        if (Utils.isConnectionOn(context = requireContext())) {
            profileViewModel.getUserStatus(
                userId = userId
            )
        } else {
            profileViewModel.getProfile(
                isRefresh = false
            )

        }
    }

    private fun setBackButton(isHome: Boolean) {
        binding?.apply {
            if (isHome) {
                layoutHeader.imgBackButton.seImageResource(R.drawable.ic_back_circle)
                layoutHeader.imgBackButton.visible()
            } else {
                layoutHeader.imgBackButton.seImageResource(R.drawable.ic_logout_white)
                layoutHeader.imgBackButton.visible()
            }
        }
    }

    private fun setUploadItemResult() {
        hideProgressBar()
        setOnResultListener(requestKey = PROFILE_ITEM, listener = { _, bundle ->
            val result = bundle.getBoolean(ITEM_UPDATE)
            if (result) {
                startShimmer()
                fetchData()
            }
        })
    }

    private fun setProfileStatus(
        statusId: Int, profileStatusId: Int?, userAllowedRedirection: Boolean
    ) {
        val isHome = if (userAllowedRedirection) {
            statusId == ProfileStatus.APPROVED.value
        } else {
            profileStatusId == NavigationKeys.NAVIGATE_TO_DASHBOARD.value || profileStatusId == NavigationKeys.NAVIGATE_TO_PROFILE_BACK_DASHBOARD.value
        }

        when (statusId) {
            ProfileStatus.APPROVED.value -> setApprovedStatus(isHome = isHome)
            ProfileStatus.PENDING.value -> setPendingStatus(isHome = isHome)
            ProfileStatus.REJECTED.value -> setRejectedStatus(isHome = isHome)
            ProfileStatus.DOCUMENTS_UNVERIFIED.value -> setRequireMoreWork(isHome = isHome)
        }
    }

    private fun setProfileAdapter(iconColorList: List<Pair<Int, Int>>) {
        profileList.clear()
        profileList.add(
            ProfileModel(
                title = getString(R.string.installer_selfie_profile),
                desc = getString(R.string.we_will_use_this_to_validate_your_id),
                icon = iconColorList[1].first, // Icon for selfie
                bgColor = ContextCompat.getColor(
                    requireContext(), iconColorList[1].second
                ), // Color for selfie
                profileKeys = ProfileKeys.PROFILE_TO_SELFIE
            )
        )

        profileList.add(
            ProfileModel(
                title = getString(R.string.driving_license),
                desc = getString(R.string.take_a_picture_profile),
                icon = iconColorList[2].first, // Icon for driver license front
                bgColor = ContextCompat.getColor(
                    requireContext(), iconColorList[2].second
                ), // Color for driver license
                profileKeys = ProfileKeys.PROFILE_TO_DRIVING_LICENSE
            )
        )

        if (isPVD) {
            profileList.add(
                ProfileModel(
                    title = getString(R.string.aso_license),
                    desc = getString(R.string.take_a_picture_of_your_aso_license_front_and_back),
                    icon = iconColorList[4].first, // Icon for ASO license front
                    bgColor = ContextCompat.getColor(
                        requireContext(), iconColorList[4].second
                    ), // Color for ASO license
                    profileKeys = ProfileKeys.PROFILE_TO_ASO
                )
            )
        }

        if (isPVD || isSWH) {
            profileList.add(
                ProfileModel(
                    title = getString(R.string.electrical_license_profile),
                    desc = getString(R.string.take_a_picture_of_your_electrical_license_front_and_back),
                    icon = iconColorList[3].first, // Icon for electrician license front
                    bgColor = ContextCompat.getColor(
                        requireContext(), iconColorList[3].second
                    ), // Color for electrician license
                    profileKeys = ProfileKeys.PROFILE_TO_ELECTRICAL
                )
            )
        }

        profileList.add(
            ProfileModel(
                title = getString(R.string.signature),
                desc = getString(R.string.profile_sign_value),
                icon = iconColorList[0].first, // Icon for signature
                bgColor = ContextCompat.getColor(
                    requireContext(), iconColorList[0].second
                ), // Color for signature
                profileKeys = ProfileKeys.PROFILE_TO_SIGNATURE
            )
        )

        profileList.add(
            ProfileModel(
                title = getString(R.string.terms_and_conditions),
                desc = getString(R.string.you_need_to_agree_our_terms_and_conditions_for_verify_your_account),
                icon = iconColorList.last().first, // Icon for terms and conditions
                bgColor = ContextCompat.getColor(
                    requireContext(), iconColorList.last().second
                ), // Color for terms and conditions
                profileKeys = ProfileKeys.PROFILE_TO_TERMS_CONDITIONS
            )
        )

        profileAdapter.setItems(newProfileList = profileList)
    }

    private fun startShimmer() {
        binding?.apply {
            setProfileVisibility(visibility = false)
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            setProfileVisibility(visibility = true)
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()
        }
    }

    private fun setProfileData(profileData: ProfileResponse?) {
        profileData?.let {
            stopLoaders()
            hideProgressBar()
            isTermsAccepted = it.isTermAccepted.safeUnwrap()
            val fullName = it.fullName.safeUnwrap()
            profileViewModel.apply {
                setUserName(userName = fullName)
                setProfileSignature(profileSignature = it.signatureUrl.safeUnwrap())
                setStatusId(statusId = it.statusId)
                setSelfieImage(selfieImage = it.installerSelfie.safeUnwrap())
                setFrontDrivingLicenseImage(image = it.driverLicenseFront.safeUnwrap())
                setBackDrivingLicenseImage(image = it.driverLicenseBack.safeUnwrap())
                setFrontAsoImage(image = it.asoLicenseFront.safeUnwrap())
                setBackAsoImage(image = it.asoLicenseBack.safeUnwrap())
                setFrontElectricalImage(image = it.electricianLicenseFront.safeUnwrap())
                setDrivingLicenseIssueDate(date = it.dlIssueDate)
                setDrivingLicenseExpiryDate(date = it.dlExpiryDate)
                setAsoLicenseIssueDate(date = it.asoIssueDate)
                setAsoLicenseExpiryDate(date = it.asoExpiryDate)
                setElectricalLicenseIssueDate(date = it.electricalIssueDate)
                setElectricalLicenseExpiryDate(date = it.electricalExpiryDate)
                setAccreditationNum(accNum = it.electricianAccreditationNumber.safeUnwrap())
                updateProfileStatusId(statusId = it.profileStatusId.safeUnwrap())
                updateIsAllowRedirection(isAllowed = it.userStatusRedirectionAllowed.safeUnwrap())
            }

            profileStatus = it.statusName.safeUnwrap()
            isPVD = it.isPVD.safeUnwrap()
            isSWH = it.isSWH.safeUnwrap()
            setProfileStatus(
                statusId = it.statusId.safeUnwrap(),
                profileStatusId = profileData.profileStatusId.safeUnwrap(),
                userAllowedRedirection = profileData.userStatusRedirectionAllowed.safeUnwrap()
            )
            setProfileItemStatus(
                signatureStatus = it.signatureVerifiedId.safeUnwrap(),
                selfieStatus = it.selfieVerfiedId.safeUnwrap(),
                driverLicenseFrontStatus = it.driverLicenseFrontVerifiedId.safeUnwrap(),
                driverLicenseBackStatus = it.driverLicenseBackVerifiedId.safeUnwrap(),
                electricianLicenseFrontStatus = it.electricianLicenseFrontVerifiedId.safeUnwrap(),
                asoLicenseFrontStatus = it.asoLicenseFrontVerifiedId.safeUnwrap(),
                asoLicenseBackStatus = it.asoLicenseBackVerifiedId.safeUnwrap(),
                termsConditionStatus = it.isTermAccepted.safeUnwrap()
            )
            binding?.apply {
                layoutHeader.userName = fullName
                layoutHeader.accreditationNum = it.electricianAccreditationNumber.safeUnwrap()
                if (isSubmitProfile.safeUnwrap() && isTermsAccepted) {
                    btnSubmit.visible()
                } else {
                    btnSubmit.gone()
                }
            }
        }
    }

    private fun setProfileItemStatus(
        signatureStatus: Int,
        selfieStatus: Int,
        driverLicenseFrontStatus: Int,
        driverLicenseBackStatus: Int,
        electricianLicenseFrontStatus: Int,
        asoLicenseFrontStatus: Int,
        asoLicenseBackStatus: Int,
        termsConditionStatus: Boolean
    ) {
        val electricianLicenseStatus = when (electricianLicenseFrontStatus) {
            ProfileStatus.REJECTED.value -> ProfileStatus.REJECTED.value
            ProfileStatus.PENDING.value -> ProfileStatus.PENDING.value
            ProfileStatus.APPROVED.value -> ProfileStatus.APPROVED.value
            else -> ProfileStatus.DOCUMENTS_UNVERIFIED.value
        }

        // Consolidate front and back statuses for licenses
        val driverLicenseStatus = consolidateStatus(
            frontStatus = driverLicenseFrontStatus,
            backStatus = driverLicenseBackStatus
        )

        val asoLicenseStatus = consolidateStatus(
            frontStatus = asoLicenseFrontStatus,
            backStatus = asoLicenseBackStatus
        )

        val statusList = listOf(
            signatureStatus,
            selfieStatus,
            driverLicenseStatus,
            electricianLicenseStatus,
            asoLicenseStatus
        )
        val iconColorList = statusList.map { status ->
            when (status) {
                ProfileStatus.APPROVED.value -> Pair(R.drawable.ic_verified, R.color.green)
                ProfileStatus.PENDING.value -> Pair(R.drawable.ic_pending, R.color.orange)
                ProfileStatus.REJECTED.value -> Pair(R.drawable.ic_rejected, R.color.red)
                else -> Pair(first = R.drawable.ic_unvarified, second = R.color.red)
            }
        }
        // Handle terms and conditions
        val termsConditionPair = if (termsConditionStatus) {
            Pair(R.drawable.ic_verified, R.color.green)
        } else {
            Pair(R.drawable.ic_unvarified, R.color.red)
        }
        val extendedIconColorList = iconColorList + termsConditionPair

        setProfileAdapter(extendedIconColorList)
    }

    private fun consolidateStatus(frontStatus: Int, backStatus: Int): Int {
        return when {
            frontStatus == ProfileStatus.REJECTED.value || backStatus == ProfileStatus.REJECTED.value -> ProfileStatus.REJECTED.value
            frontStatus == ProfileStatus.PENDING.value || backStatus == ProfileStatus.PENDING.value -> ProfileStatus.PENDING.value
            frontStatus == ProfileStatus.APPROVED.value && backStatus == ProfileStatus.APPROVED.value -> ProfileStatus.APPROVED.value
            else -> ProfileStatus.DOCUMENTS_UNVERIFIED.value // Default to unverified if neither is set
        }
    }

    private fun setProfileVisibility(visibility: Boolean) {
        binding?.apply {
            if (visibility) {
                recyclerviewProfile.visible()
                layoutHeader.constraintProfile.visible()
            } else {
                recyclerviewProfile.gone()
                layoutHeader.constraintProfile.gone()
                btnSubmit.gone()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        profileAdapter.clearListener()
    }

    private fun backPressDispatcher() {
        onBackPressedCallback = setupOnBackPressedCallback {
            if (isHome) {
                navigateToHome()
            } else {
                mContext.finish()
            }
        }
    }

    private fun navigateToHome() {
        navigate(directions = ProfileFragmentDirections.actionProfileFragmentToHomeFragment())
    }

    private fun navigateToEditProfile() {
        navigate(
            directions = ProfileFragmentDirections.actionProfileFragmentToSignupFragment(
                isSocialSignup = false, isSignup = false, email = ""
            )
        )
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.imgBackButton -> {
                if (isHome) {
                    navigateToHome()
                } else {
                    mContext.clearData()
                }
            }

            R.id.constraint_profile -> {
                withInternetCheck {
                    navigateToEditProfile()
                }
            }

            R.id.btn_submit -> {
                showProgressBar()
                profileViewModel.updateUserStatus(
                    statusRequest = UpdateStatusRequest(
                        statusId = ProfileStatus.PENDING.value,
                        userId = userId,
                        userTypeId = Keys.ELECTRICIAN_ID,
                        connectingDeviceInfo = ConnectingDeviceInfo(
                            deviceID = requireContext().getAndroidId(),
                            deviceName = requireContext().getDeviceName()
                        )
                    )
                )
            }
        }
    }

    private fun setApprovedStatus(isHome: Boolean) {
        this.setProfileStatus(
            isHome = isHome,
            backgroundColorResId = R.color.green_color,
            borderColor = R.color.primary_light_dark,
            drawableResId = R.drawable.ic_tick,
            profileEditIcon = R.drawable.ic_view_profile
        )
    }

    private fun setPendingStatus(isHome: Boolean) {
        this.setProfileStatus(
            isHome = isHome,
            borderColor = R.color.orange,
            backgroundColorResId = R.color.orange,
            drawableResId = R.drawable.ic_pending,
            profileEditIcon = R.drawable.ic_view_profile
        )
    }

    private fun setRejectedStatus(isHome: Boolean) {
        this.setProfileStatus(
            isHome = isHome,
            borderColor = R.color.red,
            backgroundColorResId = R.color.red,
            drawableResId = R.drawable.ic_rejected,
            profileEditIcon = R.drawable.ic_edit_profile

        )
    }

    private fun setRequireMoreWork(isHome: Boolean) {
        this.setProfileStatus(
            isHome = isHome,
            borderColor = R.color.red,
            backgroundColorResId = R.color.red,
            drawableResId = R.drawable.ic_unvarified,
            profileEditIcon = R.drawable.ic_edit_profile

        )
    }

    private fun setProfileStatus(
        isHome: Boolean,
        backgroundColorResId: Int,
        borderColor: Int,
        drawableResId: Int,
        profileEditIcon: Int,
    ) {
        this.isHome = isHome
        setBackButton(isHome = isHome)
        binding?.layoutHeader?.apply {
            imgProfile.borderColor = ContextCompat.getColor(requireContext(), borderColor)
            imgVerify.setImageResource(drawableResId)
            imgVerify.setBackgroundTint(colorRes = backgroundColorResId)
            imgEditProfile.seImageResource(profileEditIcon)
        }

    }

    override fun onRefresh() {
        startShimmer()
        fetchData()
    }

    private fun stopLoaders() {
        binding?.apply {
            profileSwipeRefresh.isRefreshing = false
        }
    }

    override fun onStop() {
        super.onStop()
        profileViewModel.cancelAllJobs()
    }

}