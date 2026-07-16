<script setup>
  import { onMounted, onUnmounted, ref, nextTick } from "vue"

  const props = defineProps({
    title: String,
    size: {
      type: String,
      default: "md", // sm, md, lg
    },
    showCloseButton: {
      type: Boolean,
      default: true,
    },
    closeOnBackdrop: {
      type: Boolean,
      default: true,
    },
    closeOnEscape: {
      type: Boolean,
      default: true,
    },
    busy: {
      type: Boolean,
      default: false,
    },
  })

  const emit = defineEmits(["close"])

  const modalRef = ref(null)
  let previousActiveElement = null
  let originalOverflow = ""

  const sizeClasses = {
    sm: "max-w-md",
    md: "max-w-lg",
    lg: "max-w-3xl",
  }

  const handleBackdropClick = () => {
    if (!props.busy && props.closeOnBackdrop) {
      emit("close")
    }
  }

  const handleCloseButton = () => {
    if (!props.busy) {
      emit("close")
    }
  }

  const handleKeyDown = e => {
    if (e.key === "Escape" && props.closeOnEscape && !props.busy) {
      emit("close")
      return
    }

    if (e.key === "Tab" && modalRef.value) {
      // Focus Trap
      const focusableElements = Array.from(
        modalRef.value.querySelectorAll(
          'button:not(:disabled), [href], input:not(:disabled), select:not(:disabled), textarea:not(:disabled), [tabindex]:not([tabindex="-1"])',
        ),
      )
      if (focusableElements.length === 0) return

      const firstElement = focusableElements[0]
      const lastElement = focusableElements[focusableElements.length - 1]

      if (e.shiftKey) {
        if (document.activeElement === firstElement) {
          lastElement.focus()
          e.preventDefault()
        }
      } else {
        if (document.activeElement === lastElement) {
          firstElement.focus()
          e.preventDefault()
        }
      }
    }
  }

  onMounted(() => {
    // Store previous focus
    previousActiveElement = document.activeElement

    // Body scroll lock
    originalOverflow = document.body.style.overflow || ""
    document.body.style.overflow = "hidden"

    window.addEventListener("keydown", handleKeyDown)

    // Focus initial element
    nextTick(() => {
      if (modalRef.value) {
        const focusable = modalRef.value.querySelector(
          "input:not(:disabled), select:not(:disabled), textarea:not(:disabled), button:not(:disabled)",
        )
        if (focusable) {
          focusable.focus()
        } else {
          modalRef.value.focus()
        }
      }
    })
  })

  onUnmounted(() => {
    // Restore body scroll lock
    document.body.style.overflow = originalOverflow

    window.removeEventListener("keydown", handleKeyDown)

    // Return focus
    if (
      previousActiveElement &&
      typeof previousActiveElement.focus === "function"
    ) {
      previousActiveElement.focus()
    }
  })
</script>

<template>
  <div
    class="fixed inset-0 z-50 flex items-center justify-center p-4 overflow-y-auto"
    role="dialog"
    aria-modal="true"
    aria-labelledby="modal-title"
  >
    <!-- Translucent Backdrop -->
    <div
      class="fixed inset-0 transition-opacity bg-slate-900/60 backdrop-blur-sm"
      @click="handleBackdropClick"
    ></div>

    <!-- Modal Card (no overflow-hidden on outer surface to avoid clipping dropdowns) -->
    <div
      ref="modalRef"
      tabindex="-1"
      class="relative bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-3xl shadow-[var(--shadow-modal)] text-[var(--color-text)] w-full transform transition-all flex flex-col max-h-[calc(100vh-48px)] z-10 font-outfit focus:outline-none"
      :class="sizeClasses[size]"
    >
      <!-- Close Button -->
      <button
        v-if="showCloseButton"
        @click="handleCloseButton"
        :disabled="busy"
        class="absolute top-4 right-4 text-[var(--color-text-muted)]/60 hover:text-[var(--color-text)] disabled:opacity-30 disabled:cursor-not-allowed hover:bg-[var(--color-surface-muted)] p-2 rounded-full transition-colors z-20"
        aria-label="Close modal"
      >
        <svg
          class="w-5 h-5"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="2.5"
            d="M6 18L18 6M6 6l12 12"
          />
        </svg>
      </button>

      <!-- Header -->
      <div class="px-6 pt-6 pb-4 border-b border-[var(--color-border)]">
        <slot name="header">
          <h2
            id="modal-title"
            class="text-xl font-bold text-[var(--color-text)] pr-8"
          >
            {{ title }}
          </h2>
        </slot>
      </div>

      <!-- Scrollable Body (overflow-y-auto on body but not overflow-hidden to allow dropdowns to pop up) -->
      <div class="flex-1 min-h-0 p-6 overflow-y-auto">
        <slot></slot>
      </div>

      <!-- Footer -->
      <div
        v-if="$slots.footer"
        class="px-6 py-4 bg-[var(--color-surface-muted)] border-t border-[var(--color-border)] flex justify-end gap-3 rounded-b-3xl"
      >
        <slot name="footer"></slot>
      </div>
    </div>
  </div>
</template>
