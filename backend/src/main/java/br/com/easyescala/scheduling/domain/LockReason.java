package br.com.easyescala.scheduling.domain;

/**
 * Why a day of an employee cannot be scheduled in the department.
 */
public enum LockReason {
    BEFORE_ADMISSION,
    DISMISSED,
    OTHER_DEPARTMENT
}
