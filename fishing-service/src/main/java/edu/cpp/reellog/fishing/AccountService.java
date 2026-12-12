package edu.cpp.reellog.fishing;

import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
class AccountService implements UserDetailsService {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    AccountService(AccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    private static String normalize(String name) {
        return name == null ? "" : name.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        UserAccount account =
                accounts.findByUsername(normalize(username))
                        .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
        return User.withUsername(account.username)
                .password(account.passwordHash)
                .roles("USER")
                .build();
    }

    @Transactional
    public void register(String username, String password, String confirmation) {
        String name = normalize(username);
        if (!name.matches("[a-z0-9_]{3,32}"))
            throw new IllegalArgumentException(
                    "Username must contain 3–32 letters, numbers or underscores.");
        if (password == null
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException(
                    "Password must have at least 8 characters and at most 72 UTF-8 bytes.");
        if (!password.equals(confirmation))
            throw new IllegalArgumentException("Passwords do not match.");
        if (name.equals("angler") || name.equals("river") || accounts.existsByUsername(name))
            throw new IllegalArgumentException("That username is already taken.");
        accounts.saveAndFlush(new UserAccount(name, encoder.encode(password)));
    }

    @Transactional
    public void ensureDemo(String username, String password) {
        if (!accounts.existsByUsername(username))
            accounts.saveAndFlush(new UserAccount(username, encoder.encode(password)));
    }
}
