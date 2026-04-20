/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.feature.resources.ui

import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.au.formpanda.R
import com.au.formpanda.base.BaseFragment
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.FragmentResourceBinding
import com.au.formpanda.dialog.ImageViewerDialog
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.getAndroidId
import com.au.formpanda.extensions.getCurrentDateTime
import com.au.formpanda.extensions.getUpdatedLocation
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showBottomSheetFragment
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.visible
import com.au.formpanda.feature.resources.data.model.ResourcePhotosRequest
import com.au.formpanda.feature.resources.presentation.ResourceViewModel
import com.au.formpanda.feature.resources.presentation.model.ResourceResponse
import com.au.formpanda.interfaces.AddReferenceClickListener
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.interfaces.RefPhotoClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Utils
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ResourceFragment : BaseFragment<FragmentResourceBinding>(R.layout.fragment_resource),
    OnClickListener, AddReferenceClickListener, RefPhotoClickListener,
    SwipeRefreshLayout.OnRefreshListener {
    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var referenceAdapter: ResourceAdapter
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private val resourceViewModel: ResourceViewModel by viewModels()
    private lateinit var referenceArrayList: ArrayList<ResourceResponse>
    private var performedById = 0

    private val bundle = Bundle()
    private var isCamera = false
    private var jobId = 0
    override fun init() {
        fusedLocationProviderClient =
            LocationServices.getFusedLocationProviderClient(requireContext())
        referenceArrayList = ArrayList()
        getArgument()
        referenceAdapter = ResourceAdapter(refPhotoClickListener = this)
        backPress()
        lifecycleScope.launch(resourceViewModel.coroutineContextProvider.io) {
            performedById = resourceViewModel.getUserId()
        }
    }

    private fun getArgument() {
        jobId = arguments?.getInt(Keys.JOB_ID).safeUnwrap()
    }

    private fun fetchData() {
        if (Utils.isConnectionOn(context = requireContext())) {
            startShimmer()
            resourceViewModel.getReferencePhotos(jobId = jobId, isRefresh = true)
        } else {
            resourceViewModel.getReferencePhotos(jobId = jobId, isRefresh = false)

        }
    }

    override fun onBind() {
        fetchData()
        val listener = this
        binding?.apply {
            adapter = referenceAdapter
            layoutHeader.clickListener = listener
            layoutBottom.clickListener = listener
            resourceSwipeRefresh.setOnRefreshListener(listener)
            layoutHeader.tvWelcome.text = resources.getString(R.string.job_ref)
        }
    }

    override fun setupObservers() {
        observe(resourceViewModel.getReferenceResponseState, ::referenceResponse)
        observe(resourceViewModel.addReferenceResponseState, ::addReferenceResponse)
    }

    private fun addReferenceResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                if (fetchState.data != null) {
                    hideProgressBar()
                    stopShimmer()
                    fetchState.data.cast<SuccessResponse<ResourceResponse>> { response ->
                        val refData = response.data.safeCast<ResourceResponse>()
                        if (response.isSucceeded) {
                            referenceArrayList.add(
                                ResourceResponse(
                                    id = refData?.id.safeUnwrap(),
                                    title = refData?.title.safeUnwrap(),
                                    description = refData?.description.safeUnwrap(),
                                    photoURL = refData?.photoURL.safeUnwrap(),
                                    jobID = jobId
                                )
                            )
                            alertDialog(
                                title = getString(R.string.success), getString(
                                    R.string.ref_added
                                ), icon = R.drawable.ic_success_dialog
                            ) {
                                setReferenceAdapter()
                            }

                        } else {
                            alertDialog(
                                title = getString(R.string.error),
                                message = response.message.safeUnwrap()
                            ) {}
                        }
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

    private fun referenceResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                stopShimmer()
                stopLoaders()
                hideProgressBar()
                if (fetchState.data != null) {
                    referenceArrayList.clear()
                    fetchState.data.cast<List<ResourceResponse>> { response ->
                        response.map { resource ->
                            referenceArrayList.add(resource)
                        }
                        setReferenceAdapter()
                    }
                }
            }

            is FetchState.Failure -> {
                stopShimmer()
                stopLoaders()
                hideProgressBar()
                setReferenceAdapter()
            }
        }
    }

    private fun setReferenceAdapter() {
        binding?.layoutEmpty?.apply {
            if (referenceArrayList.size.safeUnwrap() > 0) {
                referenceAdapter.setItems(newRefList = referenceArrayList.safeUnwrap())
                root.gone()
            } else {
                root.visible()
                tvEmpty.setSafeText(getString(R.string.empty_photos))
                tvStartUpload.setSafeText(getString(R.string.upload_photos_to_display))
            }
        }
    }

    override fun onItemClick(photoUrl: String?) {
        imageViewerDialog(image = photoUrl.safeUnwrap())
    }

    private fun imageViewerDialog(image: String) {
        val customDialog = ImageViewerDialog(context = requireContext(), image = image)
        customDialog.setCloseButton {
            customDialog.hide()
        }
        customDialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        referenceAdapter.clearListeners()
        binding = null
    }

    private fun navigateToAddReference() {
        val addReferenceFragment = AddReferenceBottomSheet.getInstance()
        childFragmentManager.showBottomSheetFragment(
            bottomSheetFragment = addReferenceFragment,
            tag = getString(R.string.add_resource),
            bundle = bundle,
            configureBottomSheet = {
                addReferenceFragment.setClickListener(this)
            })
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.img_back -> {
                onBackPressedCallback?.handleOnBackPressed()
            }

            R.id.tv_upload -> {
                if (Utils.isConnectionOn(context = requireContext())) {
                    isCamera = false
                    handlePermissionRequest()
                } else {
                    requireContext().showToast(toastMessage = getString(R.string.please_check_your_internet_connection_and_try_again))
                }
            }

            R.id.tv_camera -> {
                if (Utils.isConnectionOn(context = requireContext())) {
                    isCamera = true
                    handlePermissionRequest()
                } else {
                    requireContext().showToast(toastMessage = getString(R.string.please_check_your_internet_connection_and_try_again))

                }
            }
        }
    }

    private fun backPress() {
        onBackPressedCallback = setupOnBackPressedCallback {
            Keys.IS_FRAGMENT = getString(R.string.isResources)
            findNavController().popBackStack()
        }
    }

    private fun handlePermissionRequest() {
        if (Utils.checkCameraStorageAndLocationPermission(requireContext())) {
            when (isCamera) {
                true -> {
                    bundle.putBoolean(Keys.IS_CAMERA, true)
                    navigateToAddReference()
                }

                false -> {
                    bundle.putBoolean(Keys.IS_CAMERA, false)
                    navigateToAddReference()
                }
            }
        } else {
            requestPermissions()
        }
    }

    private fun serverRequest(photo: String, title: String, description: String) {
        delayOnLifecycle(
            delayInMs = 100L,
            coroutineContext = resourceViewModel.coroutineContextProvider.main,
            block = {
                val captureTime = System.currentTimeMillis().getCurrentDateTime()
                resourceViewModel.addReferencePhoto(
                    jobId = jobId, refPhotoId = 0, referencePhotosRequest = ResourcePhotosRequest(
                        captureTime = captureTime,
                        ipAddress = Utils.getDeviceIpAddress().safeUnwrap(),
                        isPhotoUpdate = false,
                        latitude = latitude.toString(),
                        longitude = longitude.toString(),
                        performedByID = performedById,
                        photoBase64 = photo.safeUnwrap(),
                        title = title,
                        description = description,
                        uploadTime = captureTime,
                        userDeviceID = requireContext().getAndroidId()
                    )
                )
            })
    }

    private fun startLocationUpdates() {
        requireContext().getUpdatedLocation(onLocationSuccess = { location ->
            this.latitude = location.latitude
            this.longitude = location.longitude
        }, onLocationFailed = {})
    }

    override fun onResume() {
        super.onResume()
        startLocationUpdates()
        if (!isAutoTimeEnabled(context = requireContext())) {
            showAutoTimeAlert()
        }
    }

    private fun startShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.startShimmer()
            shimmerLayout.shimmerEffect.visible()
            resourceSwipeRefresh.gone()
        }
    }

    private fun stopShimmer() {
        binding?.apply {
            shimmerLayout.shimmerEffect.stopShimmer()
            shimmerLayout.shimmerEffect.gone()
            resourceSwipeRefresh.visible()
        }
    }

    override fun onRefresh() {
        fetchData()
    }

    override fun onAddReferenceClicked(photo: String, title: String, description: String) {
        showProgressBar()
        serverRequest(photo, title, description)
    }

    private fun stopLoaders() {
        binding?.apply {
            resourceSwipeRefresh.isRefreshing = false
        }
    }

}