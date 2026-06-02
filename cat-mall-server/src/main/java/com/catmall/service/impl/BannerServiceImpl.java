package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catmall.entity.Banner;
import com.catmall.mapper.BannerMapper;
import com.catmall.service.BannerService;
import com.catmall.vo.BannerVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;

    @Override
    public List<BannerVO> listAll() {
        List<Banner> banners = bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>()
                        .eq(Banner::getIsShow, 1)
                        .orderByAsc(Banner::getSort));
        return banners.stream().map(b -> {
            BannerVO vo = new BannerVO();
            BeanUtil.copyProperties(b, vo);
            return vo;
        }).collect(Collectors.toList());
    }
}
