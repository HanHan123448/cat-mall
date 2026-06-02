package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.common.BusinessException;
import com.catmall.entity.Favorite;
import com.catmall.entity.Product;
import com.catmall.mapper.FavoriteMapper;
import com.catmall.mapper.ProductMapper;
import com.catmall.service.FavoriteService;
import com.catmall.vo.FavoriteVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    @Override
    public List<FavoriteVO> listByUserId(Long userId) {
        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreateTime));

        List<FavoriteVO> voList = new ArrayList<>();
        for (Favorite f : favorites) {
            FavoriteVO vo = new FavoriteVO();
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
        // Check if already exists
        Favorite existing = favoriteMapper.selectOne(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getProductId, productId));
        if (existing != null) {
            log.info("Favorite already exists: userId={}, productId={}", userId, productId);
            return;
        }

        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在");
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);
        log.info("Favorite added: userId={}, productId={}", userId, productId);
    }

    @Override
    public void remove(Long userId, Long productId) {
        favoriteMapper.delete(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getProductId, productId));
        log.info("Favorite removed: userId={}, productId={}", userId, productId);
    }
}
