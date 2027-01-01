package com.monji.loveable.service.previewservice;

public interface PreviewService {
    public String start(Long projectId);
    public String refresh(Long projectId);
    public void stop(Long projectId);

    void sync(Long projectId);
}
