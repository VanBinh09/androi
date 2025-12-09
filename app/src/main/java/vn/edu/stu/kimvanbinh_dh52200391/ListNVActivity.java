package vn.edu.stu.kimvanbinh_dh52200391;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.jspecify.annotations.NonNull;

import java.util.ArrayList;

import vn.edu.stu.kimvanbinh_dh52200391.adapter.NhanVienAdapter;
import vn.edu.stu.kimvanbinh_dh52200391.model.NhanVien;

public class ListNVActivity extends AppCompatActivity {

    public static final String DB_NAME = "dataADROI.sqlite";

    private ArrayList<NhanVien> list = new ArrayList<>();
    private NhanVienAdapter adapter;
    private ListView lvNhanvien;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_listnv);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        lvNhanvien = findViewById(R.id.LvNhanvien);
        fabAdd = findViewById(R.id.fabAdd);

        adapter = new NhanVienAdapter(this, list);
        lvNhanvien.setAdapter(adapter);

        // Thêm mới → Mở EditNVActivity KHÔNG truyền mã
        fabAdd.setOnClickListener(v -> {
            Intent i = new Intent(this, EditNVActivity.class);
            startActivity(i);
        });

        // Sửa → click vào item → mở EditNVActivity + truyền mã nhân viên (String)
        lvNhanvien.setOnItemClickListener((parent, view, position, id) -> {
            NhanVien nv = list.get(position);

            Intent i = new Intent(this, EditNVActivity.class);
            i.putExtra("ma", nv.getMa());   // QUAN TRỌNG: truyền String nguyên bản
            startActivity(i);
        });

        // Xóa: Long click
        lvNhanvien.setOnItemLongClickListener((parent, view, position, id) -> {
            NhanVien nv = list.get(position);

            new AlertDialog.Builder(this)
                    .setTitle("Xóa nhân viên")
                    .setMessage("Bạn có chắc muốn xóa " + nv.getTen() + " không?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        deleteNhanVien(nv.getMa());
                        loadNhanVien();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();

            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNhanVien();   // mỗi khi quay lại đều cập nhật danh sách
    }

    private void loadNhanVien() {
        list.clear();

        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);

        Cursor c = db.rawQuery(
                "SELECT nv.ma, nv.ten, nv.std, nv.maLoai, pb.tenLoai, nv.hinhanh " +
                        "FROM NhanVien nv " +
                        "LEFT JOIN PhongBan pb ON nv.maLoai = pb.maLoai " +
                        "ORDER BY nv.ma",
                null
        );

        while (c.moveToNext()) {
            String ma = c.getString(0);
            String ten = c.getString(1);
            String std = c.getString(2);
            String maLoai = c.getString(3);
            String tenLoai = c.getString(4);
            String hinhanh = c.getString(5);

            list.add(new NhanVien(ma, ten, std, maLoai, tenLoai, hinhanh));
        }

        c.close();
        db.close();

        adapter.notifyDataSetChanged();
    }

    private void deleteNhanVien(String ma) {
        SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);
        db.execSQL("DELETE FROM NhanVien WHERE ma=?", new Object[]{ma});
        db.close();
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
