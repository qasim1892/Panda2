package com.au.formpanda.feature.notification.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.au.formpanda.R
import com.au.formpanda.databinding.LayoutNotificationsItemBinding
import com.au.formpanda.extensions.diffList
import com.au.formpanda.extensions.gone
import com.au.formpanda.feature.notification.presentation.model.Notification
import com.au.formpanda.interfaces.NotificationClickListener

class NotificationAdapter(private val listeners:NotificationClickListener) :
    RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    private var notificationList: List<Notification> = arrayListOf()

    inner class NotificationViewHolder(val binding: LayoutNotificationsItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(items: Notification) {
            binding.notificationModel = items

            binding.root.setOnClickListener {
                items.hasRead = true
                notifyItemChanged(absoluteAdapterPosition)
                listeners.onItemClick(id = items.id, position = absoluteAdapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding: LayoutNotificationsItemBinding =
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.layout_notifications_item,
                parent,
                false
            )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(notificationList[position])
        if (position == itemCount - 1) {
            holder.binding.horizontalView.gone()
        }
    }

    fun setItems(newNotificationList: List<Notification>) {
        val diffResult = diffList(notificationList, newNotificationList) { a, b -> a.id != b.id }
        notificationList = newNotificationList
        diffResult.dispatchUpdatesTo(this)
    }
    override fun getItemCount(): Int {
        return notificationList.size
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }
}