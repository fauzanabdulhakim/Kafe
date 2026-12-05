package com.fauzan.kafe.domain.mapper

import java.util.Calendar

/**
 * Mapper domain murni Kotlin untuk kode status pesanan pelanggan dan nama hari.
 */
class OrderStatusMapper {

    companion object {
        const val STATUS_CANCELLED: Int = -1
        const val STATUS_PLACED: Int = 0
        const val STATUS_SHIPPING: Int = 1
        const val STATUS_SHIPPED: Int = 2
    }

    fun convertStatusToText(orderStatus: Int): String {
        return when (orderStatus) {
            STATUS_PLACED -> "Placed"
            STATUS_SHIPPING -> "Shipping"
            STATUS_SHIPPED -> "Shipped"
            STATUS_CANCELLED -> "Cancelled"
            else -> "Unk"
        }
    }

    /**
     * Memetakan konstanta [Calendar.DAY_OF_WEEK] (Calendar.SUNDAY = 1 .. Calendar.SATURDAY = 7)
     * menjadi nama hari yang sesuai tanpa pergeseran off-by-one.
     */
    fun getDateOfWeek(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            Calendar.SUNDAY -> "Sunday"
            Calendar.MONDAY -> "Monday"
            Calendar.TUESDAY -> "Tuesday"
            Calendar.WEDNESDAY -> "Wednesday"
            Calendar.THURSDAY -> "Thursday"
            Calendar.FRIDAY -> "Friday"
            Calendar.SATURDAY -> "Saturday"
            else -> "Unk"
        }
    }
}
