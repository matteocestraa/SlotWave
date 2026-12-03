package it.uniroma2.ispw.slotwave.config;

import it.uniroma2.ispw.slotwave.dao.DAOFactory;
import it.uniroma2.ispw.slotwave.mail.ConsoleMailService;
import it.uniroma2.ispw.slotwave.mail.MailService;
import it.uniroma2.ispw.slotwave.notification.NotificationCenter;
import it.uniroma2.ispw.slotwave.util.StandardStreams;

import java.time.Clock;
import java.util.Objects;

public final class AppContext {
    private static AppContext instance;

    private final DAOFactory daoFactory;
    private final Clock clock;
    private final NotificationCenter notificationCenter;
    private final AuthenticationService authenticationService;
    private final MailService mailService;
    private final PasswordResetRegistry passwordResetRegistry;

    private AppContext(DAOFactory daoFactory, Clock clock, MailService mailService) {
        this.daoFactory = daoFactory;
        this.clock = clock;
        this.notificationCenter = new NotificationCenter(daoFactory.getNotificationDAO(), clock);
        this.authenticationService = new LocalAuthenticationService(daoFactory.getUserDAO());
        this.mailService = mailService;
        this.passwordResetRegistry = new PasswordResetRegistry(clock);
    }

    public static synchronized void init(DAOFactory daoFactory, Clock clock) {
        init(daoFactory, clock, new ConsoleMailService(StandardStreams.output()));
    }

    public static synchronized void init(DAOFactory daoFactory, Clock clock, MailService mailService) {
        instance = new AppContext(Objects.requireNonNull(daoFactory), Objects.requireNonNull(clock), Objects.requireNonNull(mailService));
    }

    public static synchronized AppContext get() {
        if (instance == null) {
            throw new IllegalStateException("AppContext.init() must be called first");
        }
        return instance;
    }

    public DAOFactory getDaoFactory() {
        return daoFactory;
    }

    public Clock getClock() {
        return clock;
    }

    public NotificationCenter getNotificationCenter() {
        return notificationCenter;
    }

    public AuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public MailService getMailService() {
        return mailService;
    }

    public PasswordResetRegistry getPasswordResetRegistry() {
        return passwordResetRegistry;
    }
}
