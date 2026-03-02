<template>
  <el-dialog
    :title="isEdit ? '修改商品' : '新增商品'"
    :model-value="modelValue"
    width="800px"
    @close="handleClose"
    @open="handleOpen"
  >
    <el-form ref="formRef" :model="formData" :rules="rules" label-width="120px">
      <el-form-item label="商品名称" prop="goodsName">
        <el-input v-model="formData.goodsName" placeholder="请输入商品名称" />
      </el-form-item>
      
      <el-form-item label="副标题" prop="caption">
        <el-input v-model="formData.caption" placeholder="请输入副标题" />
      </el-form-item>

      <el-form-item label="商品品牌" prop="brandId">
        <el-select v-model="formData.brandId" placeholder="请选择品牌" clearable>
          <el-option
            v-for="item in brandList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-form-item label="商品分类" prop="categoryIds">
         <el-cascader
          v-model="formData.categoryIds"
          :options="productTypeOptions"
          :props="{ value: 'id', label: 'name', children: 'children' }"
          placeholder="请选择商品分类"
          clearable
          @change="handleCategoryChange"
        />
      </el-form-item>

      <el-form-item 
        v-for="spec in specList" 
        :key="spec.id" 
        :label="spec.specName"
      >
        <el-checkbox-group v-model="formData.optionIds">
          <el-checkbox 
            v-for="opt in spec.options" 
            :key="opt.id" 
            :label="opt.id"
          >
            {{ opt.optionName }}
          </el-checkbox>
        </el-checkbox-group>
      </el-form-item>
      

      <el-form-item label="商品价格" prop="price">
        <el-input-number v-model="formData.price" :precision="2" :step="0.1" :min="0" />
      </el-form-item>

      <el-form-item label="上架状态" prop="isMarketable">
        <el-switch v-model="formData.isMarketable" :active-value="1" :inactive-value="0" />
      </el-form-item>
      
      <el-form-item label="商品图片" prop="headerPic">
        <el-upload
          class="avatar-uploader"
          action="#"
          :show-file-list="false"
          :http-request="handleUpload"
          :before-upload="beforeAvatarUpload"
        >
          <div v-if="formData.headerPic" class="image-preview">
            <img :src="formData.headerPic" class="avatar" />
            <div class="image-actions" @click.stop>
               <el-icon @click.stop="handleRemovePic"><Delete /></el-icon>
            </div>
          </div>
          <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </el-upload>
      </el-form-item>

      <el-form-item label="商品画册" prop="images">
        <el-upload
          v-model:file-list="albumFileList"
          action="#"
          list-type="picture-card"
          :http-request="handleAlbumUpload"
          :on-remove="handleAlbumRemove"
          :on-preview="handlePictureCardPreview"
        >
          <el-icon><Plus /></el-icon>
        </el-upload>
        <el-dialog v-model="previewVisible">
          <img w-full :src="previewImageUrl" alt="Preview Image" style="width: 100%" />
        </el-dialog>
      </el-form-item>

      <el-form-item label="商品介绍" prop="introduction">
        <el-input type="textarea" v-model="formData.introduction" placeholder="请输入商品介绍" :rows="4" />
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
import { ref, reactive, computed, nextTick, watch } from 'vue'
import { Plus, Delete } from '@element-plus/icons-vue'
import { addProduct, updateProduct, getGoodsById } from '@/api/goods'
import { uploadFile } from '@/api/common'
import { getBrandList } from '@/api/brand'
import { getProductTypeTree } from '@/api/productType'
import { ElMessage } from 'element-plus'
import { findByProductTypeId } from '@/api/specification'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  productData: {
    type: Object,
    default: null
  }
})

const specList = ref([])

const isEchoing = ref(false)

// 🌟 2. 根据分类查规格的方法
const fetchSpecs = async (categoryId) => {
  if (!categoryId) {
    specList.value = []
    return
  }
  try {
    const res = await findByProductTypeId(categoryId)
    const data = res.code === 200 ? res.data : (res.data || res || [])
    specList.value = data

    console.log("真实规格数据：", JSON.parse(JSON.stringify(specList.value)))
  } catch (error) {
    console.error('获取规格失败', error)
  }
}


const emit = defineEmits(['update:modelValue', 'success'])

const formRef = ref(null)
const loading = ref(false)
const brandList = ref([])
const productTypeOptions = ref([])
const albumFileList = ref([])
const previewVisible = ref(false)
const previewImageUrl = ref('')

