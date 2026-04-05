package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
public class IndicatorCalculateService {

    @Autowired
    public JdbcTemplate jdbcTemplate;

    public void calculateAllIndicators(String period) {
        String profitSql = "SELECT `营业收入`, `营业成本`, `净利润` FROM profit_statement WHERE `期间` = ?";
        List<Map<String, Object>> profitList = jdbcTemplate.queryForList(profitSql, period);
        if (profitList.isEmpty()) {
            throw new RuntimeException("利润表中未找到期间：" + period + "的数据");
        }
        Map<String, Object> profitData = profitList.get(0);
        BigDecimal revenue = getBigDecimalValue(profitData.get("营业收入"));
        BigDecimal cost = getBigDecimalValue(profitData.get("营业成本"));
        BigDecimal netProfit = getBigDecimalValue(profitData.get("净利润"));

        String balanceSql = "SELECT `总资产`, `总负债` FROM balance_sheet WHERE `期间` = ?";
        List<Map<String, Object>> balanceList = jdbcTemplate.queryForList(balanceSql, period);
        if (balanceList.isEmpty()) {
            throw new RuntimeException("资产负债表中未找到期间：" + period + "的数据");
        }
        Map<String, Object> balanceData = balanceList.get(0);
        BigDecimal totalAssets = getBigDecimalValue(balanceData.get("总资产"));
        BigDecimal totalLiabilities = getBigDecimalValue(balanceData.get("总负债"));

        BigDecimal grossMargin = calculateGrossMargin(revenue, cost);
        BigDecimal netMargin = calculateNetMargin(revenue, netProfit);
        BigDecimal debtRatio = calculateDebtRatio(totalAssets, totalLiabilities);
        BigDecimal growthRate = calculateRevenueGrowth(period);

        String profitLevel = grossMargin.compareTo(new BigDecimal("20")) >= 0 ? "优" : "弱";
        String debtLevel = debtRatio.compareTo(new BigDecimal("60")) <= 0 ? "优" : "弱";

        String insertSql = "INSERT INTO financial_indicators(`period`, `毛利率`, `净利率`, `资产负债率`, `营收增长率`, `盈利能力评级`, `偿债能力评级`) VALUES (?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE `毛利率`=VALUES(`毛利率`), `净利率`=VALUES(`净利率`), `资产负债率`=VALUES(`资产负债率`), `营收增长率`=VALUES(`营收增长率`), `盈利能力评级`=VALUES(`盈利能力评级`), `偿债能力评级`=VALUES(`偿债能力评级`)";
        jdbcTemplate.update(insertSql, period, grossMargin, netMargin, debtRatio, growthRate, profitLevel, debtLevel);
    }

    private BigDecimal getBigDecimalValue(Object obj) {
        if (obj == null) return BigDecimal.ZERO;
        if (obj instanceof BigDecimal) return (BigDecimal) obj;
        if (obj instanceof String) return new BigDecimal((String) obj);
        if (obj instanceof Number) return BigDecimal.valueOf(((Number) obj).doubleValue());
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateGrossMargin(BigDecimal revenue, BigDecimal cost) {
        return revenue.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :
                revenue.subtract(cost).divide(revenue, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }

    private BigDecimal calculateNetMargin(BigDecimal revenue, BigDecimal netProfit) {
        return revenue.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :
                netProfit.divide(revenue, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }

    private BigDecimal calculateDebtRatio(BigDecimal totalAssets, BigDecimal totalLiabilities) {
        return totalAssets.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :
                totalLiabilities.divide(totalAssets, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }

    private BigDecimal calculateRevenueGrowth(String period) {
        List<BigDecimal> revenueList = jdbcTemplate.queryForList(
                "SELECT `营业收入` FROM profit_statement ORDER BY `期间`", BigDecimal.class);
        if (revenueList.size() < 2) return BigDecimal.ZERO;

        List<String> periodList = jdbcTemplate.queryForList(
                "SELECT `期间` FROM profit_statement ORDER BY `期间`", String.class);
        int currentIndex = -1;
        for (int i = 0; i < periodList.size(); i++) {
            if (periodList.get(i).equals(period)) {
                currentIndex = i;
                break;
            }
        }
        if (currentIndex <= 0) return BigDecimal.ZERO;

        BigDecimal current = revenueList.get(currentIndex);
        BigDecimal previous = revenueList.get(currentIndex - 1);
        return previous.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO :
                current.subtract(previous).divide(previous, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
    }

    // ====================== 【核心修复：去重+去空】======================
    public List<Map<String, Object>> getAllIndicators() {
        // 用DISTINCT去重，同时确保每个期间只返回1条数据
        String sql = "SELECT DISTINCT p.`期间` as period, p.`营业收入`, p.`营业成本`, p.`净利润`, " +
                "b.`总资产`, b.`总负债`, f.`毛利率`, f.`净利率`, f.`资产负债率`, f.`营收增长率`, " +
                "f.`盈利能力评级`, f.`偿债能力评级` " +
                "FROM profit_statement p " +
                "LEFT JOIN balance_sheet b ON p.`期间` = b.`期间` " +
                "LEFT JOIN financial_indicators f ON p.`期间` = f.`period` " +
                "ORDER BY p.`期间`";
        return jdbcTemplate.queryForList(sql);
    }
}