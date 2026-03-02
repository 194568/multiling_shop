<template>
  <div class="app-container">
    <div class="header-actions">
      <h2>商品规格管理</h2>
      <div>
        <el-button type="primary" @click="handleCreate">新增规格</el-button>
        <el-button type="default" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    
    <el-card>
      <el-table :data="tableData" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="编号" width="100" sortable />
        <el-table-column prop="specName" label="规格名称" />
        <el-table-column prop="productTypeName" label="所属商品类型" />
        <el-table-column label="规格选项">
          <template #default="scope">
            <el-tag 
              v-for="(opt, idx) in scope.row.options" 
              :key="idx" 
              style="margin-right: 5px; margin-bottom: 5px;"
            >
              {{ opt.optionName }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleUpdate(scope.row)">修改</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <SpecificationDialog 
      v-model="dialogVisible"
      :specification-data="currentSpecification"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSpecificationList, deleteSpecification } from '@/api/specification'
import { ElMessage, ElMessageBox } from 'element-plus'
import SpecificationDialog from './components/SpecificationDialog.vue'

const tableData = ref([])
const loading = ref(false)

// 弹窗相关
const dialogVisible = ref(false)
const currentSpecification = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getSpecificationList()
    // 兼容不同的返回结构
    const list = Array.isArray(res) ? res : (res.list || res.records || res.data || [])
    tableData.value = list
  } catch (error) {
    console.error('Fetch error:', error)
    ElMessage.error('获取规格列表失败')
  } finally {
    loading.value = false
  }
}

const handleRefresh = () => {
  fetchData()
}

const handleCreate = () => {
  currentSpecification.value = null
  dialogVisible.value = true
}

const handleUpdate = (row) => {
  // 传递行数据到弹窗
  currentSpecification.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除规格 "${row.specName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteSpecification(row.id)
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

<style scoped>
.app-container {
  padding: 20px;
}
.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
</style>
