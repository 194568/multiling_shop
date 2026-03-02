<template>
  <div class="goods-detail-container" v-loading="loading">
    <div class="header-nav">
      <el-page-header @back="router.back()" :content="$t('common.back')" title="" class="page-header" />
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">{{ $t('common.home') }}</el-breadcrumb-item>
        <el-breadcrumb-item>{{ $t('goods.detail') }}</el-breadcrumb-item>
        <el-breadcrumb-item v-if="goodsInfo">{{ currentLang === 'en' ? (goodsInfo.goodsNameEn || goodsInfo.goodsName) : goodsInfo.goodsName }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <el-card shadow="never" class="detail-card" v-if="goodsInfo">
      <el-row :gutter="60">
        <el-col :span="10">
          <div class="main-image">
            <el-image 
              :src="currentImage || goodsInfo.headerPic" 
              fit="contain" 
              class="img-box"
              :preview-src-list="[currentImage || goodsInfo.headerPic]"
            />
          </div>
          <div class="thumbnail-list">
            <div 
              v-for="(img, index) in goodsInfo.images" 
              :key="index"
              class="thumb-item"
              :class="{ active: currentImage === img.imageUrl }"
              @mouseover="currentImage = img.imageUrl"
            >
              <el-image :src="img.imageUrl" fit="cover" />
            </div>
          </div>
        </el-col>

        <el-col :span="14" class="info-area">
          <h1 class="goods-title">{{ currentLang === 'en' ? (goodsInfo.goodsNameEn || goodsInfo.goodsName) : goodsInfo.goodsName }}</h1>
          <p class="goods-caption">{{ currentLang === 'en' ? (goodsInfo.captionEn || goodsInfo.caption) : goodsInfo.caption }}</p>
          
          <div class="price-box">
            <span class="price-label">{{ $t('goods.discountPrice') }}</span>
            <span class="currency">￥</span>
            <span class="price-value">{{ goodsInfo.price?.toFixed(2) }}</span>
          </div>

          <div class="spec-area" v-if="specData.length > 0">
            <div class="spec-row" v-for="spec in specData" :key="spec.id">
              <span class="spec-label">{{ currentLang === 'en' ? (spec.specNameEn || spec.specName) : spec.specName }}</span>
              <div class="spec-options">
                <div 
                  v-for="opt in spec.options" 
                  :key="opt.id" 
                  class="spec-item"
                  :class="{ active: selectedSpec[spec.specName] === opt.id }"
                  @click="selectedSpec[spec.specName] = opt.id"
                >
                  {{ currentLang === 'en' ? (opt.optionNameEn || opt.optionName) : opt.optionName }}
                </div>
              </div>
            </div>
          </div>

          <div class="num-box">
            <span class="spec-label">{{ $t('goods.quantity') }}</span>
            <el-input-number v-model="buyNum" :min="1" :max="99" size="large" />
          </div>

          <div class="action-buttons">
            <el-button type="warning" size="large" class="cart-btn" @click="handleAddToCart">
              <el-icon><ShoppingCart /></el-icon> {{ $t('goods.addToCart') }}
            </el-button>
            <el-button type="danger" size="large" class="buy-btn">
              {{ $t('goods.buyNow') }}
            </el-button>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 商品介绍部分 -->
    <div class="intro-section" v-if="goodsInfo && goodsInfo.introduction">
       <div class="section-header">
         <span class="line"></span>
         <h3>{{ $t('goods.introduction') }}</h3>
         <span class="line"></span>
       </div>
       <div class="intro-content ql-editor" v-html="goodsInfo.introduction"></div>
    </div>

    <el-empty v-else-if="!loading" :description="$t('goods.paramsMissing')" />
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ShoppingCart } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import request from '@/utils/request' 
import { findByProductTypeId } from '@/api/specification'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addToCartApi } from '@/api/cart'

const buyNum = ref(1)
const router = useRouter()
const { t, locale } = useI18n()
const currentLang = computed(() => locale.value)

