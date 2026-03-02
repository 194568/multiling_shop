<template>
  <el-dialog
    :title="dialogTitle"
    :model-value="modelValue"
    width="500px"
    @close="handleClose"
    @open="handleOpen"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="120px">
      <!-- 新增子类型模式：只读显示父级 -->
      <el-form-item label="父级类型" v-if="parentData">
        <el-input :model-value="parentData.name" disabled />
      </el-form-item>
      
      <!-- 修改模式：且非一级分类，允许选择新的父级 -->
      <el-form-item label="所属父级" v-if="isEdit && formData.level > 1" prop="parentId">
        <el-select 
          v-model="formData.parentId" 
          placeholder="请选择父级类型" 
          style="width: 100%"
          :loading="parentLoading"
        >
          <el-option
            v-for="item in parentOptions"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="商品类型名称" prop="name">
        <el-input v-model="formData.name" placeholder="请输入商品类型名称" />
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
import { addProductType, updateProductType, getProductTypeByLevel } from '@/api/productType'
import { ElMessage } from 'element-plus'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  // 编辑时的当前数据
  productTypeData: {
    type: Object,
    default: null
  },
  // 新增子类型时的父级数据
  parentData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref(null)
const loading = ref(false)
const parentLoading = ref(false)
const parentOptions = ref([])

const isEdit = computed(() => !!props.productTypeData)
const dialogTitle = computed(() => {
  if (isEdit.value) return '修改商品类型'
  if (props.parentData) return '新增子类型'
  return '新增一级商品类型'
})

const formData = reactive({
  id: undefined,
  name: '',
  parentId: 0,
  level: 1
})

const rules = {
  name: [{ required: true, message: '请输入商品类型名称', trigger: 'blur' }],
  parentId: [{ required: true, message: '请选择父级类型', trigger: 'change' }]
}

const fetchParentOptions = async (targetLevel) => {
  parentLoading.value = true
  try {
    const res = await getProductTypeByLevel(targetLevel)
    parentOptions.value = Array.isArray(res) ? res : (res.data || [])
  } catch (error) {
    console.error('Fetch parent options error:', error)
    ElMessage.error('获取父级列表失败')
  } finally {
    parentLoading.value = false
  }
}

const handleOpen = () => {
  if (formRef.value) {
    formRef.value.clearValidate()
  }
  parentOptions.value = [] // 重置选项
  
  if (props.productTypeData) {
    // 编辑模式
    formData.id = props.productTypeData.id
    formData.name = props.productTypeData.name
    formData.parentId = props.productTypeData.parentId
    formData.level = props.productTypeData.level

    // 如果是二级或三级分类，加载对应的父级列表
    if (formData.level > 1) {
      // 查询上一级的分类列表
      fetchParentOptions(formData.level - 1)
    }
  } else if (props.parentData) {
    // 新增子类型模式
    formData.id = undefined
    formData.name = ''
    formData.parentId = props.parentData.id
    formData.level = props.parentData.level + 1
  } else {
    // 新增一级类型模式
    formData.id = undefined
    formData.name = ''
    formData.parentId = 0
    formData.level = 1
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
          await updateProductType(data)
          ElMessage.success('修改成功')
        } else {
          await addProductType(data)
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
