package com.au.formpanda.interfaces

interface IGetSignatureListener {
    /**
     * Callback Fired when installer request to get Signature
     * */
    fun getSignature(signatureTypeId: Int, jobId: Int,email: String, mobileNumber:String,name: String,label: String)
}