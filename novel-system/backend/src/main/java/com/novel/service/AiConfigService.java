package com.novel.service;

import com.novel.entity.AiConfig;

import java.util.List;

public interface AiConfigService {

    List<AiConfig> listAll();

    AiConfig getDefaultConfig();

    AiConfig getByProvider(String provider);

    boolean save(AiConfig config);

    boolean update(AiConfig config);

    boolean delete(Long id);

    boolean setDefault(Long id);

    String callAi(String originalText, int maxLength, String style);
}
