package com.example.payment.discount;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.payment.member.Grade;
import com.example.payment.member.Member;
import com.example.payment.order.Order;

public class VvipDiscountPolicyTest {

	private final VvipDiscountPolicy policy = new VvipDiscountPolicy();

	@Test
	@DisplayName("VVIP 회원의 주문에는 10% 할인이 적용된다.")
	void vvip_회원은_10퍼_할인(){
		//given : VVIP 회원의 100,000원짜리 주문
		Member vvip = Member.builder().name("김태호").grade(Grade.VVIP).build();
		Order order = Order.builder().productName("키보드").originalPrice(100000L).member(vvip).build();

		//when : 할인 금액을 계산하면
		long discount = policy.calculateDiscount(order);

		//then : 10,000원이 할인된다
		assertThat(discount).isEqualTo(10000L);
	}

	@Test
	@DisplayName("VVIP가 아닌 회원에게는 VVIP 정책이 적용되지 않는다")
	void 비vvip_회원은_적용_안됨(){
		//given : VIP 회원의 주문
		Member vip = Member.builder().name("김태호").grade(Grade.VIP).build();
		Order order = Order.builder().productName("마우스").originalPrice(100000L).member(vip).build();

		//when&then : isApplicable false, 할인액은 0
		assertThat(policy.isApplicable(order)).isFalse();
		assertThat(policy.calculateDiscount(order)).isEqualTo(0L);
	}

	@Test
	@DisplayName("소수점 내림이 잘 적용된다")
	void 소수점_내림_적용_확인(){
		//given : 9999원 상품 주문
		Member vvip=Member.builder().name("김태호").grade(Grade.VVIP).build();
		Order order = Order.builder().productName("스피커").originalPrice(9999L).member(vvip).build();

		//when : 할인 금액을 계산하면
		long discount = policy.calculateDiscount(order);

		//then : 999원이 할인된다
		assertThat(discount).isEqualTo(999L);
	}
}
