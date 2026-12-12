package edu.cpp.reellog.fishing;

import jakarta.persistence.*;

@Entity
@Table(name = "reellog_accounts")
class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, unique = true, length = 32)
    String username;

    @Column(nullable = false, length = 100)
    String passwordHash;

    protected UserAccount() {}

    UserAccount(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }
}
