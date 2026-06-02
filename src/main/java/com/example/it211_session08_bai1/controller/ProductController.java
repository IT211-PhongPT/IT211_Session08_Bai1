package com.example.it211_session08_bai1.controller;

import com.example.it211_session08_bai1.dto.StockRequest;
import com.example.it211_session08_bai1.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {
    private final InventoryService inventoryService;

    @PostMapping("/stock-in")
    public ResponseEntity<Map<String, String>> stockIn(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequest request) {

        inventoryService.stockIn(request.getSku(), request.getQuantity(), username, role);
        return ResponseEntity.ok(Map.of("message", "Nhập kho thành công"));
    }

    @PostMapping("/stock-out")
    public ResponseEntity<Map<String, String>> stockOut(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @Valid @RequestBody StockRequest request) {

        inventoryService.stockOut(request.getSku(), request.getQuantity(), username, role);
        return ResponseEntity.ok(Map.of("message", "Xuất kho thành công"));
    }

    @GetMapping("/inspect")
    public ResponseEntity<Map<String, Object>> inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role) {

        Map<String, Object> result = inventoryService.inspectInventory(username, role);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteProduct(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role,
            @PathVariable Long id) {

        inventoryService.deleteProduct(id, username, role);
        return ResponseEntity.ok(Map.of("message", "Xóa sản phẩm thành công"));
    }
}