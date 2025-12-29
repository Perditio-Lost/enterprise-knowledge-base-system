package cn.edu.zjut.kbs.service;

import java.io.IOException;
import java.util.Map;

public interface WeatherService {

    /**
     * 查询天气
     * @param lat 纬度
     * @param lon 经度
     * @return { text: 天气描述, temp: 温度 }
     */
    Map<String, Object> queryWeather(double lat, double lon) throws IOException;

    /**
     * 查询城市
     *
     * @param lat 纬度
     * @param lon 经度
     * @return 城市信息列表
     */
    Map<String, Object> queryCity(double lat, double lon) throws IOException;
}
