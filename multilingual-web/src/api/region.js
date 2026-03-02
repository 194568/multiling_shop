import request from '@/utils/request'

export const getProvincesApi = () => {
  return request({ url: '/region/provinces', method: 'get' })
}

export const getCitiesApi = (provinceId) => {
  return request({ url: '/region/cities', method: 'get', params: { provinceId } })
}

export const getAreasApi = (cityId) => {
  return request({ url: '/region/areas', method: 'get', params: { cityId } })
}