const updateImages = () => {
    formData.images = []; // 先清空车厢
  
  albumFileList.value.forEach(f => {
    let finalUrl = '';

    // 情况A：因为我们在上面强行替换了，或者这是回显的老图片，所以 f.url 就是真网址
    if (f.url && f.url.startsWith('http')) {
      finalUrl = f.url;
    } 
    // 情况B：双保险，万一在 response 里
    else if (typeof f.response === 'string' && f.response.startsWith('http')) {
      finalUrl = f.response;
    } 
    else if (f.response && f.response.data) {
      finalUrl = f.response.data;
    }

    // 只要拿到了真网址，就塞进数组里发给后端！
    if (finalUrl) {
      formData.images.push({
        imageTitle: f.name || '商品画册图',
        imageUrl: finalUrl
      });
    }
  });
}

// 监听文件列表变化，实时同步到 formData.images
watch(albumFileList, () => {
  updateImages()
}, { deep: true })



const isEdit = computed(() => !!props.productData)

const formData = reactive({
  id: undefined,
  goodsName: '',
  caption: '',
  brandId: undefined,
  productType1Id: undefined,
  productType2Id: undefined,
  productType3Id: undefined,
  categoryIds: [],
  price: 0,
  isMarketable: 0,
  headerPic: '',
  images: [],
  introduction: '',
  optionIds: []
})

const handleCategoryChange = async (val) => {
  if (isEchoing.value) {
    console.log('拦截了 Cascader 的幽灵触发！')
    return 
  }
  console.log('Category changed (handleCategoryChange):', val)
  if (val && val.length === 3) {
    const categoryId = val[2]
    formData.productType3Id = categoryId // 顺手把分类ID存进表单
    fetchSpecs(categoryId) // 去查规格
  } else {
    // 没选全或者清空了分类
    specList.value = []
  }
  // ⚠️ 极其重要：只要分类变了，以前勾选的选项全作废，必须清空！
  formData.optionIds = []
}

const fetchBrandList = async () => {
  try {
    const res = await getBrandList()
    if (Array.isArray(res)) {
      brandList.value = res
    } else if (res.data && Array.isArray(res.data)) {
      brandList.value = res.data
    } else {
      brandList.value = []
    }
  } catch (error) {
    console.error('获取品牌列表失败', error)
  }
}

const fetchProductTypeTree = async () => {
  try {
    const res = await getProductTypeTree()
    if (Array.isArray(res)) {
      productTypeOptions.value = res
    } else if (res.data && Array.isArray(res.data)) {
      productTypeOptions.value = res.data
    } else {
      productTypeOptions.value = []
    }
  } catch (error) {
    console.error('获取商品分类失败', error)
  }
}

const findPath = (tree, targetId) => {
  for (const node of tree) {
    if (node.id === targetId) {
      return [node.id]
    }
    if (node.children && node.children.length > 0) {
      const path = findPath(node.children, targetId)
      if (path) {
        return [node.id, ...path]
      }
    }
  }
  return null
}

const handleOpen = async () => {
  if (formRef.value) {
    formRef.value.clearValidate()
  }

  isEchoing.value = true

  // 确保数据已加载
  if (brandList.value.length === 0) await fetchBrandList()
  
  // 强制刷新分类树，确保数据最新
  await fetchProductTypeTree()
  
  if (props.productData) {
    // 编辑模式，准备回填数据
    let targetData = { ...props.productData }

    if (targetData.productType3Id) {
      await fetchSpecs(targetData.productType3Id)
    } else {
    // 新增模式，重置数据
    // ... 保持原有清空逻辑 ...
    specList.value = [] // 🌟 新增：新增时清空规格墙
  }

    // 调用详情接口获取完整数据（特别是图片列表）
    try {
      const res = await getGoodsById(props.productData.id)
      const detail = res.data || res
      if (Array.isArray(detail)) {
         targetData.images = detail // 如果直接返回图片数组
      } else if (detail && typeof detail === 'object') {
         if (detail.images) {
             targetData.images = detail.images // 如果返回的是包含 images 属性的对象
         }
         if (detail.headerPic && !targetData.headerPic) {
             targetData.headerPic = detail.headerPic
         }
         if (detail.optionIds && Array.isArray(detail.optionIds)) {
            targetData.optionIds = detail.optionIds.map(id => Number(id))
        }
      }
    } catch (error) {
      console.error('获取商品图片失败，将使用列表数据回显', error)
    }

    // 回填数据
    Object.keys(formData).forEach(key => {
      if (targetData[key] !== undefined) {
        formData[key] = targetData[key]
      }
    })
    // 特殊处理 id，防止漏掉
    formData.id = targetData.id
    
    // 处理分类回显
    // 如果后端 VO 中没有返回完整的 productType1Id 和 productType2Id，尝试从树中查找路径
    let ids = []
    if (targetData.productType1Id && targetData.productType2Id && targetData.productType3Id) {
       ids = [
         Number(targetData.productType1Id),
         Number(targetData.productType2Id),
         Number(targetData.productType3Id)
       ]
    } else if (targetData.productType3Id) {
       // 尝试反查路径
       const path = findPath(productTypeOptions.value, Number(targetData.productType3Id))
       if (path) {
         ids = path
       }
    }
    
    formData.categoryIds = ids
    
    // 处理画册回显
    if (targetData.images && Array.isArray(targetData.images)) {
      albumFileList.value = targetData.images.map(img => ({ 
        name: img.imageTitle || img.imageUrl, 
        url: img.imageUrl 
      }))
    } else {
      albumFileList.value = []
    }
    nextTick(() => {
        formData.categoryIds = ids // 赋值给级联选择器
        
        // 延迟 300 毫秒，等级联选择器的 @change 动画和事件彻底“安静”下来，再解除警报
        setTimeout(() => {
            isEchoing.value = false // 🔓 解锁
        }, 300)
    })
  } else {
    // 新增模式，重置数据
    formData.id = undefined
    formData.goodsName = ''
    formData.caption = ''
    formData.brandId = undefined
    formData.productType1Id = undefined
    formData.productType2Id = undefined
    formData.productType3Id = undefined
    formData.price = 0
    formData.isMarketable = 0
    formData.headerPic = ''
    formData.images = []
    formData.introduction = ''
    formData.optionIds = []
    formData.categoryIds = []
    albumFileList.value = []

    specList.value = []
    isEchoing.value = false
  }
}

