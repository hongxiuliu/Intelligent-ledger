package com.ledger.service;
import com.ledger.model.*;

import java.util.Date;

public class BudgetService {

    public void setBudget(User user, Budget budget) {
        System.out.println("为用户 " + user.getName() + " 设置预算：" + budget.getAmount() + " (" + budget.getPeriod() + ")");
    }

    public boolean checkBudget(User user, Ledger ledger, Budget budget) {
        double spending = ledger.getTotalSpending(budget.getPeriod(),new Date());
        return spending > budget.getAmount();
    }

    public void notifyBudget(User user) {
        System.out.println("⚠️ 用户 " + user.getName() + " 的支出已超出预算！");
    }
}