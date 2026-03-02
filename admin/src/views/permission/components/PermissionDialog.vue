<template>
  <el-dialog
    :title="isEdit ? '修改权限' : '新增权限'"
    :model-value="modelValue"
    width="500px"
    @close="handleClose"
    @open="handleOpen"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="权限名" prop="permissionName">
        <el-input v-model="formData.permissionName" placeholder="请输入权限名" />
      </el-form-item>
      
      <el-form-item label="接口地址" prop="url">
        <el-input v-model="formData.url" placeholder="请输入接口地址 (URL)" />
      </el-form-item>

      <el-form-item label="权限标识" prop="permissionExp">
        <el-input v-model="formData.permissionExp" placeholder="请输入权限标识 (如 user:add)" />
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
import { addPermission, updatePermission } from '@/api/permission'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  permissionData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref(null)
const loading = ref(false)

const isEdit = computed(() => !!props.permissionData)

const formData = reactive({
  pid: undefined,
  permissionName: '',
  url: '',
  permissionExp: ''
})

const rules = {
  permissionName: [{ required: true, message: '请输入权限名', trigger: 'blur' }],
  url: [{ required: true, message: '请输入接口地址', trigger: 'blur' }]
}

const handleOpen = () => {
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  
  if (props.permissionData) {
    // 编辑模式
    formData.pid = props.permissionData.pid
    formData.permissionName = props.permissionData.permissionName
    formData.url = props.permissionData.url
    formData.permissionExp = props.permissionData.permissionExp
  } else {
    // 新增模式
    formData.pid = undefined
    formData.permissionName = ''
    formData.url = ''
    formData.permissionExp = ''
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
          await updatePermission(data)
          ElMessage.success('修改成功')
        } else {
          await addPermission(data)
          ElMessage.success('新增成功')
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
