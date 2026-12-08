package service;

import model.dto.CalcDto;

import java.util.List;

public interface CalcService {
    List<CalcDto> findAll();
    CalcDto find(int id);
    void add(CalcDto dto);
    void delete(int id);
}
