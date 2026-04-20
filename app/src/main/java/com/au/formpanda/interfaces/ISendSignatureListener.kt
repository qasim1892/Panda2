package com.au.formpanda.interfaces

interface ISendSignatureListener {
    /**
     * Callback Fired when signature request send
     * */
    fun sendSignature(signatureTypeId: Int, jobId: Int, sendTo: Int)
}