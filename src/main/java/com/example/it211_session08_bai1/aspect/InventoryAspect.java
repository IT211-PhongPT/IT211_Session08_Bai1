package com.example.it211_session08_bai1.aspect;

import com.example.it211_session08_bai1.entity.InventoryLog;
import com.example.it211_session08_bai1.repository.InventoryLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class InventoryAspect {

    private final InventoryLogRepository inventoryLogRepository;

    @Before("execution(* com.example.it211_session08_bai1.service.InventoryService.deleteProduct(..)) " +
            "&& args(id, username, role)")
    public void checkAdminRole(Long id, String username, String role) {
        log.warn("Security check: user={} role={} đang cố xóa sản phẩm id={}", username, role, id);

        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException(
                    "Truy cập bị từ chối: chỉ ADMIN mới được xóa sản phẩm. " +
                            "User '" + username + "' có role '" + role + "' không đủ quyền."
            );
        }

        log.info("Security check PASSED: user={} có role ADMIN, cho phép xóa id={}", username, id);
    }

    @AfterReturning(
            pointcut = "execution(* com.example.it211_session08_bai1.service.InventoryService.stockIn(..)) " +
                    "&& args(sku, quantity, username, role)",
            returning = "result"
    )
    public void logStockIn(String sku, int quantity, String username, String role, Object result) {
        saveInventoryLog(username, "STOCK_IN",
                "User: " + username + " performed STOCK_IN successfully. " +
                        "SKU: " + sku + ". Quantity changed: +" + quantity);
    }

    @AfterReturning(
            pointcut = "execution(* com.example.it211_session08_bai1.service.InventoryService.stockOut(..)) " +
                    "&& args(sku, quantity, username, role)",
            returning = "result"
    )
    public void logStockOut(String sku, int quantity, String username, String role, Object result) {
        saveInventoryLog(username, "STOCK_OUT",
                "User: " + username + " performed STOCK_OUT successfully. " +
                        "SKU: " + sku + ". Quantity changed: -" + quantity);
    }

    private void saveInventoryLog(String username, String action, String detail) {
        InventoryLog inventoryLog = new InventoryLog();
        inventoryLog.setTimestamp(LocalDateTime.now());
        inventoryLog.setUsername(username);
        inventoryLog.setAction(action);
        inventoryLog.setDetail("[" + LocalDateTime.now() + "] - " + detail);

        inventoryLogRepository.save(inventoryLog);
        log.info("InventoryLog đã lưu vào DB: action={}, username={}", action, username);
    }

    @Around("execution(* com.example.it211_session08_bai1.service.InventoryService.inspectInventory(..)) " +
            "&& args(username, role)")
    public Object measureInspectPerformance(ProceedingJoinPoint joinPoint,
                                            String username, String role) throws Throwable {
        long startTime = System.currentTimeMillis();

        log.info("Performance tracking BẮT ĐẦU: inspectInventory — username={}", username);

        Object result = joinPoint.proceed();
        long elapsedTime = System.currentTimeMillis() - startTime;

        System.out.println("[PERFORMANCE] inspectInventory executed in " + elapsedTime + " ms " +
                "| user=" + username);
        log.info("Performance tracking KẾT THÚC: inspectInventory mất {} ms", elapsedTime);

        return result;
    }
}