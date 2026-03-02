<template>
  <div class="home-container">
    
    <div class="home-top">
      
      <!-- 🌟 左侧分类树菜单 -->
      <div class="category-menu" @mouseleave="handleMouseLeaveMenu">
        <ul class="menu-list">
          <li 
            v-for="(item, index) in productTypeTree" 
            :key="item.id" 
            class="menu-item"
            :class="{ active: activeIndex === index }"
            @mouseenter="activeIndex = index"
          >
            <span class="item-name">{{ currentLang === 'en' ? (item.nameEn || item.name) : item.name }}</span>
            <el-icon><ArrowRight /></el-icon>
          </li>
        </ul>
      </div>

      <!-- 🌟 独立的子菜单面板，移出 overflow:hidden 的区域 -->
      <div 
        class="sub-menu-panel" 
        v-show="activeIndex !== null"
        @mouseenter="cancelCloseTimer"
        @mouseleave="handleMouseLeavePanel"
      >
        <template v-if="currentSubMenu">
          <div class="sub-category-row" v-for="sub in currentSubMenu.children" :key="sub.id">
            <div class="sub-title">
              {{ currentLang === 'en' ? (sub.nameEn || sub.name) : sub.name }} <el-icon><ArrowRight /></el-icon>
            </div>
            <div class="sub-links">
              <span 
                class="leaf-link" 
                v-for="leaf in (sub.children || [])" 
                :key="leaf.id"
                @click="goToSearch(leaf.id)"
              >
                {{ currentLang === 'en' ? (leaf.nameEn || leaf.name) : leaf.name }}
              </span>
            </div>
          </div>
          <el-empty v-if="!currentSubMenu.children || currentSubMenu.children.length === 0" :description="$t('home.noSubCategories')" :image-size="60" />
        </template>
      </div>

      <div class="banner-area">
        <el-carousel height="420px" trigger="click">
          <el-carousel-item v-for="item in 4" :key="item">
            <h3 class="banner-text">🔥 {{ $t('home.bannerText') }} {{ item }}</h3>
          </el-carousel-item>
        </el-carousel>
      </div>
      
    </div>

    <h2 class="section-title">
      <span class="title-text">🔥 {{ $t('home.hotProducts') }}</span>
      <span class="title-sub">{{ $t('home.hotProductsSub') }}</span>
    </h2>

    <div class="goods-list" v-loading="loading">
      <el-card 
        v-for="item in goodsList" 
        :key="item.id" 
        class="goods-card" 
        shadow="hover"
        @click="goToDetail(item.id)" 
        :body-style="{ padding: '0px' }"
      >
        <div class="goods-img">
          <img v-if="item.headerPic" :src="item.headerPic" loading="lazy" />
          <span v-else>{{ $t('common.noData') }}</span>
        </div>
        
        <div class="card-body">
           <p class="goods-name" :title="currentLang === 'en' ? (item.goodsNameEn || item.goodsName) : item.goodsName">
             {{ currentLang === 'en' ? (item.goodsNameEn || item.goodsName || $t('home.unknownProduct')) : (item.goodsName || $t('home.unknownProduct')) }}
           </p>
           
           <div class="bottom-info">
             <p class="goods-price">
               <span class="currency">￥</span>{{ item.price ? item.price.toFixed(2) : '0.00' }}
             </p>
             <span class="buy-btn">{{ $t('home.buyNow') }} ></span>
           </div>
        </div>
      </el-card>
    </div>
    <el-empty v-if="!loading && goodsList.length === 0" :description="$t('home.noProducts')" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n' 
import { ArrowRight } from '@element-plus/icons-vue' 
import { getGoodsList } from '@/api/goods'
import { getProductTypeTreeApi } from '@/api/productType' 

const router = useRouter()
const { locale } = useI18n() 
const currentLang = computed(() => locale.value) 

const goodsList = ref([])
const loading = ref(false)
const productTypeTree = ref([]) 
const activeIndex = ref(null)

// 计算当前应该显示的子菜单数据
const currentSubMenu = computed(() => {
  if (activeIndex.value === null) return null
  return productTypeTree.value[activeIndex.value]
})

// 处理鼠标交互，防止子菜单闪烁或无法进入
let closeTimer = null

const handleMouseLeaveMenu = () => {
  // 延迟关闭，给用户时间移动到 sub-menu-panel
  closeTimer = setTimeout(() => {
    activeIndex.value = null
  }, 100)
}

const cancelCloseTimer = () => {
  if (closeTimer) {
    clearTimeout(closeTimer)
    closeTimer = null
  }
}

const handleMouseLeavePanel = () => {
  activeIndex.value = null
}


const fetchProductTypeTree = async () => {
  try {
    const res = await getProductTypeTreeApi()
    let treeData = []
    if (Array.isArray(res)) {
      treeData = res
    } else if (res && Array.isArray(res.data)) {
      treeData = res.data
    }
    productTypeTree.value = treeData
  } catch (error) {
    console.error('获取分类树失败', error)
  }
}

const goToSearch = (productTypeId) => {
  console.log("准备跳转去搜索，分类ID:", productTypeId)
  router.push({ 
    path: '/search', 
    query: { productType3Id: productTypeId } 
  })
}

const goToDetail = (id) => {
  if (!id) return
  router.push(`/goods/${id}`)
}

