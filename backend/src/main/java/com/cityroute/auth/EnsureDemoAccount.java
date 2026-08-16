package com.cityroute.auth;

import com.cityroute.auth.domain.UserAccount;
import com.cityroute.auth.domain.UserRole;
import com.cityroute.auth.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;

@Component
@Order(1)
public class EnsureDemoAccount implements ApplicationRunner {

    public static final String EMAIL = "walker@cityroute.local";
    public static final String PASSWORD = "password123";

    private static final Logger log = LoggerFactory.getLogger(EnsureDemoAccount.class);

    private final UserAccountRepository users;
    private final PasswordEncoder passwords;
    private final Clock clock;

    public EnsureDemoAccount(UserAccountRepository users, PasswordEncoder passwords, Clock clock) {
        this.users = users;
        this.passwords = passwords;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByEmail(EMAIL)) {
            return;
        }
        UserAccount walker = new UserAccount(
                EMAIL, passwords.encode(PASSWORD), "Walker", UserRole.USER, Instant.now(clock));
        walker.setPhone("+353870000001");
        users.save(walker);
        log.info("Created demo walker {}", EMAIL);
    }
}
