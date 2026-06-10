package com.example.payment.discount;

import com.example.payment.member.Grade;
import com.example.payment.order.Order;
import org.springframework.stereotype.Component;

@Component
public class VvipDiscountPolicy implements GradeDiscountPolicy {

	private static final double DISCOUNT_RATE=0.10;
	@Override
	public boolean isApplicable(Order order) {
		return order.memberGrade() == Grade.VVIP;
	}

	@Override
	public long calculateDiscount(Order order) {
		if(!isApplicable(order)){
			return 0L;
		}
		return (long)Math.floor(order.getOriginalPrice()*DISCOUNT_RATE);
	}

	@Override
	public String name() {
		return "VVIP 10% 할인";
	}
}
