package kpi.crawler.p2p;

// Вузол не відповів або відповів помилкою.
public class PeerUnavailableException extends RuntimeException {
    public PeerUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public PeerUnavailableException(String message) {
        super(message);
    }
}
