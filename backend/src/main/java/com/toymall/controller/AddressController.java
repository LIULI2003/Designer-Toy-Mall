package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.Address;
import com.toymall.service.AddressService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {
    
    private final AddressService addressService;
    
    @GetMapping
    public Result<List<Address>> getAddressList(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Address> list = addressService.getAddressList(userId);
        return Result.success(list);
    }
    
    @GetMapping("/default")
    public Result<Address> getDefaultAddress(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Address address = addressService.getDefaultAddress(userId);
        return Result.success(address);
    }
    
    @PostMapping
    public Result<Address> addAddress(HttpServletRequest request, @RequestBody Address address) {
        Long userId = (Long) request.getAttribute("userId");
        Address result = addressService.addAddress(userId, address);
        return Result.success(result);
    }
    
    @PutMapping
    public Result<Address> updateAddress(HttpServletRequest request, @RequestBody Address address) {
        Long userId = (Long) request.getAttribute("userId");
        Address result = addressService.updateAddress(userId, address.getId(), address);
        return Result.success(result);
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        addressService.deleteAddress(userId, id);
        return Result.success();
    }
}
