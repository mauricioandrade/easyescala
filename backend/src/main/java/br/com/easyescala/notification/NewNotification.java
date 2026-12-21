package br.com.easyescala.notification;

import java.util.UUID;

public record NewNotification(UUID companyId, UUID userId, String type, String title, String body) {
}
