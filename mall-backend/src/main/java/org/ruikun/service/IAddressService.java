package org.ruikun.service;

import org.ruikun.dto.AddressAddDTO;
import org.ruikun.dto.AddressUpdateDTO;
import org.ruikun.vo.AddressVO;

import java.util.List;

public interface IAddressService {

    /**
     * 添加收货地址
     */
    Long addAddress(Long userId, AddressAddDTO addressAddDTO);

    /**
     * 更新收货地址
     */
    void updateAddress(Long addressId, Long userId, AddressUpdateDTO addressUpdateDTO);

    /**
     * 删除收货地址
     */
    void deleteAddress(Long addressId, Long userId);

    /**
     * 设置默认地址
     */
    void setDefaultAddress(Long addressId, Long userId);

    /**
     * 获取用户地址列表
     */
    List<AddressVO> getAddressList(Long userId);

    /**
     * 获取默认地址
     */
    AddressVO getDefaultAddress(Long userId);
}
