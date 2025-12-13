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

import com.ledger.MyApp;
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


public class LedgerActivity extends AppCompatActivity {

    private Ledger ledger;
    private BillManager billManager;
    private TextView textReport;
    private ArrayAdapter<String> billAdapter;
    private ListView listBills;
    private User user;
    private BillDao billDao;
    private LedgerDao ledgerDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger);

        textReport = findViewById(R.id.textReport);
        Button btnAdd = findViewById(R.id.btnAddBill);
        listBills = findViewById(R.id.listBills);

        user = MyApp.getCurrentUser();

        String ledgerId = getIntent().getStringExtra("ledgerId");
        ledgerDao= new LedgerDao(this);
        ledger =ledgerDao.getLedgerById(ledgerId);
        billManager = new BillManager();
        billDao = new BillDao(this);

        // ✅ 从数据库读取账单
        List<Bill> dbBills = billDao.getBillsByLedgerId(ledgerId);
        for (Bill b : dbBills) {
            billManager.createLedgerBill(user, ledger, b);
        }

        refreshLedgerView();

        // ✅ 点击添加账单按钮
        btnAdd.setOnClickListener(v -> showAddBillDialog());

        // ✅ 点击已有账单：编辑或删除
        listBills.setOnItemClickListener((parent, view, position, id) -> {
            Bill selectedBill = ledger.getBills().get(position);
            showEditBillDialog(selectedBill);
        });
    }

    /** 刷新账单列表和汇总 */
    private void refreshLedgerView() {
        List<String> billStrings = new ArrayList<>();
        for (Bill bill : ledger.getBills()) {
            billStrings.add(
                    bill.getDate() + " - " +
                            bill.getType() + " - ￥" +
                            bill.getAmount()+"\n"+bill.getEvent()
            );
        }

        billAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, billStrings);
        listBills.setAdapter(billAdapter);
        textReport.setText(getString(R.string.total_spending, ledger.getTotalSpending(Period.MONTHLY,new Date())));
    }

    /** 弹窗：添加账单 */
    private void showAddBillDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_bill, null);
        EditText inputAmount = dialogView.findViewById(R.id.inputAmount);
        EditText inputEvent=dialogView.findViewById(R.id.inputEvent);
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
                    String event= inputEvent.getText().toString();
                    String typeStr = spinnerType.getSelectedItem().toString();
                    BillType type = typeStr.equals("支出") ? BillType.EXPENSE : BillType.INCOME;

                    Bill bill = new Bill(UUID.randomUUID().toString(), user.getId(),ledger.getLedgerId(), type, amount, new Date(),event);

                    // ✅ 写入数据库
                    billDao.insertBill(bill);

                    // ✅ 更新内存与界面
                    billManager.createLedgerBill(user,ledger,bill);
                    refreshLedgerView();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    /** 弹窗：编辑或删除账单 */
    private void showEditBillDialog(Bill bill) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_bill, null);
        EditText inputAmount = dialogView.findViewById(R.id.inputAmount);
        EditText inputEvent =dialogView.findViewById(R.id.inputEvent);
        Spinner spinnerType = dialogView.findViewById(R.id.spinnerType);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"支出", "收入"});
        spinnerType.setAdapter(spinnerAdapter);

        // ✅ 填充原有数据
        inputAmount.setText(String.valueOf(bill.getAmount()));
        inputEvent.setText( bill.getEvent());
        spinnerType.setSelection(bill.getType() == BillType.EXPENSE ? 0 : 1);

        new AlertDialog.Builder(this)
                .setTitle("编辑账单")
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    double newAmount = Double.parseDouble(inputAmount.getText().toString());
                    String event=inputEvent.getText().toString();
                    String typeStr = spinnerType.getSelectedItem().toString();
                    BillType newType = typeStr.equals("支出") ? BillType.EXPENSE : BillType.INCOME;
                    bill.setAmount(newAmount);
                    bill.setType(newType);
                    bill.setEvent(event);
                    billManager.updateLedgerBill(ledger,bill.getBillId(),bill);
                    // ✅ 更新数据库
                    billDao.updateBill(bill);

                    // ✅ 刷新列表
                    refreshLedgerView();
                })
                .setNeutralButton("删除", (dialog, which) -> {
                    billDao.deleteBill(bill.getBillId());
                    billManager.deleteLedgerBill(ledger,bill.getBillId());
                    refreshLedgerView();
                })
                .setNegativeButton("取消", null)
                .show();
    }
}


