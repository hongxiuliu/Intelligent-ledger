package com.ledger.model;

import com.ledger.utils.BillType;
import com.ledger.utils.Period;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class Ledger {
    private String ledgerId;
    private String ownerId;
    private List<Bill> bills;
    private List<User> members;
    private String name;
    private  Date date;
    public Ledger(String ledgerId, String ownerId ,String name,Date date) {
        this.ledgerId = ledgerId;
        this.ownerId = ownerId;
        this.bills = new ArrayList<>();
        this.members = new ArrayList<>();
        this.date =date;
        this.name=name;
    }

    public void addBill(Bill bill) {
        bills.add(bill);
    }

    public void removeBill(String billId) {
        bills.removeIf(b -> b.getBillId().equals(billId));
    }

    public double getTotalSpending(Period period,Date referenceDate) {
        double total = 0;
        for (Bill bill : bills) {
            if (bill.getType() == BillType.EXPENSE && matchPeriod(bill.getDate(), referenceDate, period)) {
                total += bill.getAmount();
            }
        }
        return total;
    }

    public String getReportAndChart() {
        double totalIncome = 0, totalExpense = 0;
        for (Bill bill : bills) {
            if (bill.getType() == BillType.INCOME) totalIncome += bill.getAmount();
            else totalExpense += bill.getAmount();
        }
        return "总收入: " + totalIncome + ", 总支出: " + totalExpense + ", 结余: " + (totalIncome - totalExpense);
    }

    private boolean matchPeriod(Date d1, Date d2, Period p) {
        Calendar c1 = Calendar.getInstance();
        Calendar c2 = Calendar.getInstance();
        c1.setTime(d1);
        c2.setTime(d2);

        switch (p) {
            case DAILY:
                return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                        && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
            case WEEKLY:
                return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                        && c1.get(Calendar.WEEK_OF_YEAR) == c2.get(Calendar.WEEK_OF_YEAR);
            case MONTHLY:
                return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                        && c1.get(Calendar.MONTH) == c2.get(Calendar.MONTH);
            case YEARLY:
                return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR);
        }
        return false;
    }

    public List<Bill> getBills() {
        return bills;
    }

    public String getLedgerId() {
        return ledgerId;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public Date getDate() {
        return date;
    }

    public String getName() {
        return name;
    }

}