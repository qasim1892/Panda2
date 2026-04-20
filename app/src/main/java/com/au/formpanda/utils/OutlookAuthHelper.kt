package com.au.formpanda.utils

import android.app.Activity
import android.content.Context
import com.au.formpanda.R
import com.microsoft.identity.client.AcquireTokenParameters
import com.microsoft.identity.client.AuthenticationCallback
import com.microsoft.identity.client.IAuthenticationResult
import com.microsoft.identity.client.IPublicClientApplication
import com.microsoft.identity.client.PublicClientApplication
import com.microsoft.identity.client.exception.MsalException

class OutlookAuthHelper(private val context: Context) {

    private var msalClient: IPublicClientApplication? = null

    init {
        initializeMSAL()
    }

    private fun initializeMSAL() {
        PublicClientApplication.create(
            context,
            R.raw.auth_config_single_account,
            object : IPublicClientApplication.ApplicationCreatedListener {
                override fun onCreated(application: IPublicClientApplication) {
                    msalClient = application
                }

                override fun onError(error: MsalException)= Unit
            })
    }

    fun signIn(
        activity: Activity,
        callback: (result: IAuthenticationResult?, error: MsalException?) -> Unit
    ) {
        msalClient?.let { client ->
            val parameters = AcquireTokenParameters.Builder()
                .startAuthorizationFromActivity(activity)
                .withScopes(listOf("User.Read"))
                .withCallback(object : AuthenticationCallback {
                    override fun onSuccess(authenticationResult: IAuthenticationResult?) {
                        callback(authenticationResult, null)
                    }

                    override fun onError(exception: MsalException?) {
                        callback(null, exception)
                    }

                    override fun onCancel() {
                        callback(null, null)
                    }
                })
                .build()

            client.acquireToken(parameters)
        }
    }


}