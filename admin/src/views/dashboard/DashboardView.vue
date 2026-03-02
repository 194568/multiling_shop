<template>
  <div class="welcome-card">
    <h1>欢迎回来，{{ authStore.userInfo?.nickName || authStore.userInfo?.name || '用户' }}！</h1>
    
    <div class="user-info-card">
      <h3>用户信息</h3>
      <div class="info-grid">
        <div class="info-item">
          <span class="label">用户ID：</span>
          <span class="value">{{ authStore.userInfo?.id }}</span>
        </div>
        <div class="info-item">
          <span class="label">用户名：</span>
          <span class="value">{{ authStore.userInfo?.name }}</span>
        </div>
        <div class="info-item">
          <span class="label">昵称：</span>
          <span class="value">{{ authStore.userInfo?.nickName }}</span>
        </div>
        <div class="info-item">
          <span class="label">角色：</span>
          <span class="value">{{ formatRoles(authStore.userInfo?.roles) }}</span>
        </div>
        <div class="info-item">
          <span class="label">权限：</span>
          <span class="value">{{ formatPermissions(authStore.userInfo?.permissions) }}</span>
        </div>
      </div>
    </div>
    
    <div class="action-buttons">
      <el-button type="primary" @click="goToDashboard">进入控制台</el-button>
      <el-button @click="refreshUserInfo">刷新用户信息</el-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()

// 格式化角色显示
const formatRoles = (roles) => {
  if (!roles) return '无'
  if (Array.isArray(roles)) {
    return roles.length > 0 ? roles.join(', ') : '无'
  }
  return roles
}

// 格式化权限显示
const formatPermissions = (permissions) => {
  if (!permissions) return '无'
  if (Array.isArray(permissions)) {
    return permissions.length > 0 ? permissions.join(', ') : '无'
  }
  return permissions
}

// 刷新用户信息
const refreshUserInfo = async () => {
  try {
    await authStore.getUserInfo()
    ElMessage.success('用户信息已刷新')
  } catch (error) {
    ElMessage.error('刷新失败：' + error.message)
  }
}

// 进入控制台
const goToDashboard = () => {
  ElMessage.info('您已在控制台首页')
}

// 页面加载时获取用户信息
onMounted(async () => {
  if (authStore.isAuthenticated && !authStore.userInfo) {
    try {
      await authStore.getUserInfo()
    } catch (error) {
      ElMessage.error('获取用户信息失败：' + error.message)
    }
  }
})
</script>

<style scoped>
.welcome-card {
  max-width: 800px;
  margin: 0 auto;
  padding: 30px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.welcome-card h1 {
  margin-bottom: 30px;
  color: #333;
  text-align: center;
}

.user-info-card {
  margin: 30px 0;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 6px;
}

.user-info-card h3 {
  margin-bottom: 20px;
  color: #409eff;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 15px;
}

.info-item {
  display: flex;
  padding: 10px 0;
  border-bottom: 1px solid #e4e7ed;
}

.info-item:last-child {
  border-bottom: none;
}

.label {
  font-weight: 500;
  color: #606266;
  min-width: 80px;
}

.value {
  color: #303133;
  word-break: break-all;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}
</style>
