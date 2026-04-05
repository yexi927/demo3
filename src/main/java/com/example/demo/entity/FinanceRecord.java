package com.example.demo.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class FinanceRecord {
    private Long id;
    private String period;
    private BigDecimal income;
    private BigDecimal expend;
    private BigDecimal profit;
    private LocalDateTime createTime;
}