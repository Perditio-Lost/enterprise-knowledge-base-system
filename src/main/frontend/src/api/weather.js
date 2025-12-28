import request from './request'

export const getWeather = async (lat, lon) => {
    const res = await request.get('/weather', {
        params: {
            lat,
            lon
        }
    })
    return res.data  // 直接返回 data
}

export const getCity = async (lat, lon) => {
    const res = await request.get('/weather/city', {
        params: {
            lat,
            lon
        }
    })
    return res.data  // 直接返回 data
}