package com.au.formpanda.extensions

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.au.formpanda.R
import com.au.formpanda.base.BaseActivity

fun ConnectivityManager.listenForNetworkChanges(
    lifecycle: Lifecycle, onAvailable: () -> Unit, onLost: () -> Unit
) {
    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            super.onAvailable(network)
            onAvailable()
        }

        override fun onLost(network: Network) {
            super.onLost(network)
            onLost()
        }
    }

    val networkRequest =
        NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build()
    registerNetworkCallback(networkRequest, networkCallback)

    lifecycle.addObserver(object : DefaultLifecycleObserver {
        override fun onDestroy(owner: LifecycleOwner) {
            super.onDestroy(owner)
            unregisterNetworkCallback(networkCallback)
        }
    })
}

inline fun Fragment.withInternetCheck(action: () -> Unit) {
    if (this.requireContext().isConnectionOn()) {
        action()
    } else {
        (activity as BaseActivity<*>).alertDialog(
            activity = requireActivity(),
            title = getString(R.string.error),
            icon = R.drawable.ic_alert,
            message = getString(R.string.please_check_your_internet_connection_and_try_again),
            positiveButtonClick = {})
    }
}

fun Context?.isConnectionOn(): Boolean {
    val connectivityManager =
        this?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val activeNetwork = connectivityManager?.activeNetwork
    val capabilities = connectivityManager?.getNetworkCapabilities(activeNetwork)

    return capabilities?.run {
        hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || hasTransport(
            NetworkCapabilities.TRANSPORT_ETHERNET
        )
    } == true
}