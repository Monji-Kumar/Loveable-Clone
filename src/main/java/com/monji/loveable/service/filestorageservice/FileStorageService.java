package com.monji.loveable.service.filestorageservice;

public interface FileStorageService {
    public String buildKey(Long projectId, String path);
    public void save(String key, byte[] content, String contentType);
    public byte[] read(String key);
    public void delete(String key);
}
