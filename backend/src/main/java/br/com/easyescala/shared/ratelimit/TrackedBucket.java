package br.com.easyescala.shared.ratelimit;

import io.github.bucket4j.Bucket;

final class TrackedBucket {

    private final Bucket bucket;
    private volatile long lastAccess = System.nanoTime();

    TrackedBucket(Bucket bucket) {
        this.bucket = bucket;
    }

    Bucket bucket() {
        return bucket;
    }

    long lastAccess() {
        return lastAccess;
    }

    void touch() {
        lastAccess = System.nanoTime();
    }
}
