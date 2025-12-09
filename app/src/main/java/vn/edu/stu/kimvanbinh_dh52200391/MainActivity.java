package vn.edu.stu.kimvanbinh_dh52200391;

import android.content.Intent;

import android.graphics.Color;
import android.os.Bundle;

import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;


import androidx.appcompat.app.AppCompatActivity;


import vn.edu.stu.kimvanbinh_dh52200391.util.DBUtil;

public class MainActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    CheckBox chkRemember;
    Button btnLogin;

    String userStateFile = "UserState";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Tiêu đề màn hình login (dùng string resource)
        setTitle(getString(R.string.title_login));

        // Nếu DBUtil có hàm static copyDbFromAssets
        DBUtil.copyDbFromAssets(this);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        chkRemember = findViewById(R.id.chkRemember);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String u = edtUsername.getText().toString().trim();
            String p = edtPassword.getText().toString().trim();

            if ("admin".equals(u) && "123".equals(p)) {
                Intent i = new Intent(MainActivity.this, ListNVActivity.class); // hoặc PhongBanActivity
                startActivity(i);
                finish();
            } else {
                Toast.makeText(
                        MainActivity.this,
                        getString(R.string.msg_login_failed),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }
}