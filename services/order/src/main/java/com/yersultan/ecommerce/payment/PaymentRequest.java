package com.yersultan.ecommerce.payment;

import com.yersultan.ecommerce.customer.CustomerResponse;
import com.yersultan.ecommerce.order.PaymentMethod;

import java.math.BigDecimal;

public record PaymentRequest(
        BigDecimal amount,
        PaymentMethod paymentMethod,
        Integer orderId,
        String orderReference,
        CustomerResponse customer
) {
}
