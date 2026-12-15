package com.literature.literature_platform.controller;

import com.alibaba.excel.EasyExcel;
import com.literature.literature_platform.dto.ExportDTO;
import com.literature.literature_platform.dto.PageResult;
import com.literature.literature_platform.entity.Category;
import com.literature.literature_platform.service.CategoryService;
import com.literature.literature_platform.util.Result;
import com.literature.literature_platform.util.LogAnnotation;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类管理 Controller
 *
 * <p>权限统一走方法级 {@code @PreAuthorize}（F2）：写操作只认 ADMIN，
 * 方法体里不再有手写角色 if。业务失败由 Service 抛 {@link com.literature.literature_platform.exception.BusinessException}
 * （F4），这里只负责收参、调服务、返回成功。
 *
 * <p>「分类下还有作品不能删」只保留在 Service 一处（F7），Controller 不再注入 Mapper。
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 获取所有分类（分页）
     */
    @GetMapping("/list")
    public Result<PageResult<Category>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        PageResult<Category> page = categoryService.getCategoriesByPage(pageNum, pageSize);
        return Result.success(page);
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
    @PreAuthorize("hasRole('ADMIN')")
    @LogAnnotation(value = "新增分类", operation = "CREATE")
    @PostMapping("/add")
    public Result<String> add(@RequestBody Category category) {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return Result.fail(400, "分类名称不能为空");
        }
        categoryService.addCategory(category);
        return Result.success("添加成功", null);
    }

    /**
     * 更新分类
     */
    @PreAuthorize("hasRole('ADMIN')")
    @LogAnnotation(value = "更新分类", operation = "UPDATE")
    @PutMapping("/update")
    public Result<String> update(@RequestBody Category category) {
        if (category.getId() == null) {
            return Result.fail(400, "分类ID不能为空");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            return Result.fail(400, "分类名称不能为空");
        }
        categoryService.updateCategory(category);
        return Result.success("更新成功", null);
    }

    /**
     * 删除分类
     */
    @PreAuthorize("hasRole('ADMIN')")
    @LogAnnotation(value = "删除分类", operation = "DELETE")
    @DeleteMapping("/delete/{id}")
    public Result<String> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功", null);
    }

    /**
     * 导出分类列表（Excel）
     */
    @PreAuthorize("hasRole('ADMIN')")
    @LogAnnotation(value = "导出分类列表", operation = "EXPORT")
    @GetMapping("/export")
    public void exportCategories(HttpServletResponse response) throws IOException {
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
