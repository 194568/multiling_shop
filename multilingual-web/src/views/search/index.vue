<template>
  <div class="search-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">{{ $t('common.home') }}</el-breadcrumb-item>
      <el-breadcrumb-item>{{ $t('common.productList') }}</el-breadcrumb-item>
    </el-breadcrumb>

    <div class="goods-list" v-loading="loading">
      <el-card 
        v-for="item in goodsList" 
        :key="item.id" 
        class="goods-card" 
        shadow="hover"
        @click="goToDetail(item.id)" 
      >
        <div class="goods-img">
          <img v-if="item.headerPic" :src="item.headerPic" />
          <span v-else>{{ $t('common.noData') }}</span>
        </div>
        <p class="goods-name">{{ currentLang === 'en' ? (item.goodsNameEn || item.goodsName) : item.goodsName }}</p>
        <p class="goods-price">￥ {{ item.price ? item.price.toFixed(2) : '0.00' }}</p>
      </el-card>
    </div>

    <el-empty 
      v-if="!loading && goodsList.length === 0" 
      :description="$t('common.noProductsInSearch')" 
    >
      <el-button type="primary" @click="$router.push('/')">{{ $t('common.backToHome') }}</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getGoodsList } from '@/api/goods'

const route = useRoute()
const router = useRouter()
const { locale } = useI18n()
const currentLang = computed(() => locale.value)
const loading = ref(false)
const goodsList = ref([])

// 🌟 核心：根据地址栏的参数，向后端发起精准查询！
const fetchGoods = async () => {
  loading.value = true
  try {
    // 1. 从地址栏提取 分类 ID 和 关键字
    const productType3Id = route.query.productType3Id
    const keyword = route.query.keyword // 🌟 新增：提取关键字

    // 2. 组装发给后端的参数
    const params = {
      pageNum: 1,
      pageSize: 20,
      isMarketable: 1 
    }

    if (productType3Id) {
      params.productType3Id = productType3Id
    }
    
    // 🌟 核心：如果有关键字，就把他当做商品名称(goodsName)传给后端
    // 注意：这里的属性名要根据你后端 DTO 接收的字段名来写，通常叫 goodsName 或者 keyword
    if (keyword) {
      params.goodsName = keyword 
    }

    // 3. 发送请求
    const res = await getGoodsList(params)
    goodsList.value = res.records || res.list || res || []
    
  } catch (error) {
    console.error('获取商品失败', error)
  } finally {
    loading.value = false
  }
}

const goToDetail = (id) => {
  router.push(`/goods/${id}`)
}

// 🌟 高级技巧：监听路由参数变化！
// 如果用户当前已经在搜索页，然后又在顶部导航栏点了一个新分类，页面不需要刷新，数据直接更新！
watch(() => route.query, () => {
  fetchGoods()
})

// 页面加载时执行一次
onMounted(() => {
  fetchGoods()
})
</script>

<style scoped>
.search-container { padding: 20px 0; max-width: 1200px; margin: 0 auto; }
.breadcrumb { margin-bottom: 30px; font-size: 14px; }

/* 完美复用首页的商品卡片样式 */
.goods-list { display: flex; flex-wrap: wrap; gap: 20px; min-height: 400px; }
.goods-card { width: calc(25% - 15px); text-align: center; cursor: pointer; transition: transform 0.3s; margin-bottom: 20px; border-radius: 8px; overflow: hidden; }
.goods-card:hover { transform: translateY(-5px); box-shadow: 0 8px 24px rgba(0,0,0,0.1) !important; }
.goods-img { height: 200px; display: flex; justify-content: center; align-items: center; margin-bottom: 10px; overflow: hidden; border-radius: 4px; background: #f5f7fa; }
.goods-img img { width: 100%; height: 100%; object-fit: cover; }
.goods-name { font-size: 14px; color: #303133; margin: 8px 12px; overflow: hidden; text-overflow: ellipsis; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; line-height: 1.4; height: 40px; }
.goods-price { color: #f56c6c; font-weight: bold; font-size: 18px; margin: 0 0 15px; }
</style>