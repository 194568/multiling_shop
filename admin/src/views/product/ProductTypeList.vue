<template>
  <div class="app-container">
    <div class="header-actions">
      <h2>商品类型管理</h2>
      <div class="action-bar">
        <el-input 
          v-model="searchName" 
          placeholder="请输入类型名称搜索" 
          style="width: 200px; margin-right: 10px;"
          @keyup.enter="handleSearch"
          clearable
          @clear="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button type="success" @click="handleCreateRoot">新增一级商品类型</el-button>
        <el-button type="default" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    
    <el-card>
      <el-table 
        :key="refreshTable"
        :data="tableData" 
        border 
        style="width: 100%" 
        v-loading="loading"
        row-key="id"
        lazy
        :load="loadChildren"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
      >
        <el-table-column prop="name" label="商品类型名称" min-width="200" />
        <el-table-column prop="id" label="编号" width="100" />
        <el-table-column prop="level" label="层级" width="100">
          <template #default="scope">
            <el-tag :type="getLevelTagType(scope.row.level)">{{ scope.row.level }}级</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="scope">
            <el-button 
              size="small" 
              type="primary" 
              plain 
              @click="handleAddSub(scope.row)"
              v-if="scope.row.level < 3"
            >
              新增子类型
            </el-button>
            <el-button size="small" type="primary" @click="handleUpdate(scope.row)">修改</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <ProductTypeDialog 
      v-model="dialogVisible"
      :product-type-data="currentProductType"
      :parent-data="parentProductType"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getProductTypeList, getProductTypeChildren, deleteProductType, searchProductType } from '@/api/productType'
import { ElMessage, ElMessageBox } from 'element-plus'
import ProductTypeDialog from './components/ProductTypeDialog.vue'

const tableData = ref([])
const loading = ref(false)
const searchName = ref('')
const refreshTable = ref(0)
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 弹窗相关
const dialogVisible = ref(false)
const currentProductType = ref(null) 
const parentProductType = ref(null)

// 获取数据（分页/搜索）
const fetchData = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.currentPage,
      pageSize: pagination.pageSize
    }
    
    let res
    if (searchName.value && searchName.value.trim()) {
      // 搜索模式
      params.name = searchName.value.trim()
      res = await searchProductType(params)
    } else {
      // 普通模式（获取一级分类）
      res = await getProductTypeList(params)
    }

    // 兼容 PageHelper 的 list 字段
    if (res.list) {
      tableData.value = res.list
      pagination.total = res.total
    } else if (res.records) {
      tableData.value = res.records
      pagination.total = res.total
    } else if (Array.isArray(res)) {
      tableData.value = res
      pagination.total = res.length
    } else if (res.data && Array.isArray(res.data)) {
        tableData.value = res.data
        pagination.total = res.total || res.data.length
    } else {
        tableData.value = []
        pagination.total = 0
    }
  } catch (error) {
    console.error('Fetch error:', error)
    ElMessage.error('获取列表失败')
  } finally {
    loading.value = false
  }
}

// 懒加载子分类
const loadChildren = async (tree, treeNode, resolve) => {
  try {
    const res = await getProductTypeChildren(tree.id)
    const children = Array.isArray(res) ? res : (res.data || [])
    resolve(children)
  } catch (error) {
    console.error('Load children error:', error)
    resolve([])
  }
}

const handleSearch = () => {
  pagination.currentPage = 1 // 搜索时重置到第一页
  fetchData()
}

const handleRefresh = () => {
  refreshTable.value++
  fetchData()
}

const handleSizeChange = (val) => {
  pagination.pageSize = val
  fetchData()
}

const handleCurrentChange = (val) => {
  pagination.currentPage = val
  fetchData()
}

const handleCreateRoot = () => {
  currentProductType.value = null
  parentProductType.value = null
  dialogVisible.value = true
}

const handleAddSub = (row) => {
  currentProductType.value = null
  parentProductType.value = row
  dialogVisible.value = true
}

const handleUpdate = (row) => {
  currentProductType.value = { ...row }
  parentProductType.value = null 
  dialogVisible.value = true
}

const handleDelete = (row) => {
  const hasChildren = row.hasChildren
  const confirmMsg = hasChildren 
    ? `该类型 "${row.name}" 包含子类型，确定要删除吗？` 
    : `确定要删除商品类型 "${row.name}" 吗？`

  ElMessageBox.confirm(confirmMsg, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteProductType(row.id)
      ElMessage.success('删除成功')
      refreshTable.value++
      fetchData()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleSuccess = () => {
  refreshTable.value++
  fetchData()
}

const getLevelTagType = (level) => {
  const map = {
    1: '',
    2: 'success',
    3: 'warning'
  }
  return map[level] || 'info'
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.action-bar {
  display: flex;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
