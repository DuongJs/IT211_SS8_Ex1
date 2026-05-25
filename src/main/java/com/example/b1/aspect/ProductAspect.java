package com.example.b1.aspect;

import com.example.b1.model.entity.InventoryLog;
import com.example.b1.repository.InventoryLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class ProductAspect {

    private final InventoryLogRepository inventoryLogRepository;

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    @Before("execution(* com.example.b1.service.ProductService.deleteProduct(..))")
    public void beforeDeleteProduct(JoinPoint joinPoint) {
        HttpServletRequest request = getRequest();
        if (request != null) {
            String role = request.getHeader("X-Role");
            if ("STAFF".equalsIgnoreCase(role)) {
                throw new SecurityException("STAFF role is not allowed to delete product");
            }
            if (!"ADMIN".equalsIgnoreCase(role)) {
                throw new SecurityException("Only ADMIN can delete a product");
            }
        }
    }

    @AfterReturning("execution(* com.example.b1.service.ProductService.stockIn(..)) || execution(* com.example.b1.service.ProductService.stockOut(..))")
    public void afterStockChange(JoinPoint joinPoint) {
        HttpServletRequest request = getRequest();
        String username = request != null && request.getHeader("X-User") != null ? request.getHeader("X-User") : "System";
        String methodName = joinPoint.getSignature().getName();
        String action = "stockIn".equals(methodName) ? "Stock In" : "Stock Out";

        Integer quantity = 0;
        Object[] args = joinPoint.getArgs();
        if (args.length > 1 && args[1] instanceof Integer) {
            quantity = (Integer) args[1];
        }

        String detail = String.format("[%s] - User: [%s] performed [%s] successfully. Quantity changed: [%d]",
                LocalDateTime.now(), username, action, quantity);

        InventoryLog log = InventoryLog.builder()
                .timestamp(LocalDateTime.now())
                .username(username)
                .action(action)
                .detail(detail)
                .build();

        inventoryLogRepository.save(log);
    }

    @Around("execution(* com.example.b1.service.ProductService.inspectInventory(..))")
    public Object aroundInspectInventory(ProceedingJoinPoint pjp) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = pjp.proceed();
        long endTime = System.currentTimeMillis();
        System.out.println("Time taken by inspectInventory: " + (endTime - startTime) + "ms");
        return result;
    }
}

