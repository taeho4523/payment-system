package com.example.payment.payment;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.payment.discount.DiscountCalculator;
import com.example.payment.discount.DiscountHistory;
import com.example.payment.discount.DiscountLine;
import com.example.payment.discount.DiscountResult;
import com.example.payment.order.Order;
import com.example.payment.order.OrderRepository;

@Service
@Transactional
public class PaymentService {

	private final OrderRepository orderRepository;
	private final PaymentRepository paymentRepository;
	private final DiscountCalculator discountCalculator;

	PaymentService(OrderRepository orderRepository, PaymentRepository paymentRepository, DiscountCalculator discountCalculator) {
		this.orderRepository = orderRepository;
		this.paymentRepository = paymentRepository;
		this.discountCalculator = discountCalculator;
	}

	public Payment pay(Long orderId, PaymentMethod paymentMethod){
		Order order = orderRepository.findById(orderId)
			.orElseThrow(()->new IllegalArgumentException("주문을 찾을 수 없습니다. orderId=" + orderId));
		DiscountResult result = discountCalculator.calculate(order, paymentMethod);

		Payment payment = Payment.builder()
			.order(order)
			.finalPrice(result.finalPrice())
			.paymentMethod(paymentMethod)
			.paidAt(LocalDateTime.now())
			.build();

		for(DiscountLine line : result.lines()){
			DiscountHistory history = DiscountHistory.builder()
				.discountType(line.discountType())
				.policyName(line.policyName())
				.discountAmount(line.discountAmount())
				.payment(payment)
				.build();
			payment.addDiscountHistory(history);
		}
		return paymentRepository.save(payment);
	}
}
