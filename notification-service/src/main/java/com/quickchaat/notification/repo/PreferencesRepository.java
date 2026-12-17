package com.quickchaat.notification.repo;

import com.quickchaat.notification.model.Preferences;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PreferencesRepository extends MongoRepository<Preferences, Long> {}
