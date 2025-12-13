package com.ledger;


import org.junit.Test;
import static org.junit.Assert.*;

import com.ledger.utils.ValidatorUtils;

public class ValidatorUtilsTest {

    // ==========================================
    // 1. 测试邮箱验证 (5个用例)
    // ==========================================

    @Test
    public void testIsEmailValid_Correct() {
        // 正常情况
        assertTrue(ValidatorUtils.isEmailValid("test@example.com"));
    }

    @Test
    public void testIsEmailValid_Null() {
        // 边界：Null
        assertFalse(ValidatorUtils.isEmailValid(null));
    }

    @Test
    public void testIsEmailValid_Empty() {
        // 边界：空字符串
        assertFalse(ValidatorUtils.isEmailValid(""));
    }

    @Test
    public void testIsEmailValid_NoAtSymbol() {
        // 异常格式：没有 @ 符号
        assertFalse(ValidatorUtils.isEmailValid("testexample.com"));
    }

    @Test
    public void testIsEmailValid_NoDomain() {
        // 异常格式：@后面没东西
        assertFalse(ValidatorUtils.isEmailValid("test@"));
    }

    // ==========================================
    // 2. 测试密码强度验证 (4个用例)
    // ==========================================

    @Test
    public void testIsPasswordStrong_Correct() {
        // 正常：长度够且有数字
        assertTrue(ValidatorUtils.isPasswordStrong("pass1234"));
    }

    @Test
    public void testIsPasswordStrong_Null() {
        // 边界：Null
        assertFalse(ValidatorUtils.isPasswordStrong(null));
    }

    @Test
    public void testIsPasswordStrong_TooShort() {
        // 边界：长度不够 (<6)
        assertFalse(ValidatorUtils.isPasswordStrong("12345"));
    }

    @Test
    public void testIsPasswordStrong_NoDigit() {
        // 边界：长度够但没有数字
        assertFalse(ValidatorUtils.isPasswordStrong("password"));
    }

    // ==========================================
    // 3. 测试金额验证 (5个用例)
    // ==========================================

    @Test
    public void testIsAmountValid_Correct() {
        // 正常数字
        assertTrue(ValidatorUtils.isAmountValid("100.5"));
    }

    @Test
    public void testIsAmountValid_Null() {
        // 边界：Null
        assertFalse(ValidatorUtils.isAmountValid(null));
    }

    @Test
    public void testIsAmountValid_Empty() {
        // 边界：空字符串
        assertFalse(ValidatorUtils.isAmountValid(""));
    }

    @Test
    public void testIsAmountValid_NotNumber() {
        // 异常：非数字字符
        assertFalse(ValidatorUtils.isAmountValid("abc"));
    }

    @Test
    public void testIsAmountValid_Negative() {
        // 边界：负数 (我们规则要求大于0)
        assertFalse(ValidatorUtils.isAmountValid("-10"));
    }

    @Test
    public void testIsAmountValid_Zero() {
        // 边界：0 (我们规则要求大于0)
        assertFalse(ValidatorUtils.isAmountValid("0"));
    }
}