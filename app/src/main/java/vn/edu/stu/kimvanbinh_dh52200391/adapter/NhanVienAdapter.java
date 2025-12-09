package vn.edu.stu.kimvanbinh_dh52200391.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import vn.edu.stu.kimvanbinh_dh52200391.R;
import vn.edu.stu.kimvanbinh_dh52200391.model.NhanVien;

public class NhanVienAdapter extends ArrayAdapter<NhanVien> {

    public NhanVienAdapter(@NonNull Context context, @NonNull List<NhanVien> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_nhanvien, parent, false);
        }

        NhanVien nv = getItem(position);
        if (nv == null) return row;

        ImageView img = row.findViewById(R.id.imgAvatar);
        TextView tvTen = row.findViewById(R.id.tvTen);
        TextView tvInfo = row.findViewById(R.id.tvInfo);

        tvTen.setText(nv.getTen());
        tvInfo.setText(nv.getMa() + " - " + nv.getTenLoai());

        String uriStr = nv.getHinhanh();
        if (uriStr != null && !uriStr.isEmpty()) {
            try {
                img.setImageURI(Uri.parse(uriStr));
            } catch (Exception e) {
                img.setImageResource(R.drawable.avata);
            }
        } else {
            img.setImageResource(R.drawable.avata);
        }

        return row;
    }
}
