<script setup>
  import { ref } from "vue"
  import router from "@/router"
  import { postLogin } from "@/lib/fetchMethod.js"

  // ERROR
  const errorMessage = ref("")
  const showError = message => {
    errorMessage.value = message
    setTimeout(() => {
      errorMessage.value = ""
    }, 10000)
  }
  const closeErrorBox = () => {
    errorMessage.value = ""
  }

  const user = ref({})
  const username = ref("")
  const password = ref("")
  const userIncorrect = ref("")
  const userLogin = async () => {
    user.value = {
      username: username.value,
      password: password.value,
    }

    try {
      const res = await postLogin(`${import.meta.env.VITE_BASE_URL}/login`, user.value)
      if (res.ok) {
        router.push({ name: "Board" })
      } else {
        userIncorrect.value = "Username or Password is incorrect"
        showError(userIncorrect.value)
      }
    } catch (error) {
      console.log(error)
      showError("Username or Password is incorrect")
    }
  }

  const showPassword = ref(false)
  function togglePasswordVisibility() {
    showPassword.value = !showPassword.value
  }
</script>

<template>
  <div
    class="flex items-center justify-center min-h-screen bg-gradient-to-tr from-ocean-900 via-ocean-800 to-ocean-600 font-outfit"
  >
    <!-- Main Container with Glassmorphism -->
    <div
      class="flex w-full max-w-4xl overflow-hidden bg-white/95 backdrop-blur-md shadow-2xl rounded-3xl border border-white/20 mx-4 transition-all duration-500"
    >
      <!-- Left Section: Login Form -->
      <div
        class="flex flex-col items-center justify-center flex-1 p-10 bg-white"
      >
        <div class="flex items-center space-x-2 mb-2">
          <svg class="w-8 h-8 text-ocean-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2.5" d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
          </svg>
          <span class="text-2xl font-black tracking-wider text-ocean-900">ITBKK KANBAN</span>
        </div>
        <h2 class="mb-1 text-2xl font-bold text-gray-800">Welcome Back</h2>
        <p class="mb-8 text-sm text-gray-400">
          Sign in to access your task board
        </p>

        <!-- Username Input -->
        <div class="w-full mb-4">
          <label for="username" class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">
            Username
          </label>
          <div class="flex items-center p-3 bg-ocean-50/50 border border-ocean-100 hover:border-ocean-300 focus-within:border-ocean-500 focus-within:ring-2 focus-within:ring-ocean-100 rounded-xl transition-all duration-300">
            <img
              src="@/assets/user.svg"
              alt="user icon"
              class="h-5 w-5 text-ocean-600 p-0.5 opacity-80 mr-2"
            />
            <input
              v-model="username"
              id="username"
              type="text"
              class="flex-1 bg-transparent outline-none text-gray-700 placeholder-gray-400 itbkk-username"
              placeholder="Enter your username"
              required
              maxlength="50"
            />
          </div>
        </div>

        <!-- Password Input -->
        <div class="relative w-full mb-6">
          <label for="password" class="block text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">
            Password
          </label>
          <div class="flex items-center p-3 bg-ocean-50/50 border border-ocean-100 hover:border-ocean-300 focus-within:border-ocean-500 focus-within:ring-2 focus-within:ring-ocean-100 rounded-xl transition-all duration-300 itbkk-password">
            <img
              src="@/assets/padlock.svg"
              alt="padlock icon"
              class="h-5 w-5 text-ocean-600 p-0.5 opacity-80 mr-2"
            />
            <input
              :type="showPassword ? 'text' : 'password'"
              v-model="password"
              id="password"
              class="flex-1 bg-transparent outline-none text-gray-700 placeholder-gray-400"
              placeholder="Enter your password"
              required
              maxlength="14"
            />
            <button
              type="button"
              @click="togglePasswordVisibility"
              class="text-gray-400 hover:text-ocean-600 transition-colors"
            >
              <img
                v-if="showPassword"
                src="@/assets/eye-alt.svg"
                alt="show password"
                class="h-5 w-5 opacity-80"
              />
              <img
                v-else
                src="@/assets/eye-slash-alt.svg"
                alt="hide password"
                class="h-5 w-5 opacity-80"
              />
            </button>
          </div>
          <!-- Error Message Box -->
          <div
            v-if="errorMessage"
            class="relative p-3 mt-4 text-sm text-red-800 bg-red-50 border border-red-200 rounded-xl flex items-center justify-between animate-fade-in"
          >
            <span class="flex-1 mr-6">{{ errorMessage }}</span>
            <button
              @click="closeErrorBox"
              class="text-red-500 hover:text-red-700 transition-colors"
            >
              <img src="@/assets/close.svg" alt="close" class="w-3 h-3" />
            </button>
          </div>
        </div>

        <!-- Login Button -->
        <button
          @click="userLogin"
          :disabled="!username || !password"
          class="w-full py-3 font-bold text-white rounded-xl itbkk-button-signin bg-ocean-600 hover:bg-ocean-700 disabled:bg-ocean-200 disabled:cursor-not-allowed shadow-md hover:shadow-lg transition-all duration-300 hover:-translate-y-0.5 active:translate-y-0"
        >
          Sign In
        </button>
      </div>

      <!-- Right Section: Ocean Background Panel -->
      <div class="hidden md:flex flex-col justify-between p-12 bg-gradient-to-br from-ocean-600 to-ocean-800 text-white w-1/2 relative overflow-hidden">
        <!-- Abstract wave background decor -->
        <div class="absolute inset-0 opacity-10 pointer-events-none">
          <svg class="w-full h-full" viewBox="0 0 100 100" preserveAspectRatio="none">
            <path d="M0,50 C30,40 70,60 100,50 L100,100 L0,100 Z" fill="white"></path>
          </svg>
        </div>
        <div class="relative z-10">
          <div class="bg-white/10 backdrop-blur-md px-3 py-1 rounded-full text-xs font-semibold tracking-wider inline-block mb-6 border border-white/15">
            SSA3 INTEGRATED PROJECT
          </div>
          <h3 class="text-4xl font-extrabold leading-tight mb-4">
            Manage your project tasks beautifully.
          </h3>
          <p class="text-ocean-100 text-sm leading-relaxed">
            Collaborate seamlessly with team members, track stages of development, and maintain full transparency over project goals.
          </p>
        </div>
        <div class="relative z-10 flex items-center justify-between text-xs text-ocean-200 border-t border-white/10 pt-6">
          <span>Local Portfolio Demonstration</span>
          <span>Version 3.0</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
  button {
    font-weight: bold;
  }
</style>
