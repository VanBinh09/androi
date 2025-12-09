package vn.edu.stu.kimvanbinh_dh52200391;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

public class EditNVActivity extends AppCompatActivity {

    public static final String DB_NAME = "dataADROI.sqlite";
    private static final int REQ_PICK_IMAGE = 100;

    private ImageView imgSelected;
    private Button btnPickImage, btnSaveChar;
    private EditText etCharId, etCharName, etWeapon, etRarity, etNation;
    private Spinner spElement;

    // Danh sách phòng ban cho Spinner
    private ArrayList<String> listMaLoai = new ArrayList<>();
    private ArrayList<String> listTenLoai = new ArrayList<>();

    private Uri selectedImageUri = null;

    // dùng String để giữ mã đang sửa
    private String editingMa = null;   // null = thêm mới, !=null = đang sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_editnv);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitleTextColor(Color.WHITE);

        // Insets (giữ như project của bạn)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mapViews();
        loadPhongBanToSpinner();
        setupEvents();

        // Nhận mã nhân viên nếu đang SỬA
        Intent it = getIntent();
        if (it != null && it.hasExtra("ma")) {
            editingMa = it.getStringExtra("ma");   // VD: "1", "2", "10", ...
            if (editingMa != null && !editingMa.isEmpty()) {
                loadNhanVien(editingMa);
            }
        }
    }

    private void mapViews() {
        imgSelected   = findViewById(R.id.imgSelected);
        btnPickImage  = findViewById(R.id.btnPickImage);
        btnSaveChar   = findViewById(R.id.btnSaveChar);

        etCharId      = findViewById(R.id.etCharId);
        etCharName    = findViewById(R.id.etCharName);
        etWeapon      = findViewById(R.id.etWeapon);
        etRarity      = findViewById(R.id.etRarity);
        etNation      = findViewById(R.id.etNation);
        spElement     = findViewById(R.id.spElement);
    }

    private void setupEvents() {

        btnPickImage.setOnClickListener(v -> {
            Intent pick = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(pick, REQ_PICK_IMAGE);
        });

        btnSaveChar.setOnClickListener(v -> saveNhanVien());

        // Khi chọn item spinner → tự set maLoai vào ô nhập
        spElement.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent,
                                       android.view.View view, int position, long id) {

                if (position >= 0 && position < listMaLoai.size()) {
                    etNation.setText(listMaLoai.get(position));
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    /**
     * Load danh sách PhongBan vào Spinner
     */
    private void loadPhongBanToSpinner() {
        listMaLoai.clear();
        listTenLoai.clear();

        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);
        Cursor c = db.rawQuery("SELECT maLoai, tenLoai FROM PhongBan ORDER BY maLoai", null);

        while (c.moveToNext()) {
            listMaLoai.add(String.valueOf(c.getInt(0)));
            listTenLoai.add(c.getString(1));
        }

        c.close();
        db.close();

        ArrayList<String> display = new ArrayList<>();
        for (int i = 0; i < listMaLoai.size(); i++) {
            display.add(listMaLoai.get(i) + " - " + listTenLoai.get(i));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                display
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spElement.setAdapter(adapter);
    }

    /**
     * Load dữ liệu 1 nhân viên để sửa
     */
    private void loadNhanVien(String ma) {

        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);

        Cursor c = db.rawQuery(
                "SELECT ma, ten, std, maLoai, hinhanh FROM NhanVien WHERE ma=?",
                new String[]{ma}
        );

        if (c.moveToFirst()) {
            String maNV = c.getString(0);
            String ten = c.getString(1);
            String std = c.getString(2);
            String maLoai = c.getString(3);
            String hinh = c.getString(4);

            // ======= Ở ĐÂY SẼ HIỆN THÔNG TIN CŨ =========
            etCharId.setText(maNV);
            etCharName.setText(ten);
            etWeapon.setText(std);
            etNation.setText(maLoai);
            etRarity.setText(hinh);

            // Chọn đúng phòng ban
            int index = listMaLoai.indexOf(maLoai);
            if (index >= 0) spElement.setSelection(index);

            // Thử load ảnh cũ, nếu lỗi → dùng avatar mặc định
            if (hinh != null && !hinh.isEmpty()) {
                try {
                    Uri uri = Uri.parse(hinh);
                    getContentResolver().openInputStream(uri).close(); // test
                    selectedImageUri = uri;
                    imgSelected.setImageURI(selectedImageUri);
                } catch (Exception e) {
                    imgSelected.setImageResource(R.drawable.avata);
                    selectedImageUri = null;
                }
            } else {
                imgSelected.setImageResource(R.drawable.avata);
            }
        }

        c.close();
        db.close();
    }

    /**
     * Thêm mới hoặc cập nhật nhân viên
     */
    private void saveNhanVien() {

        String ten = etCharName.getText().toString().trim();
        String std = etWeapon.getText().toString().trim();
        String maLoai = etNation.getText().toString().trim();
        String hinh = etRarity.getText().toString().trim();

        if (ten.isEmpty() || std.isEmpty() || maLoai.isEmpty()) {
            Toast.makeText(this, getString(R.string.msg_fill_all), Toast.LENGTH_SHORT).show();
            return;
        }

        // Nếu có chọn ảnh mới
        if (selectedImageUri != null) {
            hinh = selectedImageUri.toString();
        }

        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);

        if (editingMa == null || editingMa.isEmpty()) {
            // THÊM MỚI
            db.execSQL(
                    "INSERT INTO NhanVien(ten, std, maLoai, hinhanh) VALUES(?,?,?,?)",
                    new Object[]{ten, std, maLoai, hinh}
            );
            Toast.makeText(this, getString(R.string.msg_saved), Toast.LENGTH_SHORT).show();

        } else {
            // CẬP NHẬT
            db.execSQL(
                    "UPDATE NhanVien SET ten=?, std=?, maLoai=?, hinhanh=? WHERE ma=?",
                    new Object[]{ten, std, maLoai, hinh, editingMa}
            );
            Toast.makeText(this, getString(R.string.msg_updated), Toast.LENGTH_SHORT).show();
        }

        db.close();
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();

            if (selectedImageUri != null) {
                imgSelected.setImageURI(selectedImageUri);
                etRarity.setText(selectedImageUri.toString());
            }
        }
    }

    // MENU
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        return Menu.handleMenu(this, item) || super.onOptionsItemSelected(item);
    }
}
