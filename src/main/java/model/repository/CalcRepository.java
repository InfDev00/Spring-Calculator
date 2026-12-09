package model.repository;

import model.dto.CalcDto;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CalcRepository {
    @Select("SELECT * FROM calc ORDER BY id DESC LIMIT #{size} OFFSET #{offset}")
    List<CalcDto> findAll(@Param("offset") int offset, @Param("size") int size);
    @Select("SELECT COUNT(*) FROM calc")
    int count();
    @Select("SELECT * FROM calc WHERE id = #{id}")
    CalcDto findById(int id);
    @Insert("INSERT INTO calc(expression, result) VALUES (#{expression}, #{result})")
    int insert(CalcDto dto);
    @Delete("DELETE FROM calc WHERE id = #{id}")
    int delete(int id);
}
