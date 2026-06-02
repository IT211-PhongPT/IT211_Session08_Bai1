package com.example.it211_session08_bai1.service;

import com.example.it211_session08_bai1.entity.Product;
import com.example.it211_session08_bai1.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final ProductRepository productRepository;

    @Transactional
    public void stockIn(String sku, int quantity, String username, String role) {
        productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với SKU: " + sku));

        productRepository.updateQuantityBySku(sku, quantity);
        log.info("Stock-in thành công: SKU={}, quantity={}", sku, quantity);
    }

    @Transactional
    public void stockOut(String sku, int quantity, String username, String role) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với SKU: " + sku));

        if (product.getQuantity() < quantity) {
            throw new RuntimeException(
                    "Tồn kho không đủ. Hiện có: " + product.getQuantity() + ", yêu cầu xuất: " + quantity
            );
        }

        productRepository.updateQuantityBySku(sku, -quantity);
        log.info("Stock-out thành công: SKU={}, quantity={}", sku, quantity);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> inspectInventory(String username, String role) {
        List<Product> products = productRepository.findAll();

        int totalQuantity = products.stream()
                .mapToInt(Product::getQuantity)
                .sum();

        double totalValue = products.stream()
                .mapToDouble(p -> p.getQuantity() * p.getPrice())
                .sum();

        Map<String, Object> result = new HashMap<>();
        result.put("totalProducts", products.size());
        result.put("totalQuantity", totalQuantity);
        result.put("totalValue", totalValue);
        result.put("products", products);
        return result;
    }

    @Transactional
    public void deleteProduct(Long id, String username, String role) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Không tìm thấy sản phẩm với ID: " + id);
        }
        productRepository.deleteById(id);
        log.info("Xóa sản phẩm thành công: id={}, thực hiện bởi username={}", id, username);
    }
}