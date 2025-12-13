package com.ledger.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.ledger.MyApp;
import com.ledger.R;
import com.ledger.adapter.LedgerListAdapter;
import com.ledger.db.LedgerDao;
import com.ledger.model.Ledger;
import com.ledger.model.User;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class LedgerListActivity extends AppCompatActivity {

    private LedgerDao ledgerDao;
    private List<Ledger> ledgerList;
    private LedgerListAdapter adapter;
    private ListView listLedgers;
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ledger_list);

        listLedgers = findViewById(R.id.listLedgers);
        Button btnAddLedger = findViewById(R.id.btnAddLedger);

        ledgerDao = new LedgerDao(this);
        currentUser = MyApp.getCurrentUser();

        loadLedgers();

        btnAddLedger.setOnClickListener(v -> showAddLedgerDialog());

        listLedgers.setOnItemClickListener((parent, view, position, id) -> {
            Ledger ledger = ledgerList.get(position);
            Intent intent = new Intent(this, LedgerActivity.class);
            intent.putExtra("ledgerId", ledger.getLedgerId());
            startActivity(intent);
        });

        listLedgers.setOnItemLongClickListener((parent, view, position, id) -> {
            Ledger ledger = ledgerList.get(position);
            new AlertDialog.Builder(this)
                    .setTitle("删除账本")
                    .setMessage("确定删除账本 \"" + ledger.getName() + "\" 吗？")
                    .setPositiveButton("删除", (d, w) -> {
                        ledgerDao.deleteLedger(ledger.getLedgerId());
                        loadLedgers();
                    })
                    .setNegativeButton("取消", null)
                    .show();
            return true;
        });
    }

    private void loadLedgers() {
        ledgerList = ledgerDao.getLedgersByUser(currentUser.getId());
//        List<String> names = new ArrayList<>();
//        for (Ledger l : ledgerList) names.add(l.getName());
//        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, names);
        adapter = new LedgerListAdapter(this, ledgerList);
        listLedgers.setAdapter(adapter);
    }

    private void showAddLedgerDialog() {
        EditText input = new EditText(this);
        input.setHint("账本名称");

        new AlertDialog.Builder(this)
                .setTitle("新建账本")
                .setView(input)
                .setPositiveButton("确定", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        Ledger ledger = new Ledger(UUID.randomUUID().toString(), currentUser.getId(), name,new Date());
                        ledgerDao.insertLedger(ledger);
                        loadLedgers();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }
}
