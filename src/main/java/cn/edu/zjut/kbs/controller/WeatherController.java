package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    @Autowired
    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    // 改为 GET，请求参数用 @RequestParam
    @GetMapping
    public Result<Map<String, Object>> getWeather(@RequestParam double lat,
                                                   @RequestParam double lon) {
        try {
            Map<String, Object> weatherData = weatherService.queryWeather(lat, lon);
            return Result.success(weatherData);
        } catch (IOException e) {
            return Result.error("获取天气信息失败: " + e.getMessage());
        }
    }

    @GetMapping("/city")
    public Result<Map<String, Object>> getCity(@RequestParam double lat,
                                               @RequestParam double lon) {
        try {
            Map<String, Object> cityData = weatherService.queryCity(lat, lon);
            return Result.success(cityData);
        } catch (IOException e) {
            return Result.error("获取城市信息失败: " + e.getMessage());
        }
    }
}