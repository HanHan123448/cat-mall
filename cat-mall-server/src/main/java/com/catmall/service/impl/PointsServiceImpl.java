package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catmall.common.BusinessException;
import com.catmall.common.PageResult;
import com.catmall.common.constant.PointsTypeEnum;
import com.catmall.dto.PointsExchangeDTO;
import com.catmall.entity.*;
import com.catmall.mapper.*;
import com.catmall.service.PointsService;
import com.catmall.vo.PointsProductVO;
import com.catmall.vo.PointsRecordVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private final PointsProductMapper pointsProductMapper;
    private final PointsRecordMapper pointsRecordMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    @Override
    public PageResult<PointsProductVO> listProducts(int page, int pageSize) {
        Page<PointsProduct> pp = new Page<>(page, pageSize);
        Page<PointsProduct> result = pointsProductMapper.selectPage(pp,
                new LambdaQueryWrapper<PointsProduct>()
                        .eq(PointsProduct::getIsShow, 1)
                        .orderByAsc(PointsProduct::getSort));

        List<PointsProductVO> voList = result.getRecords().stream().map(ppItem -> {
            PointsProductVO vo = new PointsProductVO();
            BeanUtil.copyProperties(ppItem, vo);
            Product product = productMapper.selectById(ppItem.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductImage(product.getMainImage());
                vo.setPrice(product.getPrice());
            }
            return vo;
        }).collect(Collectors.toList());

        return new PageResult<>(voList, result.getTotal(), result.getCurrent(), result.getSize());
    }

    @Override
    public PointsProductVO getProductDetail(Long id) {
        PointsProduct pp = pointsProductMapper.selectById(id);
        if (pp == null || pp.getIsShow() == null || pp.getIsShow() != 1) {
            throw new BusinessException("积分商品不存在");
        }
        PointsProductVO vo = new PointsProductVO();
        BeanUtil.copyProperties(pp, vo);
        Product product = productMapper.selectById(pp.getProductId());
        if (product != null) {
            vo.setProductName(product.getName());
            vo.setProductImage(product.getMainImage());
            vo.setPrice(product.getPrice());
        }
        return vo;
    }

    @Override
    @Transactional
    public void exchange(Long userId, PointsExchangeDTO dto) {
        PointsProduct pp = pointsProductMapper.selectById(dto.getProductId());
        if (pp == null || pp.getIsShow() == null || pp.getIsShow() != 1) {
            throw new BusinessException("积分商品不存在");
        }
        if (pp.getStock() != null && pp.getStock() < (dto.getQuantity() != null ? dto.getQuantity() : 1)) {
            throw new BusinessException("积分商品库存不足");
        }

        int quantity = dto.getQuantity() != null ? dto.getQuantity() : 1;
        int totalPoints = pp.getPointsPrice() * quantity;

        User user = userMapper.selectById(userId);
        if (user.getPoints() == null || user.getPoints() < totalPoints) {
            throw new BusinessException("积分不足");
        }

        // Deduct user points
        user.setPoints(user.getPoints() - totalPoints);
        userMapper.updateById(user);

        // Deduct stock
        if (pp.getStock() != null) {
            pp.setStock(pp.getStock() - quantity);
        }
        pp.setExchangeCount(pp.getExchangeCount() != null ? pp.getExchangeCount() + quantity : quantity);
        pointsProductMapper.updateById(pp);

        // Save points record
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setType(PointsTypeEnum.EXCHANGE);
        record.setAmount(-totalPoints);
        record.setBalance(user.getPoints());
        record.setRemark("积分兑换: " + pp.getProductId());
        pointsRecordMapper.insert(record);

        log.info("User {} exchanged {} points for product {}, quantity={}", userId, totalPoints, pp.getProductId(), quantity);
    }

    @Override
    public List<PointsRecordVO> listRecords(Long userId) {
        List<PointsRecord> records = pointsRecordMapper.selectList(
                new LambdaQueryWrapper<PointsRecord>()
                        .eq(PointsRecord::getUserId, userId)
                        .orderByDesc(PointsRecord::getCreateTime));
        return records.stream().map(r -> {
            PointsRecordVO vo = new PointsRecordVO();
            BeanUtil.copyProperties(r, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}
