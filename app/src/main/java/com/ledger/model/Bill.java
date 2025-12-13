package com.ledger.model;
import androidx.annotation.Nullable;

import com.ledger.utils.BillType;

import java.util.Date;


public class Bill {
    private String billId;
    private String ownerId;
    private BillType type;
    private double amount;
    private Date date;
    private String ledgerId;   // ✅ 新增字段

    private String event;

    public Bill(String billId, String ownerId,String ledgerId, BillType type, double amount, Date date,String event ) {
        this.billId = billId;
        this.ownerId = ownerId;
        this.ledgerId=ledgerId;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.event=event;
    }

    public String getBillInfo() {
        return "账单ID: " + billId + " 类型: " + type + " 金额: " + amount + " 日期: " + date;
    }

    public String getBillId() { return billId; }
    public BillType getType() { return type; }
    public double getAmount() { return amount; }
    public Date getDate() { return date; }

    public String getOwnerId(){return ownerId;}

    public void setBillId(String Id){
        this.billId=Id;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public void setType(BillType type) {
        this.type = type;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getLedgerId() {
        return ledgerId;
    }

    public String getEvent() {
        return this.event;
    }

    public void setEvent(String event) {
        this.event=event;
    }
}