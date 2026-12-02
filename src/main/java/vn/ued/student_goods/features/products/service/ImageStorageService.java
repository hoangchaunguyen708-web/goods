package vn.ued.student_goods.features.products.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import vn.ued.student_goods.common.BusinessException;

/** M16: lưu ảnh sản phẩm vào thư mục uploads/products và phục vụ qua đường dẫn /uploads/**. */
@Service
public class ImageStorageService {
    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final String PREFIX = "/uploads/products/";

    private final Path dir;

    public ImageStorageService(@Value("${app.upload-dir:uploads}") String uploadDir) {
        this.dir = Paths.get(uploadDir).toAbsolutePath().normalize().resolve("products");
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("Không tạo được thư mục lưu ảnh: " + dir, e);
        }
    }

    /** Kiểm tra dung lượng và định dạng thật của ảnh (dựa trên chữ ký tệp). Trả về phần mở rộng. */
    public String validate(MultipartFile f) {
        if (f.getSize() > MAX_BYTES) throw new BusinessException("Ảnh \"" + f.getOriginalFilename() + "\" vượt quá 5MB.");
        byte[] h = new byte[12];
        int n;
        try (InputStream in = f.getInputStream()) {
            n = in.read(h);
        } catch (IOException e) {
            throw new BusinessException("Không đọc được tệp ảnh đã chọn.");
        }
        if (n >= 3 && (h[0] & 0xFF) == 0xFF && (h[1] & 0xFF) == 0xD8 && (h[2] & 0xFF) == 0xFF) return ".jpg";
        if (n >= 8 && (h[0] & 0xFF) == 0x89 && h[1] == 'P' && h[2] == 'N' && h[3] == 'G') return ".png";
        if (n >= 6 && h[0] == 'G' && h[1] == 'I' && h[2] == 'F' && h[3] == '8') return ".gif";
        if (n >= 12 && h[0] == 'R' && h[1] == 'I' && h[2] == 'F' && h[3] == 'F' && h[8] == 'W' && h[9] == 'E' && h[10] == 'B' && h[11] == 'P') return ".webp";
        throw new BusinessException("Tệp \"" + f.getOriginalFilename() + "\" không phải ảnh hợp lệ (chỉ nhận JPG, PNG, GIF, WEBP).");
    }

    public String save(MultipartFile f) {
        String ext = validate(f);
        String name = UUID.randomUUID().toString().replace("-", "") + ext;
        try (InputStream in = f.getInputStream()) {
            Files.copy(in, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException("Không lưu được ảnh, vui lòng thử lại.");
        }
        return PREFIX + name;
    }

    /** Chỉ xóa các tệp do người dùng tải lên; không đụng tới ảnh mẫu trong /images. */
    public void deleteQuietly(String url) {
        if (url == null || !url.startsWith(PREFIX)) return;
        try {
            Path target = dir.resolve(url.substring(PREFIX.length())).normalize();
            if (target.startsWith(dir)) Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // bỏ qua: tệp mồ côi không ảnh hưởng nghiệp vụ
        }
    }
}
