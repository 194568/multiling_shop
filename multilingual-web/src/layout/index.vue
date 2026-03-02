<template>
  <div class="mall-layout">
    <el-container>
      <el-header class="header">
        <div class="header-content">
          <div class="logo" @click="goHome">
            🛍️ <span>MultiShop</span>
          </div>

          <div class="search-bar">
            <el-input 
              v-model="searchKeyword"
              :placeholder="$t('goods.search')" 
              class="input-with-select"
              clearable
              @keyup.enter="doSearch"
            >
              <template #append>
                <el-button @click="doSearch"><el-icon><Search /></el-icon></el-button>
              </template>
            </el-input>
          </div>

          <div class="user-actions">
            <el-button link @click="toggleLanguage">
              <el-icon><Switch /></el-icon> 
              {{ currentLang === 'zh' ? 'EN' : '中文' }}
            </el-button>
            
            <el-divider direction="vertical" />
            
            <template v-if="!isLogin">
              <el-button link @click="goLogin">{{ $t('common.login') }}</el-button>
              <el-button link @click="$router.push('/register')">{{ $t('common.register') }}</el-button>
            </template>
            
            <template v-else>
              <el-dropdown @command="handleUserCommand">
                <span class="user-dropdown-link">
                  <el-avatar 
                    :size="26" 
                    :src="userInfo.headPic || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" 
                    class="avatar"
                  />
                  {{ $t('common.welcome') }}，{{ userInfo.nickName || userInfo.username }}
                  <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">⚙️ {{ $t('common.profile') }}</el-dropdown-item>
                    <el-dropdown-item command="orders">📦 {{ $t('cart.myOrder') }}</el-dropdown-item>
                    <el-dropdown-item command="logout" divided>🚪 {{ $t('common.logout') }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            
            <el-divider direction="vertical" />
            
            <el-badge :value="cartTotal" :hidden="cartTotal === 0" class="cart-badge">
              <el-button type="primary" round @click="goCart">
                <el-icon><ShoppingCart /></el-icon> 
                {{ $t('common.cart') }}
              </el-button>
            </el-badge>
          </div>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view />
      </el-main>

      <el-footer class="footer">
        <div class="footer-content">
          <p>© 2026 Multi-Language Shopping Store. All rights reserved.</p>
          <p>基于 Vue 3 + Element Plus 构建</p>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user' 
import { storeToRefs } from 'pinia'
import { Search, Switch, ShoppingCart, ArrowDown } from '@element-plus/icons-vue'
import { getCartListApi } from '@/api/cart'

const router = useRouter()
const userStore = useUserStore()
const { locale } = useI18n()

// 🌟 核心：从 Pinia 提取响应式数据 (HTML里直接用，不需要再定义 ref)
const { isLogin, userInfo, cartTotal } = storeToRefs(userStore)

const currentLang = computed(() => locale.value)
const searchKeyword = ref('')

// 搜索逻辑
const doSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning(locale.value === 'en' ? 'Please enter a product name to search!' : '请输入要搜索的商品名称！')
    return
  }
  router.push({ 
    path: '/search', 
    query: { keyword: searchKeyword.value.trim() } 
  })
}

// 🌟 核心：初始化导航栏状态 (彻底抛弃手动读取 localStorage)
const initHeaderStatus = async () => {
  // 只要 Pinia 里判定已登录，咱们就去查购物车数量
  if (isLogin.value) {
    try {
      const res = await getCartListApi()
      // 调用 Pinia 的 action 来设置数字，而不是直接改 cartTotal.value
      userStore.setCartTotal(res ? res.length : 0)
    } catch (error) {
      console.error('获取购物车数量失败', error)
    }
  }
}

// 页面挂载时执行
onMounted(() => {
  initHeaderStatus()
})

// 切换语言逻辑
const toggleLanguage = () => {
  const targetLang = locale.value === 'zh' ? 'en' : 'zh'
  locale.value = targetLang
  localStorage.setItem('shop-lang', targetLang)
}

// 路由跳转
const goHome = () => router.push('/')
const goLogin = () => router.push('/login')
const goCart = () => {
  if (!isLogin.value) {
    ElMessage.warning('请先登录后查看购物车！')
    router.push('/login')
    return
  }
  router.push('/cart') 
}

// 🌟 处理用户下拉菜单点击 (使用 Pinia 的 logout 动作)
const handleUserCommand = (command) => {
  if (command === 'logout') {
    // 🌟 一句话搞定退出登录！彻底清理 token、用户信息和购物车数量
    userStore.logout() 
    ElMessage.success(locale.value === 'en' ? 'Logged out successfully' : '已安全退出')
    if (router.currentRoute.value.path !== '/') {
      router.push('/')
    }
  } else if (command === 'profile') {
    router.push('/user/profile')
  } else if (command === 'orders') {
    router.push('/order/list')
  }
}
</script>

<style scoped>
.mall-layout { min-height: 100vh; display: flex; flex-direction: column; background-color: #f5f7fa; }

/* 顶部导航样式 */
.header { background-color: #ffffff; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); position: sticky; top: 0; z-index: 1000; padding: 0; }
.header-content { width: 1200px; margin: 0 auto; height: 60px; display: flex; justify-content: space-between; align-items: center; }
.logo { font-size: 24px; font-weight: bold; color: #409EFF; cursor: pointer; display: flex; align-items: center; }
.search-bar { width: 400px; }
.user-actions { display: flex; align-items: center; gap: 10px; }

/* 用户下拉菜单样式 */
.user-dropdown-link { display: flex; align-items: center; cursor: pointer; color: #409EFF; font-size: 14px; outline: none; }
.user-dropdown-link .avatar { margin-right: 8px; border: 1px solid #ebeef5; }

.cart-badge { margin-left: 10px; }

/* 中间内容区样式 */
.main-content { width: 1200px; margin: 20px auto; flex: 1; background-color: #ffffff; border-radius: 8px; padding: 40px; min-height: 500px; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05); }

/* 底部样式 */
.footer { background-color: #2c3e50; color: #a6b7c9; text-align: center; padding: 20px 0; height: auto; }
.footer-content { width: 1200px; margin: 0 auto; font-size: 14px; line-height: 1.8; }
</style>