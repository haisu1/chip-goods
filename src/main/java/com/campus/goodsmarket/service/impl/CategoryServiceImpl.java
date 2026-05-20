package com.campus.goodsmarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.goodsmarket.entity.Category;
import com.campus.goodsmarket.mapper.CategoryMapper;
import com.campus.goodsmarket.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> getCategoryTree() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort);
        List<Category> allCategories = list(wrapper);
        return allCategories.stream()
                .filter(c -> c.getParentId() == 0)
                .peek(parent -> parent.setChildren(getChildren(parent.getId(), allCategories)))
                .collect(Collectors.toList());
    }

    private List<Category> getChildren(Long parentId, List<Category> allCategories) {
        return allCategories.stream()
                .filter(c -> c.getParentId().equals(parentId))
                .peek(child -> child.setChildren(getChildren(child.getId(), allCategories)))
                .collect(Collectors.toList());
    }
}