const handleClose = () => {
  emit('update:modelValue', false)
}

const handleUpload = async (options) => {
  try {
    const res = await uploadFile(options.file)
    let realUrl = ''
    if (typeof res === 'string') {
      realUrl = res
    } else if (res && (res.code === 200 || res.code === '200')) {
      realUrl = res.data
    } else {
      // 兜底方案
      realUrl = res.url || res.data || ''
    }

    if (realUrl) {
      // 1. 赋值给表单，触发 v-if 显示图片
      formData.headerPic = realUrl 
      
      // 2. 🌟 极其重要：通知 el-upload 组件内部“上传已结束”，解除它的卡死状态
      options.onSuccess(realUrl) 
      
      ElMessage.success('上传成功')
    } else {
      ElMessage.error('未能成功提取图片地址')
      options.onError(new Error('URL提取失败'))
    }
  } catch (error) {
    console.error('头图上传异常', error)
    options.onError(error)
  }
}

const beforeAvatarUpload = (rawFile) => {
  const isValidType = ['image/jpeg', 'image/png', 'image/gif'].includes(rawFile.type)
  const isLt2M = rawFile.size / 1024 / 1024 < 2

  if (!isValidType) {
    ElMessage.error('上传图片只能是 JPG/PNG/GIF 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('上传图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleRemovePic = () => {
  formData.headerPic = ''
}

const handleAlbumUpload = async (options) => {
  try {
    const res = await uploadFile(options.file)
    
    // 1. 提取出干净的网址 (根据你刚才的 JSON，这里绝对能拿到 http...)
    const realUrl = (res.code === 200 || res.code === '200') ? res.data : res;

    // 2. 🌟 暴力破解：去文件列表里找出这个刚传完的文件，直接把它的假 url 换成真 url！
    const fileItem = albumFileList.value.find(f => f.uid === options.file.uid)
    if (fileItem) {
      fileItem.url = realUrl; // 彻底消灭 blob:，变成真正的 http://...
      fileItem.status = 'success';
    }

    options.onSuccess(realUrl)
    ElMessage.success('画册图片上传成功')
  } catch (error) {
    console.error('画册上传失败', error)
    options.onError(error)
  }
}

const handleAlbumRemove = (uploadFile, uploadFiles) => {
  // uploadFiles 是移除后的列表
  albumFileList.value = uploadFiles
  updateImages()
}

const handlePictureCardPreview = (uploadFile) => {
  previewImageUrl.value = uploadFile.url
  previewVisible.value = true
}

const handleSubmit = () => {
  // 再次确保 images 是最新的
  updateImages()
  
  // 处理分类 ID
  if (formData.categoryIds && formData.categoryIds.length > 0) {
    formData.productType1Id = formData.categoryIds[0] || null
    formData.productType2Id = formData.categoryIds[1] || null
    formData.productType3Id = formData.categoryIds[2] || null
  }

  formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const data = { ...formData }
        
        if (isEdit.value) {
          await updateProduct(data)
          ElMessage.success('修改成功')
        } else {
          await addProduct(data)
          ElMessage.success('新增成功')
        }
        
        emit('success')
        handleClose()
      } catch (error) {
        console.error(error)
        // ElMessage.error('操作失败') // request.js 统一处理了错误
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}

.image-preview {
  position: relative;
  width: 178px;
  height: 178px;
  overflow: hidden;
}

.image-actions {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  opacity: 0;
  transition: opacity 0.3s;
  color: #fff;
  font-size: 20px;
}

.image-preview:hover .image-actions {
  opacity: 1;
}

.image-actions .el-icon {
    cursor: pointer;
}
</style>

<style>
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}
</style>
