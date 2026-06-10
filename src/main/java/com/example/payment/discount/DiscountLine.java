package com.example.payment.discount;

//할인 계산 결과 운반용 객체
//어떤 유형의, 어떤 정책이, 얼마를 할인했는지 담는다
public record DiscountLine(DiscountType discountType, String policyName, long discountAmount){

}
