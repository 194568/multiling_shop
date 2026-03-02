<template>
  <div class="cart-container">
    <el-card shadow="never" class="cart-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-button @click="$router.go(-1)">
              <el-icon><ArrowLeft /></el-icon> {{ $t('common.back') }}
            </el-button>
            <h2 style="display: inline-block; margin-left: 15px;">🛒 {{ $t('cart.title') }}</h2>
          </div>
          <div class="header-right">
             <el-button type="primary" plain @click="$router.push('/order/list')">
               {{ $t('cart.myOrder') }} <el-icon class="el-icon--right"><ArrowRight /></el-icon>
             </el-button>
          </div>
        </div>
      </template>

      <div v-if="cartList.length > 0">
        <el-table 
          :data="cartList" 
          style="width: 100%" 
          v-loading="loading"
          row-key="id"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" reserve-selection />

          <el-table-column :label="$t('cart.goodsInfo')" min-width="400">
            <template #default="{ row }">
              <div class="goods-info" @click="$router.push(`/goods/${row.goodId}`)" style="cursor: pointer;">
                <el-image :src="row.headerPic" class="goods-img" fit="cover" />
                <div class="goods-desc">
                  <div class="goods-name">{{ currentLang === 'en' ? (row.goodsNameEn || row.goodsName) : row.goodsName }}</div>
                  <div class="goods-spec">{{ formatSpec(row.specInfo) }}</div>
                </div>
              </div>
            </template>
          </el-table-column>

          <el-table-column :label="$t('cart.unitPrice')" width="150" align="center">
            <template #default="{ row }">
              <span class="price">￥ {{ row.price?.toFixed(2) }}</span>
            </template>
          </el-table-column>

          <el-table-column :label="$t('cart.quantity')" width="180" align="center">
            <template #default="{ row }">
              <el-input-number 
                v-model="row.num" 
                :min="1" 
                :max="99" 
                size="small"
                @change="(newVal) => handleNumChange(row, newVal)"
              />
            </template>
          </el-table-column>

          <el-table-column :label="$t('cart.subtotal')" width="150" align="center">
            <template #default="{ row }">
              <span class="sub-total">￥ {{ (row.price * row.num).toFixed(2) }}</span>
            </template>
          </el-table-column>

          <el-table-column :label="$t('cart.operation')" width="120" align="center">
            <template #default="{ row }">
              <el-button type="danger" link @click="handleDelete(row)">{{ $t('common.delete') }}</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="cart-footer">
          <div class="footer-left">
            <span>{{ $t('cart.selected') }} <strong class="highlight">{{ selectedItems.length }}</strong> {{ $t('cart.items') }}</span>
          </div>
          <div class="footer-right">
            <div class="total-price-box">
              {{ $t('cart.total') }}：<span class="total-price">￥ {{ totalPrice.toFixed(2) }}</span>
            </div>
            <el-button 
              type="primary" 
              size="large" 
              class="checkout-btn" 
              :disabled="selectedItems.length === 0"
              @click="handleCheckout"
            >
              {{ $t('cart.checkout') }}
            </el-button>
          </div>
        </div>
      </div>

      <el-empty v-else :description="$t('cart.empty')">
        <el-button type="primary" @click="$router.push('/')">{{ $t('cart.goShopping') }}</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { getCartListApi, updateCartNumApi, deleteCartItemApi } from '@/api/cart'

const router = useRouter()
const { t, locale } = useI18n()
const currentLang = computed(() => locale.value)
const cartList = ref([])
const loading = ref(false)
const selectedItems = ref([]) // 存用户打勾选中的商品数组

// 1. 初始化拉取数据
const fetchCartList = async () => {
  loading.value = true
  try {
    const res = await getCartListApi()
    cartList.value = res.data || res || []
  } catch (error) {
    console.error('获取购物车失败', error)
  } finally {
    loading.value = false
  }
}

// 页面加载时请求数据
onMounted(() => {
  fetchCartList()
})

// 2. 表格勾选事件 (实时记录选中的行)
const handleSelectionChange = (val) => {
  selectedItems.value = val
}

