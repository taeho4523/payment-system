package com.example.payment.discount;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.example.payment.member.Grade;
import com.example.payment.member.Member;
import com.example.payment.order.Order;
import com.example.payment.payment.PaymentMethod;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DiscountCalculatorTest {

	private final DiscountCalculator calculator = new DiscountCalculator(
		List.of(new VipDiscountPolicy(), new VvipDiscountPolicy()),  // 등급 정책
		List.of(new PointDiscountPolicy())                           // 결제수단 정책
	);

	@Test
	@DisplayName("VIP 회원이 신용카드로 결제하면 1,000원 고정 할인만 적용된다")
	void vip_신용카드_최종금액() {
		// given: VIP 회원의 10,000원 주문
		Member vip = Member.builder().name("테스터").grade(Grade.VIP).build();
		Order order = Order.builder().productName("키보드").originalPrice(10000L).member(vip).build();

		// when: 신용카드 결제 (결제수단 할인 없음)
		long finalPrice = calculator.calculateFinalPrice(order, PaymentMethod.CREDIT_CARD);

		// then: 등급 할인 1,000원만 적용
		assertThat(calculator.calculateGradeDiscount(order)).isEqualTo(1000L);
		assertThat(finalPrice).isEqualTo(9000L);
	}

	@Test
	@DisplayName("VVIP 회원이 신용카드로 결제하면 10% 할인만 적용된다")
	void vvip_신용카드_최종금액() {
		// given: VVIP 회원의 50,000원 주문
		Member vvip = Member.builder().name("테스터").grade(Grade.VVIP).build();
		Order order = Order.builder().productName("모니터").originalPrice(50000L).member(vvip).build();

		// when: 신용카드 결제
		long finalPrice = calculator.calculateFinalPrice(order, PaymentMethod.CREDIT_CARD);

		// then: 등급 할인 5,000원만 적용
		assertThat(calculator.calculateGradeDiscount(order)).isEqualTo(5000L);
		assertThat(finalPrice).isEqualTo(45000L);
	}

	@Test
	@DisplayName("NORMAL 회원이 신용카드로 결제하면 할인이 없어 원가 그대로다")
	void normal_신용카드_최종금액() {
		// given: NORMAL 회원의 10,000원 주문
		Member normal = Member.builder().name("테스터").grade(Grade.NORMAL).build();
		Order order = Order.builder().productName("마우스").originalPrice(10000L).member(normal).build();

		// when: 신용카드 결제
		long finalPrice = calculator.calculateFinalPrice(order, PaymentMethod.CREDIT_CARD);

		// then: 할인 없음 → 원가 그대로
		assertThat(calculator.calculateGradeDiscount(order)).isEqualTo(0L);
		assertThat(finalPrice).isEqualTo(10000L);
	}

	@Test
	@DisplayName("NORMAL 회원이 포인트로 결제하면 등급 할인은 없고 결제수단 5% 할인만 적용된다")
	void normal_포인트_결제수단할인만() {
		// given: NORMAL 회원의 10,000원 주문
		Member normal = Member.builder().name("테스터").grade(Grade.NORMAL).build();
		Order order = Order.builder().productName("마우스").originalPrice(10000L).member(normal).build();

		// when: 포인트 결제
		long finalPrice = calculator.calculateFinalPrice(order, PaymentMethod.POINT);

		// then: 등급 할인 0 → 10,000의 5% = 500 할인
		assertThat(finalPrice).isEqualTo(9500L);
	}

	@Test
	@DisplayName("VVIP가 포인트로 결제하면 등급 10% 할인 후 추가 5% 중복 할인이 적용된다")
	void vvip_포인트_중복할인() {
		// given: VVIP 회원의 10,000원 주문
		Member vvip = Member.builder().name("테스터").grade(Grade.VVIP).build();
		Order order = Order.builder().productName("노트북").originalPrice(10000L).member(vvip).build();

		// when: 포인트로 결제하면
		long finalPrice = calculator.calculateFinalPrice(order, PaymentMethod.POINT);

		// then: 10,000 → (10% 할인) 9,000 → (5% 추가 할인) 8,550
		assertThat(finalPrice).isEqualTo(8550L);
	}
}