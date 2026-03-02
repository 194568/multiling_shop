<template>
  <el-dialog
    :title="isEdit ? '修改管理员' : '新增管理员'"
    :model-value="modelValue"
    width="500px"
    @close="handleClose"
    @open="handleOpen"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="formData.username" placeholder="请输入用户名" />
      </el-form-item>
      
      <el-form-item label="密码" prop="password" v-if="!isEdit">
        <el-input v-model="formData.password" placeholder="请输入或随机生成密码">
           <template #append>
             <el-button @click="generatePassword">随机生成</el-button>
           </template>
        </el-input>
      </el-form-item>

      <el-form-item label="角色" prop="roleIds">
        <el-select v-model="formData.roleIds" multiple placeholder="请选择角色" style="width: 100%">
          <el-option
            v-for="item in roleOptions"
            :key="item.rid"
            :label="item.roleName"
            :value="item.rid"
          />
        </el-select>
      </el-form-item>
    </el-form>
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
      </span>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { addAdmin, updateAdmin } from '@/api/admin'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  roleOptions: {
    type: Array,
    default: () => []
  },
  adminData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref(null)
const loading = ref(false)

const isEdit = computed(() => !!props.adminData)

const formData = reactive({
  aid: undefined,
  username: '',
  password: '',
  roleIds: []
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能为空', trigger: 'blur' }],
  roleIds: [{ required: true, message: '请选择至少一个角色', trigger: 'change' }]
}

const generatePassword = () => {
  // 生成8位随机密码 (数字+小写字母)
  formData.password = Math.random().toString(36).slice(-8)
}

const handleOpen = () => {
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  
  if (props.adminData) {
    // 编辑模式
    formData.aid = props.adminData.aid
    formData.username = props.adminData.username
    formData.password = '' // 编辑不显示/修改密码
    // 提取角色ID
    if (props.adminData.roles && Array.isArray(props.adminData.roles)) {
      formData.roleIds = props.adminData.roles.map(r => r.rid)
    } else {
        formData.roleIds = []
    }
  } else {
    // 新增模式
    formData.aid = undefined
    formData.username = ''
    formData.roleIds = []
    generatePassword() // 默认生成一个随机密码
  }
}

const handleClose = () => {
  emit('update:modelValue', false)
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const data = { ...formData }
        
        if (isEdit.value) {
          // 修改模式下移除密码字段
          delete data.password
          await updateAdmin(data)
          ElMessage.success('修改成功')
        } else {
          await addAdmin(data)
          ElMessage.success('新增成功，初始密码为：' + data.password)
        }
        
        emit('success')
        handleClose()
      } catch (error) {
        console.error(error)
      } finally {
        loading.value = false
      }
    }
  })
}
</script>
