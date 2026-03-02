<template>
  <div class="register-container">
    <el-card class="register-card" shadow="hover">
      <div class="logo">🛍️ MultiShop 注册</div>
      
      <el-form 
        ref="registerRef" 
        :model="registerForm" 
        :rules="registerRules" 
        label-width="0" 
        size="large"
      >
        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名 (用于登录)" :prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号码" :prefix-icon="Iphone" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="请输入密码 (至少6位)" 
            :prefix-icon="Lock" 
            show-password 
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="请再次确认密码" 
            :prefix-icon="Lock" 
            show-password 
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" class="register-btn" :loading="loading" @click="doRegister">
            立即注册
          </el-button>
        </el-form-item>

        <div class="login-link">
          已有账号？ <el-button link type="primary" @click="$router.push('/login')">去登录</el-button>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Iphone } from '@element-plus/icons-vue'
import { registerApi } from '@/api/user' // 引入刚写的 api

const router = useRouter()
const registerRef = ref(null)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

// 🌟 自定义密码一致性校验
const validateConfirmPassword = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致!'))
  } else {
    callback()
  }
}

// 🌟 严谨的表单验证规则
const registerRules = reactive({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的11位手机号码', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
})

const doRegister = () => {
  registerRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 只把后端需要的字段传过去
        const dataToSend = {
          username: registerForm.username,
          password: registerForm.password,
          phone: registerForm.phone
        }
        await registerApi(dataToSend)
        ElMessage.success('注册成功！即将为您跳转到登录页...')
        // 延迟一秒跳转，给用户看成功提示的时间
        setTimeout(() => {
          router.push('/login')
        }, 1500)
      } catch (error) {
        console.error('注册失败', error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.register-container {
  height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f0f2f5;
  background-image: url('https://gw.alipayobjects.com/zos/rmsportal/TVYTbAXWheQpRcWDaLio.svg');
  background-repeat: no-repeat;
  background-position: center 110px;
  background-size: 100%;
}
.register-card { width: 400px; padding: 20px; border-radius: 10px; }
.logo { text-align: center; font-size: 24px; font-weight: bold; color: #409EFF; margin-bottom: 30px; }
.register-btn { width: 100%; font-size: 16px; border-radius: 8px; }
.login-link { text-align: center; margin-top: 15px; font-size: 14px; color: #606266; }
</style>