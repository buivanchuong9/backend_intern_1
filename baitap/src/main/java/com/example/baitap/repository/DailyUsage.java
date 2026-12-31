package com.example.baitap.repository;

import java.math.BigDecimal;

public record DailyUsage(BigDecimal totalAmount, long count)
{ }
