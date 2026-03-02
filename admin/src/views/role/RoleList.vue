<template>
  <div class="app-container">
    <div class="header-actions">
      <h2>角色管理</h2>
      <div>
        <el-button type="primary" @click="handleCreate">新增角色</el-button>
        <el-button type="default" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    
    <el-card>
      <el-table :data="tableData" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="rid" label="编号" width="100" sortable />
        <el-table-column prop="roleName" label="角色名" width="150" />
        <el-table-column prop="roleDesc" label="描述" />
        
        <el-table-column label="权限">
          <template #default="scope">
            <template v-if="scope.row.permissions && scope.row.permissions.length > 0">
              <el-tag 
                v-for="(perm, index) in scope.row.permissions" 
                :key="index" 
                type="info" 
                style="margin-right: 5px; margin-bottom: 5px"
              >
                {{ perm.permissionName }}
              </el-tag>
            </template>
            <span v-else>无权限</span>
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

    <RoleDialog 
      v-model="dialogVisible"
      :permission-options="permissionOptions"
      :role-data="currentRole"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRoleList, deleteRole } from '@/api/role'
import { getAllPermissions } from '@/api/permission'
import { ElMessage, ElMessageBox } from 'element-plus'
import RoleDialog from './components/RoleDialog.vue'

const tableData = ref([])
const loading = ref(false)
const permissionOptions = ref([])

// 弹窗相关
const dialogVisible = ref(false)
const currentRole = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getRoleList()
    if (Array.isArray(data)) {
      tableData.value = data
    } else {
      tableData.value = data.data || []
    }
  } catch (error) {
    console.error('Fetch error:', error)
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

const fetchPermissions = async () => {
  try {
    const res = await getAllPermissions()
    permissionOptions.value = Array.isArray(res) ? res : (res.data || [])
  } catch (error) {
    console.error('Fetch permissions error:', error)
  }
}

const handleRefresh = () => {
  fetchData()
}

const handleCreate = () => {
  currentRole.value = null
  dialogVisible.value = true
  if (permissionOptions.value.length === 0) fetchPermissions()
}

const handleUpdate = (row) => {
  currentRole.value = JSON.parse(JSON.stringify(row))
  dialogVisible.value = true
  if (permissionOptions.value.length === 0) fetchPermissions()
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除角色 "${row.roleName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteRole(row.rid)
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
  fetchPermissions()
})
</script>
