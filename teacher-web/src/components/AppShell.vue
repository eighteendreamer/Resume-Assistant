<script setup lang="ts">
import { computed, h, ref } from 'vue'
import { RouterLink, RouterView, useRoute, useRouter } from 'vue-router'
import { NAvatar, NButton, NLayout, NLayoutContent, NLayoutHeader, NLayoutSider, NMenu, NText } from 'naive-ui'
import type { MenuOption, MenuProps } from 'naive-ui'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const collapsed = ref(false)

function iconNode(children: ReturnType<typeof h>[]) {
  return () =>
    h(
      'svg',
      {
        viewBox: '0 0 24 24',
        fill: 'none',
        stroke: 'currentColor',
        'stroke-width': '1.9',
        'stroke-linecap': 'round',
        'stroke-linejoin': 'round',
        class: 'menu-svg'
      },
      children
    )
}

const dashboardIcon = iconNode([
  h('rect', { x: '3.5', y: '3.5', width: '7', height: '7', rx: '2' }),
  h('rect', { x: '13.5', y: '3.5', width: '7', height: '4.5', rx: '2' }),
  h('rect', { x: '13.5', y: '10.5', width: '7', height: '10', rx: '2' }),
  h('rect', { x: '3.5', y: '13', width: '7', height: '7.5', rx: '2' })
])

const studentIcon = iconNode([
  h('path', { d: 'M8.5 10.2a3 3 0 1 0 0-6a3 3 0 0 0 0 6Z' }),
  h('path', { d: 'M15.8 11.4a2.4 2.4 0 1 0 0-4.8a2.4 2.4 0 0 0 0 4.8Z' }),
  h('path', { d: 'M3.8 19.5c.8-2.8 3-4.2 5.2-4.2s4.3 1.4 5.1 4.2' }),
  h('path', { d: 'M13.7 18.9c.5-1.9 2-2.9 3.7-2.9c1.2 0 2.3.5 3 1.5' })
])

const templateIcon = iconNode([
  h('path', { d: 'M8 4.5h7l3 3v12a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2v-13a2 2 0 0 1 2-2Z' }),
  h('path', { d: 'M15 4.5v3h3' }),
  h('path', { d: 'M9 12h6' }),
  h('path', { d: 'M9 16h6' })
])

const reviewIcon = iconNode([
  h('path', { d: 'M12 19.5l-6.2 1.3l1.3-6.2L15.9 5.8a2.2 2.2 0 1 1 3.1 3.1L12 19.5Z' }),
  h('path', { d: 'M14.7 7l3.3 3.3' }),
  h('path', { d: 'M7.5 20.5h10.8' })
])

const menuOptions: MenuOption[] = [
  {
    label: () => h(RouterLink, { to: '/dashboard' }, { default: () => '总览' }),
    key: '/dashboard',
    icon: dashboardIcon
  },
  {
    label: () => h(RouterLink, { to: '/students' }, { default: () => '学生管理' }),
    key: '/students',
    icon: studentIcon
  },
  {
    label: () => h(RouterLink, { to: '/templates' }, { default: () => '模板附件' }),
    key: '/templates',
    icon: templateIcon
  },
  {
    label: () => h(RouterLink, { to: '/reviews' }, { default: () => '过程评阅' }),
    key: '/reviews',
    icon: reviewIcon
  }
]

const selectedKey = computed(() => {
  if (route.path.startsWith('/students')) return '/students'
  if (route.path.startsWith('/templates')) return '/templates'
  if (route.path.startsWith('/reviews')) return '/reviews'
  return '/dashboard'
})

const menuThemeOverrides: MenuProps['themeOverrides'] = {
  itemColorActiveInverted: 'rgba(255, 255, 255, 0.16)',
  itemColorHoverInverted: 'rgba(255, 255, 255, 0.08)',
  itemTextColorInverted: 'rgba(242, 246, 255, 0.82)',
  itemTextColorHoverInverted: '#ffffff',
  itemTextColorActiveInverted: '#ffffff',
  itemIconColorInverted: 'rgba(242, 246, 255, 0.84)',
  itemIconColorActiveInverted: '#ffffff',
  arrowColorInverted: 'rgba(255, 255, 255, 0.72)'
}

function handleLogout() {
  auth.logout()
  router.replace('/login')
}
</script>

