package com.ledger.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.ledger.R;
import com.ledger.model.Ledger;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class LedgerListAdapter extends ArrayAdapter<Ledger> {
    private final LayoutInflater inflater;

    public LedgerListAdapter(Context context, List<Ledger> ledgers) {
        super(context, 0, ledgers);
        inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.ledger_list_item, parent, false);
        }

        Ledger ledger = getItem(position);
        TextView textName = convertView.findViewById(R.id.textLedgerName);
        TextView textDate = convertView.findViewById(R.id.textLedgerDate);

        textName.setText(ledger.getName());

        // 格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        textDate.setText("创建时间：" + sdf.format(ledger.getDate()));

        return convertView;
    }
}
