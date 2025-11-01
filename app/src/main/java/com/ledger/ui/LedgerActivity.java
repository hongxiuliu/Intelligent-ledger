package com.ledger.ui;


import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import com.ledger.R;
import com.ledger.model.*;
import com.ledger.service.BillManager;
import com.ledger.utils.BillType;
import com.ledger.utils.Period;
import com.ledger.db.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;


//public class LedgerActivity extends AppCompatActivity {
//
//    private Ledger ledger;
//    private BillManager billManager;
//    private TextView textReport;
//    private ArrayAdapter<String> billAdapter;
//    private ListView listBills;
//
//    private User user;
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_ledger);
//
//        textReport = findViewById(R.id.textReport);
//        Button btnAdd = findViewById(R.id.btnAddBill);
//        listBills = findViewById(R.id.listBills);
//
//        user = new User("u001", "小蓝鲸", "13800000000", "123456");
//        ledger = new Ledger("ledger001", user.getId());
//        billManager = new BillManager();
//        // 初始化账单列表（假设已有几条记录）
//        billManager.createLedgerBill(user,ledger,new Bill("b0001", user.getId(), BillType.EXPENSE, 50.0, new Date()));
//        billManager.createLedgerBill(user,ledger,new Bill("b0002", user.getId(), BillType.EXPENSE, 100.0, new Date()));
//
//        // 显示账单
//        refreshLedgerView();
//
//        // 添加账单按钮点击事件
//        btnAdd.setOnClickListener(v -> showAddBillDialog());
//    }
//
//    private void refreshLedgerView() {
//        List<String> billStrings = new ArrayList<>();
//        for (Bill bill : ledger.getBills()) {
//            billStrings.add(bill.getDate() + " - " + bill.getType() + " - ￥" + bill.getAmount());
//        }
//
//        billAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, billStrings);
//        listBills.setAdapter(billAdapter);
//
//        textReport.setText(getString(R.string.total_spending, ledger.getTotalSpending(Period.MONTHLY)));
//    }
//
//    private void showAddBillDialog() {
//        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_bill, null);
//        EditText inputAmount = dialogView.findViewById(R.id.inputAmount);
//        Spinner spinnerType = dialogView.findViewById(R.id.spinnerType);
//
//        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
//                android.R.layout.simple_spinner_dropdown_item,
//                new String[]{"支出", "收入"});
//        spinnerType.setAdapter(spinnerAdapter);
//
//        new AlertDialog.Builder(this)
//                .setTitle("添加账单")
//                .setView(dialogView)
//                .setPositiveButton("确定", (dialog, which) -> {
//                    double amount = Double.parseDouble(inputAmount.getText().toString());
//                    String typeStr = spinnerType.getSelectedItem().toString();
//                    BillType type = typeStr.equals("支出") ? BillType.EXPENSE : BillType.INCOME;
//
//                    Bill bill = new Bill(UUID.randomUUID().toString(), user.getId(), type, amount, new Date());
//                    ledger.addBill(bill);
//                    refreshLedgerView();
//                })
//                .setNegativeButton("取消", null)
//                .show();
//    }
//}


public class LedgerActivity extends AppCompatActivity {

    private Ledger ledger;
    private BillManager billManager;
    private TextView textReport;
    private ArrayAdapter<String> billAdapter;
    private ListView listBills;
    private User user;
    private BillDao billDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger);

        textReport = findViewById(R.id.textReport);
        Button btnAdd = findViewById(R.id.btnAddBill);
        listBills = findViewById(R.id.listBills);

        user = new User("u001", "小蓝鲸", "13800000000", "123456");
        ledger = new Ledger("ledger001", user.getId());
        billManager = new BillManager();
        billDao = new BillDao(this);

        // ✅ 从数据库读取账单
        List<Bill> dbBills = billDao.getAllBills();
        for (Bill b : dbBills) {
            ledger.addBill(b);
        }

        refreshLedgerView();

        btnAdd.setOnClickListener(v -> showAddBillDialog());
    }

    private void refreshLedgerView() {
        List<String> billStrings = new ArrayList<>();
        for (Bill bill : ledger.getBills()) {
            billStrings.add(bill.getDate() + " - " + bill.getType() + " - ￥" + bill.getAmount());
        }

        billAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, billStrings);
        listBills.setAdapter(billAdapter);
        textReport.setText(getString(R.string.total_spending, ledger.getTotalSpending(Period.MONTHLY)));
    }

    private void showAddBillDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_bill, null);
        EditText inputAmount = dialogView.findViewById(R.id.inputAmount);
        Spinner spinnerType = dialogView.findViewById(R.id.spinnerType);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"支出", "收入"});
        spinnerType.setAdapter(spinnerAdapter);

        new AlertDialog.Builder(this)
                .setTitle("添加账单")
                .setView(dialogView)
                .setPositiveButton("确定", (dialog, which) -> {
                    double amount = Double.parseDouble(inputAmount.getText().toString());
                    String typeStr = spinnerType.getSelectedItem().toString();
                    BillType type = typeStr.equals("支出") ? BillType.EXPENSE : BillType.INCOME;

                    Bill bill = new Bill(UUID.randomUUID().toString(), user.getId(), type, amount, new Date());

                    // ✅ 写入数据库
                    billDao.insertBill(bill);

                    // ✅ 更新内存与界面
                    ledger.addBill(bill);
                    refreshLedgerView();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}


