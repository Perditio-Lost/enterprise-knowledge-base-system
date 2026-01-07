<template>
  <div class="graph-container">
    <div class="toolbar">
      <div v-if="isEditMode" class="mode-indicator">
        正在编辑节点: {{ editingNodeId }} (拖拽以连接 Tag)
        <button @click="exitEditMode">退出编辑</button>
      </div>
      <div v-else>双击节点进入编辑模式 | 双击连线删除 | 点击Tag高亮</div>
    </div>

    <div ref="mountNode" class="g6-canvas"></div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, onUnmounted } from 'vue';
import G6, { Graph, INode, IEdge, IG6GraphEvent } from '@antv/g6';

// --- 1. 模拟数据 (基于你的 SQL 结构) ---
const mockData = {
  nodes: [
    // Tags (type='Tag')
    { id: '1', label: '后端开发', type: 'Tag' },
    { id: '2', label: '数据库', type: 'Tag' },
    { id: '3', label: '前端技术', type: 'Tag' },
    // Nodes (type='Node')
    { id: '101', label: 'PostgreSQL 优化', type: 'Node' },
    { id: '102', label: 'Vue3 原理', type: 'Node' },
    { id: '103', label: 'G6 可视化', type: 'Node' },
    { id: '104', label: 'Redis 缓存', type: 'Node' },
    { id: '105', label: 'Docker 部署', type: 'Node' },
  ],
  lines: [
    // nodeup 必须是 Tag
    { id: 'l1', nodeup: '1', nodedown: '101' },
    { id: 'l2', nodeup: '2', nodedown: '101' },
    { id: 'l3', nodeup: '3', nodedown: '102' },
    { id: 'l4', nodeup: '3', nodedown: '103' },
    { id: 'l5', nodeup: '2', nodedown: '104' },
    { id: 'l6', nodeup: '1', nodedown: '105' },
  ]
};

// --- 2. 状态定义 ---
const mountNode = ref<HTMLElement | null>(null);
let graph: Graph | null = null;
const isEditMode = ref(false);
const editingNodeId = ref<string | null>(null);
let guideEdge: IEdge | null = null; // 虚线引导线
let nearestTagNode: INode | null = null; // 最近的 Tag 节点

// --- 3. 初始化图谱 ---
const initGraph = () => {
  if (!mountNode.value) return;

  const width = mountNode.value.scrollWidth;
  const height = mountNode.value.scrollHeight || 600;

  // 转换数据格式为 G6 格式
  const data = {
    nodes: mockData.nodes.map(n => ({
      id: n.id,
      label: n.label,
      dataType: n.type, // 自定义属性，用于判断 Tag/Node
      // 样式配置：Tag 更大更显眼
      size: n.type === 'Tag' ? 50 : 30,
      style: {
        fill: n.type === 'Tag' ? '#4b3ca8' : '#2b2b2b',
        stroke: n.type === 'Tag' ? '#7c66d9' : '#555',
        lineWidth: n.type === 'Tag' ? 2 : 1,
      },
      labelCfg: {
        style: {
          fill: '#ccc',
          fontSize: n.type === 'Tag' ? 14 : 12,
        }
      }
    })),
    edges: mockData.lines.map(l => ({
      id: l.id,
      source: l.nodeup,
      target: l.nodedown,
      style: {
        stroke: '#555',
        endArrow: true, // 有向图箭头
      }
    }))
  };

  graph = new G6.Graph({
    container: mountNode.value,
    width,
    height,
    modes: {
      default: ['drag-canvas', 'zoom-canvas', 'drag-node'],
      edit: ['drag-canvas', 'zoom-canvas'], // 编辑模式下手动控制节点拖拽
    },
    layout: {
      type: 'gForce', // 强力导向布局，不仅有斥力还有重力
      preventOverlap: true,
      nodeSize: 40,
      linkDistance: 150,
      nodeStrength: 1000,
      edgeStrength: 200,
    },
    defaultNode: {
      type: 'circle',
    },
    defaultEdge: {
      type: 'line', // 或者 'quadratic' 曲线
      style: {
        stroke: '#777',
        lineWidth: 1
      }
    }
  });

  graph.data(data);
  graph.render();

  bindEvents();
};

