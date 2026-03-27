<template>
  <div class="min-h-screen p-4 md:p-6 lg:p-8">
    <div class="mx-auto flex min-h-[calc(100vh-2rem)] max-w-7xl overflow-hidden rounded-[32px] border border-white/60 bg-white/85 shadow-[0_24px_80px_rgba(213,168,133,0.18)] backdrop-blur-xl">
      <aside class="hidden w-[290px] flex-col border-r border-[#f2e4da] bg-[#fff8f4] px-6 py-7 lg:flex">
        <div class="flex items-center gap-3">
          <div class="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-[#ff8f6b] to-[#f4b08a] text-lg font-bold text-white shadow-[0_12px_28px_rgba(255,143,107,0.35)]">
            {{ userInitial }}
          </div>
          <div>
            <p class="text-sm font-semibold text-[#3f312b]">{{ user?.username || '待办用户' }}</p>
            <p class="text-xs text-[#b39a8d]">把今天安排得明明白白</p>
          </div>
        </div>

        <button
          @click="showTasksOverview"
          class="mt-8 flex items-center gap-3 rounded-2xl bg-[#f36d4f] px-4 py-3 text-sm font-semibold text-white shadow-[0_14px_30px_rgba(243,109,79,0.28)] transition hover:-translate-y-0.5 hover:bg-[#ea6041]"
        >
          <span class="flex h-6 w-6 items-center justify-center rounded-full bg-white/20 text-base">+</span>
          {{ selectedSection === 'notes' ? '返回任务总览' : '打开任务总览' }}
        </button>

        <div class="mt-8 space-y-2">
          <button
            type="button"
            class="flex w-full items-center justify-between rounded-2xl px-4 py-3 text-sm font-medium transition"
            :class="selectedSection === 'notes' ? 'bg-[#fff1e8] text-[#ef6f4e]' : 'text-[#7f6d63] hover:bg-white'"
            @click="selectedSection = 'notes'"
          >
            <span>个人备忘录</span>
            <span class="text-xs">Markdown</span>
          </button>
          <button
            type="button"
            class="flex w-full items-center justify-between rounded-2xl px-4 py-3 text-sm font-medium transition"
            :class="selectedSection === 'drive' ? 'bg-[#fff1e8] text-[#ef6f4e]' : 'text-[#7f6d63] hover:bg-white'"
            @click="selectedSection = 'drive'"
          >
            <span>个人网盘</span>
            <span class="text-xs">文件</span>
          </button>
          <button
            v-for="item in primaryViews"
            :key="item.key"
            type="button"
            class="flex w-full items-center justify-between rounded-2xl px-4 py-3 text-sm font-medium transition"
            :class="selectedSection === 'tasks' && selectedView === item.key ? 'bg-[#fff1e8] text-[#ef6f4e]' : 'text-[#7f6d63] hover:bg-white'"
            @click="openTaskView(item.key)"
          >
            <span>{{ item.label }}</span>
            <span class="text-xs">{{ viewCount(item.key) }}</span>
          </button>
        </div>

        <div v-if="selectedSection === 'tasks'" class="mt-10">
          <p class="mb-4 text-xs font-semibold uppercase tracking-[0.28em] text-[#c5aba0]">我的清单</p>
          <div class="space-y-3">
            <button
              v-for="tag in quickTags"
              :key="tag.key"
              type="button"
              class="flex w-full items-center justify-between rounded-2xl px-3 py-2.5 text-left transition"
              :class="selectedView === tag.key ? 'bg-white shadow-sm' : 'hover:bg-white'"
              @click="openTaskView(tag.key)"
            >
              <div class="flex items-center gap-3">
                <span :class="['h-2.5 w-2.5 rounded-full', tag.dot]"></span>
                <span class="text-sm text-[#5c4b42]">{{ tag.label }}</span>
              </div>
              <span class="text-xs text-[#b9a196]">{{ viewCount(tag.key) }}</span>
            </button>
          </div>
        </div>

        <div class="mt-8 rounded-[24px] bg-white/75 p-4">
          <p class="text-xs uppercase tracking-[0.18em] text-[#c5aba0]">当前视图</p>
          <p class="mt-2 text-lg font-semibold text-[#3f312b]">{{ selectedSection === 'notes' ? '个人备忘录' : selectedSection === 'drive' ? '个人网盘' : currentViewLabel }}</p>
          <p class="mt-2 text-sm leading-6 text-[#9a877c]">{{ selectedSection === 'notes' ? '支持 Markdown、图片、音频和视频嵌入，适合记录灵感与资料。' : selectedSection === 'drive' ? '支持上传文本、图片、音频和视频，并生成可预览链接。' : currentViewHint }}</p>
        </div>

        <button
          @click="logout"
          class="mt-auto rounded-2xl border border-[#f1d9cb] px-4 py-3 text-sm font-semibold text-[#9a5d4a] transition hover:bg-white"
        >
          退出登录
        </button>
      </aside>

      <main class="flex-1 bg-[linear-gradient(180deg,rgba(255,250,246,0.95)_0%,rgba(255,255,255,0.88)_45%,rgba(255,248,243,0.95)_100%)] px-4 py-5 md:px-8 md:py-8">
        <div class="mb-6 flex flex-col gap-4 border-b border-[#f1e4db] pb-6 md:flex-row md:items-center md:justify-between">
          <div>
            <p class="text-sm font-medium text-[#d48467]">效率面板</p>
            <h1 class="mt-2 text-3xl font-bold tracking-tight text-[#2f241f] md:text-4xl">今天</h1>
            <p class="mt-2 text-sm text-[#9f897d]">把零散待办整理成清爽、专注、可执行的一天。</p>
          </div>

          <div class="flex items-center gap-3 self-start md:self-auto">
            <div class="rounded-2xl border border-white/80 bg-white/90 px-4 py-3 shadow-[0_12px_30px_rgba(213,168,133,0.12)]">
              <p class="text-xs uppercase tracking-[0.18em] text-[#c5aba0]">当前用户</p>
              <p class="mt-1 text-sm font-semibold text-[#3f312b]">{{ user?.username || '未登录' }}</p>
            </div>
            <div class="hidden rounded-2xl border border-white/80 bg-white/90 px-4 py-3 text-right shadow-[0_12px_30px_rgba(213,168,133,0.12)] sm:block">
              <p class="text-xs uppercase tracking-[0.18em] text-[#c5aba0]">状态</p>
              <p class="mt-1 text-sm font-semibold text-[#68a47f]">{{ stats.completed }} 项已完成</p>
            </div>
          </div>
        </div>

        <TodoList
          v-if="selectedSection === 'tasks'"
          :current-user-name="user?.username || ''"
          :selected-view="selectedView"
          @stats-change="handleStatsChange"
        />
        <NoteBoard v-else-if="selectedSection === 'notes'" :current-user-name="user?.username || ''" />
        <DriveBoard v-else />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import TodoList from '../components/TodoList.vue';
