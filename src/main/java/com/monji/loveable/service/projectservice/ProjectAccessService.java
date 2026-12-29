package com.monji.loveable.service.projectservice;

import com.monji.loveable.entity.project.ProjectMember;

public interface ProjectAccessService {
    public ProjectMember requireMember(Long projectId);
    public ProjectMember requireEditor(Long projectId);
}