// --- 4. 事件绑定与交互逻辑 ---
const bindEvents = () => {
  if (!graph) return;

  // 4.1 点击 Tag 高亮相连节点
  graph.on('node:click', (e: IG6GraphEvent) => {
    if (isEditMode.value) return; // 编辑模式下禁用

    const node = e.item as INode;
    const model = node.getModel();

    // 重置所有状态
    graph?.getNodes().forEach(n => {
      graph?.clearItemStates(n, 'active');
      graph?.clearItemStates(n, 'inactive');
    });
    graph?.getEdges().forEach(edge => {
      graph?.clearItemStates(edge, 'active');
      graph?.clearItemStates(edge, 'inactive');
    });

    if (model.dataType === 'Tag') {
      // 设置当前 Tag 为 active
      graph?.setItemState(node, 'active', true);

      // 找到所有连接的边和邻居
      const edges = node.getEdges();
      edges.forEach(edge => {
        graph?.setItemState(edge, 'active', true);
        const source = edge.getSource();
        const target = edge.getTarget();
        if (source.getID() === node.getID()) {
          graph?.setItemState(target, 'active', true);
        } else {
          graph?.setItemState(source, 'active', true);
        }
      });
    }
  });

  // 4.2 双击线删除
  graph.on('edge:dblclick', (e: IG6GraphEvent) => {
    const edge = e.item as IEdge;
    const confirmDelete = confirm('确定要删除这条连线吗？');
    if (confirmDelete && graph) {
      graph.removeItem(edge);
    }
  });

  // 4.3 双击节点进入修改模式
  graph.on('node:dblclick', (e: IG6GraphEvent) => {
    const node = e.item as INode;
    enterEditMode(node);
  });

  // 4.4 编辑模式下的拖拽逻辑 (手动实现)
  let isDragging = false;

  graph.on('node:dragstart', (e: IG6GraphEvent) => {
    if (!isEditMode.value) return;
    const node = e.item as INode;
    if (node.getID() !== editingNodeId.value) return; // 只能拖拽正在编辑的节点
    isDragging = true;
  });

  graph.on('node:drag', (e: IG6GraphEvent) => {
    if (!isEditMode.value || !isDragging || !graph) return;
    const node = e.item as INode;
    const model = node.getModel();

    // 更新节点位置
    model.x = e.x;
    model.y = e.y;
    node.updatePosition({ x: e.x, y: e.y });

    // 寻找最近的 Tag 节点
    findNearestTagAndDrawGuide(node);
  });

  graph.on('node:dragend', (e: IG6GraphEvent) => {
    if (!isEditMode.value || !isDragging) return;
    isDragging = false;

    // 如果有找到最近的 Tag，弹出确认框
    if (nearestTagNode && graph) {
      const tagModel = nearestTagNode.getModel();
      const nodeModel = (e.item as INode).getModel();

      // 检查是否已经存在连接 (避免重复边)
      const existingEdges = (e.item as INode).getEdges();
      const hasConnection = existingEdges.some(edge => {
        return edge.getSource().getID() === tagModel.id && edge.getTarget().getID() === nodeModel.id;
      });

      if (!hasConnection) {
        const confirmConnect = confirm(`是否将 "${nodeModel.label}" 连接到 Tag: "${tagModel.label}"?`);
        if (confirmConnect) {
          graph.addItem('edge', {
            source: tagModel.id,
            target: nodeModel.id,
            style: { stroke: '#555', endArrow: true }
          });
        }
      }
    }

    // 清除引导线
    if (guideEdge && graph) {
      graph.removeItem(guideEdge);
      guideEdge = null;
      nearestTagNode = null;
    }
  });
};

