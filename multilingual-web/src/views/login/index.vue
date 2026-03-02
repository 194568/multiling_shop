<template>
  <div class="login-container">
    <el-card class="login-card" shadow="always">
      <div class="logo">
        🛍️ <span>MultiShop</span>
      </div>
      <h2 class="title">{{ $t('common.login') }}</h2>
      
      <el-form 
        ref="formRef" 
        :model="loginForm" 
        :rules="rules" 
        label-position="top"
        @keyup.enter="doLogin"
      >
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="loginForm.username" 
            placeholder="请输入您的账号" 
            prefix-icon="User"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input 
            v-model="loginForm.password" 
            type="password" 
            placeholder="请输入密码" 
            prefix-icon="Lock"
            show-password 
          />
        </el-form-item>
        
        <el-button 
          type="primary" 
          class="login-btn" 
          :loading="loading" 
          @click="doLogin"
        >
          立即登录
        </el-button>
        
        <div class="actions">
          <el-button link @click="$router.push('/register')">没有账号？去注册</el-button>
          <el-divider direction="vertical" />
          <el-button link @click="$router.push('/')">先去逛逛 (回首页)</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
// 🌟 引入咱们之前封装好的 request 工具
import request from '@/utils/request'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)

// 表单绑定的数据
const loginForm = reactive({
  username: '',
  password: ''
})

// 表单校验规则
const rules = reactive({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
})

// 🌟 核心：执行真实登录逻辑
const doLogin = () => {
  // 1. 先校验表单填没填完
  formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 2. 发送请求给后端的 C端登录接口
        // 假设咱们后端的路径是 /user/login
        const res = await request.post('/user/login', loginForm)
        
        // 3. 登录成功！把后端返回的 Token 和 用户信息 存进浏览器
        // 这里的 res 对应你后端组装的那个 Map（包含 token, userId, nickName 等）
        if (res && res.token) {
          // 🌟 核心修复：必须调用 store 的 action 来更新状态，否则页面不会立刻响应
          userStore.setToken(res.token)
          userStore.setUserInfo(res)
          
          ElMessage.success('登录成功，欢迎回来！')
          
          // 4. 跳转回首页
          router.push('/')
        } else {
          ElMessage.error('登录异常：未获取到有效凭证')
        }
      } catch (error) {
        console.error('登录报错：', error)
        // 错误提示（如果你后端的全局异常处理返回了 msg，axios 拦截器那边如果没有直接报错，可以在这里处理）
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container { 
  height: 100vh; 
  display: flex; 
  justify-content: center; 
  align-items: center; 
  /* 加个漂亮的渐变背景 */
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.login-card { 
  width: 420px; 
  padding: 30px 20px; 
  border-radius: 12px; 
  box-shadow: 0 8px 20px rgba(0,0,0,0.1) !important;
}

.logo {
  text-align: center;
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}

.title { 
  text-align: center; 
  margin-bottom: 30px; 
  color: #303133;
  font-weight: 500;
}

.login-btn { 
  width: 100%; 
  margin-top: 20px; 
  height: 44px;
  font-size: 16px;
  border-radius: 6px;
}

.actions { 
  margin-top: 20px; 
  text-align: center; 
  color: #909399;
}
</style>