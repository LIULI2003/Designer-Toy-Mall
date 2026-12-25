<template>
  <router-view />
  <!-- 全局悬浮 AI 桌宠（对话式导购助手） -->
  <AiChatPanel />
</template>

<script setup>
import AiChatPanel from '@/components/AiChatPanel.vue'
</script>

<style>
:root {
  /* 液态玻璃黑白配色设计系统 - 增强可访问性 */
  --color-bg-primary: #f5f5f5;
  --color-bg-secondary: #ffffff;
  --color-bg-tertiary: #f0f0f0;
  --color-bg-card: rgba(255, 255, 255, 0.92);
  --color-bg-glass: rgba(255, 255, 255, 0.88);
  --color-bg-glass-hover: rgba(255, 255, 255, 0.96);
  --color-bg-hover: rgba(0, 0, 0, 0.05);
  --color-bg-elevated: #ffffff;

  /* 增强对比度 - 符合 WCAG 2.1 AA 标准 (4.5:1+) */
  --color-text-primary: #1a1a1a;
  --color-text-secondary: #4a4a4a;
  --color-text-tertiary: #6b6b6b;
  --color-text-muted: #8a8a8a;

  --color-border: rgba(0, 0, 0, 0.12);
  --color-border-light: rgba(0, 0, 0, 0.18);
  --color-border-hover: rgba(0, 0, 0, 0.3);

  --color-accent: #1a1a1a;
  --color-accent-hover: #333333;
  
  /* 功能色 - 用于状态提示 */
  --color-primary: #409eff;
  --color-primary-light: #66b1ff;
  --color-primary-light-2: #ecf5ff;
  --color-success: #67c23a;
  --color-warning: #e6a23c;
  --color-danger: #f56c6c;
  --color-info: #909399;

  /* 焦点状态颜色 - 可访问性 */
  --color-focus-ring: rgba(26, 26, 26, 0.4);
  
  /* 触摸目标最小尺寸 */
  --touch-target-min: 44px;

  /* 液态玻璃阴影 - 自然柔和的阴影 */
  --shadow-glass: 
    0 2px 8px rgba(0, 0, 0, 0.04),
    0 4px 16px rgba(0, 0, 0, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  --shadow-glass-lg: 
    0 4px 12px rgba(0, 0, 0, 0.06),
    0 8px 24px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  --shadow-glass-hover:
    0 6px 16px rgba(0, 0, 0, 0.08),
    0 12px 32px rgba(0, 0, 0, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 1);
  
  --shadow-sm: 
    0 1px 4px rgba(0, 0, 0, 0.06);
  --shadow-md: 
    0 2px 8px rgba(0, 0, 0, 0.06),
    0 4px 16px rgba(0, 0, 0, 0.08);
  --shadow-lg: 
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 8px 24px rgba(0, 0, 0, 0.1);
  --shadow-xl: 
    0 8px 16px rgba(0, 0, 0, 0.1),
    0 16px 32px rgba(0, 0, 0, 0.12);

  --radius-sm: 6px;
  --radius-md: 12px;
  --radius-lg: 16px;
  --radius-xl: 24px;

  --transition-fast: 200ms cubic-bezier(0.4, 0, 0.2, 1);
  --transition-base: 300ms cubic-bezier(0.4, 0, 0.2, 1);
  --transition-slow: 500ms cubic-bezier(0.4, 0, 0.2, 1);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

*:focus-visible {
  outline: 3px solid var(--color-focus-ring);
  outline-offset: 2px;
}

body {
  font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background-color: var(--color-bg-primary);
  color: var(--color-text-primary);
  min-height: 100vh;
  line-height: 1.6;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 减少动画 - 可访问性 */
@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}

#app {
  width: 100%;
  min-height: 100vh;
}

/* 液态玻璃材质基础类 */
.glass {
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: var(--shadow-glass);
}

.glass-card {
  background: var(--color-bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-glass);
  transition: all var(--transition-base);
}

.glass-card:hover {
  background: var(--color-bg-glass-hover);
  box-shadow: var(--shadow-glass-hover);
  transform: translateY(-4px);
}

.glass-button {
  background: var(--color-bg-glass);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  padding: 12px 24px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-fast);
  box-shadow: var(--shadow-glass);
}

