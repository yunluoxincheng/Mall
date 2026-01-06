package org.ruikun.service;

import org.ruikun.dto.CategoryDTO;
import org.ruikun.vo.CategoryVO;

import java.util.List;

public interface ICategoryService {
    List<CategoryVO> getCategoryTree();

    void saveCategory(CategoryDTO categoryDTO);

    void updateCategory(Long id, CategoryDTO categoryDTO);

    void deleteCategory(Long id);

    CategoryVO getCategoryById(Long id);

    List<CategoryVO> getLevelCategories(Integer level);

    /**
     * 获取分类面包屑路径（从顶级到当前分类）
     * @param id 分类ID
     * @return 面包屑路径列表，按级别顺序排列
     */
    List<CategoryVO> getCategoryBreadcrumb(Long id);
}