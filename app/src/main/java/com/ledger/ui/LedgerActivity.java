package com.ledger.ui;


import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import com.ledger.R;
import com.ledger.model.*;
import com.ledger.service.BillManager;
import com.ledger.utils.BillType;
import com.ledger.utils.Period;

import java.util.Date;

public class LedgerActivity extends AppCompatActivity {

    private Ledger ledger;
    private BillManager billManager;
    private TextView textReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger);

        textReport = findViewById(R.id.textReport);
        Button btnAdd = findViewById(R.id.btnAddBill);

        User user = new User("u001", "小蓝鲸", "13800000000", "123456");
        ledger = new Ledger("ledger001", user.getId());
        billManager = new BillManager();
        Bill bill= new Bill("0000001",user.getId(), BillType.EXPENSE,25,new Date());
        btnAdd.setOnClickListener(v -> {
            billManager.createBill(user, ledger, bill);
            textReport.setText(getString(R.string.total_spending,ledger.getTotalSpending(Period.MONTHLY)));
        });
    }
}
