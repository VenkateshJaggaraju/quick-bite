package com.quickbite.featureservice.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.featureservice.mapper.FeatureRecordMapper;
import com.quickbite.featureservice.model.FeatureRecord;
import com.quickbite.featureservice.repo.FeatureRecordRepository;
import com.quickbite.featureservice.service.FeatureRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@Transactional
public class FeatureRecordServiceImpl implements FeatureRecordService {
    @Autowired
    private FeatureRecordRepository repository;
    @Autowired
    private FeatureRecordMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(String type, String owner) {
        return repository.findByFeatureTypeAndOwnerIdOrderByCreatedAtDesc(type, owner)
                .stream().map(mapper::toView).toList();
    }

    @Override
    public Map<String, Object> create(String type, String owner, Map<String, Object> data) {
        return mapper.toView(repository.save(mapper.toEntity(type, owner, data)));
    }

    @Override
    public Map<String, Object> update(String type, String id, String owner, Map<String, Object> data) {
        FeatureRecord record = repository.findByIdAndFeatureTypeAndOwnerId(id, type, owner)
                .orElseThrow(() -> new NoSuchElementException("Feature record not found"));
        record.setPayload(mapper.toPayload(data));
        return mapper.toView(repository.save(record));
    }

    @Override
    public void delete(String type, String id, String owner) {
        FeatureRecord record = repository.findByIdAndFeatureTypeAndOwnerId(id, type, owner)
                .orElseThrow(() -> new NoSuchElementException("Feature record not found"));
        repository.delete(record);
    }

}
