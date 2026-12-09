package service;

import model.dto.CalcDto;

import java.util.List;

public interface CalcService {
    List<CalcDto> findAll(int page, int size);
    int count();
    CalcDto find(int id);
    void add(String expression);
    void delete(int id);
}
