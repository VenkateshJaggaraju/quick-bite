package com.quickbite.notification.repo;

import com.quickbite.notification.model.Preferences;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PreferencesRepository extends MongoRepository<Preferences, Long> {}
