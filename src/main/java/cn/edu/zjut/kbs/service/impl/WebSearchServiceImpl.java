package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.service.WebSearchService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class WebSearchServiceImpl implements WebSearchService {

    @Value("${web.search.api.key:}")
    private String apiKey;

    @Value("${web.search.enabled:false}")
    private boolean searchEnabled;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public WebSearchServiceImpl() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public List<String> search(String query, int maxResults) {
        List<String> results = new ArrayList<>();
        
        if (!searchEnabled) {
            log.debug("联网搜索功能未启用");
            return results;
        }

        if (apiKey == null || apiKey.isEmpty()) {
            log.warn("未配置搜索 API Key，跳过联网搜索");
            return results;
        }

        try {
            // 使用 Bing Search API (需要申请 Azure Bing Search API Key)
            String url = String.format(
                "https://api.bing.microsoft.com/v7.0/search?q=%s&count=%d",
                java.net.URLEncoder.encode(query, "UTF-8"),
                maxResults
            );

            Request request = new Request.Builder()
                    .url(url)
                    .addHeader("Ocp-Apim-Subscription-Key", apiKey)
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    JsonNode root = objectMapper.readTree(jsonData);
                    JsonNode webPages = root.path("webPages").path("value");

                    for (JsonNode page : webPages) {
                        String snippet = page.path("snippet").asText();
                        if (!snippet.isEmpty()) {
                            results.add(snippet);
                        }
                    }
                    log.info("成功获取 {} 条搜索结果", results.size());
                } else {
                    log.error("搜索请求失败: {}", response.code());
                }
            }
        } catch (Exception e) {
            log.error("联网搜索失败", e);
        }

        return results;
    }
}
