/*
 * Copyright (c) Created by Qasim Abbasi on 1/15/2020. All right reserved
 */
package com.au.formpanda.feature.chat.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R

class ChatAdapter(
    private val mContext: Context
) : RecyclerView.Adapter<ChatAdapter.ViewHolder?>() {

    private val MSG_TYPE_RIGHT = 0
    private val MSG_TYPE_LEFT = 1

    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        return if (viewType == MSG_TYPE_RIGHT) {
            val view: View =
                LayoutInflater.from(mContext).inflate(R.layout.list_chat_right, viewGroup, false)
            ViewHolder(view)
        } else {
            val view: View =
                LayoutInflater.from(mContext).inflate(R.layout.list_chat_left, viewGroup, false)
            ViewHolder(view)
        }
    }

    override fun getItemCount(): Int {
        return 1
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        when (viewHolder.itemViewType) {
            MSG_TYPE_LEFT -> {}
            MSG_TYPE_RIGHT -> {}
        }
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
}