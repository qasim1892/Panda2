/*
 * Copyright (c) Qasim Abbasi 2024.
 */

package com.au.formpanda.feature.camera.ui

import android.app.AlertDialog
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.net.Uri
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.Surface
import android.view.View
import android.widget.Button
import android.widget.ImageView
import androidx.activity.OnBackPressedCallback
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.navArgs
import com.au.formpanda.R
import com.au.formpanda.base.BaseDialogFragment
import com.au.formpanda.databinding.FragmentCameraBinding
import com.au.formpanda.extensions.bitmapToUri
import com.au.formpanda.extensions.fixRotation
import com.au.formpanda.extensions.gone
import com.au.formpanda.extensions.hasCameraPermission
import com.au.formpanda.extensions.isClickAllowed
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.rotateOnClick
import com.au.formpanda.extensions.safeUnwrap
import com.au.formpanda.extensions.setSafeText
import com.au.formpanda.extensions.setupOnBackPressedCallback
import com.au.formpanda.extensions.showToast
import com.au.formpanda.extensions.visible
import com.au.formpanda.interfaces.OnClickListener
import com.au.formpanda.utils.Keys
import java.util.concurrent.TimeUnit


class CameraFragment : BaseDialogFragment<FragmentCameraBinding>(R.layout.fragment_camera),
    OnClickListener {
    private var imageCapture: ImageCapture? = null
    private var isFrontCam = false
    private var canCapture = true
    private var isLicense = false
    private lateinit var outputOptions: ImageCapture.OutputFileOptions
    private var isDialogDisplayed = false
    private var activeDialog: AlertDialog? = null
    private var flashMode: Int = ImageCapture.FLASH_MODE_OFF
    private var cameraMode: CameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
    private var onBackPressedCallback: OnBackPressedCallback? = null
    private val args: CameraFragmentArgs by navArgs()
    private var scaleGestureDetector: ScaleGestureDetector? = null
    private var camera: Camera? = null

    override fun getTheme(): Int = R.style.CameraDialogTheme

    override fun init() = Unit

    override fun onBind() {
        getArgument()
        setupClickListeners()
        if (requireContext().hasCameraPermission()) {
            binding?.viewFinder?.post {
                startCamera()
            }
        } else {
            requestPermissions()
        }
    }

    override fun setupObservers() = Unit
    private fun getArgument() {
        isFrontCam = args.frontCam
        isLicense = args.isLicense
    }

    private fun setupClickListeners() {
        backPressListener()
        binding?.clickListener = this
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())
        cameraProviderFuture.addListener({
            val cameraProvider = try {
                cameraProviderFuture.get()
            } catch (ex: Exception) {
                logCrashlytics(
                    throwable = ex,
                    tag = "startCamera",
                    message = "Start camera failed in CameraFragment"
                )
                return@addListener
            }

            val viewFinder = binding?.viewFinder ?: return@addListener
            val surfaceProvider = viewFinder.surfaceProvider
            val viewPort = viewFinder.viewPort ?: return@addListener
            val rotation = viewFinder.display?.rotation?.safeUnwrap() ?: Surface.ROTATION_0

            val preview = Preview.Builder().setTargetRotation(rotation).build().also {
                it.surfaceProvider = surfaceProvider
            }

            imageCapture = ImageCapture.Builder().setFlashMode(flashMode).build()

            val useCaseGroup = UseCaseGroup.Builder().setViewPort(viewPort).addUseCase(preview)
                .addUseCase(imageCapture!!).build()

            toggleViewsVisibility(
                condition = isLicense, visibleViews = listOfNotNull(
                    binding?.borderView,
                    binding?.topPadding,
                    binding?.bottomPadding,
                    binding?.leftPadding,
                    binding?.rightPadding
                ), goneViews = listOfNotNull(binding?.cameraToggle)
            )

            try {
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    this@CameraFragment, cameraSelector(), useCaseGroup
                )
                setupZoomAndFocus()
            } catch (ex: Exception) {
                logCrashlytics(
                    throwable = ex,
                    tag = "startCamera bindToLifecycle",
                    message = "Binding camera to lifecycle failed in CameraFragment"
                )
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun setupZoomAndFocus() {
        val factory = binding?.viewFinder?.meteringPointFactory ?: return

        scaleGestureDetector = ScaleGestureDetector(
            requireContext(), object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    camera?.cameraInfo?.zoomState?.value?.let { zoomState ->
                        val newZoom = zoomState.zoomRatio * detector.scaleFactor
                        camera?.cameraControl?.setZoomRatio(
                            newZoom.coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio)
                        )
                    }
                    return true
                }
            })

        binding?.viewFinder?.setOnTouchListener { view, event ->
            scaleGestureDetector?.onTouchEvent(event)

            if (event.action == MotionEvent.ACTION_UP) {
                view.performClick()
                val point = factory.createPoint(event.x, event.y)
                val action = FocusMeteringAction.Builder(
                    point,
                    FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE or FocusMeteringAction.FLAG_AWB
                ).setAutoCancelDuration(3, TimeUnit.SECONDS).build()
                camera?.cameraControl?.startFocusAndMetering(action)
            }
            true
        }
    }


    private fun toggleViewsVisibility(
        condition: Boolean, visibleViews: List<View>, goneViews: List<View>
    ) {
        if (condition) {
            visibleViews.forEach { it.visible() }
            goneViews.forEach { it.gone() }
        } else {
            visibleViews.forEach { it.gone() }
            goneViews.forEach { it.visible() }
        }
    }

    private fun takePhoto(onPhotoConfirmed: (Uri) -> Unit) {
        val imageCapture = imageCapture ?: return
        val contentValues = ContentValues()

        if (isFrontCam) {
            val metadataForFrontCam = ImageCapture.Metadata().apply {
                isReversedHorizontal = true
            }

            outputOptions = ImageCapture.OutputFileOptions.Builder(
                requireContext().contentResolver,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            ).setMetadata(metadataForFrontCam).build()

        } else {
            outputOptions = ImageCapture.OutputFileOptions.Builder(
                requireContext().contentResolver,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            ).build()
        }

        if (isLicense) {
            imageCapture.takePicture(
                ContextCompat.getMainExecutor(requireContext()),
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(imageProxy: ImageProxy) {
                        val croppedBitmap =
                            binding?.viewFinder?.bitmap?.let { cropBitmapToBorderView(bitmap = it) }
                        val croppedUri = croppedBitmap?.bitmapToUri(context = requireContext())
                        showPhotoConfirmationDialog(
                            photoUri = croppedUri, onContinue = { confirmedUri ->
                                onPhotoConfirmed(confirmedUri)
                            })
                        imageProxy.close()
                    }

                    override fun onError(exception: ImageCaptureException) = Unit
                })
        } else {
            imageCapture.takePicture(
                ContextCompat.getMainExecutor(requireContext()),
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(imageProxy: ImageProxy) {
                        val bitmap = imageProxy.toBitmap()
                        val correctedBitmap =
                            bitmap.fixRotation(imageProxy.imageInfo.rotationDegrees, isFrontCam)
                        imageProxy.close()
                        val imageUri = correctedBitmap.bitmapToUri(context = requireContext())
                        showPhotoConfirmationDialog(
                            photoUri = imageUri, onContinue = { confirmedUri ->
                                onPhotoConfirmed(confirmedUri)
                            })
                    }

                    override fun onError(exception: ImageCaptureException) {
                        exception.printStackTrace()
                    }
                })
        }
    }


    private fun showPhotoConfirmationDialog(photoUri: Uri?, onContinue: (Uri) -> Unit) {
        if (photoUri == null) {
            requireContext().showToast(getString(R.string.an_error_occurred_please_try_again))
            canCapture = true
            return
        }
        val builder = AlertDialog.Builder(requireContext())
        val inflater =
            requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val dialogView = inflater.inflate(R.layout.photo_confirmatio_dialog, null, false)
        val imageView = dialogView.findViewById<ImageView>(R.id.capturedImageView)
        val btnOk = dialogView.findViewById<Button>(R.id.btn_save)
        val btnRetake = dialogView.findViewById<Button>(R.id.btn_cancel)
        imageView.setImageURI(photoUri)
        btnOk.setSafeText(getString(R.string.ok))
        btnRetake.setSafeText(getString(R.string.retake))
        builder.setView(dialogView)
        val dialog = builder.create()
        isDialogDisplayed = true
        activeDialog = dialog

        btnOk.setOnClickListener {
            onContinue(photoUri)
            if (isAdded) {
                setFragmentResult(
                    Keys.CAPTURED_PHOTO_URI,
                    bundleOf(Keys.CAPTURED_PHOTO_URI to photoUri.toString())
                )
            }

            isDialogDisplayed = false
            dialog.dismiss()
            dismissDialog()
        }

        btnRetake.setOnClickListener {
            dialog.dismiss()
            isDialogDisplayed = false
            canCapture = true
        }

        dialog.setOnDismissListener {
            isDialogDisplayed = false
            canCapture = true
        }

        dialog.show()
        dialog.setCancelable(false)
    }

    private fun cameraSelector(): CameraSelector {
        return if (isFrontCam) {
            binding?.flashToggle?.gone()
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            binding?.flashToggle?.visible()
            CameraSelector.DEFAULT_BACK_CAMERA
        }
    }

    private fun cropBitmapToBorderView(bitmap: Bitmap): Bitmap {
        val previewView = binding?.viewFinder ?: return bitmap
        val borderView = binding?.borderView ?: return bitmap
        // 1. Get border position relative to PreviewView
        val borderLocation = IntArray(2)
        val previewLocation = IntArray(2)
        borderView.getLocationInWindow(borderLocation)
        previewView.getLocationInWindow(previewLocation)

        val leftInPreview = (borderLocation[0] - previewLocation[0]).toFloat()
        val topInPreview = (borderLocation[1] - previewLocation[1]).toFloat()
        val rightInPreview = leftInPreview + borderView.width
        val bottomInPreview = topInPreview + borderView.height

        // 2. Scale those coordinates to bitmap size
        val scaleX = bitmap.width / previewView.width.toFloat()
        val scaleY = bitmap.height / previewView.height.toFloat()

        val scaledRect = Rect(
            (leftInPreview * scaleX).toInt(),
            (topInPreview * scaleY).toInt(),
            (rightInPreview * scaleX).toInt(),
            (bottomInPreview * scaleY).toInt()
        )

        // 3. Clamp to bitmap boundaries (safety check)
        val safeRect = Rect(
            scaledRect.left.coerceIn(0, bitmap.width),
            scaledRect.top.coerceIn(0, bitmap.height),
            scaledRect.right.coerceIn(0, bitmap.width),
            scaledRect.bottom.coerceIn(0, bitmap.height)
        )

        // 4. Create and return cropped bitmap
        return Bitmap.createBitmap(
            bitmap, safeRect.left, safeRect.top, safeRect.width(), safeRect.height()
        )
    }

    private fun takePhotos() {
        takePhoto {}
    }

    override fun onClick(view: View) {
        if (!isClickAllowed()) return
        when (view.id) {
            R.id.btn_capture -> {
                if (canCapture) {
                    canCapture = false
                    takePhotos()
                }
            }

            R.id.flash_toggle -> {
                flashMode = when (flashMode) {
                    ImageCapture.FLASH_MODE_OFF -> {
                        binding?.flashToggle?.isSelected = true
                        ImageCapture.FLASH_MODE_ON
                    }

                    ImageCapture.FLASH_MODE_ON -> {
                        binding?.flashToggle?.isSelected = false
                        ImageCapture.FLASH_MODE_OFF
                    }

                    else -> {
                        binding?.flashToggle?.isSelected = false
                        ImageCapture.FLASH_MODE_OFF
                    }
                }
                binding?.viewFinder?.post {
                    startCamera()
                }
            }

            R.id.camera_toggle -> {
                binding?.cameraToggle?.rotateOnClick()
                isFrontCam = !isFrontCam
                cameraMode = cameraSelector()
                binding?.viewFinder?.post {
                    startCamera()
                }
            }
        }
    }

    private fun backPressListener() {
        onBackPressedCallback = setupOnBackPressedCallback {
            dismissDialog()
        }
    }

    private fun dismissDialog() {
        if (isDialogDisplayed) {
            activeDialog?.dismiss()
            isDialogDisplayed = false
        } else {
            dismiss()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        parentFragmentManager.clearFragmentResult(Keys.CAPTURED_PHOTO_URI)
        ProcessCameraProvider.getInstance(requireContext()).get().unbindAll()
    }

}
