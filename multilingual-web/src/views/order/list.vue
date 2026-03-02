<template>
  <div class="order-list-container">
    <el-card shadow="never" class="box-card">
      <template #header>
        <div class="card-header">
          <el-button link @click="$router.push('/')" style="margin-right: 10px;">
            <el-icon><ArrowLeft /></el-icon> {{ $t('order.backHome') }}
          </el-button>
          <h2>📄 {{ $t('order.myOrders') }}</h2>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane :label="$t('order.allOrders')" name="all" />
        <el-tab-pane :label="$t('order.pendingPay')" name="1" />
        <el-tab-pane :label="$t('order.pendingShip')" name="2" />
        <el-tab-pane :label="$t('order.shipped')" name="4" />
      </el-tabs>

      <div class="order-content" v-loading="loading">
        <template v-if="filteredOrderList.length > 0">
          <div class="order-item-card" v-for="order in filteredOrderList" :key="order.id">
            <div class="order-header">
              <span class="time">{{ formatDate(order.createTime) }}</span>
              <span class="order-id">{{ $t('order.orderNo') }}：{{ order.id }}</span>
              <span class="status-tag" :class="'status-' + order.status">
                {{ getStatusText(order.status) }}
              </span>
            </div>

            <div class="order-body">
              <div class="goods-list">
                <div class="goods-item" v-for="goods in order.goodsList" :key="goods.id">
                  <el-image :src="goods.headerPic" class="goods-img" fit="cover" />
                  <div class="goods-info">
                    <div class="name">{{ currentLang === 'en' ? (goods.goodsNameEn || goods.goodsName) : goods.goodsName }}</div>
                    <div class="spec">{{ formatSpec(goods.specInfo) }}</div>
                  </div>
                  <div class="price-num">
                    <div>￥{{ goods.price?.toFixed(2) }}</div>
                    <div style="color: #909399;">x {{ goods.num }}</div>
                  </div>
                </div>
              </div>

              <div class="order-action">
                <div class="total-amount">
                  {{ $t('order.realPay') }}：<span class="price">￥{{ order.payment?.toFixed(2) }}</span>
                </div>
                <el-button v-if="order.status === '1'" type="danger" size="small" @click="doPay(order)">{{ $t('order.pay') }}</el-button>
                <el-button v-if="order.status === '2'" type="primary" size="small" plain>{{ $t('order.remindShip') }}</el-button>
                <el-button v-if="order.status === '4'" type="success" size="small">{{ $t('order.confirmReceipt') }}</el-button>
                <el-button size="small" @click="$router.push({ name: 'OrderDetail', params: { id: order.id } })">{{ $t('order.viewDetail') }}</el-button>
              </div>
            </div>
          </div>
        </template>
        
        <el-empty v-else :description="$t('common.noData')" />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getOrderListApi } from '@/api/order'

const { t, locale } = useI18n()
const currentLang = computed(() => locale.value)
const activeTab = ref('all')
const loading = ref(false)
const orderList = ref([])

// 获取数据
const fetchOrderList = async () => {
  loading.value = true
  try {
    const res = await getOrderListApi()
    orderList.value = res.data || res || []
  } catch (error) {
    console.error('获取订单列表失败', error)
  } finally {
    loading.value = false
  }
}

// 根据 Tab 过滤订单
const filteredOrderList = computed(() => {
  if (activeTab.value === 'all') return orderList.value
  return orderList.value.filter(order => order.status === activeTab.value)
})

// 状态字典转换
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

// 解析规格
const formatSpec = (specStr) => {
  if (!specStr) return ''
  try {
    const obj = JSON.parse(specStr)
    return Object.keys(obj).map(k => `${k}: ${obj[k]}`).join(' ; ')
  } catch (e) { return specStr }
}

// 简单格式化时间 (真实项目推荐用 dayjs)
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  // 使用当前语言环境格式化日期
  const localeMap = {
    'zh': 'zh-CN',
    'en': 'en-US'
  }
  return new Date(dateStr).toLocaleString(localeMap[currentLang.value] || 'zh-CN')
}

// 支付逻辑
const doPay = (order) => {
  // 注意：这里的 http://localhost:8080 必须换成你真实的后端基础地址
  // 带着当前要支付的 order.id，直接用 window.open 访问后端
  const payUrl = `http://localhost:8080/pay/create?orderId=${order.id}`
  
  // 打开新页面，展示支付宝的收银台！
  window.open(payUrl, '_blank')

  // 可选体验优化：在此刻弹出一个确认框，问用户有没有支付成功
  ElMessageBox.confirm(
    t('order.payTip'),
    t('common.tips'),
    {
      confirmButtonText: t('order.payComplete'),
      cancelButtonText: t('order.payProblem'),
      type: 'warning',
    }
  ).then(() => {
    // 用户点了已完成支付，刷新当前订单列表，看看状态有没有变成“待发货”！
    fetchOrderList()
  }).catch(() => {
    // 点了取消，什么都不做
  })
}

onMounted(() => {
  fetchOrderList()
})
</script>

<style scoped>
.order-list-container { padding: 20px 0; max-width: 1200px; margin: 0 auto; }
.card-header { display: flex; align-items: center; }
.card-header h2 { margin: 0; font-size: 20px; color: #303133; margin-left: 10px; }
.order-item-card { border: 1px solid #ebeef5; border-radius: 8px; margin-bottom: 20px; overflow: hidden; transition: box-shadow 0.3s; }
.order-item-card:hover { box-shadow: 0 2px 12px 0 rgba(0,0,0,0.1); }

.order-header { background-color: #f8f9fa; padding: 12px 20px; font-size: 14px; color: #606266; display: flex; align-items: center; border-bottom: 1px solid #ebeef5; }
.order-header .time { margin-right: 20px; }
.order-header .order-id { flex: 1; }
.status-tag { font-weight: bold; }
.status-1 { color: #f56c6c; } /* 待付款红 */
.status-2, .status-4 { color: #67c23a; } /* 已发货绿 */

.order-body { display: flex; padding: 20px; }
.goods-list { flex: 1; border-right: 1px solid #ebeef5; padding-right: 20px; }
.goods-item { display: flex; margin-bottom: 15px; }
.goods-item:last-child { margin-bottom: 0; }
.goods-img { width: 70px; height: 70px; border-radius: 4px; border: 1px solid #ebeef5; margin-right: 15px; }
.goods-info { flex: 1; display: flex; flex-direction: column; justify-content: center; }
.goods-info .name { font-size: 14px; color: #303133; margin-bottom: 5px; }
.goods-info .spec { font-size: 12px; color: #909399; }
.price-num { width: 100px; text-align: right; display: flex; flex-direction: column; justify-content: center; font-size: 14px; }

.order-action { width: 180px; padding-left: 20px; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.total-amount { font-size: 14px; color: #606266; margin-bottom: 15px; }
.total-amount .price { color: #303133; font-size: 18px; font-weight: bold; }
.order-action .el-button { width: 100px; margin-left: 0; margin-bottom: 10px; }
</style>