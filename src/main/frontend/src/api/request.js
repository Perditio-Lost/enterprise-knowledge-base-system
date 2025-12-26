import axios from 'axios'

const request = axios.create({
    baseURL: 'http://localhost:8080', // JavaEE 后端地址
    timeout: 5000
})

// 请求拦截器：自动带 token
request.interceptors.request.use(config => {
    const token = localStorage.getItem('token')
    if (token) {
        config.headers.Authorization = `Bearer ${token}`
    }
    return config
})

// 响应拦截器：处理 Result 对象
request.interceptors.response.use(
    response => {
        const res = response.data
        // 如果后端返回的是 Result 对象
        if (res.code !== undefined) {
            // code === 200 表示成功
            if (res.code === 200) {
                return res
            } else {
                // code !== 200 表示业务错误，抛出异常
                return Promise.reject(new Error(res.message || '请求失败'))
            }
        }
        // 如果不是 Result 对象，直接返回
        return response
    },
    error => {
        // HTTP 错误（404, 500 等）
        return Promise.reject(error)
    }
)

export default request
