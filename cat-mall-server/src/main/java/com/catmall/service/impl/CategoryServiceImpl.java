package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.entity.Category;
import com.catmall.mapper.CategoryMapper;
import com.catmall.service.CategoryService;
import com.catmall.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryVO> listAll() {
        List<Category> all = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getIsShow, 1)
                        .orderByAsc(Category::getSort));

        List<CategoryVO> voList = all.stream().map(c -> {
            CategoryVO vo = new CategoryVO();
            BeanUtil.copyProperties(c, vo);
            vo.setChildren(new ArrayList<>());
            return vo;
        }).collect(Collectors.toList());

        // Build tree: parentId=0 are roots
        Map<Long, List<CategoryVO>> parentMap = voList.stream()
                .filter(v -> v.getParentId() != 0)
                .collect(Collectors.groupingBy(CategoryVO::getParentId));

        List<CategoryVO> roots = new ArrayList<>();
        for (CategoryVO vo : voList) {
            if (vo.getParentId() == 0) {
                vo.setChildren(parentMap.getOrDefault(vo.getId(), new ArrayList<>()));
                roots.add(vo);
            }
        }

        return roots;
    }
}
