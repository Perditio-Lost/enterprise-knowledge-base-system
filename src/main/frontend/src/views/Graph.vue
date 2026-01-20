<template>
  <div class="graph-page">
    <!-- 页面头部 -->
    <div class="graph-header">
      <div class="header-content">
        <h2>KBS 知识思维导图</h2>
        <p class="desc">可视化展示知识结构，拖拽节点更改分类</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :icon="Plus" @click="showAddTagDialog" size="default">
          新建标签
        </el-button>
        <el-button :icon="Refresh" @click="loadData" size="default">
          刷新
        </el-button>
      </div>
    </div>

    <!-- 主体区域 -->
    <div class="graph-main glass-card">
      <!-- G6 画布 -->
      <div ref="mountNode" class="g6-canvas" v-loading="loading"></div>
      
      <!-- 提示信息 -->
      <div class="graph-tips">
        <el-text size="small" type="info">
          <el-icon><InfoFilled /></el-icon>
          拖拽节点添加连接 | 双击边删除连接 | 点击知识查看详情 | 双击 Tag 删除 | 右键 Tag 创建子标签
        </el-text>
      </div>
    </div>

    <!-- 新建标签对话框 -->
    <el-dialog
      v-model="addTagDialogVisible"
      title="新建标签"
      width="400px"
    >
      <el-form :model="tagForm" label-width="80px">
        <el-form-item label="标签名称">
          <el-input v-model="tagForm.name" placeholder="请输入标签名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addTagDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateTag">确定</el-button>
      </template>
    </el-dialog>

    <!-- 新建子标签对话框 -->
    <el-dialog
      v-model="addChildTagDialogVisible"
      title="新建子标签"
      width="400px"
    >
      <el-form :model="childTagForm" label-width="80px">
        <el-form-item label="父标签">
          <el-input v-model="childTagForm.parentTag" disabled />
        </el-form-item>
        <el-form-item label="子标签">
          <el-input v-model="childTagForm.name" placeholder="请输入子标签名称" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addChildTagDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateChildTag">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import G6 from '@antv/g6'
import { Plus, Refresh, InfoFilled, Delete } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMindmapData, updateKnowledgeTag, addKnowledgeTag, removeKnowledgeTag, createTag, createChildTag, deleteTag } from '@/api/graph'

// ==================== 路由 ====================
const router = useRouter()

// ==================== 响应式数据 ====================
const mountNode = ref(null)
const loading = ref(false)
const addTagDialogVisible = ref(false)
const addChildTagDialogVisible = ref(false)
const tagForm = ref({
  name: ''
})
const childTagForm = ref({
  parentTag: '',
  name: ''
})

let graph = null
let guideEdge = null // 虚线引导线
let nearestTagNode = null // 最近的 Tag 节点
let isDragging = false
let draggedNode = null

