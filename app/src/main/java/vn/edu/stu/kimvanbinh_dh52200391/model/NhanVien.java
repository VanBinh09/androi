package vn.edu.stu.kimvanbinh_dh52200391.model;



import java.io.Serializable;

public class NhanVien implements Serializable {
    private  String ma, ten , sdt ,maLoai,tenLoai,hinhanh;


    @Override
    public String toString() {
        return "NhanVien{" +
                "ma='" + ma + '\'' +
                ", ten='" + ten + '\'' +
                ", sdt='" + sdt + '\'' +
                ", maLoai='" + maLoai + '\'' +
                ", tenLoai='" + tenLoai + '\'' +
                ", hinhanh='" + hinhanh + '\'' +
                '}';
    }

    public NhanVien(String ma, String ten, String sdt, String maLoai, String tenLoai , String hinhanh) {
        this.ma = ma;
        this.ten = ten;
        this.sdt = sdt;
        this.maLoai = maLoai;
        this.tenLoai = tenLoai;
        this.hinhanh = hinhanh;
    }

    public NhanVien() {
    }

    public String getHinhanh() {
        return hinhanh;
    }

    public void setHinhanh(String hinhanh) {
        this.hinhanh = hinhanh;
    }

    public String getMaLoai() {
        return maLoai;
    }

    public void setMaLoai(String maLoai) {
        this.maLoai = maLoai;
    }

    public String getTenLoai() {
        return tenLoai;
    }

    public void setTenLoai(String tenLoai) {
        this.tenLoai = tenLoai;
    }

    public String getMa() {
        return ma;
    }

    public void setMa(String ma) {
        this.ma = ma;
    }

    public String getTen() {
        return ten;
    }

    public void setTen(String ten) {
        this.ten = ten;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }


}