// 加入购物车
const handleAddToCart = async () => {
  // 校验有没有选全规格
  const specKeys = Object.keys(selectedSpec)
  if (specData.value.length > 0 && specKeys.length !== specData.value.length) {
    ElMessage.warning(t('goods.selectSpec'))
    return
  }

  // 2. 组装要发给后端的数据
  const cartData = {
    goodId: goodsInfo.value.id,
    goodsName: goodsInfo.value.goodsName,
    goodsNameEn: goodsInfo.value.goodsNameEn, // 🌟 补全英文名，确保购物车能多语言切换
    price: goodsInfo.value.price, 
    headerPic: currentImage.value,
    num: buyNum.value,
    
    specInfo: JSON.stringify(selectedSpec) 
  }

  try {
    // 3. 发送给后端
    await addToCartApi(cartData)
    // 🌟 增强提示：弹出确认框
    ElMessageBox.confirm(
      '<div style="text-align: center; padding: 10px 0;">' +
        `<p style="font-size: 16px; font-weight: bold; margin-bottom: 8px;">${t('goods.addedToCart')}</p>` +
        `<p style="color: #909399; font-size: 14px;">${t('goods.continueShopping')} / ${t('goods.goToCart')}</p>` +
      '</div>',
      t('common.success'),
      {
        confirmButtonText: t('goods.goToCart'),
        cancelButtonText: t('goods.continueShopping'),
        dangerouslyUseHTMLString: true,
        center: true,
        roundButton: true,
        confirmButtonClass: 'msg-confirm-btn', // 可在全局样式定义，或者利用 element 默认样式
        type: 'success',
      }
    )
      .then(() => {
        router.push('/cart')
      })
      .catch(() => {})
  } catch (error) {
    console.error('加入购物车失败', error)
  }
}

const route = useRoute()
const loading = ref(false)
const goodsInfo = ref(null)
const currentImage = ref('')

const specData = ref([]) 
const selectedSpec = reactive({})

//  组装商品专属规格的方法
const buildSpecs = async (categoryId, validOptionIds) => {
  if (!categoryId || !validOptionIds || validOptionIds.length === 0) return

  try {
    const res = await findByProductTypeId(categoryId)
    const allSpecs = res.data || res || []

    const filteredSpecs = []
    allSpecs.forEach(spec => {
      // 核心过滤逻辑：只保留被这件商品关联了的 option
      const validOptions = spec.options.filter(opt => validOptionIds.includes(opt.id))
      
      if (validOptions.length > 0) {
        filteredSpecs.push({
          ...spec,
          options: validOptions
        })
        // 自动帮用户默认选中该规格的第一个选项！体验拉满！
        selectedSpec[spec.specName] = validOptions[0].id
      }
    })
    
    specData.value = filteredSpecs
    console.log("过滤后的专属规格：", specData.value)
    console.log("默认选中的规格：", selectedSpec)
  } catch (error) {
    console.error('获取规格失败', error)
  }}

