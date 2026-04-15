import { createApp, h } from 'vue'
import { createPinia } from 'pinia'
import {
  type GlobalThemeOverrides,
  NConfigProvider,
  NDialogProvider,
  NLoadingBarProvider,
  NMessageProvider,
  dateZhCN,
  zhCN
} from 'naive-ui'
import App from './App.vue'
import router from './router'
import './style.css'

const themeOverrides: GlobalThemeOverrides = {
  common: {
    primaryColor: '#2f6bff',
    primaryColorHover: '#4e82ff',
    primaryColorPressed: '#1c49c8',
    primaryColorSuppl: '#2f6bff',
    successColor: '#2f8f6b',
    infoColor: '#2f6bff',
    warningColor: '#f59f38',
    errorColor: '#d94b5c',
    borderRadius: '16px'
  },
  Button: {
    borderRadiusMedium: '14px',
    borderRadiusSmall: '12px'
  },
  Card: {
    borderRadius: '22px'
  },
  DataTable: {
    thColor: '#f3f7ff',
    tdColor: 'rgba(255,255,255,0.82)',
    borderColor: 'rgba(63, 101, 214, 0.10)'
  },
  Input: {
    borderFocus: '1px solid #2f6bff',
    boxShadowFocus: '0 0 0 2px rgba(47, 107, 255, 0.15)'
  },
  Select: {
    peers: {
      InternalSelection: {
        borderFocus: '1px solid #2f6bff',
        boxShadowFocus: '0 0 0 2px rgba(47, 107, 255, 0.15)'
      }
    }
  }
}

const Root = {
  setup() {
    return () =>
      h(NConfigProvider, { locale: zhCN, dateLocale: dateZhCN, themeOverrides }, {
        default: () =>
          h(NLoadingBarProvider, null, {
            default: () =>
              h(NDialogProvider, null, {
                default: () =>
                  h(NMessageProvider, null, {
                    default: () => h(App)
                  })
              })
          })
      })
  }
}

createApp(Root).use(createPinia()).use(router).mount('#app')
