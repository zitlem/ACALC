package com.acalc.ui.viewmodel

import com.acalc.domain.ExpressionEvaluator
import com.acalc.domain.LengthUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuditRegressionTest {

    private fun ConverterViewModel.type(keys: String) = keys.forEach { onNumpadKey(it.toString()) }
    private fun ConverterViewModel.values() = state.value.rows.map { it.value }

    @Test
    fun `tiny conversions keep their significant digits`() {
        val vm = ConverterViewModel()
        vm.onUnitChanged(1, LengthUnit.MILE.ordinal)
        vm.type("1")                                  // 1 mm in miles
        assertEquals("0.000000621371192237", vm.values()[1])
    }

    @Test
    fun `a plain number with trailing zeros is not treated as an expression`() {
        val vm = ConverterViewModel()
        vm.type("1.50")
        assertNull(vm.getLiveResult(vm.state.value))
        vm.onNumpadKey("C"); vm.type("5.")
        assertNull(vm.getLiveResult(vm.state.value))
    }

    @Test
    fun `switching rows keeps a plain number as typed`() {
        val vm = ConverterViewModel()
        vm.type("1.50")
        vm.onRowActivated(1)
        assertEquals("1.50", vm.values()[0])
    }

    @Test
    fun `the next row key commits an expression like a tap does`() {
        val vm = ConverterViewModel()
        vm.type("2+3")
        vm.onFocusNextRow()
        assertEquals("5", vm.values()[0])
    }

    @Test
    fun `dividing by zero does not leave stale conversions`() {
        val vm = ConverterViewModel()
        vm.type("1"); vm.onNumpadKey("÷"); vm.type("0")
        assertEquals(listOf("", "", ""), vm.values().drop(1))
    }

    @Test
    fun `a lone minus sign does not leave stale conversions`() {
        val vm = ConverterViewModel()
        vm.type("5"); vm.onNumpadKey("±"); vm.onNumpadKey("⌫")
        assertEquals("-", vm.values()[0])
        assertEquals(listOf("", "", ""), vm.values().drop(1))
    }

    @Test
    fun `decimal point after a result starts a new number`() {
        val vm = CalculatorViewModel()
        vm.onDigit("5"); vm.onEquals(); vm.onDecimal()
        assertEquals("0.", vm.state.value.expression)
    }

    @Test
    fun `parentheses can be nested`() {
        val vm = CalculatorViewModel()
        vm.onParen(); vm.onParen(); vm.onDigit("1"); vm.onParen(); vm.onParen()
        assertEquals("((1))", vm.state.value.expression)
    }

    @Test
    fun `leaving the tab repeatedly records a calculation once`() {
        val vm = CalculatorViewModel()
        vm.onDigit("1"); vm.onOperator("+"); vm.onDigit("2")
        vm.onTabLeave(); vm.onTabLeave(); vm.onClear()
        assertEquals(1, vm.history.value.size)
    }

    @Test
    fun `exponent binds tighter than unary minus and associates right`() {
        val e = ExpressionEvaluator()
        assertEquals(-4.0, e.evaluate("-2^2")!!, 0.0)
        assertEquals(512.0, e.evaluate("2^3^2")!!, 0.0)
        assertEquals(0.25, e.evaluate("2^-2")!!, 0.0)
    }
}
