package bank.kyc.support;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;

/** KYC-local utilities; this service does not depend on a shared common module. */
public final class Support {
    private Support() {}

    public static String id() {
        return UUID.randomUUID().toString();
    }

    public static String uid() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
            || !StringUtils.hasText(authentication.getName())) {
            throw new Failure(401, "UNAUTHORIZED", "Authentication is required.");
        }
        return authentication.getName();
    }

    public static boolean role(String role) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role));
    }

    public static int pageSize(int requested) {
        return Math.max(1, Math.min(requested, 100));
    }

    public static void require(boolean condition, int status, String code, String message) {
        if (!condition) throw new Failure(status, code, message);
    }

    public interface Audit {
        void record(String actorId, String action, String resourceId);
    }

    public static class Failure extends RuntimeException {
        public final int status;
        public final String code;

        public Failure(int status, String code, String message) {
            super(message);
            this.status = status;
            this.code = code;
        }
    }
}
