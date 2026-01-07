import request from '@/api/request'

/**
 * 搜索API
 */

// 基础搜索
export function search(query) {
    console.log('发送搜索请求:', query);
    if (!query || !query.trim()) {
        console.warn('搜索查询为空');
        return Promise.resolve({ data: [] });
    }
    
    return request({
        url: '/search',
        method: 'get',
        params: {
            q: query.trim()
        }
    }).then(response => {
        console.log('搜索响应:', response);
        return response;
    }).catch(error => {
        console.error('搜索请求失败:', error);
        // 如果是网络错误或其他客户端错误，提供更友好的错误信息
        if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
            throw new Error('搜索请求超时，请稍后重试');
        } else if (error.response?.status === 500) {
            throw new Error('服务器内部错误，请稍后重试');
        } else if (error.response?.status === 404) {
            throw new Error('搜索服务不可用');
        } else if (error.response?.status === 400) {
            throw new Error('搜索参数错误');
        }
        throw error;
    });
}

// 高级搜索
export function advancedSearch(query, filters = {}) {
    console.log('发送高级搜索请求:', query, filters);
    
    // 修改判断逻辑：如果查询关键词和标签都为空，则不发送请求
    // 如果有标签筛选条件，则即使没有查询关键词也要发送请求
    if ((!query || !query.trim()) && (!filters.tags || (Array.isArray(filters.tags) && filters.tags.length === 0))) {
        console.warn('搜索查询和标签都为空');
        return Promise.resolve({ data: [] });
    }
    
    // 准备请求参数
    const params = {
        q: query ? query.trim() : '',  // 即使是空字符串也要传递
        tags: filters.tags && Array.isArray(filters.tags) && filters.tags.length > 0 ? filters.tags.join(',') : ''      // 传递标签参数，将数组转换为逗号分隔的字符串
    };
    
    // 只有当dateRange存在且有值时才添加到参数中
    if (filters.dateRange) {
        params.dateRange = Array.isArray(filters.dateRange) ? 
            filters.dateRange.map(date => date.toISOString()) : 
            filters.dateRange;
    }
    
    return request({
        url: '/search/advanced',
        method: 'post',
        params: params
    }).then(response => {
        console.log('高级搜索响应:', response);
        return response;
    }).catch(error => {
        console.error('高级搜索请求失败:', error);
        // 如果是网络错误或其他客户端错误，提供更友好的错误信息
        if (error.code === 'ECONNABORTED' || error.message.includes('timeout')) {
            throw new Error('搜索请求超时，请稍后重试');
        } else if (error.response?.status === 500) {
            throw new Error('服务器内部错误，请稍后重试');
        } else if (error.response?.status === 404) {
            throw new Error('搜索服务不可用');
        } else if (error.response?.status === 400) {
            throw new Error('搜索参数错误');
        }
        throw error;
    });
}

// 获取所有标签
export function getAllTags() {
    return request({
        url: '/knowledge/tags/all',
        method: 'get'
    }).then(response => {
        console.log('获取所有标签响应:', response);
        return response;
    }).catch(error => {
        console.error('获取标签失败:', error);
        throw error;
    });
}