package com.hongguo.android

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import org.junit.Assert.assertEquals
import org.junit.Test

class MainlandPhoneTest {
    @Test fun autofilledCountryCodeIsDroppedAndLengthIsCapped() {
        assertEquals("13800138000", mainlandPhoneDigits("+86 138-0013-8000"))
        assertEquals("13800138000", mainlandPhoneDigits("138001380009"))
        assertEquals("86", mainlandPhoneDigits("86"))
    }

    @Test fun editingKeepsTheCursorAndRemapsSelectionsAfterPasting() {
        val edited = TextFieldValue("13980013800", selection = TextRange(3), composition = TextRange(2, 3))
        assertEquals(edited, mainlandPhoneInput(edited))

        val pasted = TextFieldValue("+86 138-0013-8000", selection = TextRange(12, 7))
        val normalized = mainlandPhoneInput(pasted)
        assertEquals("13800138000", normalized.text)
        assertEquals(TextRange(7, 3), normalized.selection)
    }

    @Test fun displayGroupsDigitsAndKeepsCursorMappingInBounds() {
        val phone = "13800138000"
        for (length in 0..phone.length) {
            val shown = MainlandPhoneTransformation.filter(AnnotatedString(phone.take(length)))
            for (offset in 0..length) {
                val moved = shown.offsetMapping.originalToTransformed(offset)
                assert(moved in 0..shown.text.length) { "original $offset of $length" }
                assertEquals(offset, shown.offsetMapping.transformedToOriginal(moved))
            }
            for (offset in 0..shown.text.length) assert(shown.offsetMapping.transformedToOriginal(offset) in 0..length)
        }
        assertEquals("138 0013 8000", MainlandPhoneTransformation.filter(AnnotatedString(phone)).text.text)
    }
}
