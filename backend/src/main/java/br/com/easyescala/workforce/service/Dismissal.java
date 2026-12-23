package br.com.easyescala.workforce.service;

import java.time.LocalDate;

public record Dismissal(LocalDate dismissalDate, long expectedVersion) {
}
