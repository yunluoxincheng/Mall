package org.ruikun.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.ruikun.dto.AddressAddDTO;
import org.ruikun.dto.AddressUpdateDTO;
import org.ruikun.entity.ShippingAddress;
import org.ruikun.mapper.ShippingAddressMapper;
import org.ruikun.service.IAddressService;
import org.ruikun.vo.AddressVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressServiceImpl implements IAddressService {

    @Autowired
    private ShippingAddressMapper shippingAddressMapper;

    private static final int MAX_ADDRESS_COUNT = 20;

    @Override
    @Transactional
    public Long addAddress(Long userId, AddressAddDTO addressAddDTO) {
        // 检查地址数量限制
        long count = shippingAddressMapper.selectCount(
            new LambdaQueryWrapper<ShippingAddress>()
                .eq(ShippingAddress::getUserId, userId)
        );
        if (count >= MAX_ADDRESS_COUNT) {
            throw new RuntimeException("最多只能保存" + MAX_ADDRESS_COUNT + "个收货地址");
        }

        ShippingAddress address = new ShippingAddress();
        BeanUtils.copyProperties(addressAddDTO, address);
        address.setUserId(userId);

        // 如果是第一个地址，自动设为默认
        if (count == 0) {
            address.setIsDefault(1);
        } else if (addressAddDTO.getIsDefault() != null && addressAddDTO.getIsDefault() == 1) {
            // 用户明确设置为默认，需要取消其他默认地址
            clearDefaultAddress(userId);
            address.setIsDefault(1);
        } else {
            address.setIsDefault(0);
        }

        shippingAddressMapper.insert(address);
        return address.getId();
    }

    @Override
    @Transactional
    public void updateAddress(Long addressId, Long userId, AddressUpdateDTO addressUpdateDTO) {
        ShippingAddress address = shippingAddressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }

        BeanUtils.copyProperties(addressUpdateDTO, address);
        shippingAddressMapper.updateById(address);
    }

    @Override
    @Transactional
    public void deleteAddress(Long addressId, Long userId) {
        ShippingAddress address = shippingAddressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }

        shippingAddressMapper.deleteById(addressId);

        // 如果删除的是默认地址，自动设置最早创建的地址为默认
        if (address.getIsDefault() == 1) {
            List<ShippingAddress> remainingAddresses = shippingAddressMapper.selectList(
                new LambdaQueryWrapper<ShippingAddress>()
                    .eq(ShippingAddress::getUserId, userId)
                    .orderByAsc(ShippingAddress::getCreateTime)
                    .last("LIMIT 1")
            );
            if (!remainingAddresses.isEmpty()) {
                ShippingAddress newDefault = remainingAddresses.get(0);
                newDefault.setIsDefault(1);
                shippingAddressMapper.updateById(newDefault);
            }
        }
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long addressId, Long userId) {
        ShippingAddress address = shippingAddressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不存在");
        }

        // 取消所有默认地址
        clearDefaultAddress(userId);

        // 设置新的默认地址
        address.setIsDefault(1);
        shippingAddressMapper.updateById(address);
    }

    private void clearDefaultAddress(Long userId) {
        shippingAddressMapper.update(null,
            new LambdaUpdateWrapper<ShippingAddress>()
                .eq(ShippingAddress::getUserId, userId)
                .set(ShippingAddress::getIsDefault, 0)
        );
    }

    @Override
    public List<AddressVO> getAddressList(Long userId) {
        List<ShippingAddress> addresses = shippingAddressMapper.selectList(
            new LambdaQueryWrapper<ShippingAddress>()
                .eq(ShippingAddress::getUserId, userId)
                .orderByDesc(ShippingAddress::getIsDefault)
                .orderByDesc(ShippingAddress::getCreateTime)
        );

        return addresses.stream().map(addr -> {
            AddressVO vo = new AddressVO();
            BeanUtils.copyProperties(addr, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public AddressVO getDefaultAddress(Long userId) {
        ShippingAddress address = shippingAddressMapper.selectOne(
            new LambdaQueryWrapper<ShippingAddress>()
                .eq(ShippingAddress::getUserId, userId)
                .eq(ShippingAddress::getIsDefault, 1)
        );

        if (address == null) {
            return null;
        }

        AddressVO vo = new AddressVO();
        BeanUtils.copyProperties(address, vo);
        return vo;
    }
}