<template>
  <n-layout has-sider class="app-shell">
    <n-layout-sider
      bordered
      collapse-mode="width"
      :collapsed="collapsed"
      :collapsed-width="84"
      :width="256"
      class="shell-sider"
      show-trigger="bar"
      @collapse="collapsed = true"
      @expand="collapsed = false"
    >
      <div class="brand-block" :class="{ compact: collapsed }">
        <div class="brand-emblem">RA</div>
        <template v-if="!collapsed">
          <div class="brand-meta">
            <div class="brand-kicker">Resume Assistant</div>
            <div class="brand-title">教师工作台</div>
          </div>
          <p class="brand-copy">统一处理学生进度、模板资料和过程评阅。</p>
        </template>
      </div>

      <n-menu
        inverted
        :collapsed="collapsed"
        :collapsed-width="84"
        :collapsed-icon-size="20"
        :value="selectedKey"
        :options="menuOptions"
        :theme-overrides="menuThemeOverrides"
        class="shell-menu"
      />

      <div class="sider-foot" :class="{ compact: collapsed }">
        <template v-if="collapsed">
          <n-avatar round size="medium" color="rgba(255,255,255,0.18)">
            {{ auth.teacher?.teacherName?.slice(0, 1) || 'T' }}
          </n-avatar>
        </template>
        <template v-else>
          <div class="foot-copy">
            <n-text depth="3">当前角色</n-text>
            <strong>{{ auth.teacher?.role || 'TEACHER' }}</strong>
          </div>
        </template>
      </div>
    </n-layout-sider>

    <n-layout class="shell-main">
      <n-layout-header bordered class="shell-header">
        <div>
          <div class="header-eyebrow">教师端后台</div>
          <div class="header-title">毕业设计指导中心</div>
        </div>
        <div class="header-actions">
          <div class="teacher-chip">
            <n-avatar round size="small" color="#2f6bff">
              {{ auth.teacher?.teacherName?.slice(0, 1) || 'T' }}
            </n-avatar>
            <div>
              <div class="teacher-name">{{ auth.teacher?.teacherName || '教师' }}</div>
              <div class="teacher-meta">{{ auth.teacher?.teacherTitle || '指导教师' }}</div>
            </div>
          </div>
          <n-button quaternary type="primary" @click="handleLogout">退出登录</n-button>
        </div>
      </n-layout-header>

      <n-layout-content class="shell-content">
        <RouterView />
      </n-layout-content>
    </n-layout>
  </n-layout>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  background:
    radial-gradient(circle at top left, rgba(47, 107, 255, 0.16), transparent 24%),
    linear-gradient(180deg, #f3f7ff 0%, #e8f0ff 100%);
}

.shell-sider {
  background:
    linear-gradient(180deg, rgba(41, 94, 255, 0.98) 0%, rgba(22, 63, 169, 0.98) 100%);
  color: #f7fbff;
  box-shadow: inset -1px 0 0 rgba(255, 255, 255, 0.08);
}

.brand-block {
  padding: 24px 18px 18px;
  display: grid;
  grid-template-columns: 46px 1fr;
  gap: 12px;
}

.brand-block.compact {
  grid-template-columns: 1fr;
  justify-items: center;
  padding: 18px 0 14px;
}

.brand-emblem {
  width: 46px;
  height: 46px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  background: rgba(255, 255, 255, 0.16);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.14);
  color: #ffffff;
  font-size: 15px;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.brand-meta {
  min-width: 0;
}

.brand-kicker {
  color: rgba(255, 255, 255, 0.62);
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.16em;
  line-height: 1.2;
}

.brand-title {
  margin-top: 6px;
  font-size: 26px;
  line-height: 1.08;
  font-weight: 800;
  color: #ffffff;
}

.brand-copy {
  grid-column: 1 / -1;
  margin: 2px 0 0;
  color: rgba(241, 246, 255, 0.84);
  font-size: 13px;
  line-height: 1.65;
}

.shell-menu {
  padding: 12px 12px 0;
}

.shell-menu :deep(.n-menu-item) {
  margin-bottom: 8px;
  border-radius: 16px;
}

.shell-menu :deep(.n-menu-item-content) {
  height: 50px;
}

.shell-menu :deep(.n-menu-item-content-header a) {
  display: inline-block;
  width: 100%;
}

.shell-menu :deep(.n-menu-item-content__icon) {
  display: grid;
  place-items: center;
}

.shell-menu :deep(.n-menu--collapsed .n-menu-item-content) {
  justify-content: center;
  padding-left: 0 !important;
  padding-right: 0 !important;
}

.shell-menu :deep(.n-menu--collapsed .n-menu-item-content__icon) {
  margin-right: 0 !important;
}

.shell-menu :deep(.n-menu--collapsed .n-menu-item-content::before) {
  left: 10px !important;
  right: 10px !important;
  border-radius: 16px !important;
}

.shell-menu :deep(.n-menu--collapsed .n-menu-item) {
  border-radius: 16px;
}

.shell-menu :deep(.n-menu-item-content--selected .menu-svg) {
  transform: scale(1.03);
}

.menu-svg {
  width: 20px;
  height: 20px;
  transition: transform 0.18s ease;
}

.sider-foot {
  position: absolute;
  inset: auto 18px 18px 18px;
  padding-top: 14px;
  border-top: 1px solid rgba(255, 255, 255, 0.16);
}

.sider-foot.compact {
  inset: auto 0 18px 0;
  padding-top: 0;
  border-top: 0;
  display: flex;
  justify-content: center;
}

.foot-copy {
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: #f2f7ff;
}

.shell-main {
  background: transparent;
}

.shell-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 20px 32px;
  background: rgba(255, 255, 255, 0.72);
  border-bottom: 1px solid rgba(63, 101, 214, 0.10);
  backdrop-filter: blur(16px);
}

.shell-content {
  background: transparent;
}

.header-eyebrow {
  color: #5c78c5;
  font-size: 12px;
  letter-spacing: 0.18em;
  text-transform: uppercase;
}

.header-title {
  margin-top: 6px;
  font-size: 24px;
  font-weight: 700;
  color: #14284d;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.teacher-chip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  border: 1px solid rgba(47, 107, 255, 0.12);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.74);
}

.teacher-name {
  font-size: 14px;
  font-weight: 600;
}

.teacher-meta {
  font-size: 12px;
  color: #6880b6;
}

@media (max-width: 900px) {
  .shell-header {
    padding: 16px;
    align-items: flex-start;
    flex-direction: column;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }
}
</style>
