package com.example.payment.order;

import com.example.payment.member.Grade;
import com.example.payment.member.Member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "orders")
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String productName;

	@Column(nullable = false)
	private long originalPrice;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@Builder
	public Order(String productName, long originalPrice, Member member) {
		if(originalPrice<0){
			throw new IllegalArgumentException("주문 원가는 0 이상이어야 합니다.");
		}
		this.productName = productName;
		this.originalPrice = originalPrice;
		this.member = member;
	}

	public Grade memberGrade(){
		return member.getGrade();
	}
}
