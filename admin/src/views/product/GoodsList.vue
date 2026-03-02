<template>
  <div class="app-container">
    <el-card class="filter-container" shadow="never">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="输入搜索">
          <el-input v-model="query.goodsName" placeholder="商品名称" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item label="商品品牌">
          <el-select v-model="query.brandId" placeholder="请选择品牌" clearable filterable>
            <el-option
              v-for="item in brandList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="商品分类">
           <el-cascader
            v-model="query.productType3Id"
            :options="productTypeOptions"
            :props="{ value: 'id', label: 'name', children: 'children', emitPath: false, checkStrictly: true }"
            placeholder="请选择商品分类"
            clearable
          />
        </el-form-item>
        <el-form-item label="上架状态">
          <el-select v-model="query.isMarketable" placeholder="全部" clearable style="width: 120px;">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="content-container" shadow="never">
      <div class="operate-container">
        <el-button type="primary" @click="handleAdd">添加商品</el-button>
      </div>

      <el-table :data="tableData" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="编号" width="80" align="center" />
        <el-table-column label="商品图片" width="120" align="center">
          <template #default="scope">
            <el-image style="width: 80px; height: 80px" :src="scope.row.headerPic" fit="contain" v-if="scope.row.headerPic">
              <template #error>
                <div class="image-slot">
                  <el-icon><icon-picture /></el-icon>
                </div>
              </template>
            </el-image>
            <span v-else>暂无图片</span>
          </template>
        </el-table-column>
        <el-table-column label="商品名称" min-width="150">
          <template #default="scope">
            <p>{{ scope.row.goodsName }}</p>
            <p style="color: #909399; font-size: 12px">{{ scope.row.caption }}</p>
          </template>
        </el-table-column>
        <el-table-column label="品牌/分类" width="150">
          <template #default="scope">
            <p>品牌: {{ scope.row.brandName }}</p>
            <p>分类: {{ scope.row.productTypeName }}</p>
          </template>
        </el-table-column>
        <el-table-column label="价格/货号" width="120" align="center">
          <template #default="scope">
            <p>价格: ￥{{ scope.row.price }}</p>
            <!-- 货号暂时不展示，或者看有没有其他字段 -->
          </template>
        </el-table-column>
        <el-table-column label="标签" width="140" align="center">
          <template #default="scope">
            <p>
              上架: 
              <el-switch 
                v-model="scope.row.isMarketable" 
                :active-value="1" 
                :inactive-value="0" 
                inline-prompt
                active-text="是"
                inactive-text="否"
                @change="handleStatusChange(scope.row)" 
              />
            </p>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" @click="handleUpdate(scope.row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          @size-change="handleSearch"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <GoodsDialog
      v-model="dialogVisible"
      :product-data="currentProduct"
      @success="handleSuccess"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getProductList, deleteProduct, updateProductStatus } from '@/api/goods'
import { getBrandList } from '@/api/brand'
import { getProductTypeTree } from '@/api/productType'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture as IconPicture } from '@element-plus/icons-vue'
import GoodsDialog from './components/GoodsDialog.vue'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const brandList = ref([])
const productTypeOptions = ref([])

const query = reactive({
  goodsName: '',
  brandId: undefined,
  productType3Id: undefined,
  isMarketable: undefined,
  pageNum: 1,
  pageSize: 10
})

// 弹窗相关
const dialogVisible = ref(false)
const currentProduct = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getProductList(query)
    // 兼容多种返回结构
    if (res.data && Array.isArray(res.data.list)) {
        tableData.value = res.data.list
        total.value = res.data.total || res.data.totalCount || 0
    } else if (res.list && Array.isArray(res.list)) { // 用户反馈的结构
         tableData.value = res.list
         total.value = res.total || res.totalCount || res.list.length // 如果没有 total，暂时用 list.length
    } else if (Array.isArray(res)) { // 如果直接返回数组
         tableData.value = res
         total.value = res.length
    } else if (res.data && Array.isArray(res.data)) { 
         tableData.value = res.data
         total.value = res.total || res.data.length
    } else if (res.rows) { 
         tableData.value = res.rows
         total.value = res.total
    } else {
        tableData.value = []
        total.value = 0
    }
  } catch (error) {
    console.error('获取商品列表失败', error)
    tableData.value = []
  } finally {
    loading.value = false
  }
}

const fetchBrandList = async () => {
  try {
    const res = await getBrandList()
    // 兼容数组直接返回或包裹在 data 字段中的情况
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

const handleSearch = () => {
  query.pageNum = 1
  fetchData()
}

const handleReset = () => {
  query.goodsName = ''
  query.brandId = undefined
  query.productType3Id = undefined
  query.isMarketable = undefined
  handleSearch()
}

const handleAdd = () => {
  currentProduct.value = null
  dialogVisible.value = true
}

const handleUpdate = (row) => {
  currentProduct.value = JSON.parse(JSON.stringify(row))
  dialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要删除商品 "${row.goodsName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteProduct(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  })
}

const handleStatusChange = async (row) => {
  try {
    await updateProductStatus(row.id, row.isMarketable)
    ElMessage.success('修改状态成功')
  } catch (error) {
    row.isMarketable = row.isMarketable === 1 ? 0 : 1 // 恢复
    console.error(error)
  }
}

const handleSuccess = () => {
  fetchData()
}

onMounted(() => {
  fetchData()
  fetchBrandList()
  fetchProductTypeTree()
})
</script>

<style scoped>
.app-container {
  padding: 20px;
}
.filter-container {
  margin-bottom: 20px;
}
.operate-container {
  margin-bottom: 20px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
