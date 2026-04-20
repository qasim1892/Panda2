package com.au.formpanda.extensions

import androidx.lifecycle.LifecycleOwner
import com.au.formpanda.common.SingleLiveEvent

fun <T> LifecycleOwner.observe(singleLiveEvent: SingleLiveEvent<T>, action: (t: T) -> Unit) {
    singleLiveEvent.observe(this) { it?.let { t -> action(t) } }
}
 fun <T> MutableMap<String, SingleLiveEvent<*>>.getLiveEvent(key: String): SingleLiveEvent<T> {
    return synchronized(this) {
        @Suppress("UNCHECKED_CAST")
        (this[key] as? SingleLiveEvent<T>) ?: SingleLiveEvent<T>().also {
            this[key] = it
        }
    }
}