package com.example.payment.discount;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.payment.order.Order;
import com.example.payment.payment.PaymentMethod;

@Service
public class DiscountCalculator {

	private final List<GradeDiscountPolicy> gradePolicies;
	private final List<PaymentDiscountPolicy> paymentPolicies;

	public DiscountCalculator(List<GradeDiscountPolicy> policies, List<PaymentDiscountPolicy> paymentPolicies) {
		this.gradePolicies = policies;
		this.paymentPolicies = paymentPolicies;
	}

	//등급 할인 총합
	public long calculateGradeDiscount(Order order){
		long total = 0L;
		for(GradeDiscountPolicy policy : gradePolicies){
			if(policy.isApplicable(order)){
				total += policy.calculateDiscount(order);
			}
		}
		return total;
	}

	//결제수단 할인 총합(현재 금액 기준)
	public long calculatePaymentDiscount(long currentPrice, PaymentMethod method){
		long total = 0L;
		for(PaymentDiscountPolicy policy : paymentPolicies){
			if(policy.isApplicable(method)){
				total+=policy.calculateDiscount(currentPrice, method);
			}
		}
		return total;
	}

	public long calculateFinalPrice(Order order, PaymentMethod method){
		long priceAfterGrade=order.getOriginalPrice() - calculateGradeDiscount(order);
		long paymentDiscount = calculatePaymentDiscount(priceAfterGrade, method);
		return priceAfterGrade - paymentDiscount;
	}

	public DiscountResult calculate(Order order, PaymentMethod method) {
		List<DiscountLine> lines = new ArrayList<>();
		long currentPrice = order.getOriginalPrice();

		// 1단계: 등급 할인 — 적용되는 정책마다 내역을 기록
		for (GradeDiscountPolicy policy : gradePolicies) {
			if (policy.isApplicable(order)) {
				long amount = policy.calculateDiscount(order);
				lines.add(new DiscountLine(DiscountType.GRADE, policy.name(), amount));
				currentPrice -= amount;
			}
		}

		// 2단계: 결제수단 할인 — 현재 금액(등급 할인 후) 기준
		for (PaymentDiscountPolicy policy : paymentPolicies) {
			if (policy.isApplicable(method)) {
				long amount = policy.calculateDiscount(currentPrice, method);
				lines.add(new DiscountLine(DiscountType.PAYMENT, policy.name(), amount));
				currentPrice -= amount;
			}
		}

		return new DiscountResult(currentPrice, lines);
	}
}
