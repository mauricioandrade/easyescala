package br.com.easyescala.shared.error;

import java.sql.SQLException;
import java.util.Set;

final class SqlStates {

    private static final Set<String> DUPLICATE_DATA = Set.of("23505", "23P01");

    private SqlStates() {
    }

    static boolean isDuplicateData(Throwable exception) {
        for (var cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && sql.getSQLState() != null
                    && DUPLICATE_DATA.contains(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
