import axios from 'axios' // 1. 直接引入原始 axios，绕过 request.js 封装

// 1. AI 问答接口 (核弹版：独立配置，绝无超时)
export const chatApi = (data) => {
    // 手动从本地缓存拿 Token
    const token = localStorage.getItem('token')

    // 创建一个临时的、独立的请求实例
    return axios({
        method: 'post',
        // ⚠️ 注意：这里写死了后端地址，防止 baseURL 配置失效
        url: 'http://localhost:8080/api/ai-chat',
        data: data,
        // 🔴 强制设置 120秒 (120000ms)，这下绝对不会只有 5000ms 了
        timeout: 120000,
        headers: {
            'Content-Type': 'application/json',
            // 手动添加 Token
            'Authorization': token ? `Bearer ${token}` : ''
        }
    }).then(response => {
        // 模拟之前的拦截器逻辑：直接返回后端的数据部分
        // 后端返回结构: { code: 200, message: "...", data: { answer: "..." } }
        return response.data
    }).catch(error => {
        // 错误处理
        console.error("AI Chat Error:", error)
        throw error
    })
}

// 2. 知识点推荐接口
export const recommendApi = (kbId, topK = 3) => {
    const token = localStorage.getItem('token')
    return axios({
        method: 'post',
        url: 'http://localhost:8080/api/knowledge/recommend',
        data: { kbId, topK },
        timeout: 20000, // 推荐接口给 20秒
        headers: {
            'Authorization': token ? `Bearer ${token}` : ''
        }
    }).then(res => res.data)
}