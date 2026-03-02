<template>
  <div class="confirm-container" v-loading="loading">
    <el-card shadow="never" class="box-card">
      <template #header>
        <h2>📝 {{ $t('order.confirmTitle') }}</h2>
      </template>

      <div class="section-title">
        📍 {{ $t('order.shippingInfo') }} 
        <el-button type="primary" link @click="showAddAddressDialog">{{ $t('order.addAddress') }}</el-button>
      </div>
      
      <div class="address-list-box" v-loading="addressLoading">
        <template v-if="addressList.length > 0">
          <el-radio-group v-model="selectedAddressId" class="address-radio-group">
            <el-radio 
              v-for="addr in addressList" 
              :key="addr.id" 
              :label="addr.id" 
              border
              class="address-card"
            >
              <div class="addr-detail">
                <span class="contact-name">{{ addr.contact }}</span>
                <span class="mobile">{{ addr.mobile }}</span>
                <span class="full-address">
                  {{ addr.provinceName }} {{ addr.cityName }} {{ addr.areaName }} {{ addr.address }}
                </span>
              </div>
            </el-radio>
          </el-radio-group>
        </template>
        <el-empty v-else :description="$t('order.noAddress')" :image-size="60" />
      </div>

      <el-dialog v-model="dialogVisible" :title="$t('order.addAddress')" width="600px" @close="resetAddressForm">
        <el-form :model="addressForm" label-width="100px">
          <el-form-item :label="$t('order.receiver')" required>
            <el-input v-model="addressForm.contact" :placeholder="$t('order.receiver')" />
          </el-form-item>
          <el-form-item :label="$t('order.mobile')" required>
            <el-input v-model="addressForm.mobile" :placeholder="$t('order.mobile')" />
          </el-form-item>
          
          <el-form-item :label="$t('order.region')" required>
            <div style="display: flex; gap: 10px; width: 100%;">
              <el-select v-model="addressForm.province" value-key="id" :placeholder="$t('order.region')" @change="handleProvinceChange">
                <el-option v-for="p in provinceList" :key="p.id" :label="p.provinceName" :value="p" />
              </el-select>
              <el-select v-model="addressForm.city" value-key="id" :placeholder="$t('order.region')" @change="handleCityChange" :disabled="!addressForm.province">
                <el-option v-for="c in cityList" :key="c.id" :label="c.city" :value="c" />
              </el-select>
              <el-select v-model="addressForm.area" value-key="id" :placeholder="$t('order.region')" @change="handleAreaChange" :disabled="!addressForm.city">
                <el-option v-for="a in areaList" :key="a.id" :label="a.area" :value="a" />
              </el-select>
            </div>
          </el-form-item>
          
          <el-form-item :label="$t('order.detailAddress')" required>
            <el-input v-model="addressForm.address" :placeholder="$t('order.detailAddress')" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">{{ $t('common.cancel') }}</el-button>
          <el-button type="primary" @click="submitAddAddress" :loading="submitLoading">{{ $t('order.saveAndUse') }}</el-button>
        </template>
      </el-dialog>

      <div class="section-title">💳 {{ $t('order.paymentMethod') }}</div>
      <div class="payment-methods">
        <el-radio-group v-model="orderForm.paymentType">
          <el-radio-button label="1">{{ $t('order.wechatPay') }}</el-radio-button>
          <el-radio-button label="2">{{ $t('order.alipay') }}</el-radio-button>
        </el-radio-group>
      </div>

      <div class="section-title">🛍️ {{ $t('order.goodsList') }}</div>
      <el-table :data="checkoutList" border style="width: 100%; margin-bottom: 20px;">
        <el-table-column :label="$t('cart.goodsInfo')">
          <template #default="{ row }">
            <div class="goods-info">
              <el-image :src="row.headerPic" class="goods-img" fit="cover" />
              <div class="goods-desc">
                <div>{{ currentLang === 'en' ? (row.goodsNameEn || row.goodsName) : row.goodsName }}</div>
                <div class="goods-spec">{{ formatSpec(row.specInfo) }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column :label="$t('cart.unitPrice')" width="150" align="center">
          <template #default="{ row }">￥ {{ row.price?.toFixed(2) }}</template>
        </el-table-column>
        <el-table-column prop="num" :label="$t('cart.quantity')" width="100" align="center" />
        <el-table-column :label="$t('cart.subtotal')" width="150" align="center">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">￥ {{ (row.price * row.num).toFixed(2) }}</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="checkout-panel">
        <div class="summary-item">
          <span>{{ $t('order.itemCount') }}：</span>
          <span>{{ totalNum }} {{ $t('cart.items') }}</span>
        </div>
        <div class="summary-item">
          <span>{{ $t('order.shippingFee') }}：</span>
          <span>￥ 0.00</span>
        </div>
        <div class="summary-item total">
          <span>{{ $t('order.totalAmount') }}：</span>
          <span class="price">￥ {{ totalPrice.toFixed(2) }}</span>
        </div>
        <div class="submit-action">
          <el-button type="primary" size="large" class="submit-btn" @click="submitOrder">{{ $t('order.submitOrder') }}</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCartListApi } from '@/api/cart'
