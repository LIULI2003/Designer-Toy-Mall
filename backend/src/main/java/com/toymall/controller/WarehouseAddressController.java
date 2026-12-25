package com.toymall.controller;

import com.toymall.common.Result;
import com.toymall.entity.WarehouseAddress;
import com.toymall.service.WarehouseAddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class WarehouseAddressController {
    
    private final WarehouseAddressService warehouseAddressService;
    
    @GetMapping("/warehouses")
    public Result<List<WarehouseAddress>> getWarehouseList() {
        List<WarehouseAddress> list = warehouseAddressService.getEnabledWarehouseList();
        return Result.success(list);
    }
    
    @GetMapping("/warehouses/{id}")
    public Result<WarehouseAddress> getWarehouseById(@PathVariable Long id) {
        WarehouseAddress warehouse = warehouseAddressService.getWarehouseById(id);
        return Result.success(warehouse);
    }
}
