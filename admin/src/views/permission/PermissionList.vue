<template>
  <div class="app-container">
    <div class="header-actions">
      <h2>权限管理</h2>
      <div>
        <el-button type="primary" @click="handleCreate">新增权限</el-button>
        <el-button type="default" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    
    <el-card>
      <el-table :data="tableData" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="pid" label="编号" width="100" sortable />
        <el-table-column prop="permissionName" label="权限名" width="180" />
        <el-table-column prop="url" label="接口地址" />
        <el-table-column prop="permissionExp" label="权限标识">
          <template #default="scope">
            <el-tag v-if="scope.row.permissionExp" type="warning" size="small">{{ scope.row.permissionExp }}</el-tag>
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

    <PermissionDialog 
      v-model="dialogVisible"
      :permission-data="currentPermission"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPermissionList, deletePermission } from '@/api/permission'
import { ElMessage, ElMessageBox } from 'element-plus'
import PermissionDialog from './components/PermissionDialog.vue'

const tableData = ref([])
const loading = ref(false)

// 弹窗相关
const dialogVisible = ref(false)
const currentPermission = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getPermissionList()
    if (Array.isArray(data)) {
      tableData.value = data
    } else {
      tableData.value = data.data || []
    }
  } catch (error) {
    console.error('Fetch error:', error)
    ElMessage.error('获取权限列表失败')
  } finally {
    loading.value = false
  }
}

const handleRefresh = () => {
  fetchData()
}

const handleCreate = () => {
  currentPermission.value = null
  dialogVisible.value = true
}

const handleUpdate = (row) => {
  currentPermission.value = JSON.parse(JSON.stringify(row))
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除权限 "${row.permissionName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deletePermission(row.pid)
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
