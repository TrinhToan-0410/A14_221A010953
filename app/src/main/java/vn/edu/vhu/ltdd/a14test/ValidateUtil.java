package vn.edu.vhu.ltdd.a14test;
import java.util.List;
public final class ValidateUtil {
 
    private ValidateUtil() { }
 
    /** MSSV của trường: đúng 10 ký tự chữ hoặc số. */
    public static String kiemTraMaSv(String ma) {
        if (ma == null || ma.trim().isEmpty()) return "Chưa nhập mã sinh viên";
        String s = ma.trim();
        if (s.length() != 10) return "Mã sinh viên phải có đúng 10 ký tự chữ hoặc số";
        for (int i = 0; i < s.length(); i++) {
            if (!((s.charAt(i) >= '0' && s.charAt(i) <= '9') || (s.charAt(i) >= 'A' && s.charAt(i) <= 'Z') || (s.charAt(i) >= 'a' && s.charAt(i) <= 'z'))) return "Mã sinh viên chỉ gồm chữ hoặc số";
        }
        return null;
    }
 
    /** Họ tên: ít nhất 2 từ, không chứa chữ số. */
    public static String kiemTraHoTen(String ten) {
        if (ten == null || ten.trim().isEmpty()) return "Chưa nhập họ tên";
        String s = ten.trim().replaceAll("\\s+", " ");
        if (!s.contains(" ")) return "Họ tên phải có ít nhất hai từ";
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) return "Họ tên không được chứa chữ số";
        }
        return null;
    }
 
    /**
     * Email: rất đơn giản, chỉ cần có @ và có dấu chấm phía sau @.
     * Không cố viết biểu thức chính quy "đúng chuẩn RFC" — nó dài hàng trăm
     * ký tự và vẫn sai; cách duy nhất chắc chắn là gửi thư xác nhận.
     */
    public static String kiemTraEmail(String email) {
        if (email == null || email.trim().isEmpty()) return null;   // để trống được
        String s = email.trim();
        int at = s.indexOf('@');
        if (at <= 0) return "Email phải có ký tự @";
        if (s.indexOf('@', at + 1) >= 0) return "Email chỉ được có một ký tự @";
        String mien = s.substring(at + 1);
        if (!mien.contains(".") || mien.startsWith(".") || mien.endsWith(".")) {
            return "Phần sau @ chưa hợp lệ";
        }
        return null;
    }
 
    /** Điểm: số thực trong khoảng 0–10, chấp nhận cả dấu phẩy thập phân. */
    public static String kiemTraDiem(String diem) {
        if (diem == null || diem.trim().isEmpty()) return "Chưa nhập điểm";
        double d;
        try {
            d = Double.parseDouble(diem.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return "Điểm phải là số";
        }
        if (!Double.isFinite(d) || d < 0 || d > 10) return "Điểm phải trong khoảng 0–10";
        return null;
    }
}
