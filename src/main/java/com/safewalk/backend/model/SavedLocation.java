package com.safewalk.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "saved_locations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SavedLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;

    @Column(nullable = false)
    private String name; // "Home", "Work", "Gym", etc.

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false)
    @Builder.Default
    private Integer radiusMeters = 100; // default 100m tolerance

    private String address; // optional readable address
}
