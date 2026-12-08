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
    public List<CalcDto> findAll() {
        return repository.findAll();
    }

    @Override
    public CalcDto find(int id) {
        return repository.findById(id);
    }

    @Override
    public void add(CalcDto dto) {
        repository.insert(dto);
    }

    @Override
    public void delete(int id) {
        repository.delete(id);
    }
}
