package com.quickchaat.featureservice.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickchaat.featureservice.mapper.FeatureRecordMapper;
import com.quickchaat.featureservice.model.FeatureRecord;
import com.quickchaat.featureservice.repo.FeatureRecordRepository;
import com.quickchaat.featureservice.service.FeatureRecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@Transactional
public class FeatureRecordServiceImpl implements FeatureRecordService {
    @Autowired
    private FeatureRecordRepository featureRecordRepository;
    @Autowired
    private FeatureRecordMapper featureRecordMapper;

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> list(String type, String owner) {
        return featureRecordRepository.findByFeatureTypeAndOwnerIdOrderByCreatedAtDesc(type, owner)
                .stream().map(featureRecordMapper::toView).toList();
    }

    @Override
    public Map<String, Object> create(String type, String owner, Map<String, Object> data) {
        return featureRecordMapper.toView(featureRecordRepository.save(featureRecordMapper.toEntity(type, owner, data)));
    }

    @Override
    public Map<String, Object> update(String type, String id, String owner, Map<String, Object> data) {
        FeatureRecord record = featureRecordRepository.findByIdAndFeatureTypeAndOwnerId(id, type, owner)
                .orElseThrow(() -> new NoSuchElementException("Feature record not found"));
        record.setPayload(featureRecordMapper.toPayload(data));
        return featureRecordMapper.toView(featureRecordRepository.save(record));
    }

    @Override
    public void delete(String type, String id, String owner) {
        FeatureRecord record = featureRecordRepository.findByIdAndFeatureTypeAndOwnerId(id, type, owner)
                .orElseThrow(() -> new NoSuchElementException("Feature record not found"));
        featureRecordRepository.delete(record);
    }

}
