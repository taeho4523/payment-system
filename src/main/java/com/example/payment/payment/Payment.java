package com.example.payment.payment;

import java.time.LocalDateTime;

import com.example.payment.order.Order;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;

	@Column(nullable = false)
	private long finalPrice;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private PaymentMethod paymentMethod;

	@Column(nullable = false)
	private LocalDateTime paidAt;

	@Builder
	private Payment(Order order, long finalPrice, PaymentMethod paymentMethod, LocalDateTime paidAt) {
		if(finalPrice<0){
			throw new IllegalArgumentException("최종 결제 금액은 0 이상이어야 합니다.");
		}
		this.order = order;
		this.finalPrice = finalPrice;
		this.paymentMethod = paymentMethod;
		this.paidAt = paidAt;
	}
}
