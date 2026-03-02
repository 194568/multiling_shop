<template>
  <div class="order-detail-container" v-loading="loading">
    <el-card shadow="never" class="box-card">
      <template #header>
        <div class="card-header">
          <el-button link @click="$router.go(-1)" style="margin-right: 10px;">
            <el-icon><ArrowLeft /></el-icon> {{ $t('common.back') }}
          </el-button>
          <h2>📄 {{ $t('order.detailTitle') }}</h2>
        </div>
      </template>

      <div v-if="orderInfo">
        <!-- 1. 状态栏 -->
        <div class="status-bar">
          <div class="status-icon">
            <el-icon v-if="orderInfo.status === '1'" color="#f56c6c"><WarningFilled /></el-icon>
            <el-icon v-else-if="orderInfo.status === '2'" color="#409eff"><Box /></el-icon>
            <el-icon v-else-if="orderInfo.status === '4'" color="#67c23a"><Van /></el-icon>
            <el-icon v-else-if="orderInfo.status === '5'" color="#67c23a"><CircleCheckFilled /></el-icon>
            <el-icon v-else><InfoFilled /></el-icon>
          </div>
          <div class="status-text">
            <h3>{{ getStatusText(orderInfo.status) }}</h3>
            <p v-if="orderInfo.status === '1'" class="tips">{{ $t('order.payTimeOut') }}</p>
          </div>
          <div class="status-action" v-if="orderInfo.status === '1'">
            <el-button type="danger" round @click="doPay">{{ $t('order.pay') }}</el-button>
          </div>
        </div>

        <!-- 2. 收货信息 -->
        <div class="info-section">
          <h3 class="section-title">📍 {{ $t('order.shippingInfo') }}</h3>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">{{ $t('order.receiver') }}：</span>
              <span class="value">{{ orderInfo.receiver }}</span>
            </div>
            <div class="info-item">
              <span class="label">{{ $t('order.mobile') }}：</span>
              <span class="value">{{ orderInfo.receiverMobile }}</span>
            </div>
            <div class="info-item full">
              <span class="label">{{ $t('order.detailAddress') }}：</span>
              <span class="value">{{ orderInfo.receiverAreaName }}</span>
            </div>
          </div>
        </div>

        <!-- 3. 商品列表 -->
        <div class="info-section">
          <h3 class="section-title">🛍️ {{ $t('order.goodsList') }}</h3>
          <el-table :data="orderInfo.goodsList" border style="width: 100%">
            <el-table-column :label="$t('cart.goodsInfo')">
              <template #default="{ row }">
                <div class="goods-info">
                  <el-image :src="row.headerPic" class="goods-img" fit="cover" />
                  <div class="goods-desc">
                    <div class="name">{{ currentLang === 'en' ? (row.goodsNameEn || row.goodsName) : row.goodsName }}</div>
                    <div class="spec">{{ formatSpec(row.specInfo) }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="price" :label="$t('cart.unitPrice')" width="120" align="center">
              <template #default="{ row }">￥{{ row.price?.toFixed(2) }}</template>
            </el-table-column>
            <el-table-column prop="num" :label="$t('cart.quantity')" width="100" align="center" />
            <el-table-column :label="$t('cart.subtotal')" width="120" align="center">
              <template #default="{ row }">
                <span style="color: #f56c6c; font-weight: bold;">￥{{ (row.price * row.num).toFixed(2) }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 4. 订单金额与时间 -->
        <div class="info-section">
          <h3 class="section-title">🧾 {{ $t('order.confirmTitle') }}</h3>
          <div class="info-grid">
            <div class="info-item">
              <span class="label">{{ $t('order.orderNo') }}：</span>
              <span class="value">{{ orderInfo.id }}</span>
            </div>
            <div class="info-item">
              <span class="label">{{ $t('order.createTime') }}：</span>
              <span class="value">{{ formatDate(orderInfo.createTime) }}</span>
            </div>
            <div class="info-item">
              <span class="label">{{ $t('order.paymentMethod') }}：</span>
              <span class="value">{{ orderInfo.paymentType === '1' ? $t('order.wechatPay') : $t('order.alipay') }}</span>
            </div>
            <div class="info-item">
              <span class="label">{{ $t('order.shippingFee') }}：</span>
              <span class="value">￥{{ orderInfo.postFee || '0.00' }}</span>
            </div>
          </div>
          <div class="total-row">
            <span class="label">{{ $t('order.realPay') }}：</span>
            <span class="price">￥{{ orderInfo.payment?.toFixed(2) }}</span>
          </div>
        </div>
      </div>

      <el-empty v-else-if="!loading" :description="$t('common.noData')" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ArrowLeft, WarningFilled, CircleCheckFilled, Box, Van, InfoFilled } from '@element-plus/icons-vue'
import { getOrderDetailApi } from '@/api/order'
import { ElMessage, ElMessageBox } from 'element-plus'

const { t, locale } = useI18n()
const currentLang = computed(() => locale.value)
const route = useRoute()
const loading = ref(false)
const orderInfo = ref(null)

const getStatusText = (status) => {
  const map = { 
    '1': t('order.pendingPay'), 
    '2': t('order.pendingShip'), 
    '3': t('order.pendingShip'), 
    '4': t('order.shipped'), 
    '5': t('order.success'), 
    '6': t('order.closed') 
  }
  return map[status] || t('order.unknownStatus')
}

const formatSpec = (specStr) => {
  if (!specStr) return ''
  try {
    const obj = JSON.parse(specStr)
    return Object.keys(obj).map(k => `${k}: ${obj[k]}`).join(' ; ')
  } catch (e) { return specStr }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const localeMap = {
    'zh': 'zh-CN',
    'en': 'en-US'
  }
  return new Date(dateStr).toLocaleString(localeMap[currentLang.value] || 'zh-CN')
}

const fetchDetail = async () => {
  const id = route.params.id
  if (!id) return
  
  loading.value = true
  try {
    const res = await getOrderDetailApi(id)
    orderInfo.value = res.data || res // 兼容后端返回结构
  } catch (error) {
    console.error('获取订单详情失败', error)
  } finally {
    loading.value = false
  }
}

const doPay = () => {
  if (!orderInfo.value) return
  const payUrl = `http://localhost:8080/pay/create?orderId=${orderInfo.value.id}`
  window.open(payUrl, '_blank')
  ElMessageBox.confirm(t('order.payTip'), t('common.tips'), {
    confirmButtonText: t('order.payComplete'),
    cancelButtonText: t('order.payProblem'),
    type: 'warning'
  }).then(() => {
    fetchDetail() // 刷新状态
  })
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.order-detail-container { padding: 20px 0; max-width: 1200px; margin: 0 auto; }
.card-header { display: flex; align-items: center; }
.card-header h2 { margin: 0; font-size: 20px; color: #303133; margin-left: 10px; }

/* 状态栏 */
.status-bar { background: #fdf6ec; padding: 25px; border-radius: 8px; margin-bottom: 30px; display: flex; align-items: center; }
.status-icon .el-icon { font-size: 40px; margin-right: 20px; }
.status-text h3 { margin: 0; font-size: 20px; color: #e6a23c; margin-bottom: 5px; }
.status-text .tips { margin: 0; color: #909399; font-size: 13px; }
.status-action { margin-left: auto; }

.section-title { font-size: 16px; border-left: 4px solid #409EFF; padding-left: 10px; margin: 30px 0 20px; }

.info-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 15px; font-size: 14px; color: #606266; }
.info-item .label { color: #909399; width: 80px; display: inline-block; }
.info-item .value { color: #303133; }
.info-item.full { grid-column: span 2; }

.goods-info { display: flex; align-items: center; }
.goods-img { width: 60px; height: 60px; border-radius: 4px; border: 1px solid #eee; margin-right: 15px; }
.goods-desc .name { font-size: 14px; margin-bottom: 5px; }
.goods-desc .spec { color: #909399; font-size: 12px; }

.total-row { text-align: right; margin-top: 20px; padding-top: 20px; border-top: 1px solid #ebeef5; font-size: 16px; }
.total-row .price { color: #f56c6c; font-size: 24px; font-weight: bold; }
</style>