<template>
  <div class="min-h-screen px-4 py-6 md:px-6 lg:px-8">
    <div class="mx-auto grid min-h-[calc(100vh-3rem)] max-w-6xl overflow-hidden rounded-[32px] border border-white/60 bg-white/85 shadow-[0_24px_80px_rgba(213,168,133,0.18)] backdrop-blur-xl lg:grid-cols-[1.1fr_0.9fr]">
      <section class="relative hidden overflow-hidden bg-[linear-gradient(180deg,#fff7f1_0%,#fffdfb_100%)] p-10 lg:block">
        <div class="absolute right-0 top-0 h-64 w-64 rounded-full bg-[#ffe3d3] blur-3xl"></div>
        <div class="absolute -left-10 bottom-0 h-48 w-48 rounded-full bg-[#f9ede3] blur-3xl"></div>

        <div class="relative z-10 flex h-full flex-col">
          <div class="flex items-center gap-3">
            <div class="flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-br from-[#ff8f6b] to-[#f4b08a] text-lg font-bold text-white shadow-[0_12px_28px_rgba(255,143,107,0.35)]">
              T
            </div>
            <div>
              <p class="text-sm font-semibold text-[#3f312b]">ToDoList</p>
              <p class="text-xs text-[#b39a8d]">轻盈的个人与协作任务台</p>
            </div>
          </div>

          <div class="my-auto max-w-lg">
            <p class="text-sm font-semibold text-[#d48467]">创建账户</p>
            <h1 class="mt-4 text-5xl font-bold leading-tight text-[#2f241f]">把你的清单、协作者和节奏都收进一个页面里。</h1>
            <p class="mt-5 text-base leading-8 text-[#8e776c]">
              注册后就可以使用新的待办首页风格，任务卡片、统计面板、我的清单筛选和错误弹框都已经统一好了。
            </p>

            <div class="mt-8 space-y-4">
              <div class="rounded-[24px] bg-white/85 p-5 shadow-[0_16px_36px_rgba(213,168,133,0.12)]">
                <p class="text-sm font-semibold text-[#352823]">页面更接近参考图</p>
                <p class="mt-2 text-sm leading-6 text-[#8d776c]">暖色背景、左侧导航、大圆角卡片和更细腻的分区层次都已经打通。</p>
              </div>
              <div class="rounded-[24px] bg-white/85 p-5 shadow-[0_16px_36px_rgba(213,168,133,0.12)]">
                <p class="text-sm font-semibold text-[#352823]">交互更完整</p>
                <p class="mt-2 text-sm leading-6 text-[#8d776c]">登录、注册、任务接口异常会直接以弹框提示，信息反馈更直观。</p>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="flex items-center justify-center bg-[linear-gradient(180deg,rgba(255,250,246,0.95)_0%,rgba(255,255,255,0.88)_45%,rgba(255,248,243,0.95)_100%)] p-6 md:p-10">
        <div class="w-full max-w-md">
          <div class="mb-8 text-center lg:text-left">
            <p class="text-sm font-semibold text-[#d48467]">注册账户</p>
            <h2 class="mt-3 text-3xl font-bold text-[#2f241f]">开始整理你的任务节奏</h2>
            <p class="mt-2 text-sm leading-6 text-[#9f897d]">填写基础信息后，就可以进入新的待办界面。</p>
          </div>

          <form @submit.prevent="handleRegister" class="space-y-5 rounded-[28px] border border-white/75 bg-white/92 p-6 shadow-[0_20px_50px_rgba(213,168,133,0.14)]">
            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">用户名</span>
              <input v-model="registerForm.username" type="text" required class="todo-input" placeholder="请输入用户名" />
            </label>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">邮箱</span>
              <input v-model="registerForm.email" type="email" required class="todo-input" placeholder="you@example.com" />
            </label>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">密码</span>
              <input v-model="registerForm.password" type="password" required class="todo-input" placeholder="至少填写一个可用密码" />
            </label>

            <button
              type="submit"
              :disabled="submitting"
              class="w-full rounded-2xl bg-[#f36d4f] px-5 py-3.5 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:bg-[#ea6041] disabled:cursor-not-allowed disabled:opacity-60"
            >
              {{ submitting ? '注册中...' : '注册' }}
            </button>

            <p class="text-center text-sm text-[#8d776c]">
              已有账号？
              <router-link to="/login" class="font-semibold text-[#d56f54] transition hover:text-[#bc563c]">去登录</router-link>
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
const registerForm = ref({
  username: '',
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

const handleRegister = async () => {
  submitting.value = true;
  try {
    await axios.post('http://localhost:8080/api/auth/register', registerForm.value);
    showNotice('注册成功', '账号已经创建完成，请使用刚注册的邮箱和密码登录。', 'info');
    window.setTimeout(() => {
      router.push('/login');
    }, 600);
  } catch (error) {
    showNotice('注册失败', extractErrorMessage(error, '注册失败，请检查输入内容后重试。'));
  } finally {
    submitting.value = false;
  }
};
</script>
