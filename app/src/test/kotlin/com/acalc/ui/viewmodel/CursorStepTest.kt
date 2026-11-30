package com.acalc.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Test

class CursorStepTest {

    @Test
    fun `converter arrows move the cursor so a middle digit can be changed`() {
        val vm = ConverterViewModel()
        "123".forEach { vm.onNumpadKey(it.toString()) }
        vm.onCursorStep(-1)
        vm.onNumpadKey("⌫"); vm.onNumpadKey("9")
        assertEquals("193", vm.state.value.rows[0].value)
        assertEquals("19.3", vm.state.value.rows[1].value)   // 193 mm in cm
    }

    @Test
    fun `converter cursor stops at both ends`() {
        val vm = ConverterViewModel()
        vm.onNumpadKey("7")
        repeat(3) { vm.onCursorStep(-1) }
        assertEquals(0, vm.state.value.rows[0].cursorPos)
        repeat(3) { vm.onCursorStep(1) }
        assertEquals(1, vm.state.value.rows[0].cursorPos)
    }

    @Test
    fun `a calculator result can be edited after moving the cursor`() {
        val vm = CalculatorViewModel()
        vm.onDigit("1"); vm.onDigit("2"); vm.onEquals()
        vm.onCursorStep(-1); vm.onDigit("5")
        assertEquals("152", vm.state.value.expression)
    }

    @Test
    fun `tapping into a calculator result allows editing it`() {
        val vm = CalculatorViewModel()
        vm.onDigit("1"); vm.onDigit("2"); vm.onEquals()
        vm.onCursorMoved(0); vm.onDigit("5")
        assertEquals("512", vm.state.value.expression)
    }
}
