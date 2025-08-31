package com.yersultan.ecommerce.kafka;

import com.yersultan.ecommerce.customer.CustomerResponse;
import com.yersultan.ecommerce.order.PaymentMethod;
import com.yersultan.ecommerce.product.PurchaseResponse;

import java.math.BigDecimal;
import java.util.List;

public record OrderConfirmation(
        String orderReference,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        CustomerResponse customer,
        List<PurchaseResponse> products
) {
}
