package com.drinkmart.service;

import com.drinkmart.dto.pos.PosItemRequest;
import com.drinkmart.dto.pos.PosSaleRequest;
import com.drinkmart.dto.pos.PosSaleResponse;
import com.drinkmart.entity.*;
import com.drinkmart.exception.ResourceNotFoundException;
import com.drinkmart.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Service managing offline POS checkouts and generating transactions.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PosService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final StockService stockService;

    @Transactional
    public PosSaleResponse createPosSale(PosSaleRequest request) {
        log.info("Processing POS checkout. Method: {}", request.getPaymentMethod());

        // 1. Generate unique POS order number
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int randVal = new Random().nextInt(10000);
        String orderNumber = "POS-" + dateStr + "-" + String.format("%04d", randVal);

        // 2. Build the Order
        Order order = Order.builder()
                .orderNumber(orderNumber)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.COMPLETED)
                .customerName(request.getCustomerName() != null && !request.getCustomerName().trim().isEmpty() 
                        ? request.getCustomerName().trim() 
                        : "Guest Customer")
                .notes(request.getNotes())
                .totalAmount(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .finalAmount(BigDecimal.ZERO)
                .build();

        List<OrderItem> items = new ArrayList<>();
        BigDecimal totalOrderSum = BigDecimal.ZERO;
        BigDecimal totalDiscountSum = BigDecimal.ZERO;

        // 3. Loop items, deduct stock, and calculate price totals
        for (PosItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", "id", itemReq.getProductId()));

            int qty = itemReq.getQuantity();

            // Deduct stock levels (raises validation error and logs stock change internally)
            stockService.deductStockForSale(product.getId(), qty, orderNumber);

            BigDecimal unitPrice = product.getPrice();
            BigDecimal costPrice = product.getCostPrice() != null ? product.getCostPrice() : unitPrice.multiply(BigDecimal.valueOf(0.6));
            BigDecimal originalLineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));

            BigDecimal discountPercentage = product.getDiscountPercentage() != null ? product.getDiscountPercentage() : BigDecimal.ZERO;
            BigDecimal lineDiscount = BigDecimal.ZERO;
            if (discountPercentage.compareTo(BigDecimal.ZERO) > 0) {
                lineDiscount = originalLineTotal.multiply(discountPercentage)
                        .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP);
            }

            BigDecimal lineFinalTotal = originalLineTotal.subtract(lineDiscount);

            totalOrderSum = totalOrderSum.add(originalLineTotal);
            totalDiscountSum = totalDiscountSum.add(lineDiscount);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getProductName())
                    .quantity(qty)
                    .unitPrice(unitPrice)
                    .costPrice(costPrice)
                    .discountPercentage(discountPercentage)
                    .totalPrice(lineFinalTotal)
                    .build();

            items.add(orderItem);
        }

        order.setTotalAmount(totalOrderSum);
        order.setDiscountAmount(totalDiscountSum);
        order.setFinalAmount(totalOrderSum.subtract(totalDiscountSum));
        order.setItems(items);

        // Save order structure
        final Order savedOrder = orderRepository.save(order);

        // 4. Create Payment
        Payment payment = Payment.builder()
                .order(savedOrder)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.COMPLETED)
                .amount(savedOrder.getFinalAmount())
                .transactionId("POS-TXN-" + dateStr + "-" + String.format("%04d", randVal))
                .paidAt(LocalDateTime.now())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        savedOrder.setPayment(savedPayment);
        orderRepository.save(savedOrder);

        log.info("POS checkout successful. Order: {}, Final Amount: {}", orderNumber, savedOrder.getFinalAmount());

        // 5. Build DTO Response
        List<PosSaleResponse.ItemResponse> itemResponses = savedOrder.getItems().stream()
                .map(item -> PosSaleResponse.ItemResponse.builder()
                        .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .discountPercentage(item.getDiscountPercentage())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return PosSaleResponse.builder()
                .orderId(savedOrder.getId())
                .orderNumber(savedOrder.getOrderNumber())
                .customerName(savedOrder.getCustomerName())
                .orderDate(savedOrder.getOrderDate())
                .totalAmount(savedOrder.getTotalAmount())
                .discountAmount(savedOrder.getDiscountAmount())
                .finalAmount(savedOrder.getFinalAmount())
                .paymentMethod(savedPayment.getPaymentMethod().name())
                .paymentStatus(savedPayment.getPaymentStatus().name())
                .transactionId(savedPayment.getTransactionId())
                .items(itemResponses)
                .build();
    }
}
