package com.monji.loveable.dto.projectmember;

import com.monji.loveable.entity.project.ProjectMember;
import com.monji.loveable.enums.ProjectRole;

import java.time.Instant;

public record MemberResponseDto (
        Long userId,
        String name,
        String avatarUrl,
        ProjectRole role,
        Instant joinedAt
){
    public static MemberResponseDto from(ProjectMember member){
        return new MemberResponseDto(member.getUser().getId(), member.getUser().getName(), member.getUser().getAvatarUrl(), member.getRole(), member.getJoinedAt());
    }
}