const fetchGoods = async () => {
  loading.value = true
  try {
    const res = await getGoodsList({
      pageNum: 1,
      pageSize: 12, 
      isMarketable: 1 
    })
    goodsList.value = res.records || res.list || res || []
  } catch (error) {
    console.error('获取商品失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchProductTypeTree()
  fetchGoods()
})
</script>
<style scoped>
.home-container { max-width: 1200px; margin: 0 auto; padding-top: 20px; }

/* 🌟 顶部左右结构 */
.home-top { display: flex; gap: 15px; margin-bottom: 40px; height: 420px; position: relative; }

/* 🌟 左侧分类树菜单 */
.category-menu { width: 240px; background-color: #fff; color: #333; height: 100%; border-radius: 8px; position: relative; box-shadow: 0 4px 12px rgba(0,0,0,0.05); border: 1px solid #ebeef5; z-index: 200; overflow: hidden; }
.menu-list { 
  list-style: none; 
  padding: 10px 0; 
  margin: 0; 
  height: 100%; 
  overflow-y: auto; /* 允许纵向滚动 */
  box-sizing: border-box; 
  display: block; 
  scrollbar-width: none; /* Firefox 隐藏滚动条 */
  -ms-overflow-style: none;  /* IE 10+ 隐藏滚动条 */
}
.menu-list::-webkit-scrollbar { 
  display: none; /* Chrome Safari 隐藏滚动条 */
}

.menu-item { padding: 0 20px; height: 42px; display: flex; justify-content: space-between; align-items: center; cursor: pointer; transition: all 0.2s ease; position: static; }
.menu-item:hover { background-color: #fff0e6; color: #ff6a00; font-weight: bold; }
.menu-item.active { background-color: #fff0e6; color: #ff6a00; }
.item-name { font-size: 14px; font-weight: 500; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; flex: 1; margin-right: 10px; }

/* 🌟 悬浮超大子面板 (独立出来，不再受 menu-list overflow 影响) */
.sub-menu-panel { 
  position: absolute; 
  top: 0; 
  left: 240px; /* 紧贴菜单右侧 */
  width: 700px; /* 超宽大面板 */
  height: 100%; /* 跟随父容器高度 */
  min-height: 420px; 
  max-height: 420px; 
  background-color: #fff; 
  color: #333; 
  box-shadow: 4px 0 16px rgba(0,0,0,0.1); 
  z-index: 300; 
  padding: 30px; 
  box-sizing: border-box; 
  border-radius: 0 8px 8px 0;
  border: 1px solid #ebeef5;
  border-left: none;
  display: flex;
  flex-direction: column;
  overflow-y: auto; /* 内容过多允许滚动 */
}

.sub-category-row { display: flex; margin-bottom: 20px; line-height: 24px; align-items: flex-start; flex-shrink: 0; }
.sub-title { width: 100px; font-weight: bold; color: #303133; font-size: 14px; display: flex; align-items: center; justify-content: space-between; margin-right: 25px; cursor: pointer; flex-shrink: 0; }
.sub-title:hover { color: #ff6a00; }

.sub-links { flex: 1; display: flex; flex-wrap: wrap; gap: 15px; border-bottom: 1px dashed #f0f2f5; padding-bottom: 15px; }
.sub-category-row:last-child .sub-links { border-bottom: none; }
.leaf-link { font-size: 13px; color: #666; cursor: pointer; transition: color 0.2s; }
.leaf-link:hover { color: #ff6a00; text-decoration: underline; }

/* 🌟 右侧轮播图区域 */
.banner-area { flex: 1; border-radius: 8px; overflow: hidden; box-shadow: 0 4px 12px rgba(0,0,0,0.05); position: relative; z-index: 100; }
.banner-text { color: #fff; line-height: 420px; text-align: center; background: linear-gradient(135deg, #a0cfff 0%, #409eff 100%); margin: 0; font-size: 28px; font-weight: bold; text-shadow: 0 2px 4px rgba(0,0,0,0.2); }


.section-title { margin: 40px 0 24px; font-size: 26px; color: #303133; display: flex; align-items: baseline; gap: 12px; }
.title-text { font-weight: 800; }
.title-sub { font-size: 14px; color: #909399; font-weight: normal; background: #f4f4f5; padding: 2px 8px; border-radius: 4px; }

/* Grid 布局 */
.goods-list { display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; min-height: 200px; padding-bottom: 40px; }

.goods-card { 
  width: auto; 
  cursor: pointer; 
  transition: all 0.3s ease; 
  border: none; 
  overflow: hidden; 
  border-radius: 12px;
  background: #fff;
}
.goods-card:hover { transform: translateY(-5px); box-shadow: 0 12px 24px rgba(0,0,0,0.1); }

.goods-img { height: 220px; display: flex; justify-content: center; align-items: center; overflow: hidden; background-color: #f9f9f9; position: relative; }
.goods-img img { width: 100%; height: 100%; object-fit: contain; transition: transform 0.5s; padding: 10px; box-sizing: border-box; }
.goods-card:hover .goods-img img { transform: scale(1.08); }

.card-body { padding: 16px; }
.goods-name { font-size: 15px; color: #303133; margin: 0 0 12px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-weight: 500; height: 22px; }

.bottom-info { display: flex; justify-content: space-between; align-items: flex-end; }
.goods-price { color: #ff5000; font-weight: bold; font-size: 22px; margin: 0; font-family: 'Arial', sans-serif; line-height: 1; }
.goods-price .currency { font-size: 14px; margin-right: 2px; }

.buy-btn { font-size: 12px; color: #909399; opacity: 0; transition: all 0.3s; transform: translateX(10px); }
.goods-card:hover .buy-btn { opacity: 1; transform: translateX(0); color: #ff6a00; }

</style>