.glass-button:hover {
  background: var(--color-bg-glass-hover);
  border-color: var(--color-border-hover);
  box-shadow: var(--shadow-glass-lg);
}

.glass-button-primary {
  background: var(--color-text-primary);
  color: var(--color-bg-primary);
  border: none;
  backdrop-filter: none;
}

.glass-button-primary:hover {
  background: var(--color-accent-hover);
  box-shadow: var(--shadow-glass-lg);
}

.glass-input {
  background: var(--color-bg-glass);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: 12px 16px;
  color: var(--color-text-primary);
  font-size: 14px;
  transition: all var(--transition-fast);
  outline: none;
}

.glass-input:focus {
  border-color: var(--color-border-hover);
  background: var(--color-bg-glass-hover);
  box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.05);
}

.glass-input::placeholder {
  color: var(--color-text-tertiary);
}

/* Element Plus 主题覆盖 - 液态玻璃风格 */
.el-button {
  --el-button-bg-color: var(--color-bg-glass);
  --el-button-text-color: var(--color-text-primary);
  --el-button-border-color: var(--color-border);
  --el-button-hover-bg-color: var(--color-bg-glass-hover);
  --el-button-hover-text-color: var(--color-text-primary);
  --el-button-hover-border-color: var(--color-border-hover);
  --el-button-active-bg-color: var(--color-bg-hover);
  --el-button-active-text-color: var(--color-text-primary);
  --el-button-active-border-color: var(--color-text-secondary);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.el-button:hover {
  box-shadow: var(--shadow-glass);
}

.el-button--primary {
  --el-button-bg-color: var(--color-accent);
  --el-button-text-color: var(--color-bg-primary);
  --el-button-border-color: var(--color-accent);
  --el-button-hover-bg-color: #333;
  --el-button-hover-text-color: var(--color-bg-primary);
  --el-button-hover-border-color: #333;
  --el-button-active-bg-color: #222;
  --el-button-active-border-color: #222;
  backdrop-filter: none;
  font-weight: 600;
  border: 2px solid var(--color-accent);
  outline: none;
  box-shadow: none;
}

.el-button--primary:hover {
  border: 2px solid #333;
}

.el-input {
  --el-input-bg-color: var(--color-bg-glass);
  --el-input-text-color: var(--color-text-primary);
  --el-input-border-color: var(--color-border);
  --el-input-hover-border-color: var(--color-border-hover);
  --el-input-focus-border-color: var(--color-text-secondary);
}

.el-input__wrapper {
  background-color: var(--color-bg-glass) !important;
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  box-shadow: 0 0 0 1px var(--color-border) inset !important;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
}

.el-input__wrapper:hover {
  box-shadow: 0 0 0 1px var(--color-border-hover) inset !important;
  background-color: var(--color-bg-glass-hover) !important;
}

.el-input__wrapper.is-focus {
  box-shadow: 0 0 0 1px var(--color-border-hover) inset, 0 0 0 3px rgba(255, 255, 255, 0.05) !important;
  background-color: var(--color-bg-glass-hover) !important;
}

.el-input__inner {
  color: var(--color-text-primary) !important;
}

.el-input__inner::placeholder {
  color: var(--color-text-tertiary) !important;
}

.el-card {
  --el-card-bg-color: var(--color-bg-glass);
  --el-card-border-color: var(--color-border);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: var(--shadow-glass);
  transition: all var(--transition-base);
}

.el-card:hover {
  border-color: var(--color-border-hover);
  box-shadow: var(--shadow-glass-lg);
}

.el-menu {
  --el-menu-bg-color: transparent;
  --el-menu-text-color: var(--color-text-secondary);
  --el-menu-hover-text-color: var(--color-text-primary);
  --el-menu-active-color: var(--color-text-primary);
  border-bottom: none !important;
}

.el-menu--horizontal .el-menu-item {
  border-bottom: none !important;
  border-radius: var(--radius-md);
  margin: 0 4px;
}

.el-menu--horizontal .el-menu-item:hover {
  background-color: var(--color-bg-glass);
  backdrop-filter: blur(10px);
  color: var(--color-text-primary);
}

.el-dropdown-menu {
  --el-dropdown-menuItem-hover-fill: var(--color-bg-glass-hover);
  --el-dropdown-menuItem-hover-color: var(--color-text-primary);
  background: rgba(255, 255, 255, 0.72) !important;
  backdrop-filter: blur(32px) saturate(180%) !important;
  -webkit-backdrop-filter: blur(32px) saturate(180%) !important;
  border: 1px solid rgba(255, 255, 255, 0.6) !important;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.9) !important;
  border-radius: 24px !important;
  overflow: hidden !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
  outline: none !important;
  background-clip: padding-box !important;
  padding: 8px !important;
  min-width: 180px !important;
}