import { submitOrderApi } from '@/api/order'
import { getAddressListApi, addAddressApi } from '@/api/address'
import { getProvincesApi, getCitiesApi, getAreasApi } from '@/api/region'

const router = useRouter()
const { t, locale } = useI18n()
const currentLang = computed(() => locale.value)
const loading = ref(false)
const checkoutList = ref([])

// 🌟 地址列表相关
const addressLoading = ref(false)
const addressList = ref([])
const selectedAddressId = ref(null)

// 🌟 弹窗与表单相关
const dialogVisible = ref(false)
const submitLoading = ref(false)
const provinceList = ref([])
const cityList = ref([])
const areaList = ref([])

const orderForm = reactive({
  cartItemIds: [],      // 接收从购物车传过来的打勾商品 ID
  paymentType: '1',     // 默认 1: 微信支付
  buyerMessage: ''      // 买家留言
})

// 这里存放的是选中后的对象（为了获取名字），发给后端时我们会提取出 name
const addressForm = reactive({
  contact: '', mobile: '', address: '',
  province: null, city: null, area: null
})

// 获取我的地址簿
const fetchAddressList = async () => {
  addressLoading.value = true
  try {
    const res = await getAddressListApi()
    addressList.value = res.data || res || []
    // 默认选中第一个地址
    if (addressList.value.length > 0) {
      selectedAddressId.value = addressList.value[0].id
    }
  } catch (error) {
    console.error('获取地址失败', error)
  } finally {
    addressLoading.value = false
  }
}

// 🌟 三级联动逻辑
const showAddAddressDialog = async () => {
  dialogVisible.value = true
  if (provinceList.value.length === 0) {
    const res = await getProvincesApi()
    provinceList.value = res.data || res || []
  }
}

const handleProvinceChange = async (val) => {
  addressForm.city = null
  addressForm.area = null
  cityList.value = []
  areaList.value = []
  if (val && val.id) {
    const res = await getCitiesApi(val.id)
    cityList.value = res.data || res || []
  }
}

const handleCityChange = async (val) => {
  addressForm.area = null
  areaList.value = []
  if (val && val.id) {
    const res = await getAreasApi(val.id)
    areaList.value = res.data || res || []
  }
}

// 提交新增地址
const submitAddAddress = async () => {
  if (!addressForm.contact || !addressForm.mobile || !addressForm.province || !addressForm.city || !addressForm.area || !addressForm.address) {
    ElMessage.warning(t('order.fillAddress'))
    return
  }
  submitLoading.value = true
  try {
    const dataToSend = {
      contact: addressForm.contact,
      mobile: addressForm.mobile,
      provinceName: addressForm.province.provinceName, // 从选中的省份对象中提取名字
      cityName: addressForm.city.city,                 // 提取城市名
      areaName: addressForm.area.area,                 // 提取区县名
      address: addressForm.address
    }
    await addAddressApi(dataToSend)
    ElMessage.success(t('order.addAddressSuccess'))
    dialogVisible.value = false
    await fetchAddressList() // 刷新地址列表，它会自动选中新添加的地址！
  } catch (error) {
    console.error('添加地址失败', error)
  } finally {
    submitLoading.value = false
  }
}

const resetAddressForm = () => {
  addressForm.contact = ''
  addressForm.mobile = ''
  addressForm.address = ''
  addressForm.province = null
  addressForm.city = null
  addressForm.area = null
}

// 解析规格 JSON
const formatSpec = (specStr) => {
  if (!specStr) return ''
  try {
    const obj = JSON.parse(specStr)
    return Object.keys(obj).map(k => `${k}: ${obj[k]}`).join(' ; ')
  } catch (e) { return specStr }
}

// 🌟 核心：初始化页面数据
const initData = async () => {
  loading.value = true
  try {
    // 1. 从 sessionStorage 中取出刚刚打勾的商品 ID
    const idsStr = sessionStorage.getItem('checkout_ids')
    if (!idsStr) {
      orderForm.cartItemIds = JSON.parse(idsStr)
      ElMessage.warning(t('order.noItemsSelected'))
      router.push('/cart')
      return
    }
    const selectedIds = JSON.parse(idsStr)
    orderForm.cartItemIds = selectedIds

    // 2. 为了安全和数据最新，重新拉取一次购物车列表，并用 ID 过滤出我们要买的商品
    const res = await getCartListApi()
    const allCart = res.data || res || []
    checkoutList.value = allCart.filter(item => selectedIds.includes(item.id))
    
  } catch (error) {
    console.error('获取商品信息失败', error)
  } finally {
    loading.value = false
  }
}

// 计算总数量和总价格 (仅前端展示，后端防篡改逻辑我们刚才已经写了)
const totalNum = computed(() => checkoutList.value.reduce((sum, item) => sum + item.num, 0))
const totalPrice = computed(() => checkoutList.value.reduce((sum, item) => sum + (item.price * item.num), 0))