// ==================== 加载数据 ====================
const loadData = async () => {
  loading.value = true
  try {
    const response = await getMindmapData()
    if (response.code === 200) {
      initGraph(response.data)
    } else {
      ElMessage.error(response.message || '加载数据失败')
    }
  } catch (error) {
    console.error('加载思维导图数据失败:', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// ==================== 初始化图谱 ====================
const initGraph = (data) => {
  if (!mountNode.value) return

  // 销毁旧图
  if (graph) {
    graph.destroy()
  }

  const width = mountNode.value.scrollWidth
  const height = mountNode.value.scrollHeight || 600

  // 转换数据格式
  const graphData = {
    nodes: data.nodes.map(n => ({
      id: n.id,
      label: n.label,
      nodeType: n.type,
      knowledgeId: n.knowledgeId,
      style: getNodeStyle(n.type),
      labelCfg: {
        style: {
          fill: '#fff',
          fontSize: n.type === 'root' ? 16 : n.type === 'tag' ? 14 : 12,
          fontWeight: n.type === 'root' ? 'bold' : 'normal',
          fontFamily: 'LXGW WenKai, sans-serif'
        }
      },
      // 启用动画
      stateStyles: {
        hover: {
          fill: n.type === 'root' ? '#66b1ff' : n.type === 'tag' ? '#85ce61' : '#f6ba2d',
          lineWidth: 3,
          shadowColor: 'rgba(0, 0, 0, 0.3)',
          shadowBlur: 10
        },
        active: {
          fill: n.type === 'root' ? '#409eff' : n.type === 'tag' ? '#67c23a' : '#e6a23c',
          lineWidth: 4,
          shadowColor: 'rgba(0, 0, 0, 0.5)',
          shadowBlur: 15
        }
      }
    })),
    edges: data.edges.map(e => ({
      source: e.source,
      target: e.target,
      style: {
        stroke: '#c0c4cc',
        lineWidth: 2,
        endArrow: {
          path: G6.Arrow.triangle(8, 10, 0),
          fill: '#c0c4cc'
        },
        opacity: 0.6
      },
      // 边的状态样式
      stateStyles: {
        hover: {
          stroke: '#409eff',
          lineWidth: 3,
          opacity: 1
        }
      }
    }))
  }

  graph = new G6.TreeGraph({
    container: mountNode.value,
    width,
    height,
    modes: {
      default: [
        'drag-canvas',
        'zoom-canvas',
        {
          type: 'drag-node',
          enableDelegate: true,
          delegateStyle: {
            fillOpacity: 0.3,
            fill: '#409eff',
            stroke: '#409eff',
            strokeOpacity: 0.8,
            lineWidth: 2
          },
          shouldBegin: (e) => {
            // 允许拖拽所有节点（除了根节点）
            const model = e.item.getModel()
            return model.nodeType !== 'root'
          }
        }
      ]
    },
    layout: {
      type: 'mindmap',
      direction: 'H',
      getHeight: () => 32,
      getWidth: (node) => {
        // 根据节点类型动态调整宽度
        return node.nodeType === 'root' ? 150 : node.nodeType === 'tag' ? 120 : 100
      },
      getVGap: () => 20,
      getHGap: () => 120,
      getSide: () => 'right'
    },
    defaultNode: {
      type: 'rect',
      size: [120, 40],
      style: {
        radius: 10,
        cursor: 'pointer'
      },
      // 节点文字超长省略
      labelCfg: {
        style: {
          cursor: 'pointer'
        }
      }
    },
    defaultEdge: {
      type: 'cubic-horizontal',
      style: {
        radius: 20
      }
    },
    // 启用动画
    animate: true,
    animateCfg: {
      duration: 500,
      easing: 'easeCubic'
    }
  })

  // 转换为树形结构
  const treeData = convertToTree(graphData)
  graph.data(treeData)
  graph.render()
  graph.fitView(20)

  bindEvents()
}

// ==================== 获取节点样式 ====================
const getNodeStyle = (type) => {
  switch (type) {
    case 'root':
      return {
        fill: '#409eff',
        stroke: '#409eff',
        lineWidth: 3,
        shadowColor: 'rgba(64, 158, 255, 0.3)',
        shadowBlur: 10,
        cursor: 'default'
      }
    case 'tag':
      return {
        fill: '#67c23a',
        stroke: '#67c23a',
        lineWidth: 2,
        shadowColor: 'rgba(103, 194, 58, 0.2)',
        shadowBlur: 8,
        cursor: 'pointer'
      }
    case 'knowledge':
      return {
        fill: '#e6a23c',
        stroke: '#e6a23c',
        lineWidth: 1,
        shadowColor: 'rgba(230, 162, 60, 0.2)',
        shadowBlur: 6,
        cursor: 'move'
      }
    default:
      return {
        fill: '#909399',
        stroke: '#909399',
        lineWidth: 1,
        cursor: 'pointer'
      }
  }
}

// ==================== 转换为树形结构 ====================
const convertToTree = (graphData) => {
  const nodesMap = new Map()
  
  // 创建所有节点的副本（避免引用问题）
  graphData.nodes.forEach(node => {
    nodesMap.set(node.id, {
      ...node,
      children: []
    })
  })
  
  // 获取根节点
  const rootNode = nodesMap.get('root')
  if (!rootNode) {
    console.error('没有找到根节点')
    return { id: 'root', label: 'KBS', children: [] }
  }

  // 建立父子关系
  graphData.edges.forEach(edge => {
    const parent = nodesMap.get(edge.source)
    const child = nodesMap.get(edge.target)
    if (parent && child) {
      parent.children.push(child)
    }
  })

  return rootNode
}

// ==================== 事件绑定 ====================
const bindEvents = () => {
  if (!graph) return

  // 鼠标悬停效果
  graph.on('node:mouseenter', (e) => {
    const node = e.item
    graph.setItemState(node, 'hover', true)
  })

  graph.on('node:mouseleave', (e) => {
    const node = e.item
    graph.setItemState(node, 'hover', false)
  })

  graph.on('edge:mouseenter', (e) => {
    const edge = e.item
    graph.setItemState(edge, 'hover', true)
  })

  graph.on('edge:mouseleave', (e) => {
    const edge = e.item
    graph.setItemState(edge, 'hover', false)
  })

  // 点击知识节点跳转详情
  graph.on('node:click', (e) => {
    const node = e.item
    const model = node.getModel()
    
    if (model.nodeType === 'knowledge' && model.knowledgeId) {
      graph.setItemState(node, 'active', true)
      setTimeout(() => {
        graph.setItemState(node, 'active', false)
      }, 300)
      router.push(`/app/knowledge-detail/${model.knowledgeId}`)
    }
  })

  // Tag 节点双击删除
  graph.on('node:dblclick', async (e) => {
    const node = e.item
    const model = node.getModel()
    
    if (model.nodeType === 'tag') {
      const tagName = model.label
      try {
        await ElMessageBox.confirm(
          `确定要删除标签 "${tagName}" 吗？该标签将从所有知识中移除！`,
          '删除标签',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        const response = await deleteTag(tagName)
        if (response.code === 200) {
          ElMessage.success('标签删除成功')
          setTimeout(() => {
            loadData()
          }, 300)
        } else {
          ElMessage.error(response.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除标签失败:', error)
          ElMessage.error('删除失败')
        }
      }
    }
  })

  // 边双击删除连接
  graph.on('edge:dblclick', async (e) => {
    const edge = e.item
    const model = edge.getModel()
    const sourceNode = graph.findById(model.source)
    const targetNode = graph.findById(model.target)
    
    if (!sourceNode || !targetNode) return
    
    const sourceModel = sourceNode.getModel()
    const targetModel = targetNode.getModel()
    
    // 只允许删除 Tag -> 知识 的连接
    if (sourceModel.nodeType === 'tag' && targetModel.nodeType === 'knowledge') {
      const tagName = sourceModel.label
      const knowledgeName = targetModel.label
      const knowledgeId = targetModel.knowledgeId
      
      try {
        await ElMessageBox.confirm(
          `确定要从 "${knowledgeName}" 中移除标签 "${tagName}" 吗？`,
          '移除标签',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        
        const response = await removeKnowledgeTag(knowledgeId, tagName)
        if (response.code === 200) {
          ElMessage.success('标签移除成功')
          setTimeout(() => {
            loadData()
          }, 300)
        } else {
          ElMessage.error(response.message || '移除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('移除标签失败:', error)
          ElMessage.error('移除失败')
        }
      }
    }
  })

  // Tag 节点右键点击 - 创建子标签
  graph.on('node:contextmenu', (e) => {
    e.preventDefault()
    const node = e.item
    const model = node.getModel()
    
    if (model.nodeType === 'tag') {
      const tagName = model.label
      childTagForm.value.parentTag = tagName
      childTagForm.value.name = ''
      addChildTagDialogVisible.value = true
    }
  })

  // 拖拽开始
  graph.on('node:dragstart', (e) => {
    const node = e.item
    const model = node.getModel()
    
    if (model.nodeType === 'root') {
      return
    }
    
    isDragging = true
    draggedNode = node
    graph.setItemState(node, 'active', true)
  })

  // 拖拽中
  graph.on('node:drag', (e) => {
    if (!isDragging || !draggedNode) return
    
    const point = graph.getPointByClient(e.clientX, e.clientY)
    findNearestTagAndDrawGuide(draggedNode, point.x, point.y)
  })

  // 拖拽结束 - 添加连接（不断开原有连接）
  graph.on('node:dragend', async (e) => {
    if (!isDragging || !draggedNode) return
    
    isDragging = false
    const node = e.item
    const model = node.getModel()
    graph.setItemState(node, 'active', false)

    // 如果找到最近的 Tag 且是知识节点
    if (nearestTagNode && model.nodeType === 'knowledge') {
      const tagModel = nearestTagNode.getModel()
      const tagName = tagModel.label
      
      try {
        await ElMessageBox.confirm(
          `确定将 "${model.label}" 添加到标签 "${tagName}" 吗？`,
          '添加标签',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'info'
          }
        )
        
        // 添加标签（不删除原有标签）
        const response = await addKnowledgeTag(model.knowledgeId, tagName)
        if (response.code === 200) {
          ElMessage.success('标签添加成功')
          setTimeout(() => {
            loadData()
          }, 300)
        } else {
          ElMessage.error(response.message || '添加失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('添加标签失败:', error)
          ElMessage.error('添加失败')
        }
      }
    }

    // 清除引导线
    if (guideEdge && graph) {
      graph.removeItem(guideEdge)
      guideEdge = null
      nearestTagNode = null
    }
    
    draggedNode = null
  })
}

// ==================== 寻找最近的 Tag 并绘制引导线 ====================
const findNearestTagAndDrawGuide = (currentNode, x, y) => {
  if (!graph) return
  
  const nodes = graph.getNodes()
  const currentModel = currentNode.getModel()

  let minDistance = Infinity
  let tempNearest = null

  nodes.forEach(n => {
    const model = n.getModel()
    // 只寻找 Tag 类型的节点
    if (model.nodeType === 'tag') {
      const dist = Math.sqrt(
        Math.pow(model.x - x, 2) + Math.pow(model.y - y, 2)
      )
      if (dist < minDistance) {
        minDistance = dist
        tempNearest = n
      }
    }
  })

  // 如果距离小于 200，显示虚线（增大吸附范围）
  if (tempNearest && minDistance < 200) {
    nearestTagNode = tempNearest
    const tagModel = tempNearest.getModel()

    // 给最近的 Tag 添加高亮状态
    graph.getNodes().forEach(n => {
      if (n.getModel().nodeType === 'tag') {
        graph.clearItemStates(n, 'active')
      }
    })
    graph.setItemState(tempNearest, 'active', true)

    // 绘制或更新虚线
    if (!guideEdge) {
      guideEdge = graph.addItem('edge', {
        source: tagModel.id,
        target: currentModel.id,
        type: 'line',
        style: {
          lineDash: [5, 5],
          stroke: '#ff4d4f',
          lineWidth: 3,
          opacity: 0.8,
          shadowColor: 'rgba(255, 77, 79, 0.5)',
          shadowBlur: 10,
          endArrow: {
            path: G6.Arrow.triangle(10, 12, 0),
            fill: '#ff4d4f'
          }
        }
      })
    } else {
      graph.updateItem(guideEdge, {
        source: tagModel.id,
        target: currentModel.id
      })
    }
  } else {
    // 超出距离，移除虚线和高亮
    if (guideEdge) {
      graph.removeItem(guideEdge)
      guideEdge = null
    }
    if (nearestTagNode) {
      graph.clearItemStates(nearestTagNode, 'active')
    }
    nearestTagNode = null
  }
}

// ==================== 显示新建标签对话框 ====================
const showAddTagDialog = () => {
  tagForm.value.name = ''
  addTagDialogVisible.value = true
}

// ==================== 创建新标签 ====================
const handleCreateTag = async () => {
  if (!tagForm.value.name.trim()) {
    ElMessage.warning('请输入标签名称')
    return
  }
  
  try {
    const response = await createTag(tagForm.value.name)
    if (response.code === 200) {
      ElMessage.success('标签创建成功')
      addTagDialogVisible.value = false
      setTimeout(() => {
        loadData()
      }, 300)
    } else {
      ElMessage.error(response.message || '创建失败')
    }
  } catch (error) {
    console.error('创建标签失败:', error)
    ElMessage.error('创建失败')
  }
}

// ==================== 创建子标签 ====================
const handleCreateChildTag = async () => {
  if (!childTagForm.value.name.trim()) {
    ElMessage.warning('请输入子标签名称')
    return
  }
  
  try {
    const response = await createChildTag(childTagForm.value.parentTag, childTagForm.value.name)
    if (response.code === 200) {
      ElMessage.success('子标签创建成功')
      addChildTagDialogVisible.value = false
      setTimeout(() => {
        loadData()
      }, 300)
    } else {
      ElMessage.error(response.message || '创建失败')
    }
  } catch (error) {
    console.error('创建子标签失败:', error)
    ElMessage.error('创建失败')
  }
}

// ==================== 生命周期 ====================
onMounted(() => {
  loadData()
})

onUnmounted(() => {
  if (graph) {
    graph.destroy()
  }
})
</script>

<style scoped>
.graph-page {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
  overflow: hidden;
  padding: 5px;
}

/* 页面头部 */
.graph-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.header-content h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: var(--text-main);
  font-family: 'LXGW WenKai', sans-serif;
}

.header-content .desc {
  margin: 4px 0 0 0;
  font-size: 14px;
  color: var(--text-sub);
  font-family: 'LXGW WenKai', sans-serif;
}

.header-actions {
  display: flex;
  gap: 12px;
}

/* 主体区域 */
.graph-main {
  flex: 1;
  position: relative;
  overflow: hidden;
  min-height: 0;
  background: var(--bg-color);
  transition: background 0.3s ease;
}

.g6-canvas {
  width: 100%;
  height: 100%;
}

/* G6 画布样式优化 */
.graph-main :deep(canvas) {
  background: var(--bg-color);
  transition: background 0.3s ease;
}

/* 深色模式下的画布背景 */
:deep(html.dark) .graph-main {
  background: var(--bg-color);
}

/* 提示信息 */
.graph-tips {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  background: var(--glass-bg);
  padding: 10px 20px;
  border-radius: 20px;
  border: 1px solid rgba(0, 0, 0, 0.08);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  animation: tipsFadeIn 0.5s ease;
}

@keyframes tipsFadeIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

.graph-tips:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
  transform: translateX(-50%) translateY(-2px);
}

:deep(html.dark) .graph-tips {
  border: 1px solid var(--glass-border);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

:deep(html.dark) .graph-tips:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.5);
}

.graph-tips .el-text {
  display: flex;
  align-items: center;
  gap: 8px;
  font-family: 'LXGW WenKai', sans-serif;
  font-size: 13px;
}

.graph-tips .el-icon {
  animation: iconPulse 2s ease-in-out infinite;
}

@keyframes iconPulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.6;
  }
}

/* 响应式适配 */
@media (max-width: 768px) {
  .graph-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .header-actions {
    width: 100%;
  }
  
  .header-actions .el-button {
    flex: 1;
  }
  
  .graph-tips {
    left: 10px;
    right: 10px;
    transform: none;
    font-size: 12px;
  }
}
</style>