.el-dropdown-menu__item {
  border: none !important;
  outline: none !important;
  box-shadow: none !important;
}

.el-dropdown-menu__item--divided {
  border-top: 1px solid rgba(0, 0, 0, 0.05) !important;
  margin-top: 8px !important;
  padding-top: 14px !important;
}

.el-dropdown-menu__item--divided:before {
  display: none !important;
}

.el-dropdown-menu .el-popper__arrow,
.el-dropdown-menu .el-popper__arrow::before {
  display: none !important;
}

.el-popper.is-light .el-popper__arrow::before {
  display: none !important;
}

.el-dropdown-menu__item {
  border-radius: 12px !important;
}

.glass-dropdown-menu {
  background: rgba(255, 255, 255, 0.72) !important;
  backdrop-filter: blur(32px) saturate(180%) !important;
  -webkit-backdrop-filter: blur(32px) saturate(180%) !important;
  border: 1px solid rgba(255, 255, 255, 0.6) !important;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.9) !important;
  border-radius: 24px !important;
  overflow: hidden !important;
  padding: 12px !important;
}

.glass-dropdown-menu .el-dropdown-menu__item {
  color: var(--color-text-secondary) !important;
  border-radius: 14px !important;
  margin: 2px 0 !important;
  padding: 11px 14px !important;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

.glass-dropdown-menu .el-dropdown-menu__item:hover {
  color: var(--color-text-primary) !important;
  background-color: rgba(255, 255, 255, 0.65) !important;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8) !important;
  transform: translateX(2px) !important;
}

.glass-dropdown-menu .el-dropdown-menu__item--divided {
  border-top: 1px solid rgba(0, 0, 0, 0.06) !important;
  margin-top: 8px !important;
  padding-top: 14px !important;
}

.glass-dropdown-menu .el-popper__arrow,
.glass-dropdown-menu .el-popper__arrow::before {
  display: none !important;
}

.glass-dropdown-menu .el-popper__arrow,
.glass-dropdown-menu .el-popper__arrow::before {
  display: none !important;
}

/* 彻底清除 popper 容器样式 */
.el-popper,
.el-popper.is-light,
.el-popper__arrow {
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
  backdrop-filter: none !important;
  padding: 0 !important;
  margin: 0 !important;
  transition: none !important;
  animation: none !important;
}

/* 消除 Element Plus dropdown popper 展开时的透明闪烁 */
.el-fade-in-linear-enter-active,
.el-fade-in-linear-leave-active {
  transition: none !important;
}

.el-fade-in-linear-enter-from,
.el-fade-in-linear-enter-to {
  opacity: 1 !important;
}

.el-fade-in-linear-leave-to,
.el-fade-in-linear-leave-from {
  opacity: 1 !important;
}

.el-zoom-in-top-enter-active,
.el-zoom-in-top-leave-active {
  transition: none !important;
}

.el-zoom-in-top-enter-from,
.el-zoom-in-top-enter-to {
  opacity: 1 !important;
  transform: none !important;
}

.el-zoom-in-top-leave-to,
.el-zoom-in-top-leave-from {
  opacity: 1 !important;
  transform: none !important;
}

.el-popper__arrow {
  display: none !important;
}

/* 修复下拉框圆角问题 */
.el-popper {
  border-radius: 24px !important;
  overflow: hidden !important;
}

.el-popper.is-light {
  border-radius: 24px !important;
  overflow: hidden !important;
}

.glass-dropdown-menu {
  border-radius: 24px !important;
  overflow: hidden !important;
}

