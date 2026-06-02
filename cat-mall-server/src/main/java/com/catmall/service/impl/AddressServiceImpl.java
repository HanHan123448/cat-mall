package com.catmall.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.catmall.common.BusinessException;
import com.catmall.dto.AddressDTO;
import com.catmall.entity.Address;
import com.catmall.mapper.AddressMapper;
import com.catmall.service.AddressService;
import com.catmall.vo.AddressVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressMapper addressMapper;

    @Override
    public List<AddressVO> listByUserId(Long userId) {
        List<Address> addresses = addressMapper.selectList(
                new LambdaQueryWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .orderByDesc(Address::getIsDefault)
                        .orderByDesc(Address::getCreateTime));
        return addresses.stream().map(addr -> {
            AddressVO vo = new AddressVO();
            BeanUtil.copyProperties(addr, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public AddressVO getDetail(Long id, Long userId) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        AddressVO vo = new AddressVO();
        BeanUtil.copyProperties(address, vo);
        return vo;
    }

    @Override
    public Address add(Long userId, AddressDTO dto) {
        Address address = new Address();
        BeanUtil.copyProperties(dto, address);
        address.setUserId(userId);
        // If this is the first address or isDefault=1, set as default and unset others
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            unsetAllDefault(userId);
            address.setIsDefault(1);
        } else {
            // Check if this is the first address
            Long count = addressMapper.selectCount(
                    new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId));
            if (count == 0) {
                address.setIsDefault(1);
            } else {
                address.setIsDefault(0);
            }
        }
        addressMapper.insert(address);
        log.info("Address added for user {}: {}", userId, address.getId());
        return address;
    }

    @Override
    public void update(Long id, Long userId, AddressDTO dto) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        if (dto.getReceiverName() != null) address.setReceiverName(dto.getReceiverName());
        if (dto.getPhone() != null) address.setPhone(dto.getPhone());
        if (dto.getProvince() != null) address.setProvince(dto.getProvince());
        if (dto.getCity() != null) address.setCity(dto.getCity());
        if (dto.getDistrict() != null) address.setDistrict(dto.getDistrict());
        if (dto.getDetail() != null) address.setDetail(dto.getDetail());
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            unsetAllDefault(userId);
            address.setIsDefault(1);
        }
        addressMapper.updateById(address);
        log.info("Address {} updated for user {}", id, userId);
    }

    @Override
    public void delete(Long id, Long userId) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        addressMapper.deleteById(id);
        log.info("Address {} deleted for user {}", id, userId);
    }

    @Override
    public void setDefault(Long id, Long userId) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        unsetAllDefault(userId);
        address.setIsDefault(1);
        addressMapper.updateById(address);
        log.info("Address {} set as default for user {}", id, userId);
    }

    private void unsetAllDefault(Long userId) {
        addressMapper.update(null,
                new LambdaUpdateWrapper<Address>()
                        .eq(Address::getUserId, userId)
                        .set(Address::getIsDefault, 0));
    }
}
