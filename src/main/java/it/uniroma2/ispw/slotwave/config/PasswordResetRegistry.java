package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.exception.InvalidResetCodeException;
import it.uniroma2.ispw.slotwave.util.PasswordHasher;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PasswordResetRegistry {
    public static final Duration VALIDITY = Duration.ofMinutes(15);
    public static final int MAX_ATTEMPTS = 5;

    private static final int CODE_RANGE = 1_000_000;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String NEW_CODE_NEEDED = "Codice scaduto o non piu' valido: richiedine uno nuovo";

    private record Ticket(String userId, String codeHash, Instant expiresAt, int attemptsLeft) {
    }

    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();
    private final Clock clock;

    public PasswordResetRegistry(Clock clock) {
        this.clock = clock;
    }

    public String issue(String email, String userId) {
        String code = String.format("%06d", RANDOM.nextInt(CODE_RANGE));
        tickets.put(email, new Ticket(userId, PasswordHasher.hash(code.toCharArray()), clock.instant().plus(VALIDITY), MAX_ATTEMPTS));
        return code;
    }

    public String verifyAndConsume(String email, String code) throws InvalidResetCodeException {
        Ticket ticket = tickets.get(email);
        if (ticket == null || !clock.instant().isBefore(ticket.expiresAt())) {
            tickets.remove(email);
            throw new InvalidResetCodeException(NEW_CODE_NEEDED, true);
        }
        if (PasswordHasher.matches(code.toCharArray(), ticket.codeHash())) {
            tickets.remove(email);
            return ticket.userId();
        }
        int left = ticket.attemptsLeft() - 1;
        if (left == 0) {
            tickets.remove(email);
            throw new InvalidResetCodeException("Codice errato troppe volte: richiedine uno nuovo", true);
        }
        tickets.put(email, new Ticket(ticket.userId(), ticket.codeHash(), ticket.expiresAt(), left));
        throw new InvalidResetCodeException("Codice errato: " + (left == 1 ? "ti resta 1 tentativo" : "ti restano " + left + " tentativi"), false);
    }

    public void revoke(String email) {
        tickets.remove(email);
    }
}
