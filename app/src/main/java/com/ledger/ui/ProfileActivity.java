package com.ledger.ui;


import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import com.ledger.R;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView userInfo = findViewById(R.id.textUserInfo);
        userInfo.setText("用户名：小蓝鲸\n手机号：13800000000");
    }
}
