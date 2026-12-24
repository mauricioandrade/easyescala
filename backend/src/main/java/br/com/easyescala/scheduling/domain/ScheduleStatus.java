package br.com.easyescala.scheduling.domain;

/**
 * A draft is edited freely, a published schedule is read-only, and a superseded one was replaced by a new version.
 */
public enum ScheduleStatus {
    DRAFT,
    PUBLISHED,
    SUPERSEDED
}
