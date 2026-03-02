<template>
  <el-container class="home-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo-area">
          <span class="logo">Vue3后台管理系统</span>
        </div>
        <div class="user-info" v-if="authStore.userInfo">
          <el-avatar :size="32" :src="authStore.userInfo.avatar" class="avatar">
            {{ authStore.userInfo.name?.charAt(0) }}
          </el-avatar>
          <span class="username">{{ authStore.userInfo.nickName || authStore.userInfo.name }}</span>
          <el-button type="text" @click="handleLogout" class="logout-btn">退出登录</el-button>
        </div>
      </div>
    </el-header>
    
    <el-container class="main-container">
      <!-- 左侧侧边栏 -->
      <el-aside width="220px" class="aside">
        <el-menu
          router
          :default-active="$route.path"
          class="el-menu-vertical"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409eff"
          :unique-opened="true"
        >
          <el-menu-item index="/dashboard">
            <el-icon><Odometer /></el-icon>
            <span>首页</span>
          </el-menu-item>

          <el-sub-menu index="1">
            <template #title>
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/admin">管理员管理</el-menu-item>
            <el-menu-item index="/role">角色管理</el-menu-item>
            <el-menu-item index="/permission">权限管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="2">
            <template #title>
              <el-icon><Goods /></el-icon>
              <span>商品管理</span>
            </template>
            <el-menu-item index="/product/brand">品牌管理</el-menu-item>
            <el-menu-item index="/product/productType">商品类型管理</el-menu-item>
            <el-menu-item index="/product/specification">商品规格管理</el-menu-item>
            <el-menu-item index="/product/list">商品管理</el-menu-item>
            <el-menu-item index="/product/seckill">秒杀商品管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>

      <!-- 主内容区域 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { User, Odometer, Goods } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await authStore.logout()
    ElMessage.success('已退出登录')
  } catch (error) {
    // 用户取消退出
  }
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
.home-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #2b2f3a;
  color: white;
  height: 50px;
  line-height: 50px;
  padding: 0;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.logo-area {
  display: flex;
  align-items: center;
}

.logo {
  font-size: 18px;
  font-weight: bold;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.avatar {
  background-color: #409eff;
  color: white;
  font-size: 14px;
}

.username {
  font-size: 14px;
  color: #fff;
}

.logout-btn {
  color: #fff;
}
.logout-btn:hover {
  color: #409eff;
}

.main-container {
  flex: 1;
  overflow: hidden;
}

.aside {
  background-color: #304156;
  overflow-y: auto;
  transition: width 0.3s;
}

.el-menu-vertical {
  border-right: none;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
