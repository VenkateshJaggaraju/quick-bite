package com.quickchaat.notification.model;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("notifications")
@CompoundIndex(def = "{'userId': 1, 'createdAt': -1}")
@Getter
@Setter
@NoArgsConstructor
public class Notification {
    @Id
    private String id;
    private Long userId;
    private String type;
    private String title;
    private String body;
    private boolean read;
    private Instant createdAt = Instant.now();
}
