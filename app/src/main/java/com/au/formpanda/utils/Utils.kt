/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.core.app.ActivityCompat
import com.au.formpanda.extensions.logCrashlytics
import com.au.formpanda.extensions.safeUnwrap
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketException
import java.util.Enumeration


object Utils {
    val NA: String by lazy { "N/A" }
    var dateRangeSelectors: ((String, String) -> Unit)? = null
    const val DB_NAME = "db_formPanda"
    var START_DATE = ""
    var END_DATE = ""
    var JOB_STATUS_LIST: ArrayList<Int>? = null
    var JOB_TYPE_LIST: ArrayList<Int>? = null
    const val TERMS_CONDITIONS = "terms-and-conditions/"
    const val PRIVACY_POLICY = "privacy-policy/"
    const val INPUT_DATE_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"
    const val DATE_FORMAT_WITH_SECONDS = "dd/MM/yyyy HH:mm:ss"
    const val DISPLAY_DATE_TIME_FORMAT = "dd/MM/yyyy, hh:mm a"
    const val DISPLAY_DATE_FORMAT = "dd/MM/yyyy"
    const val YY_MM_DD_FORMAT = "yyyy-MM-dd"
    const val JPEG_IMAGE = ".JPEG"
    const val PDF_DOC = "pdf"
    const val RESEND_OTP_TIME = 120000L //2 minutes
    const val OTP_LENGTH = 6
    const val UPDATE_APP_REMINDER_DAYS = 3 //3 days

    fun hideKeyboard(context: Context, view: View) {
        val imm = context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    /***
     *Check Internet connectivity
     */
    fun isConnectionOn(context: Context?): Boolean {
        val connectivityManager =
            context?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)

        if (capabilities != null) {
            when {
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> return true
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> return true
            }
        }
        return false
    }

    fun checkCameraStorageAndLocationPermission(context: Context?): Boolean {
        return getRequiredPermissions().all { permission ->
            ActivityCompat.checkSelfPermission(
                context!!, permission
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun Context.hasLocationPermission(): Boolean {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED || checkSelfPermission(
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun getRequiredPermissions(): Array<String> {
        val permissions = mutableListOf<String>()

        permissions.addAll(
            listOf(
                Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        permissions.add(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            permissions.addAll(
                listOf(
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            permissions.addAll(
                listOf(
                    Manifest.permission.FOREGROUND_SERVICE,
                    Manifest.permission.FOREGROUND_SERVICE_DATA_SYNC
                )
            )
        }

        return permissions.toTypedArray()
    }

    fun getDeviceIpAddress(): String? {
        try {
            val en: Enumeration<NetworkInterface> = NetworkInterface.getNetworkInterfaces()
            while (en.hasMoreElements()) {
                val intf: NetworkInterface = en.nextElement()
                val enumIpAddr: Enumeration<InetAddress> = intf.inetAddresses
                while (enumIpAddr.hasMoreElements()) {
                    val inetAddress: InetAddress = enumIpAddr.nextElement()
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        return inetAddress.hostAddress.safeUnwrap()
                    }
                }
            }
        } catch (ex: SocketException) {
            logCrashlytics(
                throwable = ex,
                tag = "getDeviceIpAddress",
                message = "getDeviceIpAddress failed"
            )
        }
        return null
    }

    fun parsePhoneNumber(phoneNumber: String): Pair<String, String> {
        val countryCodeRegex = """^\+?(61|64)""".toRegex()
        val matchResult = countryCodeRegex.find(phoneNumber)

        return if (matchResult != null) {
            val countryCode = matchResult.value
            var number = phoneNumber.removePrefix(countryCode).trim()

            // Remove leading 0 if present
            if (number.startsWith(prefix = "0")) {
                number = number.removePrefix(prefix = "0")
            }

            Pair(first = countryCode, second = number)
        } else {
            // Handle case without country code, remove leading 0 if present
            val cleanedNumber = phoneNumber.trim().removePrefix("0")
            Pair(first = "", second=cleanedNumber)
        }
    }
}