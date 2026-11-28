package com.scholarsphere.usage.repository;

import com.scholarsphere.usage.entity.UsageHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsageRepository extends JpaRepository<UsageHistory, Long> {

    List<UsageHistory> findByUserId(Long userId);

    List<UsageHistory> findByContentId(Long contentId);

    List<UsageHistory> findByUserIdAndContentId(
            Long userId,
            Long contentId
    );
}