import axios from 'axios'

const request = axios.create({
  baseURL: 'http://localhost:8080', 
  timeout: 5000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    // 从本地取出 Token
    const token = localStorage.getItem('satoken') 
    if (token) {
      // 放到名为 'Authorization' 的请求头里
      config.headers['Authorization'] = token 
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    // 业务成功
    if (res.code === 200 || res.code === '200') {
      return res.data
    }
    // 业务报错
    return res
  },
  error => {
    console.error('网络请求报错:', error)
    return Promise.reject(error)
  }
)

export default request