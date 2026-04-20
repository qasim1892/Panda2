/*
 * Copyright (c) 2025 Qasim Abbasi
 */

package com.au.formpanda.feature.scanner.ui

import android.graphics.Bitmap
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.au.formpanda.BuildConfig
import com.au.formpanda.R
import com.au.formpanda.base.BaseActivity
import com.au.formpanda.common.FetchState
import com.au.formpanda.databinding.ActivityScannerBinding
import com.au.formpanda.dialog.BarcodeDialogFragment
import com.au.formpanda.extensions.bitmapToBase64
import com.au.formpanda.extensions.bitmapToFile
import com.au.formpanda.extensions.cast
import com.au.formpanda.extensions.convertUri
import com.au.formpanda.extensions.decodeSmart
import com.au.formpanda.extensions.delayOnLifecycle
import com.au.formpanda.extensions.getCurrentDateTime
import com.au.formpanda.extensions.getUpdatedLocation
import com.au.formpanda.extensions.identifier
import com.au.formpanda.extensions.isValid
import com.au.formpanda.extensions.isValidBarcode
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.observe
import com.au.formpanda.extensions.onBackPressed
import com.au.formpanda.extensions.safeCast
import com.au.formpanda.extensions.safeToString
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.showDialogFragment
import com.au.formpanda.extensions.splitBase64IntoParts
import com.au.formpanda.extensions.toStringOrEmpty
import com.au.formpanda.feature.requirements.presentation.model.CheckListPhoto
import com.au.formpanda.feature.scanner.presentation.ScannerViewModel
import com.au.formpanda.feature.starter.presentation.model.AppConfigResponse
import com.au.formpanda.geotag.GeoTagImage
import com.au.formpanda.interfaces.ManuallyEnterBarcodeDialogInterface
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.network.response.SuccessResponse
import com.au.formpanda.utils.BindingAdapters.setOnCheckedChanged
import com.au.formpanda.utils.Keys
import com.au.formpanda.utils.Keys.SCAN_BARCODE
import com.au.formpanda.utils.Keys.SCAN_IMAGE
import com.au.formpanda.utils.Keys.UPLOADED_ITEM_COUNT
import com.au.formpanda.utils.StcException
import com.au.formpanda.utils.SwitchTrackTextDrawable
import com.au.formpanda.utils.Utils.JPEG_IMAGE
import com.au.formpanda.utils.Utils.isConnectionOn
import com.au.formpanda.utils.enums.UploadPhotoType
import com.barkoder.Barkoder
import com.barkoder.BarkoderConfig
import com.barkoder.BarkoderHelper
import com.barkoder.enums.BarkoderARLocationType
import com.barkoder.enums.BarkoderARMode
import com.barkoder.enums.BarkoderConfigTemplate
import com.barkoder.enums.BarkoderResolution
import com.barkoder.interfaces.BarkoderResultCallback
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.lang.System.currentTimeMillis
import java.util.Random

