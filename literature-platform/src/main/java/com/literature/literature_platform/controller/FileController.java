package com.literature.literature_platform.controller;

import com.literature.literature_platform.util.CurrentUserUtil;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 只允许常见的静态图片；SVG/HTML 等可执行内容的格式不进入 uploads 目录。 */
    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    /**
     * 上传目录。<b>不要写死绝对路径</b>：在 Linux 上 {@code D:/...} 会被当成相对路径，
     * 结果"上传成功、图片 404"。这里从配置项读，默认 {@code ./uploads/}（相对工作目录，
     * Windows/Linux 通用），与 {@code spring.web.resources.static-locations} 用同一个值，
     * 保证"写文件的目录"和"读文件的映射"永远一致（见 B17/B18）。
     */
    @Value("${file.upload-dir:./uploads/}")
    private String uploadDir;

    @Autowired
    private JwtUtil jwtUtil;

    @LogAnnotation(value = "文件上传", operation = "CREATE")
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        // 🆕 校验登录：上传需登录态
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            return Result.fail(401, "请先登录");
        }
        try {
            File dir = new File(uploadDir);
            if (!dir.exists() && !dir.mkdirs()) {
                return Result.fail(500, "上传目录创建失败：" + dir.getAbsolutePath());
            }

            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || !originalFilename.contains(".")) {
                return Result.fail(400, "文件名不合法");
            }
            String ext = originalFilename.substring(originalFilename.lastIndexOf("."))
                    .toLowerCase(Locale.ROOT);
            if (!ALLOWED_EXTENSIONS.contains(ext)) {
                return Result.fail(400, "仅支持 JPG、JPEG、PNG、GIF、WEBP 图片");
            }
            String filename = UUID.randomUUID() + ext;

            File dest = new File(dir, filename).getAbsoluteFile();
            // ⚠️ 必须用绝对路径：Spring 6 / Servlet 6 里 transferTo 对相对路径的解析基准是
            // Tomcat 的 multipart 临时目录（tomcat.xxxx/work/Tomcat/localhost/ROOT/），
            // 不是进程工作目录，传相对 File 会报 FileNotFoundException。
            file.transferTo(dest);

            String url = "/uploads/" + filename;
            return Result.success(url);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.fail(500, "上传失败：" + e.getMessage());
        }
    }

    private Long getCurrentUserId(HttpServletRequest request) {
        return CurrentUserUtil.getUserId(request, jwtUtil);
    }
}