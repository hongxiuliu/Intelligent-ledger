package com.ledger;



import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.ledger.model.User;


public class MainActivity extends AppCompatActivity {

    private Button btnLedger, btnBudget, btnReport, btnProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnLedger = findViewById(R.id.btnLedger);
        btnBudget = findViewById(R.id.btnBudget);
        btnReport = findViewById(R.id.btnReport);
        btnProfile = findViewById(R.id.btnProfile);
        User user=new User("u001", "小蓝鲸", "13800000000", "123456");
        MyApp.setCurrentUser(user);

        btnLedger.setOnClickListener(v -> startActivity(new Intent(this, com.ledger.ui.LedgerListActivity.class)));
        btnBudget.setOnClickListener(v -> startActivity(new Intent(this, com.ledger.ui.BudgetActivity.class)));
        btnReport.setOnClickListener(v -> startActivity(new Intent(this, com.ledger.ui.ReportActivity.class)));
        btnProfile.setOnClickListener(v -> startActivity(new Intent(this, com.ledger.ui.ProfileActivity.class)));
    }
}
