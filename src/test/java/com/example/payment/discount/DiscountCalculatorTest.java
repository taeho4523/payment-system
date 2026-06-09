package com.example.payment.discount;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.payment.member.Grade;
import com.example.payment.member.Member;
import com.example.payment.order.Order;

public class DiscountCalculatorTest {

	private final DiscountCalculator calculator = new DiscountCalculator(List.of(new VipDiscountPolicy(), new VvipDiscountPolicy()));

	//검증 시나리오 3개
	//1. vip, 10000, 기대최종금액 9000, 계산 10000-1000
	//2. vvip , 50000, 45000, 50000-5000
	//3. normal, 10000 10000 할인없음
	@Test
	@DisplayName("VIP 회원은 1,000원 고정 할인이 적용되어 최종 금액이 원가 - 1,000원이다")
	void vip_최종금액(){
		//given : VIP 회원 10,000원 주문
		Member vip = Member.builder().name("김태호").grade(Grade.VIP).build();
		Order order = Order.builder().productName("키보드").originalPrice(10000L).member(vip).build();

		//when&then : 총 할인 1,000원, 최종 금액 9,000원
		assertThat(calculator.calculateTotalDiscount(order)).isEqualTo(1000L);
		assertThat(calculator.calculateFinalPrice(order)).isEqualTo(9000L);
	}

	@Test
	@DisplayName("VVIP 회원은 10% 할인이 적용되어 최종 금액이 원가의 90%이다")
	void vvip_최종금액(){
		//given : VVIP 회원 50,000원 주문
		Member vvip = Member.builder().name("김태호").grade(Grade.VVIP).build();
		Order order = Order.builder().productName("키보드").originalPrice(50000L).member(vvip).build();

		//when&then : 총 할인 5,000원, 최종 금액 45,000원
		assertThat(calculator.calculateTotalDiscount(order)).isEqualTo(5000L);
		assertThat(calculator.calculateFinalPrice(order)).isEqualTo(45000L);
	}

	@Test
	@DisplayName("NORMAL 회원은 할인이 없다")
	void normal_최종금액(){
		//given : NORMAL 회원의 10,000원 주문
		Member normal=Member.builder().name("김태호").grade(Grade.NORMAL).build();
		Order order = Order.builder().productName("키보드").originalPrice(10000L).member(normal).build();

		//when&then : 할인 없음
		assertThat(calculator.calculateTotalDiscount(order)).isEqualTo(0L);
		assertThat(calculator.calculateFinalPrice(order)).isEqualTo(10000L);
	}

}
