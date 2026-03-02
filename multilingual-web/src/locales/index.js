import { createI18n } from 'vue-i18n'
import zh from './zh'
import en from './en'

// 尝试从本地存储获取用户上次选择的语言，默认设为中文
const defaultLanguage = localStorage.getItem('shop-lang') || 'zh'

const i18n = createI18n({
  legacy: false, // 🌟 极其重要：Vue3 必须设为 false，开启 Composition API 模式
  locale: defaultLanguage, // 当前语言
  fallbackLocale: 'en', // 如果某个词找不到翻译，默认用英文兜底
  messages: {
    zh,
    en
  }
})

export default i18n