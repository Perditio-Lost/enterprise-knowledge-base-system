package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.service.WeatherService;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WeatherServiceImpl implements WeatherService {

    @Value("${weather.url}")
    private String apiUrl;
    @Value("${weather.key}")
    private String apiKey;
    @Value("${weather.city}")
    private String cityUrl;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Map queryWeather(double lat, double lon) throws java.io.IOException {
        // 检查配置是否为空
        if (apiUrl == null || apiUrl.isEmpty() || apiKey == null || apiKey.isEmpty()) {
            throw new java.io.IOException("天气服务未配置，请在 .env 文件中设置 WEATHER_API_URL 和 WEATHER_API_KEY");
        }
        
        // 替换成你的天气接口 URL
        String url = String.format(
                "%s?location=%f,%f&key=%s",
                apiUrl, lon, lat, apiKey
        );

        return executeGzipRequest(url);
    }

    @Override
    public Map queryCity(double lat, double lon) throws java.io.IOException {
        // 检查配置是否为空
        if (cityUrl == null || cityUrl.isEmpty() || apiKey == null || apiKey.isEmpty()) {
            throw new java.io.IOException("天气服务未配置，请在 .env 文件中设置 WEATHER_CITY_URL 和 WEATHER_API_KEY");
        }
        
        // 城市查询接口 URL
        String url = String.format(
                "%s?location=%f,%f&key=%s",
                cityUrl, lon, lat,  apiKey
        );

        return executeGzipRequest(url);
    }

    /**
     * 执行 Gzip 压缩的 HTTP 请求
     *
     * @param url 请求 URL
     * @return 解析后的 JSON 数据
     */
    private Map executeGzipRequest(String url) throws java.io.IOException {
        // 设置请求头，告知服务器可接收 gzip
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept-Encoding", "gzip");
        headers.set(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<byte[]> responseEntity = restTemplate.exchange(url, HttpMethod.GET, entity, byte[].class);

        byte[] body = responseEntity.getBody();
        if (body == null) {
            throw new IOException("Empty response");
        }

        // 解压 Gzip
        ByteArrayInputStream bis = new ByteArrayInputStream(body);
        GZIPInputStream gzipInputStream = new GZIPInputStream(bis);
        StringBuilder sb = new StringBuilder();
        byte[] buffer = new byte[1024];
        int len;
        while ((len = gzipInputStream.read(buffer)) > 0) {
            sb.append(new String(buffer, 0, len, StandardCharsets.UTF_8));
        }
        gzipInputStream.close();

        // 解析 JSON
        Map map = objectMapper.readValue(sb.toString(), Map.class);
        return map;
    }
}
