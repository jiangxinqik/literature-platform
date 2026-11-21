package com.literature.literature_platform.controller;

import com.alibaba.excel.EasyExcel;
import com.literature.literature_platform.dto.ExportDTO;
import com.literature.literature_platform.entity.Category;
import com.literature.literature_platform.service.CategoryService;
import com.literature.literature_platform.util.JwtUtil;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类管理 Controller
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private com.literature.literature_platform.mapper.CategoryMapper categoryMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 🆕 获取当前用户角色（游客为 null）
     */
    private String getCurrentUserRole(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getRole(token);
            }
        } catch (Exception e) {
            System.out.println("获取用户角色失败");
        }
        return null;
    }

    /**
     * 获取所有分类
     */
    @GetMapping("/list")
    public Result<List<Category>> list() {
        List<Category> categories = categoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 获取所有启用的分类（供前台选择使用）
     */
    @GetMapping("/enabled")
    public Result<List<Category>> enabled() {
        List<Category> categories = categoryService.getEnabledCategories();
        return Result.success(categories);
    }

    /**
     * 根据ID获取分类详情
     */
    @GetMapping("/{id}")
    public Result<Category> getById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        if (category == null) {
            return Result.fail(404, "分类不存在");
        }
        return Result.success(category);
    }

    /**
     * 新增分类
     */
    @LogAnnotation(value = "新增分类", operation = "CREATE")
    @PostMapping("/add")
    public Result<String> add(@RequestBody Category category, HttpServletRequest request) {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "无权限新增分类");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return Result.fail(400, "分类名称不能为空");
        }
        boolean success = categoryService.addCategory(category);
        if (success) {
            return Result.success("添加成功");
        } else {
            return Result.fail(409, "分类名称已存在");
        }
    }

    /**
     * 更新分类
     */
    @LogAnnotation(value = "更新分类", operation = "UPDATE")
    @PutMapping("/update")
    public Result<String> update(@RequestBody Category category, HttpServletRequest request) {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "无权限更新分类");
        }
        if (category.getId() == null) {
            return Result.fail(400, "分类ID不能为空");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return Result.fail(400, "分类名称不能为空");
        }
        if (categoryService.getCategoryById(category.getId()) == null) {
            return Result.fail(404, "分类不存在");
        }
        boolean success = categoryService.updateCategory(category);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.fail(409, "更新失败，分类名称已被其他分类占用");
        }
    }

    /**
     * 删除分类
     */
    @LogAnnotation(value = "删除分类", operation = "DELETE")
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id, HttpServletRequest request) {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            return Result.fail(403, "无权限删除分类");
        }
        Category category = categoryService.getCategoryById(id);
        if (category == null) {
            return Result.fail(404, "分类不存在");
        }
        if (categoryMapper.countArticlesByCategory(category.getName()) > 0) {
            return Result.fail(409, "该分类下还有作品，无法删除");
        }
        boolean success = categoryService.deleteCategory(id);
        if (success) {
            return Result.success("删除成功");
        } else {
            return Result.fail(400, "删除失败");
        }
    }

    /**
     * 导出分类列表（Excel）
     */
    @GetMapping("/export")
    @LogAnnotation(value = "导出分类列表", operation = "EXPORT")
    public void exportCategories(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!"ADMIN".equals(getCurrentUserRole(request))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        // 1. 查询所有分类
        List<Category> categories = categoryService.getAllCategories();

        // 2. 转换为导出DTO
        List<ExportDTO.CategoryExport> list = categories.stream().map(cat -> {
            ExportDTO.CategoryExport dto = new ExportDTO.CategoryExport();
            dto.setId(cat.getId());
            dto.setName(cat.getName());
            dto.setDescription(cat.getDescription());
            dto.setSortOrder(cat.getSortOrder());
            dto.setStatusText(cat.getStatus() == 1 ? "启用" : "禁用");
            dto.setCreateTime(cat.getCreateTime());
            return dto;
        }).collect(Collectors.toList());

        // 3. 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("分类列表_" + LocalDate.now(), "UTF-8").replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        // 4. 导出
        EasyExcel.write(response.getOutputStream(), ExportDTO.CategoryExport.class)
                .sheet("分类列表")
                .doWrite(list);
    }
}