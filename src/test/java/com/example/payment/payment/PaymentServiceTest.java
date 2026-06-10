package com.example.payment.payment;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.payment.discount.DiscountHistory;
import com.example.payment.discount.DiscountType;
import com.example.payment.member.Grade;
import com.example.payment.member.Member;
import com.example.payment.member.MemberRepository;
import com.example.payment.order.Order;
import com.example.payment.order.OrderRepository;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class PaymentServiceTest {

	@Autowired
	private PaymentService paymentService;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private PaymentRepository paymentRepository;

	@Test
	@DisplayName("VVIP가 포인트로 결제하면 등급 할인과 결제수단 할인 이력이 모두 저장된다")
	void 결제시_할인이력_저장() {
		// given: VVIP 회원의 10,000원 주문
		Member vvip = memberRepository.save(
			Member.builder().name("테스터").grade(Grade.VVIP).build());
		Order order = orderRepository.save(
			Order.builder().productName("노트북").originalPrice(10_000L).member(vvip).build());

		// when: 포인트로 결제
		Payment payment = paymentService.pay(order.getId(), PaymentMethod.POINT);

		// then: 최종 금액 8,550원, 할인 이력 2건(등급 + 결제수단)
		assertThat(payment.getFinalPrice()).isEqualTo(8_550L);
		assertThat(payment.getDiscountHistories()).hasSize(2);
	}

	@Test
	@DisplayName("결제 후 DB에서 다시 조회해도 할인 이력이 값으로 보존된다")
	void 정책과_무관하게_이력_보존() {
		// given: VVIP 회원의 10,000원 주문, 포인트 결제
		Member vvip = memberRepository.save(
			Member.builder().name("테스터").grade(Grade.VVIP).build());
		Order order = orderRepository.save(
			Order.builder().productName("노트북").originalPrice(10_000L).member(vvip).build());
		Payment saved = paymentService.pay(order.getId(), PaymentMethod.POINT);

		// when: DB에서 결제를 다시 조회 (정책 객체와 무관하게 저장된 값을 읽음)
		Payment found = paymentRepository.findById(saved.getId()).orElseThrow();
		List<DiscountHistory> histories = found.getDiscountHistories();

		// then: 이력은 정책명·할인액을 "값"으로 보존하고 있다
		assertThat(histories).hasSize(2);

		// 등급 할인 이력
		DiscountHistory gradeHistory = histories.stream()
			.filter(h -> h.getDiscountType() == DiscountType.GRADE)
			.findFirst().orElseThrow();
		assertThat(gradeHistory.getPolicyName()).isEqualTo("VVIP 10% 할인");
		assertThat(gradeHistory.getDiscountAmount()).isEqualTo(1_000L);

		// 결제수단 할인 이력
		DiscountHistory paymentHistory = histories.stream()
			.filter(h -> h.getDiscountType() == DiscountType.PAYMENT)
			.findFirst().orElseThrow();
		assertThat(paymentHistory.getPolicyName()).isEqualTo("포인트 결제 5% 할인");
		assertThat(paymentHistory.getDiscountAmount()).isEqualTo(450L);
	}
}