package vn.edu.stu.kimvanbinh_dh52200391;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

import vn.edu.stu.kimvanbinh_dh52200391.model.PhongBan;

public class PhongBanActivity extends AppCompatActivity {

    private EditText etId, etName;
    private ListView lv;
    private ArrayAdapter<String> adapter;
    private final List<PhongBan> phongBanList = new ArrayList<>();
    private PhongBan selected = null;

    public static final String DB_NAME = "dataADROI.sqlite";

    // ===== MENU =====
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // dùng helper Menu của bạn
        return vn.edu.stu.kimvanbinh_dh52200391.Menu.handleMenu(this, item)
                || super.onOptionsItemSelected(item);
    }

    // ===== LIFECYCLE =====
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_phongban);
        setTitle("Quản lý phòng ban");

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitleTextColor(Color.WHITE);
        setSupportActionBar(toolbar);

        etId = findViewById(R.id.etElementId);      // maLoai (disable trong XML)
        etName = findViewById(R.id.etElementName);  // tenLoai
        lv = findViewById(R.id.lvElements);

        findViewById(R.id.btnClear).setOnClickListener(v -> clearForm());
        findViewById(R.id.btnSave).setOnClickListener(v -> savePhongBan());

        // Click chọn 1 phòng ban để sửa
        lv.setOnItemClickListener((parent, view, position, id) -> {
            selected = phongBanList.get(position);
            etId.setText(String.valueOf(selected.getMaLoai()));
            etName.setText(selected.getTenLoai());
        });

        // Long click để xóa
        lv.setOnItemLongClickListener((parent, view, position, id) -> {
            PhongBan pb = phongBanList.get(position);

            if (isPhongBanHasNhanVien(pb.getMaLoai())) {
                Toast.makeText(this,
                        "Phòng ban này đang có nhân viên, không thể xóa.",
                        Toast.LENGTH_SHORT).show();
                return true;
            }

            new AlertDialog.Builder(this)
                    .setTitle("Xóa phòng ban")
                    .setMessage("Bạn có chắc muốn xóa \"" + pb.getTenLoai() + "\"?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        deletePhongBan(pb.getMaLoai());
                        loadPhongBan();
                        clearForm();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            return true;
        });

        loadPhongBan();
    }

    // ===== LOAD DATA =====
    private void loadPhongBan() {
        phongBanList.clear();
        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);

        Cursor c = db.rawQuery("SELECT maLoai, tenLoai FROM PhongBan ORDER BY maLoai", null);
        while (c.moveToNext()) {
            phongBanList.add(new PhongBan(c.getInt(0), c.getString(1)));
        }
        c.close();
        db.close();

        List<String> names = new ArrayList<>();
        for (PhongBan pb : phongBanList) {
            names.add(pb.getMaLoai() + " - " + pb.getTenLoai());
        }

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                names);
        lv.setAdapter(adapter);
    }

    // ===== CLEAR FORM =====
    private void clearForm() {
        selected = null;
        etId.setText("");
        etName.setText("");
    }

    // ===== SAVE (THÊM / SỬA) =====
    private void savePhongBan() {
        String name = etName.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this,
                    "Vui lòng nhập tên phòng ban.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);

        if (etId.getText().toString().trim().isEmpty()) {
            // Thêm mới: maLoai AUTOINCREMENT, không cần truyền
            db.execSQL("INSERT INTO PhongBan(tenLoai) VALUES(?)",
                    new Object[]{name});
            Toast.makeText(this,
                    "Đã thêm phòng ban.",
                    Toast.LENGTH_SHORT).show();
        } else {
            // Cập nhật
            int id = Integer.parseInt(etId.getText().toString());
            db.execSQL("UPDATE PhongBan SET tenLoai=? WHERE maLoai=?",
                    new Object[]{name, id});
            Toast.makeText(this,
                    "Đã cập nhật phòng ban.",
                    Toast.LENGTH_SHORT).show();
        }

        db.close();
        loadPhongBan();
        clearForm();
    }

    // ===== DELETE =====
    private void deletePhongBan(int maLoai) {
        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);
        db.execSQL("DELETE FROM PhongBan WHERE maLoai=?",
                new Object[]{maLoai});
        db.close();
    }

    // ===== RÀNG BUỘC: PHÒNG BAN CÓ NHÂN VIÊN KHÔNG =====
    private boolean isPhongBanHasNhanVien(int maLoai) {
        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM NhanVien WHERE maLoai=?",
                new String[]{String.valueOf(maLoai)}
        );
        boolean has = false;
        if (c.moveToFirst()) {
            has = c.getInt(0) > 0;
        }
        c.close();
        db.close();
        return has;
    }
}
