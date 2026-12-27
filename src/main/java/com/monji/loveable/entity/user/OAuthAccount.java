package com.monji.loveable.entity.user;

import com.monji.loveable.enums.AuthProvider;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Table(name = "o_auth_account", uniqueConstraints = {
        @UniqueConstraint(name = "uk_oauth_provider_user", columnNames = {"auth_provider", "provider_user_id"})
})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OAuthAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "o_auth_acc_seq_gen")
    @SequenceGenerator(name = "o_auth_acc_seq_gen", sequenceName = "o_auth_acc_seq", allocationSize = 1, initialValue = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "auth_provider", nullable = false)
    private AuthProvider authProvider;

    @Column(name = "provider_user_id", nullable = false)
    private String providerUserId;

    @Column
    private String email;
}
