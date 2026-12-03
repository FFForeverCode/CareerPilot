package com.careerpilot.service;

import com.careerpilot.common.ApiException;
import com.careerpilot.common.Texts;
import com.careerpilot.domain.Rules;
import com.careerpilot.persistence.StudentProfile;
import com.careerpilot.persistence.StudentProfileRepository;
import com.careerpilot.persistence.SysUser;
import com.careerpilot.persistence.SysUserRepository;
import com.careerpilot.web.Payloads.ProfileSaveRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProfileService {

    private final SysUserRepository users;
    private final StudentProfileRepository profiles;

    public ProfileService(SysUserRepository users, StudentProfileRepository profiles) {
        this.users = users;
        this.profiles = profiles;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> get(Long userId) {
        SysUser user = users.findById(userId).orElseThrow(() -> new ApiException("用户不存在。"));
        StudentProfile profile = profiles.findByUserId(userId).orElseThrow(() -> new ApiException("档案不存在。"));
        return view(user, profile, "已读取档案。");
    }

    @Transactional
    public Map<String, Object> save(Long userId, ProfileSaveRequest request) {
        SysUser user = users.findById(userId).orElseThrow(() -> new ApiException("用户不存在。"));
        StudentProfile profile = profiles.findByUserId(userId).orElseThrow(() -> new ApiException("档案不存在。"));
        validate(request);
        apply(user, profile, request);
        users.save(user);
        profiles.save(profile);
        List<String> missing = missingOf(user, profile);
        String message = missing.isEmpty() ? "已保存。档案已完整。" : "已保存。还缺：" + String.join("、", missing) + "。";
        return view(user, profile, message);
    }

    private void validate(ProfileSaveRequest request) {
        if (request.preference() != null && !request.preference().isBlank()
                && !Rules.allowed(request.preference().trim(), Texts.PREFERENCES)) {
            throw new ApiException("去向偏好只能是就业、考研、考公、创业、还没想好。");
        }
        if (request.rankBand() != null && !request.rankBand().isBlank()
                && !Rules.allowed(request.rankBand().trim(), Texts.RANK_BANDS)) {
            throw new ApiException("成绩档次只能是前 30%、中游、后 30%、未填。");
        }
        if (request.intro() != null && request.intro().length() > 300) {
            throw new ApiException("自我说明最多 300 字。");
        }
        checkLength(request.name(), 20, "姓名最多 20 个字。");
        checkLength(request.grade(), 10, "年级最多 10 个字。");
        checkLength(request.major(), 40, "专业最多 40 个字。");
        checkLength(request.gender(), 4, "性别最多 4 个字。");
        checkLength(request.className(), 20, "班级最多 20 个字。");
        checkLength(request.phone(), 20, "手机号最多 20 个字。");
        checkLength(request.email(), 60, "邮箱最多 60 个字。");
        checkLength(request.city(), 20, "意向城市最多 20 个字。");
    }

    private void checkLength(String value, int max, String message) {
        if (value != null && value.trim().length() > max) {
            throw new ApiException(message);
        }
    }

    private void apply(SysUser user, StudentProfile profile, ProfileSaveRequest request) {
        if (request.name() != null) {
            String name = request.name().trim();
            user.realName = name.isEmpty() ? Rules.placeholderName(user.studentNo) : name;
        }
        if (request.grade() != null) {
            profile.grade = blankToNull(request.grade());
        }
        if (request.major() != null) {
            profile.major = blankToNull(request.major());
        }
        if (request.preference() != null) {
            profile.preference = blankToNull(request.preference());
        }
        if (request.rankBand() != null) {
            profile.rankBand = request.rankBand().isBlank() ? "未填" : request.rankBand().trim();
        }
        if (request.gender() != null) {
            profile.gender = blankToNull(request.gender());
        }
        if (request.className() != null) {
            profile.className = blankToNull(request.className());
        }
        if (request.phone() != null) {
            profile.phone = blankToNull(request.phone());
        }
        if (request.email() != null) {
            profile.email = blankToNull(request.email());
        }
        if (request.city() != null) {
            profile.city = blankToNull(request.city());
        }
        if (request.intro() != null) {
            profile.intro = request.intro().isBlank() ? null : request.intro().trim();
        }
        profile.completeFlag = missingOf(user, profile).isEmpty() ? 1 : 0;
    }

    private Map<String, Object> view(SysUser user, StudentProfile profile, String message) {
        List<String> missing = missingOf(user, profile);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("userId", user.id);
        body.put("name", displayName(user));
        body.put("grade", profile.grade);
        body.put("major", profile.major);
        body.put("preference", profile.preference);
        body.put("rankBand", profile.rankBand);
        body.put("gender", profile.gender);
        body.put("className", profile.className);
        body.put("email", profile.email);
        body.put("city", profile.city);
        body.put("intro", profile.intro);
        body.put("completeFlag", profile.completeFlag);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("profile", body);
        data.put("phoneMasked", Rules.maskPhone(profile.phone));
        data.put("missing", missing);
        data.put("completeFlag", profile.completeFlag);
        data.put("message", message);
        return data;
    }

    public static String displayName(SysUser user) {
        return Rules.isPlaceholderName(user.studentNo, user.realName) ? "" : user.realName;
    }

    public static List<String> missingOf(SysUser user, StudentProfile profile) {
        return Rules.missingProfile(displayName(user), profile.grade, profile.major, profile.preference);
    }

    private static String blankToNull(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
