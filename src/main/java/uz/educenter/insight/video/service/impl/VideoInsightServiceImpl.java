package uz.educenter.insight.video.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.educenter.insight.video.dto.VideoCompletedFact;
import uz.educenter.insight.video.dto.VideoEngagementRow;
import uz.educenter.insight.video.dto.VideoWatchedFact;
import uz.educenter.insight.video.repository.VideoEngagementRepository;
import uz.educenter.insight.video.service.VideoInsightService;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VideoInsightServiceImpl implements VideoInsightService {

    private final VideoEngagementRepository repository;

    @Override
    @Transactional
    public void applyWatched(VideoWatchedFact fact) {
        repository.watched(fact.studentId(), fact.groupId(), fact.watchedAt());
    }

    @Override
    @Transactional
    public void applyCompleted(VideoCompletedFact fact) {
        repository.completed(fact.videoId(), fact.studentId(), fact.groupId(), fact.completedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, Map<UUID, VideoEngagementRow>> ofGroups(Collection<UUID> groupIds) {
        Map<UUID, Map<UUID, VideoEngagementRow>> result = new HashMap<>();
        repository.ofGroups(groupIds).forEach(row ->
                result.computeIfAbsent(row.studentId(), k -> new HashMap<>()).put(row.groupId(), row));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean groupHasActivity(UUID groupId) {
        return repository.groupHasActivity(groupId);
    }
}
