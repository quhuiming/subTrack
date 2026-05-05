package com.subtrack.category;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.subtrack.category.dto.CategorySaveRequest;
import com.subtrack.category.vo.CategoryVo;
import com.subtrack.common.exception.BusinessException;
import com.subtrack.common.exception.ErrorCode;
import com.subtrack.common.security.UserContext;
import com.subtrack.common.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryMapper categoryMapper;

    public List<CategoryVo> list() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, UserContext.userId())
                .eq(Category::getDeleted, 0)
                .orderByAsc(Category::getSortOrder)
                .orderByDesc(Category::getCreatedAt))
            .stream().map(this::toVo).toList();
    }

    public CategoryVo create(CategorySaveRequest request) {
        Category category = new Category();
        apply(category, request);
        category.setUserId(UserContext.userId());
        category.setCreatedAt(TimeUtil.now());
        category.setUpdatedAt(TimeUtil.now());
        category.setDeleted(0);
        categoryMapper.insert(category);
        return toVo(category);
    }

    public CategoryVo update(Long id, CategorySaveRequest request) {
        Category category = owned(id);
        apply(category, request);
        category.setUpdatedAt(TimeUtil.now());
        categoryMapper.updateById(category);
        return toVo(category);
    }

    public void delete(Long id) {
        Category category = owned(id);
        category.setDeleted(1);
        category.setUpdatedAt(TimeUtil.now());
        categoryMapper.updateById(category);
    }

    public Category owned(Long id) {
        Category category = categoryMapper.selectById(id);
        if (category == null || category.getDeleted() == 1 || !category.getUserId().equals(UserContext.userId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Category not found");
        }
        return category;
    }

    private void apply(Category category, CategorySaveRequest request) {
        category.setName(request.name());
        category.setIcon(resolveIcon(request.icon()));
        category.setColor(request.color());
        category.setMonthlyBudget(request.monthlyBudget());
        category.setSortOrder(request.sortOrder());
    }

    private String resolveIcon(String icon) {
        if (icon != null && !icon.isBlank()) return icon;
        return "grid";
    }

    private CategoryVo toVo(Category category) {
        return new CategoryVo(category.getId(), category.getName(), category.getIcon(), category.getColor(), category.getMonthlyBudget(), category.getSortOrder());
    }
}
