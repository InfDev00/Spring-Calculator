package model.repository;

import model.dto.CalcDto;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CalcRepository {
    @Select("SELECT * FROM calc")
    List<CalcDto> findAll();
    @Select("SELECT * FROM calc WHERE id = #{id}")
    CalcDto findById(int id);
    @Insert("INSERT INTO calc(expression) VALUES (#{expression})")
    int insert(CalcDto dto);
    @Delete("DELETE FROM calc WHERE id = #{id}")
    int delete(int id);
}
