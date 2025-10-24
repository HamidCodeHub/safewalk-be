package com.safewalk.backend.model;

import com.safewalk.backend.model.enums.AlertType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    @ToString.Exclude
    private Trip trip;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertType type;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Builder.Default
    private Boolean userRespondedOk = false;

    private LocalDateTime userResponseTime;

    @Builder.Default
    private Boolean contactCalled = false;

    private LocalDateTime contactCalledTime;

    private String notes; // additional context about the alert
}
