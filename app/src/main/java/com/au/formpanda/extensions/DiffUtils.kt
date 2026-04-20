/*
 * Copyright (c) 2024 Qasim Abbasi
 */

package com.au.formpanda.extensions

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListUpdateCallback
import androidx.recyclerview.widget.RecyclerView

fun <T> diffList(
    oldList: List<T>,
    newList: List<T>,
    sameItem: (a: T, b: T) -> Boolean
): DiffUtil.DiffResult {
    val callback: DiffUtil.Callback = object : DiffUtil.Callback() {
        override fun getOldListSize(): Int {
            return oldList.size
        }

        override fun getNewListSize(): Int {
            return newList.size
        }

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return sameItem(oldList[oldItemPosition], newList[newItemPosition])
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
        }
    }

    return DiffUtil.calculateDiff(callback)
}
fun DiffUtil.DiffResult.dispatchUpdates(adapter: RecyclerView.Adapter<*>) {
    dispatchUpdatesTo(object : ListUpdateCallback {
        override fun onChanged(position: Int, count: Int, payload: Any?) {
            adapter.notifyItemRangeChanged(position, count, payload)
        }

        override fun onMoved(fromPosition: Int, toPosition: Int) {
            adapter.notifyItemMoved(fromPosition, toPosition)
        }

        override fun onInserted(position: Int, count: Int) {
            adapter.notifyItemRangeInserted(position, count)
        }

        override fun onRemoved(position: Int, count: Int) {
            adapter.notifyItemRangeRemoved(position, count)
        }
    })
}