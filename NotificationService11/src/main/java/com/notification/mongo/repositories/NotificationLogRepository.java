package com.notification.mongo.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.notification.mongo.model.NotificationLog;

public interface NotificationLogRepository extends MongoRepository<NotificationLog, String> {
}