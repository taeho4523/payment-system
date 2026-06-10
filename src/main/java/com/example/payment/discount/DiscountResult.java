package com.example.payment.discount;

import java.util.List;

//할인 계산의 전체 결과
public record DiscountResult(long finalPrice, List<DiscountLine> lines){}
