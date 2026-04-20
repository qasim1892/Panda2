/*
 * Copyright (c) Qasim Abbasi 2023.
 */

package com.au.formpanda.extensions

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.annotation.IdRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.fragment.DialogFragmentNavigator
import androidx.navigation.fragment.FragmentNavigator
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.au.formpanda.R

fun Fragment.navigate(
    directions: NavDirections,
    popUpTo: Int? = null,
    inclusive: Boolean = false,
    saveState: Boolean = false
) {
    val controller = findNavController()
    val currentDestination =
        (controller.currentDestination as? FragmentNavigator.Destination)?.className
            ?: (controller.currentDestination as? DialogFragmentNavigator.Destination)?.className


    if (currentDestination == this.javaClass.name) {
        val navOptions = navOptions {
            popUpTo?.let {
                popUpTo(it) {
                    this.saveState = saveState
                    this.inclusive = inclusive // Specify if the destination should also be popped
                }
            }
        }
        controller.navigate(directions, navOptions)
    }
}


fun NavController.setStartDestination(
    @IdRes loginFragmentId: Int,
    @IdRes homeFragmentId: Int,
    @IdRes profileFragmentId: Int,
    isProfileVerified: Boolean,
    userEmail: String?,
    isAllowedRedirection: Boolean,
    profileStatusId: Int
) {
    val navInflater = this.navInflater
    val graph = navInflater.inflate(R.navigation.main_graph)

    try {
        val startDestination = when {
            userEmail.isNullOrEmpty() -> loginFragmentId

            isAllowedRedirection -> when {
                isProfileVerified.not() -> profileFragmentId
                else -> homeFragmentId
            }

            else -> when (profileStatusId) {
                1 -> homeFragmentId // Dashboard
                2 -> profileFragmentId // Profile doc screen (but user can still navigate to dashboard)
                else -> profileFragmentId // Profile doc screen (user can only logout)
            }
        }

        graph.setStartDestination(startDestination)
    } catch (ex: Exception) {
        logCrashlytics(
            throwable = ex,
            tag = "setStartDestination",
            message = "setStartDestination failed"
        )
    }

    this.graph = graph
}

fun FragmentActivity.findNavControllerById(@IdRes navHostFragmentId: Int): NavController? {
    val navHostFragment =
        supportFragmentManager.findFragmentById(navHostFragmentId) as? NavHostFragment
    return navHostFragment?.navController
}



fun FragmentManager.replaceFragment(
    containerId: Int,
    fragment: Fragment,
    bundle: Bundle? = null,
    addToBackStack: Boolean = false,
    backStackName: String? = null,
    transition: Int = FragmentTransaction.TRANSIT_FRAGMENT_FADE
) {
    fragment.arguments = bundle
    beginTransaction().apply {
        setTransition(transition)
        replace(containerId, fragment)
        if (addToBackStack) addToBackStack(backStackName)
        commit()
    }
}

fun Fragment.setupOnBackPressedCallback(
    callbackAction: () -> Unit
): OnBackPressedCallback {
    val callback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            callbackAction.invoke()
        }
    }
    requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    return callback
}

fun Fragment.setOnResultListener(
    requestKey: String, listener: ((requestKey: String, bundle: Bundle) -> Unit)
) {
    parentFragmentManager.setFragmentResultListener(requestKey, this, listener)
}

inline fun <reified T> Fragment.findCallback(): T? {
    return activity as? T
}