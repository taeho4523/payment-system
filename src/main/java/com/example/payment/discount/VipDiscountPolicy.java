package com.example.payment.discount;

import com.example.payment.member.Grade;
import com.example.payment.order.Order;
import org.springframework.stereotype.Component;

@Component
public class VipDiscountPolicy implements GradeDiscountPolicy {

	private static final long DISCOUNT_AMOUNT = 1000L;

	@Override
	public boolean isApplicable(Order order){
		return order.memberGrade()== Grade.VIP;
	}

	@Override
	public long calculateDiscount(Order order){
		if(!isApplicable(order)){
			return 0L;
		}
		return Math.min(DISCOUNT_AMOUNT, order.getOriginalPrice());
	}

	@Override
	public String name(){
		return "VIP 고정할인";
	}
}
