package com.careerpilot.service;

import com.careerpilot.common.ApiException;
import com.careerpilot.common.Texts;
import com.careerpilot.domain.Rules;
import com.careerpilot.persistence.Announcement;
import com.careerpilot.persistence.AnnouncementRepository;
import com.careerpilot.persistence.DirectionItem;
import com.careerpilot.persistence.DirectionItemRepository;
import com.careerpilot.persistence.UserFavorite;
import com.careerpilot.persistence.UserFavoriteRepository;
import com.careerpilot.web.Payloads.AnnouncementBody;
import com.careerpilot.web.Payloads.DirectionBody;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CatalogService {

    private final DirectionItemRepository directions;
    private final UserFavoriteRepository favorites;
    private final AnnouncementRepository announcements;
    private final RecommendService recommendService;
    private final AuditService auditService;

    public CatalogService(DirectionItemRepository directions, UserFavoriteRepository favorites,
                          AnnouncementRepository announcements, RecommendService recommendService,
                          AuditService auditService) {
        this.directions = directions;
        this.favorites = favorites;
        this.announcements = announcements;
        this.recommendService = recommendService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> directionPage(Long userId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("recommendation", recommendService.recommend(userId));
        data.put("favorites", favorites.findByUserIdOrderByIdAsc(userId).stream().map(this::favoriteView).toList());
        data.put("favoriteIds", favorites.findByUserIdOrderByIdAsc(userId).stream().map(item -> item.directionId).toList());
        return data;
    }

    @Transactional
    public Map<String, Object> toggleFavorite(Long userId, Long directionId) {
        DirectionItem direction = directions.findById(directionId).orElseThrow(() -> new ApiException("方向不存在。"));
        UserFavorite existing = favorites.findByUserIdAndDirectionId(userId, directionId).orElse(null);
        if (existing != null) {
            favorites.delete(existing);
            return Map.of("favorite", false);
        }
        if (direction.status == null || direction.status != 1) {
            throw new ApiException("该方向已下架，不能收藏。");
        }
        UserFavorite favorite = new UserFavorite();
        favorite.userId = userId;
        favorite.directionId = directionId;
        favorites.save(favorite);
        return Map.of("favorite", true);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> adminDirections() {
        return directions.findAllByOrderByIdAsc().stream().map(this::directionView).toList();
    }

    @Transactional
    public Map<String, Object> createDirection(Long adminId, DirectionBody body) {
        DirectionItem item = new DirectionItem();
        fillDirection(item, body);
        directions.save(item);
        auditService.write(adminId, "改方向", "direction_item", String.valueOf(item.id));
        return directionView(item);
    }

    @Transactional
    public Map<String, Object> updateDirection(Long adminId, Long id, DirectionBody body) {
        DirectionItem item = directions.findById(id).orElseThrow(() -> new ApiException("方向不存在。"));
        fillDirection(item, body);
        auditService.write(adminId, "改方向", "direction_item", String.valueOf(id));
        return directionView(item);
    }

    @Transactional
    public Map<String, Object> setDirectionStatus(Long adminId, Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new ApiException("上架状态只能是 0 或 1。");
        }
        DirectionItem item = directions.findById(id).orElseThrow(() -> new ApiException("方向不存在。"));
        item.status = status;
        directions.save(item);
        auditService.write(adminId, "改方向", "direction_item", String.valueOf(id));
        return directionView(item);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> visibleAnnouncements() {
        return announcements.findByOfflineOrderByPinnedDescIdDesc(0).stream().map(this::announcementView).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> adminAnnouncements() {
        return announcements.findAllByOrderByPinnedDescIdDesc().stream().map(this::announcementView).toList();
    }

    @Transactional
    public Map<String, Object> saveAnnouncement(Long id, AnnouncementBody body) {
        if (body == null) {
            throw new ApiException("请填写公告内容。");
        }
        Announcement announcement = id == null
                ? new Announcement()
                : announcements.findById(id).orElseThrow(() -> new ApiException("公告不存在。"));
        String title = body.title() == null ? announcement.title : body.title().trim();
        String content = body.content() == null ? announcement.content : body.content().trim();
        if (title == null || title.isEmpty() || title.length() > 40) {
            throw new ApiException("公告标题需要 1～40 字。");
        }
        if (content == null || content.isEmpty() || content.length() > 500) {
            throw new ApiException("公告正文需要 1～500 字。");
        }
        announcement.title = title;
        announcement.content = content;
        if (body.pinned() != null) {
            announcement.pinned = body.pinned() == 1 ? 1 : 0;
        }
        if (body.offline() != null) {
            announcement.offline = body.offline() == 1 ? 1 : 0;
        }
        announcements.save(announcement);
        return announcementView(announcement);
    }

    private void fillDirection(DirectionItem item, DirectionBody body) {
        if (body == null) {
            throw new ApiException("请填写方向内容。");
        }
        String name = body.name() == null ? "" : body.name().trim();
        if (name.isEmpty() || name.length() > 20) {
            throw new ApiException("方向名称需要 1～20 字。");
        }
        directions.findByName(name).ifPresent(found -> {
            if (!found.id.equals(item.id)) {
                throw new ApiException("方向名称已存在。");
            }
        });
        if (!Rules.allowed(body.category(), Texts.CATEGORIES) || body.category() == null || body.category().isBlank()) {
            throw new ApiException("方向类别只能是就业、考研、考公、创业。");
        }
        String tags = body.hollandTags() == null ? "" : body.hollandTags().trim();
        String tagsError = Rules.tagsError(tags);
        if (tagsError != null) {
            throw new ApiException(tagsError);
        }
        String summary = body.summary() == null ? "" : body.summary().trim();
        if (summary.isEmpty() || summary.length() > 200) {
            throw new ApiException("简介需要 1～200 字。");
        }
        if (summary.contains("薪资") || summary.contains("工资") || summary.contains("月薪")) {
            throw new ApiException("简介里不要写薪资。");
        }
        if (body.actions() == null || body.actions().size() != 2
                || body.actions().get(0) == null || body.actions().get(0).isBlank()
                || body.actions().get(1) == null || body.actions().get(1).isBlank()) {
            throw new ApiException("请填写两条在校可做的事。");
        }
        item.name = name;
        item.category = body.category().trim();
        item.hollandTags = tags;
        item.summary = summary;
        item.actionText = body.actions().get(0).trim() + "\n" + body.actions().get(1).trim();
        if (item.status == null) {
            item.status = 1;
        }
    }

    private Map<String, Object> directionView(DirectionItem item) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", item.id);
        row.put("name", item.name);
        row.put("category", item.category);
        row.put("tags", Rules.splitTags(item.hollandTags));
        row.put("summary", item.summary);
        row.put("actions", Rules.splitActions(item.actionText));
        row.put("status", item.status);
        row.put("referenced", favorites.existsByDirectionId(item.id));
        return row;
    }

    private Map<String, Object> favoriteView(UserFavorite favorite) {
        DirectionItem item = directions.findById(favorite.directionId).orElse(null);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", favorite.directionId);
        if (item == null) {
            row.put("offline", true);
            return row;
        }
        row.put("name", item.name);
        row.put("category", item.category);
        row.put("tags", Rules.splitTags(item.hollandTags));
        row.put("summary", item.summary);
        row.put("actions", Rules.splitActions(item.actionText));
        row.put("offline", item.status == null || item.status != 1);
        return row;
    }

    private Map<String, Object> announcementView(Announcement announcement) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", announcement.id);
        row.put("title", announcement.title);
        row.put("content", announcement.content);
        row.put("pinned", announcement.pinned);
        row.put("offline", announcement.offline);
        row.put("createdAt", announcement.createdAt);
        return row;
    }
}
