package com.ledger;


import android.app.Application;

import com.ledger.model.User;

public class MyApp extends Application {
    private static User currentUser;

    @Override
    public void onCreate() {
        super.onCreate();
        // 可在此做全局初始化，比如数据库、日志等
    }

    /** ✅ 保存当前登录用户 */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /** ✅ 获取当前登录用户 */
    public static User getCurrentUser() {
        return currentUser;
    }

    /** ✅ 判断是否已登录 */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
}

