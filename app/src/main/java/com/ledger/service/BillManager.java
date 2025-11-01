package com.ledger.service;
import com.ledger.model.*;

public class BillManager {

    public void createBill(User user, Ledger ledger, Bill bill) {
        if (bill != null && user.getId().equals(bill.getBillInfo())) {
            ledger.addBill(bill);
        }
    }

    public void updateBill(Ledger ledger, String billId, Bill newBill) {
        ledger.removeBill(billId);
        ledger.addBill(newBill);
    }

    public void deleteBill(Ledger ledger, String billId) {
        ledger.removeBill(billId);
    }

    public void queryBill(Ledger ledger) {
        for (Bill bill : ledger.getBills()) {
            System.out.println(bill.getBillInfo());
        }
    }
}
