package upcareer.app.exception;

public class PromotionLimitReachedException extends RuntimeException {
    public PromotionLimitReachedException(String message) {
        super(message);
    }
}
