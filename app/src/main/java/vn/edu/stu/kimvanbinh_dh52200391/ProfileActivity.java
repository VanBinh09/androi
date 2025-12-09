package vn.edu.stu.kimvanbinh_dh52200391;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class ProfileActivity extends AppCompatActivity {

    private static final int REQ_CALL_PHONE = 100;

    private TextView tvPhone;
    private Button btnCall, btnDial;
    private ImageView imgMap;
    private String phoneNumber = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_profile);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        tvPhone = findViewById(R.id.tvPhone);
        btnCall = findViewById(R.id.btnCall);
        btnDial = findViewById(R.id.btnDial);
        imgMap = findViewById(R.id.imgMap);

        // Lấy số điện thoại từ TextView
        String txt = tvPhone.getText().toString();
        // Giữ lại chỉ chữ số và dấu +
        phoneNumber = txt.replaceAll("[^0-9+]", "");   // "Phone: 0826881409" -> "0826881409"

        // Nút CALL: gọi trực tiếp
        btnCall.setOnClickListener(v -> makeCall());

        // Nút DIAL: mở màn hình quay số
        btnDial.setOnClickListener(v -> openDialer());

        // Click vào hình bản đồ: mở Google Maps theo ĐỊA CHỈ (Cách 1)
        imgMap.setOnClickListener(v -> openMapByAddress());
    }

    // ================= MENU CHUNG =================
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return vn.edu.stu.kimvanbinh_dh52200391.Menu.handleMenu(this, item)
                || super.onOptionsItemSelected(item);
    }

    // ================= GỌI ĐIỆN TRỰC TIẾP =================
    private void makeCall() {
        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Không có số điện thoại.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra quyền CALL_PHONE
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    REQ_CALL_PHONE
            );
        } else {

            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(intent);
        }
    }

    // ================= MỞ MÀN HÌNH QUAY SỐ =================
    private void openDialer() {
        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Không có số điện thoại.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CALL_PHONE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makeCall();
            } else {
                Toast.makeText(this,
                        "Ứng dụng cần quyền gọi điện để thực hiện CALL.",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }


//    private void openMapByAddress() {
//        // Địa chỉ bạn muốn tới
//        String address = "Trường Đại Học Công nghệ Sài Gòn";
//
//        // Dùng URL Google Maps
//        String url = "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address);
//        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
//
//        if (intent.resolveActivity(getPackageManager()) != null) {
//            startActivity(intent);
//        } else {
//            Toast.makeText(this, "Không tìm thấy ứng dụng để mở bản đồ.", Toast.LENGTH_SHORT).show();
//        }
//    }
private void openMapByAddress() {
    String address = "Trường Đại Học Công nghệ Sài Gòn";
    String url = "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(address);

    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

    // ép dùng trình duyệt thay vì ứng dụng Google Maps
    intent.setPackage("com.android.chrome");

    try {
        startActivity(intent);
    } catch (Exception e) {

        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(i);
    }
}

}
