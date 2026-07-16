<script setup>
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/authStore';
import AppModal from "./AppModal.vue";

const router = useRouter();
const userLogin = JSON.parse(localStorage.getItem("payload"));

const logout = () => {
  const authStore = useAuthStore();
  authStore.clearTokens()
  router.push({ name: 'Login' });
};

</script>

<template>
  <AppModal title="User Profile" size="sm" @close="$emit('close')">
    <div class="space-y-6">
      <!-- User Info Header -->
      <div class="flex items-center space-x-4 p-4 bg-[var(--color-surface-muted)] border border-[var(--color-border)] rounded-2xl">
        <img
          src="@/assets/profile-user-b.svg"
          alt="User Profile"
          class="object-cover w-14 h-14 rounded-full shadow-md border-2 border-white"
        />
        <div>
          <h3 class="text-lg font-bold text-[var(--color-text)] leading-tight">
            {{ userLogin.name }}
          </h3>
          <p class="text-xs font-semibold text-[var(--color-primary)] mt-0.5 tracking-wider uppercase">Role: {{ userLogin.role }}</p>
        </div>
      </div>

      <!-- User Details -->
      <div class="space-y-3 px-1 text-sm">
        <div class="flex items-center justify-between border-b border-[var(--color-border)]/50 pb-2">
          <span class="font-semibold text-[var(--color-text-muted)]">Username</span>
          <span class="text-[var(--color-text)] font-medium">{{ userLogin.sub }}</span>
        </div>
        <div class="flex items-center justify-between border-b border-[var(--color-border)]/50 pb-2">
          <span class="font-semibold text-[var(--color-text-muted)]">Email</span>
          <span class="text-[var(--color-text)] font-medium">{{ userLogin.email }}</span>
        </div>
        <div class="flex items-center justify-between">
          <span class="font-semibold text-[var(--color-text-muted)]">Issuer (ISS)</span>
          <span class="text-[var(--color-text)] font-medium">{{ userLogin.iss }}</span>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="flex justify-end gap-3 w-full">
        <button
          @click="logout"
          class="flex items-center px-5 py-2.5 text-sm font-semibold text-white bg-red-600 hover:bg-red-700 rounded-xl shadow-md hover:shadow-lg transition-all"
        >
          <img src="@/assets/alert.svg" class="h-4 w-4 mr-2 text-white fill-current" alt="Logout Icon" />
          <span>Logout</span>
        </button>
        <button
          @click="$emit('close')"
          class="px-5 py-2.5 text-sm font-semibold text-[var(--color-text-muted)] bg-[var(--color-surface-muted)] border border-[var(--color-border)] hover:bg-[var(--color-surface-hover)] rounded-xl transition-all"
        >
          Cancel
        </button>
      </div>
    </template>
  </AppModal>
</template>
