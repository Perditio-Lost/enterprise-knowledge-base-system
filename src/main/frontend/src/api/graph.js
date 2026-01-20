import request from './request'

/**
 * 获取思维导图数据
 */
export const getMindmapData = () => {
  return request.get('/graph/mindmap')
}

/**
 * 更新知识的标签（替换为单个标签）
 */
export const updateKnowledgeTag = (knowledgeId, newTag) => {
  return request.post('/graph/update-knowledge-tag', null, {
    params: { knowledgeId, newTag }
  })
}

/**
 * 为知识添加标签（不删除原有标签）
 */
export const addKnowledgeTag = (knowledgeId, tagName) => {
  return request.post('/graph/add-knowledge-tag', null, {
    params: { knowledgeId, tagName }
  })
}

/**
 * 从知识中移除标签
 */
export const removeKnowledgeTag = (knowledgeId, tagName) => {
  return request.post('/graph/remove-knowledge-tag', null, {
    params: { knowledgeId, tagName }
  })
}

/**
 * 创建新标签（顶级标签）
 */
export const createTag = (tagName) => {
  return request.post('/graph/create-tag', null, {
    params: { tagName }
  })
}

/**
 * 创建子标签（嵌套标签）
 */
export const createChildTag = (parentTagName, childTagName) => {
  return request.post('/graph/create-child-tag', null, {
    params: { parentTagName, childTagName }
  })
}

/**
 * 删除标签
 */
export const deleteTag = (tagName) => {
  return request.post('/graph/delete-tag', null, {
    params: { tagName }
  })
}
