package com.example.payment.discount;

import com.example.payment.order.Order;

/*
* 할인 정책은 수시로 추가/변경 가능
* 각 할인 규칙을 이 인터페이스의 구현체로 분리하여 새 정책은 구현체를 추가만 하면되고 기존 코드는 수정X
* ->> 개방 폐쇄 원칙 고려
*  */
//등급 기반 할인 정책
public interface GradeDiscountPolicy {

	// 정책이 해당 주문에 적용 가능한지 판단
	boolean isApplicable(Order order);

	// 주문에 대한 할인 금액 계산
	long calculateDiscount(Order order);

	String name();
}
