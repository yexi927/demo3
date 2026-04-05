package com.example.demo.mapper;

import com.example.demo.entity.FinanceRecord;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FinanceRecordMapper {

    @Select("SELECT * FROM finance_record")
    List<FinanceRecord> list();

    @Select("SELECT * FROM finance_record WHERE id=#{id}")
    FinanceRecord getById(Long id);

    @Insert("INSERT INTO finance_record(period,income,expend,profit) VALUES(#{period},#{income},#{expend},#{profit})")
    int insert(FinanceRecord record);

    @Update("UPDATE finance_record SET period=#{period},income=#{income},expend=#{expend},profit=#{profit} WHERE id=#{id}")
    int update(FinanceRecord record);

    @Delete("DELETE FROM finance_record WHERE id=#{id}")
    int delete(Long id);
}