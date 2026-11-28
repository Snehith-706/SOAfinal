
package com.scholarsphere.usage.service;

import com.scholarsphere.usage.entity.UsageHistory;
import com.scholarsphere.usage.repository.UsageRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsageService {

    private final UsageRepository usageRepository;

    public UsageService(UsageRepository usageRepository) {
        this.usageRepository = usageRepository;
    }

    // Record content usage
    public UsageHistory recordUsage(
            Long userId,
            Long contentId,
            Integer duration) {

        if (userId == null || userId <= 0
                || contentId == null || contentId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User ID and Content ID must be positive"
            );
        }

        if (duration == null || duration <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duration must be greater than zero"
            );
        }

        UsageHistory usage = new UsageHistory();
        usage.setUserId(userId);
        usage.setContentId(contentId);
        usage.setDuration(duration);
        usage.setStartedAt(LocalDateTime.now());

        return usageRepository.save(usage);
    }

    // Get usage history of a user
    public List<UsageHistory> getUsageByUser(Long userId) {
        validateId(userId, "User ID");
        return usageRepository.findByUserId(userId);
    }

    // Get usage history of a content item
    public List<UsageHistory> getUsageByContent(Long contentId) {
        validateId(contentId, "Content ID");
        return usageRepository.findByContentId(contentId);
    }

    // Get usage history of a user for a particular content
    public List<UsageHistory> getUsageByUserAndContent(
            Long userId,
            Long contentId) {

        validateId(userId, "User ID");
        validateId(contentId, "Content ID");

        return usageRepository.findByUserIdAndContentId(
                userId, contentId
        );
    }

    private void validateId(Long id, String fieldName) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " must be positive"
            );
        }
    }
}