.el-dropdown-menu__item {
  color: var(--color-text-secondary) !important;
  border-radius: 12px;
  margin: 2px 0;
  padding: 11px 14px !important;
  transition: all var(--transition-fast);
  position: relative;
  overflow: hidden;
}

.el-dropdown-menu__item:hover {
  color: var(--color-text-primary) !important;
  background-color: rgba(255, 255, 255, 0.65) !important;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  box-shadow: 
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  transform: translateX(2px);
}

.el-dropdown-menu__item::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left var(--transition-slow);
}

.el-dropdown-menu__item:hover::before {
  left: 100%;
}

.el-carousel__indicators .el-carousel__indicator .el-carousel__button {
  background-color: var(--color-text-muted);
  border-radius: 2px;
  transition: all var(--transition-fast);
}

.el-carousel__indicators .el-carousel__indicator.is-active .el-carousel__button {
  background-color: var(--color-text-primary);
  width: 24px;
}

.el-pagination {
  --el-pagination-bg-color: transparent;
  --el-pagination-text-color: var(--color-text-secondary);
  --el-pagination-button-color: var(--color-text-secondary);
  --el-pagination-hover-color: var(--color-text-primary);
  --el-pagination-button-disabled-color: var(--color-text-muted);
}

.el-pagination .el-pager li {
  background-color: transparent;
  color: var(--color-text-secondary);
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.el-pagination .el-pager li.is-active {
  color: var(--color-text-primary);
  background-color: var(--color-bg-glass);
  backdrop-filter: blur(10px);
  border: 1px solid var(--color-border);
}

.el-pagination .el-pager li:hover {
  color: var(--color-text-primary);
  background-color: var(--color-bg-glass);
}

.el-pagination button {
  background-color: transparent !important;
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
}

.el-pagination button:hover {
  background-color: var(--color-bg-glass) !important;
}

.el-select {
  --el-select-bg-color: var(--color-bg-glass);
  --el-select-border-color: var(--color-border);
  --el-select-hover-border-color: var(--color-border-hover);
}

.el-select .el-input__wrapper {
  background-color: var(--color-bg-glass) !important;
  backdrop-filter: blur(10px);
}

.el-select-dropdown {
  background-color: rgba(255, 255, 255, 0.7) !important;
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 1px solid rgba(255, 255, 255, 0.3) !important;
  box-shadow: 
    0 8px 32px rgba(0, 0, 0, 0.1),
    0 1px 2px rgba(0, 0, 0, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.6) !important;
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: all var(--transition-base);
}

.el-select-dropdown__item {
  color: var(--color-text-secondary) !important;
  border-radius: var(--radius-sm);
  margin: 4px 8px;
  padding: 10px 12px !important;
  transition: all var(--transition-fast);
  position: relative;
  overflow: hidden;
}

.el-select-dropdown__item.selected,
.el-select-dropdown__item:hover {
  color: var(--color-text-primary) !important;
  background-color: rgba(255, 255, 255, 0.5) !important;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  box-shadow: 
    0 2px 8px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  transform: translateY(-1px);
}

.el-select-dropdown__item::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left var(--transition-slow);
}

.el-select-dropdown__item:hover::before {
  left: 100%;
}

.el-dialog {
  --el-dialog-bg-color: rgba(255, 255, 255, 0.95);
  --el-dialog-title-font-size: 18px;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}

.el-dialog__header {
  border-bottom: 1px solid var(--color-border);
  margin-right: 0;
  padding: 20px 24px;
}

.el-dialog__title {
  color: var(--color-text-primary);
  font-weight: 600;
}

.el-dialog__body {
  color: var(--color-text-secondary);
  padding: 24px;
}

.el-dialog__footer {
  border-top: 1px solid var(--color-border);
  padding: 16px 24px;
}

.el-form-item__label {
  color: var(--color-text-secondary);
}

.el-radio {
  --el-radio-text-color: var(--color-text-secondary);
  --el-radio-input-border-color: var(--color-border);
  --el-radio-input-bg-color: var(--color-bg-glass);
}

