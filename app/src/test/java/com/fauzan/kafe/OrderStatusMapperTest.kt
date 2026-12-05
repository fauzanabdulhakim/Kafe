package com.fauzan.kafe

import com.fauzan.kafe.domain.mapper.OrderStatusMapper
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Calendar

/**
 * Unit test untuk memverifikasi pemetaan teks status pesanan dan nama hari berbasis Calendar.DAY_OF_WEEK.
 */
class OrderStatusMapperTest {

    private lateinit var mapper: OrderStatusMapper

    @Before
    fun setUp() {
        mapper = OrderStatusMapper()
    }

    @Test
    fun convertStatusToText_shouldMapKnownCodesCorrectly() {
        assertEquals("Placed", mapper.convertStatusToText(0))
        assertEquals("Shipping", mapper.convertStatusToText(1))
        assertEquals("Shipped", mapper.convertStatusToText(2))
        assertEquals("Cancelled", mapper.convertStatusToText(-1))
    }

    @Test
    fun convertStatusToText_whenUnknownCode_shouldReturnUnk() {
        assertEquals("Unk", mapper.convertStatusToText(99))
        assertEquals("Unk", mapper.convertStatusToText(-5))
    }

    @Test
    fun getDateOfWeek_shouldMapCalendarDaysCorrectly() {
        assertEquals("Sunday", mapper.getDateOfWeek(Calendar.SUNDAY))
        assertEquals("Monday", mapper.getDateOfWeek(Calendar.MONDAY))
        assertEquals("Tuesday", mapper.getDateOfWeek(Calendar.TUESDAY))
        assertEquals("Wednesday", mapper.getDateOfWeek(Calendar.WEDNESDAY))
        assertEquals("Thursday", mapper.getDateOfWeek(Calendar.THURSDAY))
        assertEquals("Friday", mapper.getDateOfWeek(Calendar.FRIDAY))
        assertEquals("Saturday", mapper.getDateOfWeek(Calendar.SATURDAY))
    }

    @Test
    fun getDateOfWeek_whenUsingRealCalendarDates_shouldMatchActualWeekday() {
        val mondayCal = Calendar.getInstance().apply {
            set(2024, Calendar.JANUARY, 1) // 1 Januari 2024 adalah hari Senin
        }
        val sundayCal = Calendar.getInstance().apply {
            set(2024, Calendar.JANUARY, 7) // 7 Januari 2024 adalah hari Minggu
        }
        assertEquals("Monday", mapper.getDateOfWeek(mondayCal.get(Calendar.DAY_OF_WEEK)))
        assertEquals("Sunday", mapper.getDateOfWeek(sundayCal.get(Calendar.DAY_OF_WEEK)))
    }

    @Test
    fun getDateOfWeek_whenInvalidIndex_shouldReturnUnk() {
        assertEquals("Unk", mapper.getDateOfWeek(0))
        assertEquals("Unk", mapper.getDateOfWeek(8))
        assertEquals("Unk", mapper.getDateOfWeek(-1))
    }
}
