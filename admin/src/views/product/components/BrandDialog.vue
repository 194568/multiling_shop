<template>
  <el-dialog
    :title="isEdit ? '修改品牌' : '新增品牌'"
    :model-value="modelValue"
    width="500px"
    @close="handleClose"
    @open="handleOpen"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
      <el-form-item label="品牌名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入品牌名称" />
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
import { addBrand, updateBrand } from '@/api/brand'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  brandData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref(null)
const loading = ref(false)

const isEdit = computed(() => !!props.brandData)

const formData = reactive({
  id: undefined,
  name: ''
})

const rules = {
  name: [{ required: true, message: '请输入品牌名称', trigger: 'blur' }]
}

const handleOpen = () => {
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  
  if (props.brandData) {
    // 编辑模式
    formData.id = props.brandData.id
    formData.name = props.brandData.name
  } else {
    // 新增模式
    formData.id = undefined
    formData.name = ''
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
          await updateBrand(data)
          ElMessage.success('修改成功')
        } else {
          await addBrand(data)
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
