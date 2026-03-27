<template>
  <div class="min-h-screen px-4 py-6 md:px-6 lg:px-8">
    <div class="mx-auto grid min-h-[calc(100vh-3rem)] max-w-6xl overflow-hidden rounded-[32px] border border-white/60 bg-white/85 shadow-[0_24px_80px_rgba(213,168,133,0.18)] backdrop-blur-xl lg:grid-cols-[1.1fr_0.9fr]">
      <section class="relative hidden overflow-hidden bg-[linear-gradient(180deg,#fff7f1_0%,#fffdfb_100%)] p-10 lg:block">
        <div class="absolute -right-16 top-10 h-56 w-56 rounded-full bg-[#ffe0d2] blur-3xl"></div>
        <div class="absolute -left-8 bottom-8 h-40 w-40 rounded-full bg-[#f8eadf] blur-3xl"></div>

        <div class="relative z-10 flex h-full flex-col">
          <div class="flex items-center gap-3">
            <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-br from-[#ff8f6b] to-[#f4b08a] text-lg font-bold text-white shadow-[0_12px_28px_rgba(255,143,107,0.35)]">
              T
            </div>
            <div>
              <p class="text-sm font-semibold text-[#3f312b]">ToDoList</p>
              <p class="text-xs text-[#b39a8d]">清爽地安排每一天</p>
            </div>
          </div>

          <div class="my-auto max-w-lg">
            <p class="text-sm font-semibold text-[#d48467]">欢迎回来</p>
            <h1 class="mt-4 text-5xl font-bold leading-tight text-[#2f241f]">用更舒服的方式管理待办、协作与节奏。</h1>
            <p class="mt-5 text-base leading-8 text-[#8e776c]">
              参考首页的新风格，登录页也统一成柔和暖色和大圆角卡片。进入后，你可以直接在“我的清单”里切换视图、查看协作任务和即将到期事项。
            </p>

            <div class="mt-8 grid gap-4 sm:grid-cols-2">
              <div class="rounded-[24px] bg-white/85 p-5 shadow-[0_16px_36px_rgba(213,168,133,0.12)]">
                <p class="text-xs uppercase tracking-[0.18em] text-[#c5aba0]">今日焦点</p>
                <p class="mt-3 text-xl font-semibold text-[#352823]">专注区分明</p>
                <p class="mt-2 text-sm leading-6 text-[#8d776c]">进行中、协作中、已完成三块内容一眼看清。</p>
              </div>
              <div class="rounded-[24px] bg-white/85 p-5 shadow-[0_16px_36px_rgba(213,168,133,0.12)]">
                <p class="text-xs uppercase tracking-[0.18em] text-[#c5aba0]">体验升级</p>
                <p class="mt-3 text-xl font-semibold text-[#352823]">错误可感知</p>
                <p class="mt-2 text-sm leading-6 text-[#8d776c]">后端返回的报错会直接以弹框方式提示，不再只留在控制台。</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="flex items-center justify-center bg-[linear-gradient(180deg,rgba(255,250,246,0.95)_0%,rgba(255,255,255,0.88)_45%,rgba(255,248,243,0.95)_100%)] p-6 md:p-10">
        <div class="w-full max-w-md">
          <div class="mb-8 text-center lg:text-left">
            <p class="text-sm font-semibold text-[#d48467]">登录账户</p>
            <h2 class="mt-3 text-3xl font-bold text-[#2f241f]">继续你的待办计划</h2>
            <p class="mt-2 text-sm leading-6 text-[#9f897d]">请输入邮箱和密码，进入今天的任务面板。</p>
          </div>

          <form @submit.prevent="handleLogin" class="space-y-5 rounded-[28px] border border-white/75 bg-white/92 p-6 shadow-[0_20px_50px_rgba(213,168,133,0.14)]">
            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">邮箱</span>
              <input v-model="loginForm.email" type="email" required class="todo-input" placeholder="you@example.com" />
            </label>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">密码</span>
              <input v-model="loginForm.password" type="password" required class="todo-input" placeholder="请输入密码" />
            </label>

            <button
              type="submit"
              :disabled="submitting"
              class="w-full rounded-2xl bg-[#f36d4f] px-5 py-3.5 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:bg-[#ea6041] disabled:cursor-not-allowed disabled:opacity-60"
            >
              {{ submitting ? '登录中...' : '登录' }}
            </button>

            <p class="text-center text-sm text-[#8d776c]">
              还没有账号？
              <router-link to="/register" class="font-semibold text-[#d56f54] transition hover:text-[#bc563c]">立即注册</router-link>
            </p>
          </form>
        </div>
      </section>
    </div>

    <NoticeDialog
      :open="notice.open"
      :title="notice.title"
      :message="notice.message"
      :tone="notice.tone"
      @close="closeNotice"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import NoticeDialog from './NoticeDialog.vue';
import { extractErrorMessage } from '../utils/http';

const router = useRouter();
const submitting = ref(false);
const loginForm = ref({
  email: '',
  password: ''
});

const notice = ref({
  open: false,
  title: '',
  message: '',
  tone: 'error' as 'error' | 'info'
});

const showNotice = (title: string, message: string, tone: 'error' | 'info' = 'error') => {
  notice.value = {
    open: true,
    title,
    message,
    tone
  };
};

const closeNotice = () => {
  notice.value.open = false;
};

const handleLogin = async () => {
  submitting.value = true;
  try {
    const response = await axios.post('http://localhost:8080/api/auth/login', loginForm.value);
    localStorage.setItem('token', response.data.token);
    localStorage.setItem('user', JSON.stringify(response.data.user));
    router.push('/');
  } catch (error) {
    showNotice('登录失败', extractErrorMessage(error, '登录失败，请检查邮箱和密码后重试。'));
  } finally {
    submitting.value = false;
  }
};
</script>
