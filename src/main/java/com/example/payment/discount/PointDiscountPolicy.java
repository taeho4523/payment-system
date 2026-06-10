package com.example.payment.discount;

import org.springframework.stereotype.Component;

import com.example.payment.payment.PaymentMethod;

@Component
public class PointDiscountPolicy implements PaymentDiscountPolicy{

	private static final double DISCOUNT_RATE = 0.05;

	@Override
	public boolean isApplicable(PaymentMethod method) {
		return method==PaymentMethod.POINT;
	}

	@Override
	public long calculateDiscount(long currentPrice, PaymentMethod method) {
		if(!isApplicable(method)) {
			return 0L;
		}
		return (long)Math.floor(currentPrice*DISCOUNT_RATE);
	}

	@Override
	public String name() {
		return "포인트 결제 5% 할인";
	}
}
