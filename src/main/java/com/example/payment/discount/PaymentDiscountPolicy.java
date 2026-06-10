package com.example.payment.discount;

import com.example.payment.payment.PaymentMethod;

/*
* 결제 수단 기반 할인 정책
* 등급 할인과 다르게 이미 등급 할인이 적용된 현재 금액을 기준으로 추가 할인을 계산.
* */
public interface PaymentDiscountPolicy {

	//결제 수단에 적용 가능한지 판단
	boolean isApplicable(PaymentMethod method);

	//현재 금액(등급 할인 적용 후)을 기준으로 추가 할인 금액을 계산
	long calculateDiscount(long currentPrice, PaymentMethod method);

	String name();
}
