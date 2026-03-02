<template>
  <div class="app-container">
    <div class="header-actions">
      <h2>品牌管理</h2>
      <div>
        <el-button type="primary" @click="handleCreate">新增品牌</el-button>
        <el-button type="default" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    
    <el-card>
      <el-table :data="tableData" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="编号" width="100" sortable />
        <el-table-column prop="name" label="品牌名称" />
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleUpdate(scope.row)">修改</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <BrandDialog 
      v-model="dialogVisible"
      :brand-data="currentBrand"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getBrandList, deleteBrand } from '@/api/brand'
import { ElMessage, ElMessageBox } from 'element-plus'
import BrandDialog from './components/BrandDialog.vue'

const tableData = ref([])
const loading = ref(false)

// 弹窗相关
const dialogVisible = ref(false)
const currentBrand = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getBrandList()
    if (Array.isArray(data)) {
      tableData.value = data
    } else {
      tableData.value = data.data || []
    }
  } catch (error) {
    console.error('Fetch error:', error)
    ElMessage.error('获取品牌列表失败')
  } finally {
    loading.value = false
  }
}

const handleRefresh = () => {
  fetchData()
}

const handleCreate = () => {
  currentBrand.value = null
  dialogVisible.value = true
}

const handleUpdate = (row) => {
  currentBrand.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除品牌 "${row.name}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteBrand(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleSuccess = () => {
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>
