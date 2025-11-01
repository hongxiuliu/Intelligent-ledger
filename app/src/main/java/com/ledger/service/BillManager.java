package com.ledger.service;
import com.ledger.model.*;

public class BillManager {

    public void createLedgerBill(User user, Ledger ledger, Bill bill) {
        //System.out.println(bill.getBillInfo());
        if (bill != null && user.getId().equals(bill.getOwnerId())) {
            ledger.addBill(bill);
        }
    }

    public void updateLedgerBill(Ledger ledger, String billId, Bill newBill) {

        ledger.removeBill(billId);
        ledger.addBill(newBill);
    }

    public void deleteLedgerBill(Ledger ledger, String billId) {
        ledger.removeBill(billId);
    }

    public void queryLedgerBill(Ledger ledger) {
        for (Bill bill : ledger.getBills()) {
            System.out.println(bill.getBillInfo());
        }
    }
}
