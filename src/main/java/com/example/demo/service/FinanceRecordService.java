package com.example.demo.service;

import com.example.demo.entity.FinanceRecord;
import com.example.demo.mapper.FinanceRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FinanceRecordService {
    private final FinanceRecordMapper mapper;

    public List<FinanceRecord> list() {
        return mapper.list();
    }

    public FinanceRecord getById(Long id) {
        return mapper.getById(id);
    }

    public boolean add(FinanceRecord record) {
        return mapper.insert(record) > 0;
    }

    public boolean update(FinanceRecord record) {
        return mapper.update(record) > 0;
    }

    public boolean delete(Long id) {
        return mapper.delete(id) > 0;
    }
}
