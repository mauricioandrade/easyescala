package br.com.easyescala.identity;

/**
 * App access of an employee record: no access, invitation pending, membership active or membership inactive.
 */
public enum AppAccessStatus {
    NONE,
    INVITED,
    ACTIVE,
    INACTIVE
}
