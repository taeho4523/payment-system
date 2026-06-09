package com.example.payment.discount;


import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.payment.member.Grade;
import com.example.payment.member.Member;
import com.example.payment.order.Order;

public class VipDiscountPolicyTest {

	private final VipDiscountPolicy policy = new VipDiscountPolicy();

	@Test
	@DisplayName("VIP 회원의 주문에는 1,000원 고정 할인이 적용된다.")
	void vip_회원은_1000원_할인(){
		//given : 10,000원 주문
		Member vip = Member.builder().name("김태호").grade(Grade.VIP).build();
		Order order = Order.builder().productName("키보드").originalPrice(10000L).member(vip).build();

		//when : 할인 금액을 계산하면
		long discount = policy.calculateDiscount(order);

		//then : 1,000원 할인됨
		assertThat(discount).isEqualTo(1000L);
	}

	@Test
	@DisplayName("VIP가 아닌 회원들에게는 VIP 정책이 적용되지 않는다.")
	void 비vip_회원은_적용_안됨(){
		//given : NORMAL 회원의 주문
		Member normal = Member.builder().name("김태호").grade(Grade.NORMAL).build();
		Order order = Order.builder().productName("마우스").originalPrice(10000L).member(normal).build();

		//when&then : isApplicable은 false, 할인액은 0
		assertThat(policy.isApplicable(order)).isFalse();
		assertThat(policy.calculateDiscount(order)).isEqualTo(0L);
	}

	@Test
	@DisplayName("원가가 할인액보다 작으면 원가까지만 할인된다")
	void 원가가_할인액보다_작으면_원가까지만(){
		//given : 원가 500원짜리 주문
		Member vip = Member.builder().name("김태호").grade(Grade.VIP).build();
		Order order = Order.builder().productName("스피커").originalPrice(500L).member(vip).build();

		//when : 할인 금액을 계산하면
		long discount = policy.calculateDiscount(order);

		//then : 1,000원이 아니라 500원만 할인된다
		assertThat(discount).isEqualTo(500L);
	}
}
