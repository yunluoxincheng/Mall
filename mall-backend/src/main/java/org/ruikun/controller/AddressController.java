package org.ruikun.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.ruikun.common.Result;
import org.ruikun.dto.AddressAddDTO;
import org.ruikun.dto.AddressUpdateDTO;
import org.ruikun.service.IAddressService;
import org.ruikun.vo.AddressVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private IAddressService addressService;

    @PostMapping
    public Result<Long> addAddress(@Valid @RequestBody AddressAddDTO addressAddDTO, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Long addressId = addressService.addAddress(userId, addressAddDTO);
        return Result.success(addressId);
    }

    @GetMapping("/list")
    public Result<List<AddressVO>> getAddressList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<AddressVO> addresses = addressService.getAddressList(userId);
        return Result.success(addresses);
    }

    @PutMapping("/{id}")
    public Result<Void> updateAddress(@PathVariable Long id,
                                     @Valid @RequestBody AddressUpdateDTO addressUpdateDTO,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.updateAddress(id, userId, addressUpdateDTO);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.deleteAddress(id, userId);
        return Result.success();
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefaultAddress(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.setDefaultAddress(id, userId);
        return Result.success();
    }
}
