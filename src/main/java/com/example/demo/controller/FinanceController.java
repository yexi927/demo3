package com.example.demo.controller;

import com.example.demo.common.result.Result;
import com.example.demo.service.IndicatorCalculateService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    @Autowired
    private IndicatorCalculateService indicatorService;

    /**
     * 计算指定期间的财务指标
     */
    @GetMapping("/analyze/{period}")
    public Result<String> analyzeFinance(@PathVariable String period) {
        indicatorService.calculateAllIndicators(period);
        return Result.success(period + "财务指标计算完成，可访问/api/finance/indicators查看数据，/api/finance/export/" + period + "导出报告");
    }

    /**
     * 获取所有财务指标数据
     */
    @GetMapping("/indicators")
    public Result<List<Map<String, Object>>> getIndicators() {
        return Result.success(indicatorService.getAllIndicators());
    }

    /**
     * 导出指定期间的Excel报告
     */
    @GetMapping("/export/{period}")
    public void exportExcel(@PathVariable String period, HttpServletResponse response) throws IOException {
        String sql = "SELECT * FROM financial_indicators WHERE `period` = ?";
        List<Map<String, Object>> reportData = indicatorService.jdbcTemplate.queryForList(sql, period);

        // 修正响应类型，解决拼写警告
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String fileName = URLEncoder.encode(period + "财务分析报告", StandardCharsets.UTF_8) + ".xlsx";
        response.setHeader("Content-disposition", "attachment;filename*=UTF-8''" + fileName);

        List<List<String>> head = new ArrayList<>();
        if (!reportData.isEmpty()) {
            for (String column : reportData.get(0).keySet()) {
                head.add(List.of(column));
            }
        }
        List<List<Object>> data = new ArrayList<>();
        for (Map<String, Object> row : reportData) {
            data.add(new ArrayList<>(row.values()));
        }

        com.alibaba.excel.EasyExcel.write(response.getOutputStream())
                .head(head)
                .sheet(period + "指标分析")
                .doWrite(data);
    }
}