@AndroidEntryPoint
class ScannerActivity : BaseActivity<ActivityScannerBinding>(R.layout.activity_scanner),
    BarkoderResultCallback, OnClickListener, ManuallyEnterBarcodeDialogInterface {

    private val scannerViewModel: ScannerViewModel by viewModels()
    private var barkoderKey: String = ""
    private var regex: String = ""
    private var location: Location? = null
    private var requiredUploadCount = 0
    private var performedById = 0
    private var checkListPhotos: ArrayList<CheckListPhoto>? = arrayListOf()
    private var geoTagImage: GeoTagImage? = null
    private var jobId = 0
    private var classTypeId = 0
    private var jobChecklistTemplateItemID = 0
    private var requiredCount: Int? = 0
    private var isFlashLightOn: Boolean = false
    var isSavingPhoto = false
    private var scanJob: Job? = null
    private var resolution: Int? = 0

    override fun init() {
        getUserId()
        getArguments()
        setBackPress()
        barkoderKey = scannerViewModel.getBarkoderKey()
        regex = scannerViewModel.getBarcodeRegex()
        geoTagImage = GeoTagImage(context = this)
        requiredCount = intent.getIntExtra(UPLOADED_ITEM_COUNT, 0)
        if (barkoderKey.isEmpty() || regex.isEmpty()) {
            if (isConnectionOn(context = this)) {
                showProgressDialog(context = this)
                scannerViewModel.getAppConfig(
                    sKey = BuildConfig.SECRET_KEY,
                    viewModelScope = scannerViewModel.viewModelScope,
                    apiCallJobs = scannerViewModel.apiCallJobs
                )
            }
        }
    }

    private fun getArguments() {
        intent.apply {
            jobId = getIntExtra(Keys.JOB_ID, 0).safeUnwrap()
            jobChecklistTemplateItemID = getIntExtra(Keys.TEMPLATE_ITEM_ID, 0).safeUnwrap()
            classTypeId = getIntExtra(Keys.CLASS_TYPE_ID, 0).safeUnwrap()
            resolution = getIntExtra(Keys.RESOLUTION, 0).safeUnwrap()
            requiredUploadCount = getIntExtra(Keys.REQUIRED_ITEM_COUNT, 0).safeUnwrap()
        }
    }

    override fun onBind() {
        setViews()
        fetchData()
    }

    private fun setViews() {
        val listener = this
        binding?.apply {
            setBarcoderConfigKey(key = scannerViewModel.getBarkoderKey())
            clickListener = listener
            startCamera()
            setQRConde(isQrCodeEnabled = false)
            scanModeToggle.setOnCheckedChanged { isQrCodeEnabled ->
                setQRConde(isQrCodeEnabled = isQrCodeEnabled)
            }
        }
    }

    private fun fetchData() {
        lifecycleScope.launch(scannerViewModel.coroutineContextProvider.main) {
            val barcodePhotsAsyncResult = async {
                scannerViewModel.getBarcodePhotos(
                    jobId = jobId, templateId = jobChecklistTemplateItemID
                )
            }
            val barcodePhotoResponse = barcodePhotsAsyncResult.await()
            checkListPhotos =
                barcodePhotoResponse.filter { !it.isDeleted }.safeCast<ArrayList<CheckListPhoto>>()
            val totalPhotoCount = checkListPhotos?.size.safeUnwrap()
            binding?.apply {
                scannedNum = "$totalPhotoCount / $requiredUploadCount"
            }
            startLocationUpdates()
            openScanner()
        }
    }

    override fun setupObservers() {
        observe(scannerViewModel.appConfigResponseState, ::appConfigResponse)
    }

    private fun appConfigResponse(fetchState: FetchState) {
        when (fetchState) {
            is FetchState.Loading -> Unit
            is FetchState.Success<*> -> {
                fetchState.data?.cast<SuccessResponse<List<AppConfigResponse>>> { response ->
                    if (response.isSucceeded) {
                        val appConfigResponse = response.data.safeCast<List<AppConfigResponse>>()
                        appConfigResponse?.forEach { config ->
                            when (config.key) {
                                Keys.GOOGLE_API_KEY -> {
                                    scannerViewModel.setGoogleApiKey(key = config.value.safeUnwrap())
                                }

                                Keys.BARKODER_KEY -> {
                                    scannerViewModel.setBarkoderKey(key = config.value.safeUnwrap())
                                }

                                Keys.BARCODE_REGEX -> {
                                    scannerViewModel.setBarcodeRegex(regex = config.value.safeUnwrap())
                                }

                                else -> Unit
                            }
                        }
                        setBarcoderConfigKey(key = scannerViewModel.getBarkoderKey())
                        hideProgressDialog(context = this)
                    }

                }
            }

            is FetchState.Failure -> {
                hideProgressDialog(context = this)
            }
        }
    }

    private fun setBarcoderConfigKey(key: String) {
        binding?.apply {
            barkoderView.config = BarkoderConfig(this@ScannerActivity, key) {}
        }
    }

    private fun handleImageProcessing(
        barcodeImage: String?, barcode: String?, captureTime: String, uploadTypeId: Int
    ) {
        try {

            val geoTagBitmapImage = processGeoTagImage(
                barcodeImage = barcodeImage, barcode = barcode
            )
            handleGeoTagResult(
                barcode = barcode,
                latitude = location?.latitude.safeUnwrap(),
                longitude = location?.longitude.safeUnwrap(),
                geoTagBitmapImage = geoTagBitmapImage,
                captureTime = captureTime,
                uploadTypeId = uploadTypeId
            )
        } catch (ex: StcException) {
            ex.printStackTrace()
            openScanner()
        }
    }

    private fun processGeoTagImage(
        barcodeImage: String?, barcode: String?
    ): Bitmap? {
        val fileName = "${jobId}_$barcode"
        geoTagImage?.apply {
            createImage(
                jobId = jobId.toStringOrEmpty(),
                fileUri = barcodeImage?.convertUri(),
                fileName = "${fileName.take(100)}$JPEG_IMAGE",
                location = location
            )
            setTextColor(Color.WHITE)
            setBackgroundColor(
                ContextCompat.getColor(
                    this@ScannerActivity, R.color.image_background
                )
            )
        }
        return geoTagImage?.getGeoTagBitmap()
    }


    private fun handleGeoTagResult(
        barcode: String?,
        latitude: Double,
        longitude: Double,
        geoTagBitmapImage: Bitmap?,
        captureTime: String,
        uploadTypeId: Int
    ) {

        val photoBase64 = geoTagBitmapImage?.bitmapToBase64(maxResolution = resolution.safeUnwrap())
        if (!photoBase64.isNullOrEmpty()) {
            handleLocalSave(
                photoBase64 = photoBase64,
                barcode = barcode,
                latitude = latitude,
                longitude = longitude,
                captureTime = captureTime,
                uploadTypeId = uploadTypeId,
                isOnlineCapture = isConnectionOn(context = this)
            )
        } else {
            isSavingPhoto = false
            handleError(error = getString(R.string.unable_to_scan_barcode))

        }
    }

    private fun handleLocalSave(
        photoBase64: String?,
        barcode: String?,
        latitude: Double?,
        longitude: Double?,
        captureTime: String,
        uploadTypeId: Int,
        isOnlineCapture: Boolean
    ) {
        lifecycleScope.launch(context = scannerViewModel.coroutineContextProvider.io) {
            val (p1, p2, p3) = splitBase64IntoParts(photoBase64.safeUnwrap())
            scannerViewModel.saveBarcodePhotoToLocal(
                CheckListPhoto(
                    id = Random().nextInt().safeUnwrap(),
                    photoURL = null,
                    photoBase64 = p1,
                    photoBase64Part2 = p2,
                    photoBase64Part3 = p3,
                    fileExtension = JPEG_IMAGE,
                    scannedCode = barcode.safeUnwrap(),
                    jobID = jobId,
                    checklistClassTypeID = classTypeId,
                    isSelected = false,
                    isSync = false,
                    jobChecklistTemplateItemID = jobChecklistTemplateItemID,
                    createdOn = captureTime,
                    latitude = latitude.safeUnwrap().safeToString(),
                    longitude = longitude.safeUnwrap().safeToString(),
                    createdByID = performedById,
                    photoCaptureTime = captureTime,
                    source = Keys.PLATFORM_ANDROID,
                    identifier = String.identifier(),
                    uploadTypeId = uploadTypeId,
                    isOnlineCapture = isOnlineCapture.safeUnwrap()
                )
            )
            isSavingPhoto = false
        }
        delayOnLifecycle(
            delayInMs = 500L,
            coroutineContext = scannerViewModel.coroutineContextProvider.main,
            block = {
                fetchData()
            })
    }

    private fun handleError(error: String) {
        alertDialog(
            activity = this,
            title = getString(R.string.error),
            icon = R.drawable.ic_alert,
            message = error,
            positiveButtonClick = {
                openScanner()
            })

    }

    private fun handleActivityResult(barcodeImage: String?, barcode: String?, uploadTypeId: Int) {
        hideProgressDialog(context = this)
        val exists = checkListPhotos?.any {
            it.scannedCode.equals(barcode, ignoreCase = true)
        } == true
        if (exists.safeUnwrap()) {
            isSavingPhoto = false
            handleError(error = getString(R.string.scanned_code_already_exists))
            return
        }
        if (location.isValid()) {
            handleImageProcessing(
                barcodeImage = barcodeImage,
                barcode = barcode,
                uploadTypeId = uploadTypeId,
                captureTime = currentTimeMillis().getCurrentDateTime()
            )
        } else {
            startLocationUpdates()
            isSavingPhoto = false
            handleError(error = getString(R.string.location_error))
        }
    }

    private fun getUserId() {
        lifecycleScope.launch(scannerViewModel.coroutineContextProvider.io) {
            performedById = scannerViewModel.getUserId()
        }
    }

    private fun startLocationUpdates() {
        getUpdatedLocation(onLocationSuccess = { location ->
            this.location = location
        }, onLocationFailed = {
            Log.d("invalid", "Invalid Location")
        })
    }

    private fun setQRConde(isQrCodeEnabled: Boolean) {
        binding?.apply {
            scanModeToggle.isChecked = isQrCodeEnabled
            if (isQrCodeEnabled) {
                settings(
                    barcodeWidth = 40.0f, barcodeHeight = 20.0f, type = BarkoderConfigTemplate.QR
                )
            } else {
                settings(
                    barcodeWidth = 95.0f, barcodeHeight = 7.0f, type = BarkoderConfigTemplate.ALL_1D

                )
            }
        }
    }

    private fun openScanner() {
        toggleFlashlight(forceState = isFlashLightOn)
        startScannerWithDelay()
    }

    private fun settings(barcodeWidth: Float, barcodeHeight: Float, type: BarkoderConfigTemplate) {
        val switchTrackTextDrawable = SwitchTrackTextDrawable(
            mContext = this@ScannerActivity,
            leftTextId = R.string.barcode,
            rightTextId = R.string.qr_code
        )
        binding?.apply {
            scanModeToggle.trackDrawable = switchTrackTextDrawable
            barkoderView.config.let { config ->
                BarkoderHelper.applyConfigSettingsFromTemplate(
                    this@ScannerActivity, config, type, null
                )
                Barkoder.SetCustomOption(config.decoderConfig, Keys.CENTER_ONLY_SCAN, 1)
                config.scanningIndicatorColor = Color.TRANSPARENT
                config.isPinchToZoomEnabled = true
                config.isVibrateOnSuccessEnabled = true
                config.isRegionOfInterestVisible = true
                config.isBeepOnSuccessEnabled = true
                config.arConfig.doubleTapToFreezeEnabled = false
                config.arConfig.barcodeThumbnailOnResult = true
                config.arConfig.imageResultEnabled = true
                config.decoderConfig.decodingSpeed = Barkoder.DecodingSpeed.Fast
                config.barkoderResolution = BarkoderResolution.UHD
                config.isCloseSessionOnResultEnabled = false
                config.arConfig.isDoubleTapToFreezeEnabled = false
                config.arConfig.arMode = BarkoderARMode.InteractiveEnabled
                config.arConfig.locationType = BarkoderARLocationType.TIGHT
                config.arConfig.locationType
                val left = (100f - barcodeWidth) / 2f
                val top = (100f - barcodeHeight) / 2f
                config.setRegionOfInterest(left, top, barcodeWidth, barcodeHeight)
            }
        }
    }


    override fun scanningFinished(
        results: Array<Barkoder.Result>, thumbnails: Array<Bitmap>, imageResult: Bitmap?
    ) {
        if (imageResult != null && results.isNotEmpty()) {
            if (isFinishing) return
            val barcodeText = results.first().binaryData.decodeSmart()
            val barcodeImage = imageResult.bitmapToFile(context = this)
            val barcodeImagePath = barcodeImage?.absolutePath ?: ""
            isSavingPhoto = true
            if (isFinishing || isDestroyed || binding == null) return
            binding?.barkoderView?.stopScanning()
            delayOnLifecycle(
                delayInMs = 200L,
                coroutineContext = scannerViewModel.coroutineContextProvider.main,
                block = {
                    startCamera()
                })
            if (!barcodeText.isValidBarcode(
                    regex = Regex(
                        pattern = regex, option = RegexOption.IGNORE_CASE
                    )
                )
            ) {
                submitInvalidManually(
                    barcodeText = barcodeText, barcodeImage = barcodeImagePath
                )
                return
            }
            handleActivityResult(
                barcodeImage = barcodeImagePath,
                barcode = barcodeText,
                uploadTypeId = UploadPhotoType.CAMERA.intValue
            )

        }
    }

    private fun startCamera() {
        binding?.apply {
            try {
                barkoderView.startCamera()
            } catch (ex: Exception) {
                logCrashlytics(
                    throwable = ex,
                    tag = "startCamera",
                    message = "startCamera in scannerActivity ${ex.localizedMessage}"
                )
            }
        }
    }

    private fun submitInvalidManually(barcodeText: String, barcodeImage: String) {
        isSavingPhoto = false
        showManualBarcodeDialog(barcodeText = barcodeText, barcodeImage = barcodeImage)
    }

    private fun showManualBarcodeDialog(
        barcodeText: String, barcodeImage: String
    ) {
        val tag = BarcodeDialogFragment::class.java.simpleName

        val existingDialog = supportFragmentManager.findFragmentByTag(tag)
        if (existingDialog != null && existingDialog.isVisible) {
            return
        }

        val barcodeDialogFragment = BarcodeDialogFragment()
        val bundle = Bundle().apply {
            putString(SCAN_BARCODE, barcodeText)
            putString(SCAN_IMAGE, barcodeImage)
            putBoolean(Keys.IS_UPLOAD_GALLERY, false)
        }

        supportFragmentManager.showDialogFragment(
            dialogFragment = barcodeDialogFragment, tag = tag, bundle = bundle, configureDialog = {
                barcodeDialogFragment.setClickListener(this)
            })
        // On cancel the manual barcode popup
        barcodeDialogFragment.setOnDismissCallback {
            startCamera()
            openScanner()
        }
    }

    private fun startScannerWithDelay() {
        binding?.apply {
            scanJob = delayOnLifecycle(
                delayInMs = 3000L, scannerViewModel.coroutineContextProvider.main, block = {
                    barkoderView.startScanning(this@ScannerActivity)
                })
        }
    }

    private fun setResultCancel() {
        setResult(RESULT_CANCELED)
        finish()
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.imgFlashButton -> {
                toggleFlashlight()
            }

            R.id.imgBackButton -> {
                if (!isSavingPhoto) {
                    setResultCancel()
                }

            }
        }
    }

    private fun turnOnFlashLight() {
        binding?.apply {
            barkoderView.setFlashEnabled(true)
        }
    }

    private fun turnOffFlashLight() {
        binding?.apply {
            barkoderView.setFlashEnabled(false)
        }
    }

    fun toggleFlashlight(forceState: Boolean? = null) {
        isFlashLightOn = forceState ?: !isFlashLightOn
        binding?.imgFlashButton?.isSelected = isFlashLightOn

        if (isFlashLightOn) {
            turnOnFlashLight()
        } else {
            turnOffFlashLight()
        }
    }

    override fun submitManually(barcodeText: String, barcodeImage: String) {
        showProgressDialog(context = this)
        handleActivityResult(
            barcodeImage = barcodeImage,
            barcode = barcodeText,
            uploadTypeId = UploadPhotoType.MANUAL_BARCODE.intValue
        )
    }

    private fun setBackPress() {
        this.onBackPressed {
            Keys.IS_FRAGMENT = getString(R.string.isRequirements)
            if (!isSavingPhoto) {
                setResultCancel()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (binding != null) {
            scanJob?.cancel()
            binding?.barkoderView?.stopScanning()
            binding = null
        }
    }
}
