<template>
  <el-dialog
    :title="isEdit ? '修改角色' : '新增角色'"
    :model-value="modelValue"
    width="500px"
    @close="handleClose"
    @open="handleOpen"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="角色名" prop="roleName">
        <el-input v-model="formData.roleName" placeholder="请输入角色名" />
      </el-form-item>
      
      <el-form-item label="描述" prop="roleDesc">
        <el-input v-model="formData.roleDesc" placeholder="请输入角色描述" />
      </el-form-item>

      <el-form-item label="权限" prop="permissionIds">
        <el-select 
          v-model="formData.permissionIds" 
          multiple 
          collapse-tags
          collapse-tags-tooltip
          placeholder="请选择权限" 
          style="width: 100%"
        >
          <el-option
            v-for="item in permissionOptions"
            :key="item.pid"
            :label="item.permissionName"
            :value="item.pid"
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
import { addRole, updateRole } from '@/api/role'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  permissionOptions: {
    type: Array,
    default: () => []
  },
  roleData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref(null)
const loading = ref(false)

const isEdit = computed(() => !!props.roleData)

const formData = reactive({
  rid: undefined,
  roleName: '',
  roleDesc: '',
  permissionIds: []
})

const rules = {
  roleName: [{ required: true, message: '请输入角色名', trigger: 'blur' }]
}

const handleOpen = () => {
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  
  if (props.roleData) {
    // 编辑模式
    formData.rid = props.roleData.rid
    formData.roleName = props.roleData.roleName
    formData.roleDesc = props.roleData.roleDesc
    // 提取权限ID
    if (props.roleData.permissions && Array.isArray(props.roleData.permissions)) {
      formData.permissionIds = props.roleData.permissions.map(p => p.pid)
    } else {
      formData.permissionIds = []
    }
  } else {
    // 新增模式
    formData.rid = undefined
    formData.roleName = ''
    formData.roleDesc = ''
    formData.permissionIds = []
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
          await updateRole(data)
          ElMessage.success('修改成功')
        } else {
          await addRole(data)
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
