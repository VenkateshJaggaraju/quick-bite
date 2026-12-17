package com.quickchaat.notification.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("notification_preferences")
@Getter
@Setter
@NoArgsConstructor
public class Preferences {
    @Id
    private Long userId;
    private boolean email = true;
    private boolean sms = false;
    private boolean push = true;

    public Preferences(Long userId) {
        this.userId = userId;
    }
}
