package com.ledger.ui;


import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import com.ledger.MyApp;
import com.ledger.R;
import com.ledger.model.*;
import com.ledger.service.BudgetService;
import com.ledger.utils.Period;

import java.util.Date;

public class BudgetActivity extends AppCompatActivity {

    private BudgetService budgetService;
    private TextView textBudget;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        budgetService = new BudgetService();
        textBudget = findViewById(R.id.textBudget);
        Button btnCheck = findViewById(R.id.btnCheckBudget);

        User user = MyApp.getCurrentUser();
        Ledger ledger = new Ledger("ledger001", user.getId(),"日常",new Date());
        Budget budget = new Budget("b001", user.getId(), 100.0, Period.DAILY);

        btnCheck.setOnClickListener(v -> {
            boolean ok = budgetService.checkBudget(user, ledger, budget);
            textBudget.setText(ok ? "未超支 ✅" : "已超支 ⚠️");
        });
    }
}
