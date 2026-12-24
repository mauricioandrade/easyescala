package br.com.easyescala.scheduling.domain;

/**
 * BLOCKING: impossible, cannot be saved. LEGAL_WARNING: law rule, never blocks, needs confirmation to publish.
 * ADVISORY: good practice, display only.
 */
public enum Severity {
    BLOCKING,
    LEGAL_WARNING,
    ADVISORY
}