// 3. 🌟 实时计算总价 (核心：把打勾的商品 单价*数量 累加)
const totalPrice = computed(() => {
  return selectedItems.value.reduce((sum, item) => {
    return sum + (item.price * item.num)
  }, 0)
})

// 4. 动态解析 JSON 规格字符串为可读文本
const formatSpec = (specStr) => {
  if (!specStr) return t('cart.defaultSpec')
  try {
    const specObj = JSON.parse(specStr)
    return Object.keys(specObj).map(key => `${key}: ${specObj[key]}`).join(' ; ')
  } catch (e) {
    return specStr
  }
}

// 5. 修改数量并通知后端
const handleNumChange = async (row, newNum) => {
  try {
    await updateCartNumApi(row.id, newNum)
  } catch (error) {
    console.error('修改数量失败', error)
    fetchCartList()
  }
}

// 6. 删除商品
const handleDelete = (row) => {
  ElMessageBox.confirm(t('cart.deleteConfirm'), t('common.tips'), {
    confirmButtonText: t('common.confirm'),
    cancelButtonText: t('common.cancel'),
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCartItemApi(row.id)
      ElMessage.success(t('common.success'))
      fetchCartList() // 删除完重新拉取最新列表
    } catch (error) {
      console.error('删除失败', error)
    }
  }).catch(() => {})
}

// 7. 去结算
const handleCheckout = () => {
  if (selectedItems.value.length === 0) return
  
  // 提取所有打勾的商品 ID，拼成一个数组
  const ids = selectedItems.value.map(item => item.id)
  
  // 🌟 把 ID 存进 sessionStorage，防止刷新页面丢失，然后跳转到确认页
  sessionStorage.setItem('checkout_ids', JSON.stringify(ids))
  router.push('/order/confirm')
}
</script>

<style scoped>
.cart-container { padding: 20px 0; max-width: 1200px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left { display: flex; align-items: center; }
.card-header h2 { margin: 0; font-size: 20px; color: #303133; font-weight: 600; }

.goods-info { display: flex; align-items: center; transition: opacity 0.2s; }
.goods-info:hover { opacity: 0.8; }
.goods-img { width: 80px; height: 80px; border-radius: 4px; border: 1px solid #ebeef5; margin-right: 15px; flex-shrink: 0; }
.goods-desc { display: flex; flex-direction: column; justify-content: space-around; height: 80px; }
.goods-name { font-size: 14px; color: #303133; font-weight: bold; overflow: hidden; text-overflow: ellipsis; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; line-height: 1.4; }
.goods-spec { font-size: 12px; color: #909399; background: #f4f4f5; padding: 2px 6px; border-radius: 4px; display: inline-block; margin-top: 5px; }

.price { color: #303133; font-weight: 500; }
.sub-total { color: #f56c6c; font-weight: bold; font-size: 16px; }

/* 底部结算悬浮条优化 */
.cart-footer { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  margin-top: 0; /* 贴紧表格底部 */
  padding: 15px 30px; 
  background-color: #fff; 
  border-top: 1px solid #ebeef5;
  box-shadow: 0 -4px 12px rgba(0,0,0,0.08);
  
  /* 固定在视口底部，确保随时可见 */
  position: sticky;
  bottom: 0;
  z-index: 999;
}

/* 使得表格内容多的时候，底部栏不被遮挡 */
.cart-card :deep(.el-card__body) {
  padding-bottom: 0; /* 让 footer 贴底 */
}

.highlight { color: #f56c6c; font-size: 20px; margin: 0 5px; font-weight: bold; }
.footer-right { display: flex; align-items: center; gap: 20px; }
.total-price-box { font-size: 16px; color: #606266; display: flex; align-items: baseline; }
.total-price { color: #f56c6c; font-size: 28px; font-weight: bold; margin-left: 10px; }
.checkout-btn { width: 140px; height: 44px; font-size: 16px; border-radius: 22px; background: linear-gradient(90deg, #ff9000 0%, #ff5000 100%); border: none; box-shadow: 0 4px 12px rgba(255, 80, 0, 0.3); }
.checkout-btn:hover { opacity: 0.9; transform: translateY(-1px); }
.checkout-btn.is-disabled { background: #a0cfff; opacity: 0.6; box-shadow: none; }
</style>