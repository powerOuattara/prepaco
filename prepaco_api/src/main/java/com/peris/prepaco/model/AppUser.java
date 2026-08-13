package com.peris.prepaco.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.peris.prepaco.enums.Gender;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Utilisateur de la plateforme PrePaCo.
 * Implémente {@link UserDetails} pour l'intégration Spring Security.
 * Table : T_USER
 */
@Entity
@Table(name = "T_USER")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "USERNAME", nullable = false, unique = true, length = 100)
    private String username;

    @Column(name = "PASSWORD")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Column(name = "ENABLED")
    @Builder.Default
    private Boolean enabled = true;

    @Column(name = "FIRST_NAME", length = 100)
    private String firstName;

    @Column(name = "LAST_NAME", length = 100)
    private String lastName;

    @Column(name = "EMAIL", length = 150)
    private String email;

    @Column(name = "PHONE", unique = true, length = 30)
    private String phone;

    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "GENDAR", length = 10)
    private Gender gender;

    @Column(name = "DEVICE_ID")
    private String deviceId;

    @Column(name = "DEVICE_NAME", length = 100)
    private String deviceName;

    @Column(name = "ACCOUNT_EXPIRED")
    @Builder.Default
    private Boolean accountNonExpired = true;

    @Column(name = "CREDENTIALS_EXPIRED")
    @Builder.Default
    private Boolean credentialsNonExpired = true;

    @Column(name = "ACCOUNT_LOCKED")
    @Builder.Default
    private Boolean accountNonLocked = true;

    @Column(name = "CREATION_DATE", updatable = false)
    @Builder.Default
    private LocalDateTime creationDate = LocalDateTime.now();

    @Column(name = "PROFILE_PATH")
    private String profilePath;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "USER_ROLE",
        joinColumns = @JoinColumn(name = "USER_ID"),
        inverseJoinColumns = @JoinColumn(name = "ROLE_ID")
    )
    @Builder.Default
    private Collection<AppRole> roles = new ArrayList<>();

    // ---- Helpers -----------------------------------------------------------

    public void addRole(AppRole role) {
        this.roles.add(role);
    }

    // ---- UserDetails -------------------------------------------------------

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        roles.forEach(role -> {
            if (role.getName() != null) {
                authorities.add(new SimpleGrantedAuthority(role.getName()));
                if (!role.getName().startsWith("ROLE_")) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));
                }
            }
        });
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return Boolean.TRUE.equals(accountNonExpired);
    }

    @Override
    public boolean isAccountNonLocked() {
        return Boolean.TRUE.equals(accountNonLocked);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return Boolean.TRUE.equals(credentialsNonExpired);
    }

    @Override
    public boolean isEnabled() {
        return Boolean.TRUE.equals(enabled);
    }
}
