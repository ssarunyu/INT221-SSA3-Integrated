<script setup>
import { ref } from 'vue';
import router from '@/router';
import UserInfoPopup from './UserInfoPopup.vue';
// Payload
let userAuthItem = JSON.parse(localStorage.getItem("payload"))

// This is default for unauth kub
if(userAuthItem === null || userAuthItem === undefined) {
    userAuthItem = {name: 'Unauthenticate user'}
}

const userInfoStatus = ref(false)
const openUserInfoPopup = () => {
    userInfoStatus.value = true
}
const closeUserInfoPopup = () => {
    userInfoStatus.value = false
}
const handleLogout = () => {
    localStorage.removeItem("payload")
    router.push({ name: 'Login' })
}
</script>

<template>
        <!-- User Info Popup -->
    <UserInfoPopup
        v-if="userInfoStatus"
        @close="closeUserInfoPopup"
        @logout="handleLogout"
    />
    <div class="flex items-center justify-between p-5 bg-gradient-to-r from-[#4195CC] to-[#155a88] text-white rounded-b-lg shadow-lg">
        <h1
            class="text-2xl font-bold transition-transform cursor-pointer hover:scale-105"
            @click="router.push({ name: 'Board' })"
        >
            ITBKK-SSA3 Taskboard
        </h1>
        <div class="flex items-center gap-4">
            <span class="text-sm text-right">
            <div class="font-semibold">{{ userAuthItem.name }}</div>
            <div>{{ userAuthItem.email }}</div>
            </span>
            <img
            src="@/assets/profile-user.svg"
            alt="User Profile"
            class="w-12 h-12 border-2 border-white rounded-full cursor-pointer hover:bg-[#17415e] transition-transform hover:scale-105"
            @click="openUserInfoPopup"
            />
        </div>
    </div>
</template>