package service;

import model.dto.CalcDto;
import model.repository.CalcRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CalcServiceImpl implements CalcService {
    private final CalcRepository repository;

    @Autowired
    public CalcServiceImpl(CalcRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<CalcDto> findAll(int page, int size) {
        int offset = (page - 1) * size;
        return repository.findAll(offset, size);
    }

    @Override
    public int count() {
        return repository.count();
    }

    @Override
    public CalcDto find(int id) {
        return repository.findById(id);
    }

    @Override
    public void add(String expression) {
        repository.insert(new CalcDto(expression, Calculator.evaluate(expression)));
    }

    @Override
    public void delete(int id) {
        repository.delete(id);
    }
}
