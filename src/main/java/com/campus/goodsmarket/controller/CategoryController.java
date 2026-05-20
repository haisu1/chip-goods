package com.campus.goodsmarket.controller;

import com.campus.goodsmarket.common.Result;
import com.campus.goodsmarket.entity.Category;
import com.campus.goodsmarket.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Api(tags = "分类管理")
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @ApiOperation("分类树形列表")
    @GetMapping("/tree")
    public Result<List<Category>> tree() {
        List<Category> categories = categoryService.getCategoryTree();
        return Result.success(categories);
    }

    @ApiOperation("全部分类")
    @GetMapping("/all")
    public Result<List<Category>> all() {
        List<Category> categories = categoryService.list();
        return Result.success(categories);
    }
}