// 获取商品详情数据
const fetchGoodsDetail = async (id) => {
  loading.value = true
  try {
    // ⚠️ 确保这个路径对应你后端的详情接口
    const res = await request.get('/goods/getGoodsDetail', { params: { id } })
    goodsInfo.value = res.data || res
    
    // 默认展示画册的第一张图，如果没有就展示头图
    if (goodsInfo.value.images && goodsInfo.value.images.length > 0) {
      currentImage.value = goodsInfo.value.images[0].imageUrl
    } else {
      currentImage.value = goodsInfo.value.headerPic
    }

    if (goodsInfo.value.productType3Id && goodsInfo.value.optionIds) {
      // 防止 optionIds 里的数字变成了字符串
      const validIds = goodsInfo.value.optionIds.map(id => Number(id))
      await buildSpecs(goodsInfo.value.productType3Id, validIds)
    }
    
    console.log("拿到的商品详情：", goodsInfo.value)
  } catch (error) {
    console.error('获取详情失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // route.params.id 对应咱们马上要在路由配置里写的动态参数
  const goodsId = route.params.id 
  if (goodsId) {
    fetchGoodsDetail(goodsId)
  }
})
</script>

<style scoped>
.goods-detail-container { padding: 20px 0; max-width: 1200px; margin: 0 auto; }
.header-nav { display: flex; align-items: center; margin-bottom: 25px; gap: 20px; }
.page-header { margin-right: auto; }
.breadcrumb { font-size: 14px; }
.detail-card { border-radius: 12px; border: none; overflow: visible; }

.main-image { width: 100%; height: 450px; border: 1px solid #f2f2f2; border-radius: 8px; overflow: hidden; margin-bottom: 20px; display: flex; align-items: center; justify-content: center; background: #fff; }
.img-box { width: 100%; height: 100%; }

.thumbnail-list { display: flex; gap: 12px; overflow-x: auto; padding-bottom: 5px; }
.thumb-item { width: 70px; height: 70px; border: 2px solid #eee; border-radius: 6px; cursor: pointer; overflow: hidden; transition: all 0.2s; }
.thumb-item.active { border-color: #ff6a00; }
.thumb-item:hover { border-color: #ff6a00; }
.thumb-item .el-image { width: 100%; height: 100%; }

.info-area { padding-left: 20px; }
.goods-title { font-size: 26px; font-weight: 700; color: #303133; margin-top: 0; margin-bottom: 12px; line-height: 1.3; }
.goods-caption { color: #909399; font-size: 14px; margin-bottom: 25px; }

.price-box { background: linear-gradient(90deg, #fff5f2 0%, #fff 100%); padding: 15px 0; margin-bottom: 30px; display: flex; align-items: baseline; border-radius: 8px; }
.price-label { color: #909399; margin-right: 10px; font-size: 14px; }
.currency { color: #ff5000; font-size: 20px; font-weight: bold; }
.price-value { color: #ff5000; font-size: 36px; font-weight: bold; font-family: 'Arial', sans-serif; }

.spec-area { margin-bottom: 30px; padding: 20px 0; border-top: 1px solid #f0f0f0; border-bottom: 1px solid #f0f0f0; }
.spec-row { display: flex; align-items: flex-start; margin-bottom: 20px; }
.spec-row:last-child { margin-bottom: 0; }
.spec-label { width: 60px; color: #909399; font-size: 14px; line-height: 34px; flex-shrink: 0; }
.spec-options { flex: 1; display: flex; flex-wrap: wrap; gap: 12px; }

/* 自定义规格按钮样式，替代 el-radio-button */
.spec-item {
  padding: 6px 20px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  color: #606266;
  transition: all 0.2s;
  font-size: 13px;
  background: #fff;
}
.spec-item:hover { border-color: #ff6a00; color: #ff6a00; }
.spec-item.active { border-color: #ff6a00; color: #ff6a00; background-color: #fff0e6; position: relative; }

.num-box { margin-bottom: 40px; display: flex; align-items: center; }

.action-buttons { display: flex; gap: 20px; }
.action-buttons .el-button { 
  height: 54px; 
  font-size: 18px; 
  border-radius: 8px; 
  padding: 0 50px;
  font-weight: bold;
}
.cart-btn { background-color: #ffae00; border-color: #ffae00; color: #fff; }
.cart-btn:hover { background-color: #ffbf33; border-color: #ffbf33; }
.buy-btn { background: linear-gradient(90deg, #ff9000 0%, #ff5000 100%); border: none; }

/* 商品介绍 */
.intro-section { margin-top: 40px; background: #fff; border-radius: 12px; padding: 40px; box-shadow: 0 4px 12px rgba(0,0,0,0.04); }
.section-header { display: flex; align-items: center; justify-content: center; margin-bottom: 30px; }
.section-header h3 { margin: 0 20px; font-size: 20px; color: #303133; font-weight: 600; }
.section-header .line { width: 60px; height: 1px; background: #dcdfe6; }

.intro-content { line-height: 1.8; color: #606266; font-size: 16px; overflow: hidden; }
.intro-content :deep(img) { max-width: 100%; height: auto !important; display: block; margin: 20px auto; border-radius: 8px; }
.intro-content :deep(p) { margin-bottom: 1em; }
</style>