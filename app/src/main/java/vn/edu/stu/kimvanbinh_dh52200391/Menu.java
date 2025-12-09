package vn.edu.stu.kimvanbinh_dh52200391;

import android.content.Intent;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public final class Menu {

    // Không cho tạo đối tượng Menu
    private Menu() {
    }

    /**
     * Xử lý chọn item trong main_menu cho mọi Activity.
     */
    public static boolean handleMenu(@NonNull AppCompatActivity activity,
                                     @NonNull MenuItem item) {

        int id = item.getItemId();
        Intent intent = null;

        // KHÔNG dùng switch vì R.id.* không còn là hằng số final trên AGP 8.0+
        if (id == R.id.menu_elements) {

            // Đang ở PhongBanActivity rồi thì khỏi mở lại
            if (!(activity instanceof PhongBanActivity)) {
                intent = new Intent(activity, PhongBanActivity.class);
            }

        } else if (id == R.id.menu_characters) {

            if (!(activity instanceof ListNVActivity)) {
                intent = new Intent(activity, ListNVActivity.class);
            }

        } else if (id == R.id.menu_about) {

            if (!(activity instanceof ProfileActivity)) {
                intent = new Intent(activity, ProfileActivity.class);
            }

        } else if (id == R.id.menu_logout) {

            // Quay về màn login, xóa hết stack Activity
            intent = new Intent(activity, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
            activity.finish();   // đóng Activity hiện tại
            return true;
        } else {
            // Không phải menu mình xử lý
            return false;
        }

        if (intent != null) {
            activity.startActivity(intent);
            return true;
        }

        return false;
    }
}
