package com.ofss.AccountService.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "Customer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Customer implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 255)
    private String password; // store as BCrypt hash!

    @Column(length = 255)
    private String address;

    @Column(unique = true, length = 255)
    @Email
    private String email;

    private boolean enabled; // changed from Long to boolean

    @Column(length = 15)
    private String phone;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Account> accounts;

    // Convenience constructor
    public Customer(Long customerId, String name, String address, String email,
                    String phone, String password, Role role, boolean enabled) {
        this.customerId = customerId;
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
    }

    // 🔹 Spring Security methods

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() {
        return email; // login via email
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // change if you want account expiration
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // change if you want locking
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }


    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    public boolean getEnabled() {
        return enabled;
    }
}
