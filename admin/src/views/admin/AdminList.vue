<template>
  <div class="app-container">
    <div class="header-actions">
      <h2>管理员管理</h2>
      <div>
        <el-button type="primary" @click="handleCreate">新增管理员</el-button>
        <el-button type="default" @click="handleRefresh">刷新</el-button>
      </div>
    </div>
    
    <el-card>
      <el-table :data="tableData" border stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="aid" label="编号" width="100" sortable />
        <el-table-column prop="username" label="用户名" width="150" />
        
        <el-table-column label="角色名">
          <template #default="scope">
            <template v-if="scope.row.roles && scope.row.roles.length > 0">
              <el-tag 
                v-for="(role, index) in scope.row.roles" 
                :key="index" 
                type="success" 
                style="margin-right: 5px; margin-bottom: 5px"
              >
                {{ role.roleName }}
              </el-tag>
            </template>
            <span v-else>暂无角色</span>
          </template>
        </el-table-column>
        
        <el-table-column label="权限名">
          <template #default="scope">
            <template v-if="getPermissionNames(scope.row.roles).length > 0">
              <el-tag 
                v-for="(pName, index) in getPermissionNames(scope.row.roles)" 
                :key="index" 
                type="info" 
                style="margin-right: 5px; margin-bottom: 5px"
              >
                {{ pName }}
              </el-tag>
            </template>
            <span v-else>暂无权限</span>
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

    <!-- 抽离出的弹窗组件 -->
    <AdminDialog 
      v-model="dialogVisible"
      :role-options="roleOptions"
      :admin-data="currentAdmin"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAdminList, deleteAdmin } from '@/api/admin'
import { getAllRoles } from '@/api/role'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminDialog from './components/AdminDialog.vue'

const tableData = ref([])
const loading = ref(false)
const roleOptions = ref([])

// 弹窗相关
const dialogVisible = ref(false)
const currentAdmin = ref(null)

// 提取权限名
const getPermissionNames = (roles) => {
  if (!roles || !Array.isArray(roles)) return []
  
  const permissions = new Set()
  roles.forEach(role => {
    if (role.permissions && Array.isArray(role.permissions)) {
      role.permissions.forEach(p => {
        if (p.permissionName) {
          permissions.add(p.permissionName)
        }
      })
    }
  })
  
  return Array.from(permissions)
}

const fetchData = async () => {
  loading.value = true
  try {
    const data = await getAdminList()
    if (Array.isArray(data)) {
      tableData.value = data
    } else {
      tableData.value = data.data || []
    }
  } catch (error) {
    console.error('Fetch error:', error)
    ElMessage.error('获取管理员列表失败')
  } finally {
    loading.value = false
  }
}

const fetchRoles = async () => {
  try {
    const res = await getAllRoles()
    roleOptions.value = Array.isArray(res) ? res : (res.data || [])
  } catch (error) {
    console.error('Fetch roles error:', error)
  }
}

const handleRefresh = () => {
  fetchData()
}

const handleCreate = () => {
  currentAdmin.value = null
  dialogVisible.value = true
  if (roleOptions.value.length === 0) fetchRoles()
}

const handleUpdate = (row) => {
  currentAdmin.value = JSON.parse(JSON.stringify(row)) // 简单深拷贝，防止污染
  dialogVisible.value = true
  if (roleOptions.value.length === 0) fetchRoles()
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除管理员 "${row.username}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdmin(row.aid)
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
  fetchRoles()
})
</script>
