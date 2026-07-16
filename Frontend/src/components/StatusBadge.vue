<script setup>
import { computed } from 'vue'
import { statusBadgeStyle } from '@/utils/statusColor'

const props = defineProps({
  /** Full status object { id, name, statusColor|color, ... } */
  status: { type: Object, default: null },
  /** Override: status display name */
  name: { type: String, default: null },
  /** Override: hex color string */
  color: { type: String, default: null },
  /** Compact size variant */
  compact: { type: Boolean, default: false },
  /** Show a small dot indicator instead of full background */
  dot: { type: Boolean, default: false },
})

/**
 * Resolve the display name from either the explicit prop or the status object.
 */
const displayName = computed(() => {
  if (props.name) return props.name
  if (props.status?.name) return props.status.name
  return '—'
})

/**
 * Resolve the color from either the explicit prop or the status object.
 * The status object may have `statusColor` (from task responses embedding StatusList)
 * or `color` (from the /statuses DTO endpoint).
 */
const resolvedColor = computed(() => {
  if (props.color) return props.color
  if (props.status?.statusColor) return props.status.statusColor
  if (props.status?.color) return props.status.color
  return null
})

/**
 * Computed badge styles using the shared utility.
 */
const badgeResult = computed(() => statusBadgeStyle(resolvedColor.value))
</script>

<template>
  <!-- Dot mode: small colored circle + text -->
  <span
    v-if="dot"
    class="inline-flex items-center gap-1.5 text-xs font-semibold tracking-wide"
    :title="displayName"
  >
    <span
      class="w-2.5 h-2.5 rounded-full shrink-0 ring-1 ring-black/5"
      :style="{ backgroundColor: resolvedColor || 'var(--color-text-muted)' }"
    ></span>
    <span class="text-[var(--color-text)]">{{ displayName }}</span>
  </span>

  <!-- Badge mode: pill with dynamic background and calculated foreground -->
  <span
    v-else
    class="inline-flex items-center rounded-full font-bold shadow-xs tracking-wide leading-none whitespace-nowrap"
    :class="compact ? 'text-[10px] px-2 py-1' : 'text-xs px-3 py-1.5'"
    :style="badgeResult.style"
    :title="displayName"
  >
    {{ displayName }}
  </span>
</template>
