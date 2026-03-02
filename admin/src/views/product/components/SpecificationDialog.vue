<template>
  <el-dialog
    :title="isEdit ? '修改规格' : '新增规格'"
    :model-value="modelValue"
    width="600px"
    @close="handleClose"
    @open="handleOpen"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="120px">
      <el-form-item label="规格名称" prop="specName">
        <el-input v-model="formData.specName" placeholder="请输入规格名称" />
      </el-form-item>
      
      <el-form-item label="所属商品类型" prop="productTypeId">
        <el-cascader
          v-model="formData.productTypeId"
          :options="productTypeOptions"
          :props="cascaderProps"
          placeholder="请选择商品类型"
          style="width: 100%"
          clearable
        />
      </el-form-item>

      <el-form-item label="规格选项">
        <div v-for="(item, index) in formData.options" :key="index" class="option-row">
          <el-input v-model="item.optionName" placeholder="选项值 (如: 红色)" style="width: 200px; margin-right: 10px;" />
          <el-button type="danger" circle size="small" @click="removeOption(index)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
        <el-button type="primary" plain size="small" @click="addOption" style="margin-top: 10px;">
          + 新增选项
        </el-button>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { addSpecification, updateSpecification } from '@/api/specification'
import { getProductTypeList, getProductTypeChildren, getProductTypeTree } from '@/api/productType'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  specificationData: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref(null)
const loading = ref(false)
const productTypeOptions = ref([]) // 用于存储级联选择器的选项数据

const isEdit = computed(() => !!props.specificationData)

const formData = reactive({
  id: undefined,
  specName: '',
  productTypeId: undefined,
  options: []
})

const rules = {
  specName: [{ required: true, message: '请输入规格名称', trigger: 'blur' }],
  productTypeId: [{ required: true, message: '请选择商品类型', trigger: 'change' }]
}

const cascaderProps = {
  emitPath: false, // 只返回选中节点的 value
  checkStrictly: true, // 允许选择任意一级的节点
  value: 'id',
  label: 'name',
  children: 'children'
}

// 递归加载所有分类数据（如果后端没有树形接口，可以使用此方法构建）
const fetchAllProductTypes = async () => {
  try {
    // 尝试直接获取树形结构
    const res = await getProductTypeTree()
    if (res.code === 200 || Array.isArray(res) || res.data) {
       productTypeOptions.value = Array.isArray(res) ? res : (res.data || [])
       return
    }
  } catch (e) {
    // 忽略错误，降级处理
    console.warn('Backend does not support getProductTypeTree, falling back to recursive fetch')
  }

  // 降级方案：递归获取（慎用，如果数据量大可能会慢）
  // 这里简化处理：先获取一级分类，展开时再加载（恢复 lazy 模式）或者一次性加载所有（如果知道层级不深）
  // 鉴于编辑回显问题，最好的方式是：
  // 1. 获取所有一级分类
  // 2. 如果是编辑模式，我们需要找到 productTypeId 对应的路径并加载相关节点。
  // 但由于不知道路径，这里我们只能尝试加载所有或者让用户重新选择。
  
  // 既然用户要求“正确显示”，最稳妥的方式是把 lazy: true 改回 false 并加载整个树。
  // 我们手动构建树：
  const rootRes = await getProductTypeList({ pageNum: 1, pageSize: 1000 })
  const roots = Array.isArray(rootRes) ? rootRes : (rootRes.list || rootRes.records || rootRes.data || [])
  
  // 递归获取子节点
  const buildTree = async (nodes) => {
    for (const node of nodes) {
      if (node.hasChildren || node.children) { // 假设 hasChildren 字段存在
         try {
           const childrenRes = await getProductTypeChildren(node.id)
           const children = Array.isArray(childrenRes) ? childrenRes : (childrenRes.data || [])
           if (children.length > 0) {
             node.children = children
             await buildTree(node.children)
           }
         } catch (e) {
           console.error(e)
         }
      }
    }
    return nodes
  }
  
  productTypeOptions.value = await buildTree(roots)
}

const handleOpen = async () => {
  if (formRef.value) {
    formRef.value.clearValidate()
  }

  // 加载分类数据
  await fetchAllProductTypes()

  if (props.specificationData) {
    // 编辑模式
    formData.id = props.specificationData.id
    formData.specName = props.specificationData.specName
    formData.productTypeId = props.specificationData.productTypeId
    // 深拷贝选项，防止修改影响原数据
    formData.options = props.specificationData.options 
      ? JSON.parse(JSON.stringify(props.specificationData.options)) 
      : []
  } else {
    // 新增模式
    formData.id = undefined
    formData.specName = ''
    formData.productTypeId = undefined
    formData.options = [{ optionName: '' }] // 默认给一个空选项
  }
}

const handleClose = () => {
  emit('update:modelValue', false)
}

const addOption = () => {
  formData.options.push({ optionName: '' })
}

const removeOption = (index) => {
  formData.options.splice(index, 1)
}

const handleSubmit = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      // 过滤空选项
      const validOptions = formData.options.filter(opt => opt.optionName && opt.optionName.trim())
      if (validOptions.length === 0) {
        ElMessage.warning('请至少填写一个规格选项')
        return
      }

      loading.value = true
      try {
        const data = {
          ...formData,
          options: validOptions
        }
        
        if (isEdit.value) {
          await updateSpecification(data)
          ElMessage.success('修改成功')
        } else {
          await addSpecification(data)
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

<style scoped>
.option-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
</style>
