package com.careerpilot.service;

import com.careerpilot.domain.Rules;
import com.careerpilot.domain.Rules.DirectionSeed;
import com.careerpilot.domain.Rules.Recommendation;
import com.careerpilot.persistence.AssessmentResult;
import com.careerpilot.persistence.AssessmentResultRepository;
import com.careerpilot.persistence.DirectionItem;
import com.careerpilot.persistence.DirectionItemRepository;
import com.careerpilot.persistence.StudentProfile;
import com.careerpilot.persistence.StudentProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecommendService {

    private final AssessmentResultRepository results;
    private final StudentProfileRepository profiles;
    private final DirectionItemRepository directions;

    public RecommendService(AssessmentResultRepository results, StudentProfileRepository profiles,
                            DirectionItemRepository directions) {
        this.results = results;
        this.profiles = profiles;
        this.directions = directions;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> recommend(Long userId) {
        AssessmentResult latest = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).orElse(null);
        Map<String, Object> data = new LinkedHashMap<>();
        if (latest == null) {
            data.put("needAssessment", true);
            data.put("list", List.of());
            return data;
        }
        String preference = profiles.findByUserId(userId).map(profile -> profile.preference).orElse(null);
        List<Recommendation> list = score(latest, preference);
        data.put("needAssessment", false);
        data.put("list", list.stream().map(this::toMap).toList());
        return data;
    }

    @Transactional(readOnly = true)
    public List<Recommendation> score(AssessmentResult latest, String preference) {
        List<DirectionSeed> online = directions.findByStatusOrderByIdAsc(1).stream()
                .map(this::seed)
                .toList();
        return Rules.recommend(latest.top1, latest.top2, preference, online);
    }

    public Map<String, Object> toMap(Recommendation item) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", item.id());
        row.put("name", item.name());
        row.put("category", item.category());
        row.put("tags", item.tags());
        row.put("summary", item.summary());
        row.put("actions", item.actions());
        row.put("score", item.score());
        row.put("reason", item.reason());
        return row;
    }

    private DirectionSeed seed(DirectionItem item) {
        return new DirectionSeed(item.id, item.name, item.category, item.hollandTags, item.summary, item.actionText);
    }

    @Transactional(readOnly = true)
    public StudentProfile profile(Long userId) {
        return profiles.findByUserId(userId).orElse(null);
    }
}
