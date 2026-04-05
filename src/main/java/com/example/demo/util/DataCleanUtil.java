package com.example.demo.util;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 财务数据治理工具类：缺失值、异常值处理
 */
@Component
public class DataCleanUtil {

    /**
     * 缺失值填充：用0填充空值
     */
    public List<Map<String, Object>> fillMissingValue(List<Map<String, Object>> dataList) {
        for (Map<String, Object> data : dataList) {
            data.forEach((key, value) -> {
                if (value == null || value.toString().isEmpty()) {
                    data.put(key, BigDecimal.ZERO);
                }
            });
        }
        return dataList;
    }

    /**
     * 异常值检测：营收/成本为负则标记为异常
     */
    public boolean checkAbnormalValue(BigDecimal revenue, BigDecimal cost) {
        return revenue.compareTo(BigDecimal.ZERO) < 0 || cost.compareTo(BigDecimal.ZERO) < 0;
    }
}