package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.entity.Footprint;
import com.catmall.entity.Product;
import com.catmall.mapper.FootprintMapper;
import com.catmall.mapper.ProductMapper;
import com.catmall.service.FootprintService;
import com.catmall.vo.FootprintVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FootprintServiceImpl implements FootprintService {

    private final FootprintMapper footprintMapper;
    private final ProductMapper productMapper;

    @Override
    public List<FootprintVO> listByUserId(Long userId) {
        List<Footprint> footprints = footprintMapper.selectList(
                new LambdaQueryWrapper<Footprint>()
                        .eq(Footprint::getUserId, userId)
                        .orderByDesc(Footprint::getCreateTime));

        // Deduplicate by product_id, keep the most recent
        Map<Long, Footprint> deduped = new LinkedHashMap<>();
        for (Footprint f : footprints) {
            deduped.putIfAbsent(f.getProductId(), f);
        }

        List<FootprintVO> voList = new ArrayList<>();
        for (Footprint f : deduped.values()) {
            FootprintVO vo = new FootprintVO();
            vo.setId(f.getId());
            vo.setUserId(f.getUserId());
            vo.setProductId(f.getProductId());
            vo.setCreateTime(f.getCreateTime());

            Product product = productMapper.selectById(f.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductImage(product.getMainImage());
                vo.setPrice(product.getPrice());
            }
            voList.add(vo);
        }
        return voList;
    }

    @Override
    public void add(Long userId, Long productId) {
        // Check if already exists for this user and product
        Footprint existing = footprintMapper.selectOne(
                new LambdaQueryWrapper<Footprint>()
                        .eq(Footprint::getUserId, userId)
                        .eq(Footprint::getProductId, productId));
        if (existing != null) {
            // Update create_time
            existing.setCreateTime(LocalDateTime.now());
            footprintMapper.updateById(existing);
        } else {
            Footprint footprint = new Footprint();
            footprint.setUserId(userId);
            footprint.setProductId(productId);
            footprintMapper.insert(footprint);
        }
        log.debug("Footprint recorded: userId={}, productId={}", userId, productId);
    }

    @Override
    public void clearAll(Long userId) {
        footprintMapper.delete(
                new LambdaQueryWrapper<Footprint>().eq(Footprint::getUserId, userId));
        log.info("Footprints cleared for user {}", userId);
    }
}
