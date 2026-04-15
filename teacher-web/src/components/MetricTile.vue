<script setup lang="ts">
defineProps<{
  label: string
  value: string | number
  hint: string
}>()
</script>

<template>
  <div class="surface metric-tile">
    <div class="metric-label">{{ label }}</div>
    <div class="metric-value">{{ value }}</div>
    <div class="metric-hint">{{ hint }}</div>
  </div>
</template>

<style scoped>
.metric-tile {
  padding: 18px 18px 20px;
  position: relative;
  overflow: hidden;
}

.metric-tile::before {
  content: "";
  position: absolute;
  inset: 0 auto 0 0;
  width: 4px;
  background: linear-gradient(180deg, #2f6bff 0%, #6ea8ff 100%);
}

.metric-label {
  color: var(--text-soft);
  font-size: 12px;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.metric-value {
  margin-top: 12px;
  font-size: 34px;
  font-weight: 700;
  letter-spacing: -0.04em;
}

.metric-hint {
  margin-top: 8px;
  color: var(--text-soft);
  font-size: 13px;
}
</style>
