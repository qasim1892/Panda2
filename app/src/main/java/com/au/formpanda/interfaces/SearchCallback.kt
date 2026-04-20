package com.au.formpanda.interfaces

fun interface SearchCallback {
    fun onSearchResult(isEmpty: Boolean,searchCount:Int)
}