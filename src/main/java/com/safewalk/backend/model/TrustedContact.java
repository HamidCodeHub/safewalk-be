package com.safewalk.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "trusted_contacts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrustedContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private Integer priority; // 1 = first to call, 2 = second, etc.

    private String email;

    private String relationship; // "friend", "family", "partner", etc.
}
