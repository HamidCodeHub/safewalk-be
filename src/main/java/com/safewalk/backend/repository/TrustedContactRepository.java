package com.safewalk.backend.repository;

import com.safewalk.backend.model.TrustedContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrustedContactRepository extends JpaRepository<TrustedContact, Long> {

    /**
     * Find all trusted contacts for a specific user
     */
    List<TrustedContact> findByUserId(Long userId);

    /**
     * Find all trusted contacts for a user, ordered by priority
     */
    List<TrustedContact> findByUserIdOrderByPriorityAsc(Long userId);

    /**
     * Find a specific contact for a user
     */
    Optional<TrustedContact> findByIdAndUserId(Long contactId, Long userId);

    /**
     * Check if a phone number is already added as trusted contact for a user
     */
    boolean existsByUserIdAndPhoneNumber(Long userId, String phoneNumber);

    /**
     * Check if a priority is already taken for a user
     */
    boolean existsByUserIdAndPriority(Long userId, Integer priority);

    /**
     * Count trusted contacts for a user
     */
    long countByUserId(Long userId);

    /**
     * Find contact by user ID and priority
     */
    Optional<TrustedContact> findByUserIdAndPriority(Long userId, Integer priority);

    /**
     * Delete all contacts for a user
     */
    void deleteByUserId(Long userId);

    /**
     * Get the highest priority number for a user's contacts
     */
    @Query("SELECT MAX(tc.priority) FROM TrustedContact tc WHERE tc.user.id = :userId")
    Optional<Integer> findMaxPriorityByUserId(@Param("userId") Long userId);
}
