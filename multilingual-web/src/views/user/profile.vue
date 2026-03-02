<template>
  <div class="profile-container">
    <el-card class="box-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button link @click="$router.push('/')" style="margin-right: 10px;">
              <el-icon><ArrowLeft /></el-icon> 返回首页
            </el-button>
            <span>⚙️ 个人信息设置</span>
          </div>
        </div>
      </template>

      <el-form 
        ref="formRef" 
        :model="userForm" 
        label-width="100px" 
        class="profile-form"
        v-loading="loading"
      >
        <el-form-item label="用户头像">
          <el-upload
            class="avatar-uploader"
            action="http://localhost:8080/common/upload" 
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
            name="file"
          >
            <img v-if="userForm.headPic" :src="userForm.headPic" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">点击图片更换头像 (支持 jpg/png，小于 2MB)</div>
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="userForm.username" disabled placeholder="登录账号不可修改" />
        </el-form-item>

        <el-form-item label="真实姓名">
          <el-input v-model="userForm.name" placeholder="请输入您的真实姓名" />
        </el-form-item>

        <el-form-item label="昵称">
          <el-input v-model="userForm.nickName" placeholder="请输入您的专属昵称" />
        </el-form-item>

        <el-form-item label="性别">
          <el-radio-group v-model="userForm.sex">
            <el-radio label="男">男</el-radio>
            <el-radio label="女">女</el-radio>
            <el-radio label="保密">保密</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="手机号码">
          <el-input v-model="userForm.phone" placeholder="请输入绑定的手机号码" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitUpdate" :loading="submitLoading">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { Plus, ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request' 
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

// 🌟 严格对应 t_shopping_user 表字段
const userForm = reactive({
  id: '',
  username: '',
  nickName: '',
  name: '',
  headPic: '',
  sex: '保密',
  phone: ''
})

const fetchUserProfile = async () => {
  loading.value = true
  try {
    const res = await request.get('/user/info')
    // 假设后端返回的数据在 res.data
    const data = res.data || res 
    Object.assign(userForm, data)
    // 🌟 同步更新 Store，防止页面刷新前 Header 信息不一致
    userStore.setUserInfo(userForm)
  } catch (error) {
    console.error('获取用户信息失败', error)
  } finally {
    loading.value = false
  }
}

const handleAvatarSuccess = (res) => {
  if (res.code === 200) {
    userForm.headPic = res.data // 🌟 接收后端传回来的图片 URL
    ElMessage.success('头像上传成功！')
  } else {
    ElMessage.error(res.msg || '头像上传失败')
  }
}

const beforeAvatarUpload = (file) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isJPGOrPNG) ElMessage.error('头像只能是 JPG/PNG 格式!')
  if (!isLt2M) ElMessage.error('头像大小不能超过 2MB!')
  return isJPGOrPNG && isLt2M
}

const submitUpdate = async () => {
  submitLoading.value = true
  try {
    await request.post('/shoppingUser/update', userForm)
    
    // 🌟 增强提示
    ElMessageBox.alert(
      '<div style="text-align: center; padding: 15px 0;">' +
        '<i class="el-icon-circle-check" style="font-size: 48px; color: #67c23a; margin-bottom: 10px;"></i>' +
        '<p style="font-size: 18px; font-weight: bold; color: #303133;">个人信息已更新</p>' +
        '<p style="color: #909399; font-size: 14px; margin-top: 5px;">您的最新资料已保存成功！</p>' +
      '</div>', 
      '操作成功', 
      {
        confirmButtonText: '我知道了',
        dangerouslyUseHTMLString: true,
        center: true,
        showIcon: false, // 我们自己画了大图标
        roundButton: true
      }
    )
    
    // 🌟 关键修改：更新成功后，立即更新全局 Store
    await fetchUserProfile()
    
  } catch (error) {
    console.error('修改失败', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchUserProfile()
})
</script>

<style scoped>
.profile-container { max-width: 800px; margin: 20px auto; }
.card-header { display: flex; align-items: center; justify-content: space-between; }
.header-left { display: flex; align-items: center; font-size: 18px; font-weight: bold; }
.profile-form { margin-top: 20px; }

/* 头像样式 */
.avatar-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 50%;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
  width: 120px;
  height: 120px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.avatar-uploader :deep(.el-upload:hover) { border-color: #ff6a00; }
.avatar-uploader-icon { font-size: 28px; color: #8c939d; }
.avatar { width: 120px; height: 120px; display: block; object-fit: cover; }
.upload-tip { font-size: 12px; color: #999; margin-top: 10px; }
</style>