.el-radio__input.is-checked .el-radio__inner {
  background-color: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

.el-radio__label {
  color: var(--color-text-secondary);
}

.el-radio.is-checked .el-radio__label {
  color: var(--color-text-primary);
}

.el-checkbox {
  --el-checkbox-text-color: var(--color-text-secondary);
  --el-checkbox-input-border-color: var(--color-border);
  --el-checkbox-input-bg-color: var(--color-bg-glass);
}

.el-checkbox__input.is-checked .el-checkbox__inner {
  background-color: var(--color-text-primary);
  border-color: var(--color-text-primary);
}

.el-checkbox__input.is-checked .el-checkbox__inner::after {
  border-color: var(--color-bg-primary);
}

.el-checkbox__label {
  color: var(--color-text-secondary);
}

.el-checkbox.is-checked .el-checkbox__label {
  color: var(--color-text-primary);
}

.el-tag {
  --el-tag-bg-color: var(--color-bg-glass);
  --el-tag-border-color: var(--color-border);
  --el-tag-text-color: var(--color-text-secondary);
  backdrop-filter: blur(10px);
  border-radius: var(--radius-sm);
}

.el-tag--success {
  --el-tag-bg-color: rgba(74, 222, 128, 0.1);
  --el-tag-border-color: rgba(74, 222, 128, 0.2);
  --el-tag-text-color: #4ade80;
}

.el-tag--warning {
  --el-tag-bg-color: rgba(251, 191, 36, 0.1);
  --el-tag-border-color: rgba(251, 191, 36, 0.2);
  --el-tag-text-color: #fbbf24;
}

.el-tag--danger {
  --el-tag-bg-color: rgba(248, 113, 113, 0.1);
  --el-tag-border-color: rgba(248, 113, 113, 0.2);
  --el-tag-text-color: #f87171;
}

.el-table {
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: var(--color-bg-glass);
  --el-table-header-text-color: var(--color-text-secondary);
  --el-table-text-color: var(--color-text-primary);
  --el-table-border-color: var(--color-border);
  --el-table-row-hover-bg-color: var(--color-bg-glass-hover);
}

.el-table th.el-table__cell {
  background-color: var(--color-bg-glass);
  backdrop-filter: blur(10px);
  color: var(--color-text-secondary);
  font-weight: 500;
}

.el-table td.el-table__cell {
  border-bottom: 1px solid var(--color-border);
}

.el-empty {
  --el-empty-text-color: var(--color-text-tertiary);
}

.el-tabs {
  --el-tabs-header-bg-color: transparent;
}

.el-tabs__item {
  color: var(--color-text-tertiary);
  transition: all var(--transition-fast);
}

.el-tabs__item.is-active {
  color: var(--color-text-primary);
}

.el-tabs__item:hover {
  color: var(--color-text-secondary);
}

.el-tabs__active-bar {
  background-color: var(--color-text-primary);
}

.el-tabs__nav-wrap::after {
  background-color: var(--color-border);
}

/* 页面变换动画 - 优化后的丝滑切换 */
.page-transition-enter-active,
.page-transition-leave-active {
  transition: opacity 0.2s ease;
}

.page-transition-enter-from,
.page-transition-leave-to {
  opacity: 0;
}

/* 通用工具类 */
.container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 24px;
}

.card-hover {
  transition: transform var(--transition-base), box-shadow var(--transition-base);
}

.card-hover:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-glass-lg);
}

.text-gradient {
  background: linear-gradient(135deg, #ffffff 0%, rgba(255, 255, 255, 0.6) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 滚动条样式 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: var(--color-bg-secondary);
}

::-webkit-scrollbar-thumb {
  background: var(--color-border-light);
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: var(--color-border-hover);
}

/* 光效装饰 */
.glow-effect {
  position: relative;
}

.glow-effect::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(0, 0, 0, 0.03) 0%, transparent 70%);
  pointer-events: none;
}

/* 悬浮动画 */
@keyframes float {
  0%, 100% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
}

.animate-float {
  animation: float 6s ease-in-out infinite;
}

/* 脉冲光效 */
@keyframes pulse-glow {
  0%, 100% { box-shadow: 0 0 20px rgba(0, 0, 0, 0.1); }
  50% { box-shadow: 0 0 40px rgba(0, 0, 0, 0.15); }
}

.animate-pulse-glow {
  animation: pulse-glow 3s ease-in-out infinite;
}
</style>