import DriveBoard from '../components/DriveBoard.vue';
import NoteBoard from '../components/NoteBoard.vue';

type ViewKey = 'today' | 'all' | 'collaborative' | 'completed' | 'created' | 'dueSoon' | 'assigned';

const router = useRouter();
const user = ref<any>(null);
const userInitial = ref('T');
const selectedSection = ref<'tasks' | 'notes' | 'drive'>('tasks');
const selectedView = ref<ViewKey>('today');
const stats = ref<Record<ViewKey, number>>({
  today: 0,
  all: 0,
  collaborative: 0,
  completed: 0,
  created: 0,
  dueSoon: 0,
  assigned: 0
});

const primaryViews: Array<{ key: ViewKey; label: string }> = [
  { key: 'today', label: '今天' },
  { key: 'all', label: '全部任务' },
  { key: 'collaborative', label: '协作事项' },
  { key: 'completed', label: '已完成' }
];

const quickTags: Array<{ key: ViewKey; label: string; dot: string }> = [
  { key: 'created', label: '我创建的', dot: 'bg-[#ff8e72]' },
  { key: 'assigned', label: '分配给我的', dot: 'bg-[#7ab8ff]' },
  { key: 'dueSoon', label: '即将到期', dot: 'bg-[#8fcf9f]' }
];

const currentViewMeta: Record<ViewKey, { label: string; hint: string }> = {
  today: { label: '今天', hint: '聚焦今天要推进的事项，默认隐藏已完成内容。' },
  all: { label: '全部任务', hint: '查看你当前能访问到的所有任务，包含进行中和已完成。' },
  collaborative: { label: '协作事项', hint: '只看多人协作任务，便于跟进配合状态。' },
  completed: { label: '已完成', hint: '回顾已经收尾的内容，检查归档情况。' },
  created: { label: '我创建的', hint: '查看你创建并负责维护的任务列表。' },
  dueSoon: { label: '即将到期', hint: '优先处理截止时间临近的任务，避免遗忘。' },
  assigned: { label: '分配给我的', hint: '筛选包含你参与的任务，快速进入执行。' }
};

const currentViewLabel = computed(() => currentViewMeta[selectedView.value].label);
const currentViewHint = computed(() => currentViewMeta[selectedView.value].hint);

const viewCount = (key: ViewKey) => stats.value[key];

const openTaskView = (view: ViewKey) => {
  selectedSection.value = 'tasks';
  selectedView.value = view;
};

const showTasksOverview = () => {
  selectedSection.value = 'tasks';
  selectedView.value = 'all';
};

const handleStatsChange = (nextStats: Record<ViewKey, number>) => {
  stats.value = nextStats;
};

onMounted(() => {
  const userStr = localStorage.getItem('user');
  if (userStr) {
    user.value = JSON.parse(userStr);
    userInitial.value = user.value?.username?.slice(0, 1)?.toUpperCase() || 'T';
  }
});

const logout = () => {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
  router.push('/login');
};
</script>