// --- 5. 辅助逻辑 ---

const enterEditMode = (node: INode) => {
  if (!graph) return;
  isEditMode.value = true;
  editingNodeId.value = node.getID();

  // 锁定其他节点 (通过设置 fx, fy 固定位置，或者 simply 不响应 drag)
  graph.getNodes().forEach(n => {
    if (n.getID() !== node.getID()) {
      const model = n.getModel();
      // 在力导向图中，设置 fx/fy 可以固定节点
      model.fx = model.x;
      model.fy = model.y;

      // 视觉上变暗
      graph?.updateItem(n, {
        style: { opacity: 0.3 }
      });
    } else {
      // 当前节点高亮
      graph?.updateItem(n, {
        style: { stroke: '#ff0000', lineWidth: 3 }
      });
    }
  });

  // 切换图模式，禁用默认的 drag-node，使用我们在事件里手写的 drag 逻辑
  graph.setMode('edit');
};

const exitEditMode = () => {
  if (!graph) return;
  isEditMode.value = false;
  editingNodeId.value = null;

  // 恢复所有节点
  graph.getNodes().forEach(n => {
    const model = n.getModel();
    // 解锁位置
    model.fx = null;
    model.fy = null;

    // 恢复样式
    graph?.updateItem(n, {
      style: {
        opacity: 1,
        lineWidth: model.dataType === 'Tag' ? 2 : 1,
        stroke: model.dataType === 'Tag' ? '#7c66d9' : '#555',
      }
    });
  });

  graph.setMode('default');
};

const findNearestTagAndDrawGuide = (currentNode: INode) => {
  if (!graph) return;
  const nodes = graph.getNodes();
  const currentModel = currentNode.getModel();

  let minDistance = Infinity;
  let tempNearest: INode | null = null;

  nodes.forEach(n => {
    const model = n.getModel();
    // 只寻找 Tag 类型的节点，且不是自己
    if (model.dataType === 'Tag' && n.getID() !== currentModel.id) {
      const dist = Math.sqrt(
          Math.pow((model.x as number) - (currentModel.x as number), 2) +
          Math.pow((model.y as number) - (currentModel.y as number), 2)
      );
      if (dist < minDistance) {
        minDistance = dist;
        tempNearest = n;
      }
    }
  });

  // 如果距离小于一定阈值 (比如 200)，显示虚线
  if (tempNearest && minDistance < 200) {
    nearestTagNode = tempNearest;
    const tagModel = tempNearest.getModel();

    // 绘制或更新虚线
    if (!guideEdge) {
      guideEdge = graph.addItem('edge', {
        source: tagModel.id,
        target: currentModel.id,
        style: {
          lineDash: [4, 4],
          stroke: '#ff0000',
          lineWidth: 2
        }
      }) as IEdge;
    } else {
      guideEdge.update({
        source: tagModel.id,
        target: currentModel.id
      });
    }
  } else {
    // 超出距离，移除虚线
    if (guideEdge) {
      graph.removeItem(guideEdge);
      guideEdge = null;
    }
    nearestTagNode = null;
  }
};

onMounted(() => {
  initGraph();
});

onUnmounted(() => {
  if (graph) {
    graph.destroy();
  }
});
</script>

<style scoped>
.graph-container {
  width: 100%;
  height: 100vh;
  position: relative;
  background-color: #111; /* Obsidian 深色背景 */
  overflow: hidden;
}

.toolbar {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 9;
  color: #ccc;
  background: rgba(0,0,0,0.6);
  padding: 10px;
  border-radius: 4px;
  pointer-events: none; /* 让鼠标事件穿透到 Canvas */
}

.toolbar button {
  pointer-events: auto; /* 按钮可以点击 */
  background: #4b3ca8;
  border: none;
  color: white;
  padding: 5px 10px;
  margin-left: 10px;
  cursor: pointer;
}

.g6-canvas {
  width: 100%;
  height: 100%;
}
</style>