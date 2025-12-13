package com.ledger.utils;


import java.util.regex.Pattern;

public class ValidatorUtils {

    // 简单的邮箱正则
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    /**
     * 验证邮箱格式
     * 测试点：null, 空串, 正确邮箱, 错误邮箱(无@), 错误邮箱(有特殊字符)
     */
    public static boolean isEmailValid(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(EMAIL_PATTERN, email);
    }

    /**
     * 验证密码强度
     * 规则：不能为null，长度至少6位，必须包含数字
     * 测试点：null, "123", "abcde", "abcdef", "abc1234", "123456"
     */
    public static boolean isPasswordStrong(String password) {
        if (password == null) {
            return false;
        }
        if (password.length() < 6) {
            return false;
        }
        // 检查是否包含数字
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                hasDigit = true;
                break;
            }
        }
        return hasDigit;
    }

    /**
     * 验证金额输入
     * 测试点：null, "", "abc", "-10", "0", "100"
     */
    public static boolean isAmountValid(String amountStr) {
        if (amountStr == null || amountStr.isEmpty()) {
            return false;
        }
        try {
            double amount = Double.parseDouble(amountStr);
            return amount > 0; // 假设金额必须大于0
        } catch (NumberFormatException e) {
            return false;
        }
    }
}