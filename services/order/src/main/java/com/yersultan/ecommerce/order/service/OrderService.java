package com.yersultan.ecommerce.order.service;


import com.yersultan.ecommerce.customer.CustomerClient;
import com.yersultan.ecommerce.exception.BusinessException;
import com.yersultan.ecommerce.kafka.OrderConfirmation;
import com.yersultan.ecommerce.kafka.OrderProducer;
import com.yersultan.ecommerce.order.OrderRequest;
import com.yersultan.ecommerce.order.OrderResponse;
import com.yersultan.ecommerce.order.mapper.OrderMapper;
import com.yersultan.ecommerce.order.repository.OrderRepository;
import com.yersultan.ecommerce.orderLine.OrderLineRequest;
import com.yersultan.ecommerce.orderLine.OrderLineService;
import com.yersultan.ecommerce.payment.PaymentClient;
import com.yersultan.ecommerce.payment.PaymentRequest;
import com.yersultan.ecommerce.product.ProductClient;
import com.yersultan.ecommerce.product.PurchaseRequest;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class OrderService {

    private final OrderRepository repository;
    private final OrderMapper mapper;
    private final CustomerClient customerClient;
    private final PaymentClient paymentClient;
    private final ProductClient productClient;
    private final OrderLineService orderLineService;
    private final OrderProducer orderProducer;



    public Integer createOrder(OrderRequest request) {
        var customer = this.customerClient.findCustomerById(request.customerId())
                .orElseThrow(() -> new BusinessException("Cannot create order:: No Customer exists with the provided ID"));
        var purchasedProducts = productClient.purchaseProducts(request.products());

        var order = this.repository.save(mapper.toOrder(request));

        for (PurchaseRequest purchaseRequest: request.products()) {
            orderLineService.saveOrderLine(
                    new OrderLineRequest(
                            null,
                            order.getId(),
                            purchaseRequest.productId(),
                            purchaseRequest.quantity()
                    )
            );
        }
        var paymentRequest = new PaymentRequest(
                request.amount(),
                request.paymentMethod(),
                order.getId(),
                order.getReference(),
                customer
        );

        paymentClient.requestOrderPayment(paymentRequest);


        orderProducer.sendOrderConfirmation(
                new OrderConfirmation(
                        request.reference(),
                        request.amount(),
                        request.paymentMethod(),
                        customer,
                        purchasedProducts
                )
        );
        return order.getId();
    }

    public List<OrderResponse> findAllOrders() {
        return this.repository.findAll()
                .stream()
                .map(this.mapper::fromOrder)
                .collect(Collectors.toList());
    }

    public OrderResponse findById(Integer id) {
        return this.repository.findById(id)
                .map(this.mapper::fromOrder)
                .orElseThrow(() -> new EntityNotFoundException(String.format("No Order not found with the provided ID: %d", id)));
    }

}
