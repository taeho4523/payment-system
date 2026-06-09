package com.example.payment.discount;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.payment.order.Order;

@Service
public class DiscountCalculator {

	private final List<DiscountPolicy> policies;

	public DiscountCalculator(List<DiscountPolicy> policies){
		this.policies = policies;
	}

	public long calculateTotalDiscount(Order order){
		long total = 0L;
		for(DiscountPolicy policy : policies){
			if(policy.isApplicable(order)){
				total += policy.calculateDiscount(order);
			}
		}
		return total;
	}

	public long calculateFinalPrice(Order order){
		long discount = calculateTotalDiscount(order);
		return order.getOriginalPrice()-discount;
	}
}
