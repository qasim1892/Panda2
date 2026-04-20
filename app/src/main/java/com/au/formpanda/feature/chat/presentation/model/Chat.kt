/*
 * Copyright (c) Created by Qasim Abbasi on 1/15/2020. All right reserved
 */
package com.au.formpanda.feature.chat.presentation.model

class Chat {

    var sender: String? = null
    var receiver: String? = null
    var message: String? = null
    var isMsgseen = false
    var datetime: String? = null
    var type: String? = null //IMAGE
    var imgPath: String? = null //Full Image Path
    override fun toString(): String {
        return "Chat{sender='$sender', receiver='$receiver', message='$message', msgseen=$isMsgseen, datetime='$datetime', type='$type', imgPath='$imgPath'}"
    }
}