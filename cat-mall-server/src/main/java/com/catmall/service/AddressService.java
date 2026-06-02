package com.catmall.service;

import com.catmall.dto.AddressDTO;
import com.catmall.entity.Address;
import com.catmall.vo.AddressVO;
import java.util.List;

public interface AddressService {

    List<AddressVO> listByUserId(Long userId);

    AddressVO getDetail(Long id, Long userId);

    Address add(Long userId, AddressDTO dto);

    void update(Long id, Long userId, AddressDTO dto);

    void delete(Long id, Long userId);

    /**
     * Unset previous default, set new default.
     */
    void setDefault(Long id, Long userId);
}