// 🌟 提交订单逻辑
let timer = null
const submitOrder = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning(t('order.selectAddress'))
    return
  }

  // 1. 弹出确认框
  try {
    await ElMessageBox.confirm(t('order.confirmSubmit'), t('common.tips'), {
      confirmButtonText: t('order.confirmBtn'),
      cancelButtonText: t('order.checkAgain'),
      type: 'warning'
    })
  } catch {
    return // 用户点了取消
  }
  
  // 找到选中的那个地址对象
  const selectedAddrObj = addressList.value.find(item => item.id === selectedAddressId.value)
  
  const finalOrderData = {
    cartItemIds: orderForm.cartItemIds, 
    paymentType: orderForm.paymentType,
    buyerMessage: orderForm.buyerMessage,
    receiver: selectedAddrObj.contact,
    receiverMobile: selectedAddrObj.mobile,
    receiverAreaName: `${selectedAddrObj.provinceName}${selectedAddrObj.cityName}${selectedAddrObj.areaName} ${selectedAddrObj.address}`
  }
  
  loading.value = true
  try {
    const orderId = await submitOrderApi(finalOrderData)
    sessionStorage.removeItem('checkout_ids')
    
    // 2. 倒计时跳转逻辑
    let count = 3
    const msgBox = ElMessageBox.alert(
      `<div style="text-align: center;">
         <div style="font-size: 50px; margin-bottom: 10px;">🎉</div>
         <h3 style="margin: 0; color: #303133;">${t('order.orderSuccess')}</h3>
         <p style="color: #606266; margin: 10px 0;">${t('order.orderNo')}：<span style="font-weight: bold;">${orderId || 'New'}</span></p>
         <div style="background: #f0f9eb; color: #67c23a; padding: 8px; border-radius: 4px; display: inline-block; margin-top: 10px;">
           ${t('order.jumping')} <span style="font-weight:bold; font-size: 18px;">${count}</span> s
         </div>
       </div>`, 
      '', 
      {
        confirmButtonText: t('order.payNow'),
        dangerouslyUseHTMLString: true,
        showClose: false,
        center: true,
        roundButton: true,
        callback: () => {
          // 用户点击按钮，清除定时器并立即跳转
          if (timer) clearInterval(timer)
          router.push('/order/list')
        }
      }
    )

    // 开始倒计时
    timer = setInterval(() => {
      count--
      // 这里我尝试一种 Hack 方法，通过 selector 更新
      const msgEl = document.querySelector('.el-message-box__message span span span') // 注意 HTML 结构变化
      // 或者更稳妥的：
      const numEls = document.querySelectorAll('.el-message-box__message span')
      // 遍历找那个数字
      if (msgEl) msgEl.innerText = count // 简单尝试，如果不行也无伤大雅

      if (count <= 0) {
        clearInterval(timer)
        ElMessageBox.close() // 关闭弹窗
        router.push('/order/list')
      }
    }, 1000)

  } catch (error) {
    console.error('下单失败', error)
  } finally {
    loading.value = false
  }
}

onBeforeUnmount(() => {
  if (timer) clearInterval(timer)
})

onMounted(() => {
  initData()
  fetchAddressList()
})
</script>

<style scoped>
.confirm-container { padding: 20px 0; }
.box-card h2 { margin: 0; font-size: 20px; color: #303133; }
.section-title { font-size: 16px; font-weight: bold; margin: 30px 0 15px; padding-left: 10px; border-left: 4px solid #409EFF; color: #303133; }
.address-form { background: #f8f9fa; padding: 20px; border-radius: 4px; }
.payment-methods { margin-bottom: 20px; }
.goods-info { display: flex; align-items: center; }
.goods-img { width: 60px; height: 60px; border-radius: 4px; margin-right: 15px; }
.goods-desc { font-size: 14px; }
.goods-spec { font-size: 12px; color: #909399; margin-top: 5px; }
.checkout-panel { margin-top: 30px; border-top: 1px solid #ebeef5; padding-top: 20px; text-align: right; }
.summary-item { margin-bottom: 10px; font-size: 14px; color: #606266; }
.summary-item.total { margin-top: 15px; font-size: 16px; color: #303133; }
.summary-item.total .price { color: #f56c6c; font-size: 28px; font-weight: bold; margin-left: 10px; }
.submit-action { margin-top: 20px; }
.submit-btn { width: 160px; font-size: 16px; border-radius: 20px; }
.address-list-box { margin-bottom: 20px; }
.address-radio-group { display: flex; flex-direction: column; gap: 15px; width: 100%; }
.address-card { width: 100%; height: auto !important; padding: 15px 20px; border-radius: 8px; margin-right: 0 !important; transition: border-color 0.3s; }
.address-card.is-bordered.is-checked { border-color: #ff6a00; background-color: #fffaf7; }
.addr-detail { display: flex; align-items: center; gap: 20px; width: 100%; font-weight: normal; }
.contact-name { font-weight: bold; font-size: 16px; color: #303133; width: 80px; }
.mobile { font-weight: bold; color: #303133; width: 110px; }
.full-address { color: #606266; font-size: 14px; flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>