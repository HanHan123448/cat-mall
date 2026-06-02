package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.catmall.common.BusinessException;
import com.catmall.dto.CartAddDTO;
import com.catmall.dto.CartUpdateDTO;
import com.catmall.entity.Cart;
import com.catmall.entity.Product;
import com.catmall.entity.ProductSku;
import com.catmall.mapper.CartMapper;
import com.catmall.mapper.ProductMapper;
import com.catmall.mapper.ProductSkuMapper;
import com.catmall.service.CartService;
import com.catmall.vo.CartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;

    @Override
    public List<CartVO> listByUserId(Long userId) {
        List<Cart> carts = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .orderByDesc(Cart::getCreateTime));

        List<CartVO> voList = new ArrayList<>();
        for (Cart cart : carts) {
            CartVO vo = new CartVO();
            BeanUtil.copyProperties(cart, vo);

            // Join product info
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductImage(product.getMainImage());
                vo.setPrice(product.getPrice());
                vo.setVipPrice(product.getVipPrice());
            }

            // Join SKU info
            if (cart.getSkuId() != null && cart.getSkuId() > 0) {
                ProductSku sku = productSkuMapper.selectById(cart.getSkuId());
                if (sku != null) {
                    vo.setSkuSpec(sku.getSpecValues());
                    vo.setStock(sku.getStock());
                    vo.setAvailable(sku.getStock() != null && sku.getStock() > 0);
                } else {
                    vo.setAvailable(false);
                }
            } else {
                // Product has no SKUs, use product stock
                vo.setStock(product != null ? product.getStock() : 0);
                vo.setAvailable(product != null && product.getStock() != null && product.getStock() > 0);
            }

            voList.add(vo);
        }

        return voList;
    }

    @Override
    public void add(Long userId, CartAddDTO dto) {
        // Check if same userId+skuId exists
        Cart existing = cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getSkuId, dto.getSkuId()));

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + dto.getQuantity());
            cartMapper.updateById(existing);
            log.info("Cart item updated: userId={}, skuId={}, quantity={}", userId, dto.getSkuId(), existing.getQuantity());
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(dto.getProductId());
            cart.setSkuId(dto.getSkuId());
            cart.setQuantity(dto.getQuantity());
            cart.setSelected(1);
            cartMapper.insert(cart);
            log.info("Cart item added: userId={}, productId={}, skuId={}", userId, dto.getProductId(), dto.getSkuId());
        }
    }

    @Override
    public void updateItem(Long id, Long userId, CartUpdateDTO dto) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }
        if (dto.getQuantity() != null) {
            cart.setQuantity(dto.getQuantity());
        }
        if (dto.getSelected() != null) {
            cart.setSelected(dto.getSelected());
        }
        cartMapper.updateById(cart);
    }

    @Override
    public void deleteItem(Long id, Long userId) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }
        cartMapper.deleteById(id);
        log.info("Cart item {} deleted for user {}", id, userId);
    }

    @Override
    public void clearCart(Long userId) {
        cartMapper.delete(
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        log.info("Cart cleared for user {}", userId);
    }

    @Override
    public void selectAll(Long userId, Boolean selected) {
        cartMapper.update(null,
                new LambdaUpdateWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .set(Cart::getSelected, selected ? 1 : 0));
        log.info("Cart selectAll={} for user {}", selected, userId);
    }
}
