<template>
  <div class="space-y-6">
    <section class="grid gap-4 xl:grid-cols-[minmax(0,1.6fr)_340px]">
      <div class="rounded-[28px] border border-white/70 bg-white/92 p-5 shadow-[0_18px_50px_rgba(214,177,149,0.15)] md:p-6">
        <div class="flex flex-col gap-5 lg:flex-row lg:items-start lg:justify-between">
          <div>
            <p class="text-sm font-semibold text-[#d37b61]">我的项目</p>
            <h2 class="mt-2 text-2xl font-bold text-[#2f241f]">把重点留给真正重要的事</h2>
            <p class="mt-2 max-w-2xl text-sm leading-6 text-[#9c867b]">
              当前正在查看“{{ activeViewText }}”视图，左侧“我的清单”已经接入真实筛选逻辑。
            </p>
          </div>

          <div class="flex flex-wrap gap-3">
            <button
              @click="showAddForm = true"
              class="rounded-2xl bg-[#f36d4f] px-5 py-3 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:-translate-y-0.5 hover:bg-[#ea6041]"
            >
              + 添加任务
            </button>
            <button
              @click="completedListExpanded = !completedListExpanded"
              class="rounded-2xl border border-[#f2ddd1] bg-[#fff8f4] px-5 py-3 text-sm font-semibold text-[#9e6654] transition hover:bg-white"
            >
              {{ completedListExpanded ? '收起已完成' : '查看已完成' }}
            </button>
          </div>
        </div>

        <div class="mt-6 grid gap-3 sm:grid-cols-3">
          <div class="rounded-2xl bg-[#fff7f1] p-4">
            <p class="text-xs uppercase tracking-[0.16em] text-[#c5a498]">全部任务</p>
            <p class="mt-3 text-3xl font-bold text-[#362924]">{{ todos.length }}</p>
          </div>
          <div class="rounded-2xl bg-[#f7fbff] p-4">
            <p class="text-xs uppercase tracking-[0.16em] text-[#9bb6d8]">筛选结果</p>
            <p class="mt-3 text-3xl font-bold text-[#28435d]">{{ filteredActiveTodos.length + filteredCompletedTodos.length }}</p>
          </div>
          <div class="rounded-2xl bg-[#f6fbf7] p-4">
            <p class="text-xs uppercase tracking-[0.16em] text-[#9bb89d]">即将到期</p>
            <p class="mt-3 text-3xl font-bold text-[#28533a]">{{ dueSoonCount }}</p>
          </div>
        </div>
      </div>

      <div class="rounded-[28px] border border-[#f1e3d9] bg-[linear-gradient(180deg,#fff6ef_0%,#fffdfb_100%)] p-5 shadow-[0_18px_50px_rgba(214,177,149,0.12)]">
        <p class="text-xs font-semibold uppercase tracking-[0.24em] text-[#c6a99b]">今日概览</p>
        <div class="mt-5 space-y-4">
          <div class="rounded-2xl bg-white/90 p-4">
            <p class="text-sm text-[#9d887c]">当前负责人</p>
            <p class="mt-1 text-lg font-semibold text-[#352823]">{{ currentUserName || '未命名用户' }}</p>
          </div>
          <div class="rounded-2xl bg-white/90 p-4">
            <p class="text-sm text-[#9d887c]">即将到期</p>
            <p class="mt-1 text-lg font-semibold text-[#d96f54]">{{ dueSoonCount }} 项任务需要留意</p>
          </div>
          <div class="rounded-2xl bg-white/90 p-4">
            <p class="text-sm text-[#9d887c]">团队协作</p>
            <p class="mt-1 text-lg font-semibold text-[#4d647b]">{{ collaborativeCount }} 项任务正在协同推进</p>
          </div>
        </div>
      </div>
    </section>

    <section v-if="showAddForm" class="rounded-[28px] border border-[#f1e3d9] bg-white/95 p-5 shadow-[0_18px_50px_rgba(214,177,149,0.14)] md:p-6">
      <div class="mb-5 flex items-center justify-between">
        <div>
          <p class="text-sm font-semibold text-[#d37b61]">新建任务</p>
          <h3 class="mt-1 text-xl font-bold text-[#2f241f]">补充标题、说明和协作者</h3>
        </div>
        <button @click="showAddForm = false" class="rounded-full bg-[#fff3ed] px-4 py-2 text-sm font-medium text-[#b26a52] transition hover:bg-[#ffe8dd]">关闭</button>
      </div>

      <form @submit.prevent="addTodo" class="grid gap-4 md:grid-cols-2">
        <label class="space-y-2">
          <span class="text-sm font-medium text-[#6e5b52]">标题</span>
          <input v-model="newTodo.title" required type="text" class="todo-input" placeholder="例如：完成周报整理" />
        </label>

        <label class="space-y-2">
          <span class="text-sm font-medium text-[#6e5b52]">截止日期</span>
          <input v-model="newTodo.dueDate" type="datetime-local" class="todo-input" />
        </label>

        <label class="space-y-2 md:col-span-2">
          <span class="text-sm font-medium text-[#6e5b52]">描述</span>
          <textarea v-model="newTodo.description" rows="4" class="todo-input resize-none" placeholder="写一点任务背景或验收标准"></textarea>
        </label>

        <label class="space-y-2">
          <span class="text-sm font-medium text-[#6e5b52]">协作模式</span>
          <select v-model="newTodo.collaborationMode" class="todo-input">
            <option value="ANY_COMPLETE">任意一人完成</option>
            <option value="ALL_COMPLETE">所有人完成</option>
          </select>
        </label>

        <div class="space-y-2">
          <span class="text-sm font-medium text-[#6e5b52]">协作人员</span>
          <div class="flex flex-wrap gap-2 rounded-2xl border border-[#f2e4db] bg-[#fffaf7] p-3">
            <label v-for="user in users" :key="user.id" class="flex items-center gap-2 rounded-full bg-white px-3 py-2 text-sm text-[#5b4b43] shadow-sm">
              <input v-model="newTodo.collaboratorIds" :value="user.id" type="checkbox" class="h-4 w-4 rounded border-[#d9c1b6] text-[#f36d4f] focus:ring-[#f2a089]" />
              <span>{{ user.username }}</span>
            </label>
          </div>
        </div>

        <div class="flex gap-3 md:col-span-2">
          <button type="submit" class="rounded-2xl bg-[#f36d4f] px-5 py-3 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:bg-[#ea6041]">保存任务</button>
          <button type="button" @click="showAddForm = false" class="rounded-2xl border border-[#f0dad0] bg-[#fff7f2] px-5 py-3 text-sm font-semibold text-[#a36855] transition hover:bg-white">取消</button>
        </div>
      </form>
    </section>

    <section class="grid gap-6 xl:grid-cols-[minmax(0,1.4fr)_minmax(0,1fr)]">
      <div class="rounded-[28px] border border-[#f1e3d9] bg-white/94 p-5 shadow-[0_18px_50px_rgba(214,177,149,0.14)] md:p-6">
        <div class="mb-5 flex items-center justify-between">
          <div>
            <p class="text-sm font-semibold text-[#d37b61]">今天</p>
            <h3 class="mt-1 text-xl font-bold text-[#2f241f]">进行中的任务</h3>
          </div>
          <button @click="toggleActiveList" class="rounded-full bg-[#fff3ed] px-4 py-2 text-sm font-medium text-[#a96a55] transition hover:bg-[#ffe8dd]">
            {{ activeListExpanded ? '收起' : '展开' }}
          </button>
        </div>

        <div v-if="activeListExpanded" class="space-y-4">
          <div v-if="filteredActiveTodos.length === 0" class="rounded-[24px] border border-dashed border-[#ecd8cb] bg-[#fffaf7] px-6 py-14 text-center text-[#ab9488]">
            当前筛选下没有进行中的任务，试试切换“我的清单”或新建一个任务。
          </div>

          <draggable v-else :list="filteredActiveTodos" item-key="id" handle=".drag-handle" @end="onDragEnd">
            <template #item="{ element }">
              <article :class="['group rounded-[24px] border p-5 transition duration-300 hover:-translate-y-0.5 hover:shadow-[0_18px_36px_rgba(213,168,133,0.16)]', cardTone(element)]">
                <div class="flex flex-col gap-4 md:flex-row md:items-start">
                  <div class="flex items-start gap-3">
                    <button class="drag-handle mt-1 cursor-grab text-[#c4a99b] transition hover:text-[#8d7368]">::</button>
                    <input v-model="element.completed" type="checkbox" class="mt-1 h-5 w-5 rounded border-[#d7c1b8] text-[#f36d4f] focus:ring-[#f2a089]" @change="updateTodo(element)" />
                  </div>

                  <div class="min-w-0 flex-1">
                    <div class="flex flex-wrap items-center gap-2">
                      <h4 class="text-lg font-semibold text-[#342925]">{{ element.title }}</h4>
                      <span v-if="isDueSoon(element.dueDate)" class="rounded-full bg-[#ffe3dc] px-2.5 py-1 text-xs font-semibold text-[#d9684b]">明日优先</span>
                      <span class="rounded-full bg-white/80 px-2.5 py-1 text-xs font-medium text-[#90766a]">{{ collaborationLabel(element.collaborationMode) }}</span>
                    </div>

                    <p v-if="element.description" class="mt-2 text-sm leading-6 text-[#8e786d]">{{ element.description }}</p>

                    <div class="mt-4 flex flex-wrap gap-3 text-sm text-[#8f786d]">
                      <span class="rounded-full bg-white/80 px-3 py-1.5">截止：{{ formatDate(element.dueDate) }}</span>
                      <span class="rounded-full bg-white/80 px-3 py-1.5">协作者：{{ collaboratorCount(element) }} 人</span>
                      <span class="rounded-full bg-white/80 px-3 py-1.5">{{ isCreatedByCurrentUser(element) ? '我创建的' : '我参与的' }}</span>
                    </div>

                    <div v-if="element.collaborations && element.collaborations.length > 0" class="mt-4 flex flex-wrap gap-2">
                      <span
                        v-for="collab in element.collaborations"
                        :key="collab.userId"
                        class="flex items-center gap-2 rounded-full px-3 py-2 text-sm"
                        :class="collab.completed ? 'bg-[#edf7ef] text-[#4b7b59]' : 'bg-white/85 text-[#6e5b52]'"
                      >
                        <span>{{ collab.username }}</span>
                        <span class="text-xs font-semibold">{{ collab.completed ? '已完成' : '待确认' }}</span>
                        <button
                          v-if="!collab.completed"
                          @click="completeTodo(element.id)"
                          class="rounded-full bg-[#f36d4f] px-2.5 py-1 text-xs font-semibold text-white transition hover:bg-[#ea6041]"
                        >
                          完成
                        </button>
                      </span>
                    </div>
                  </div>

                  <div class="flex gap-2 md:flex-col">
                    <button @click="editTodo(element)" class="rounded-2xl bg-white/90 px-4 py-2.5 text-sm font-semibold text-[#6c554c] transition hover:bg-white">编辑</button>
                    <button @click="deleteTodo(element.id)" class="rounded-2xl bg-[#fff0eb] px-4 py-2.5 text-sm font-semibold text-[#d06a51] transition hover:bg-[#ffe5dc]">删除</button>
                  </div>
                </div>
              </article>
            </template>
          </draggable>
        </div>
      </div>

      <div class="space-y-6">
        <section class="rounded-[28px] border border-[#e7efe6] bg-white/94 p-5 shadow-[0_18px_50px_rgba(174,196,171,0.14)] md:p-6">
          <div class="mb-5 flex items-center justify-between">
            <div>
              <p class="text-sm font-semibold text-[#7da080]">完成区</p>
              <h3 class="mt-1 text-xl font-bold text-[#2f241f]">已完成事项</h3>
            </div>
            <button @click="toggleCompletedList" class="rounded-full bg-[#eef7f0] px-4 py-2 text-sm font-medium text-[#65846a] transition hover:bg-[#e5f3e8]">
              {{ completedListExpanded ? '收起' : '展开' }}
            </button>
          </div>

          <div v-if="completedListExpanded" class="space-y-3">
            <div v-if="filteredCompletedTodos.length === 0" class="rounded-[24px] border border-dashed border-[#dbe7dc] bg-[#f9fcf9] px-6 py-12 text-center text-[#95a497]">
              当前筛选下没有已完成事项。
            </div>

            <draggable v-else :list="filteredCompletedTodos" item-key="id" handle=".drag-handle" @end="onDragEnd">
              <template #item="{ element }">
                <article class="rounded-[22px] border border-[#e4efe5] bg-[#f9fcf9] p-4">
                  <div class="flex items-start gap-3">
                    <button class="drag-handle mt-1 cursor-grab text-[#acc1af]">::</button>
                    <input v-model="element.completed" type="checkbox" class="mt-1 h-5 w-5 rounded border-[#bfd2c2] text-[#6da67a] focus:ring-[#b4d4ba]" @change="updateTodo(element)" />
                    <div class="min-w-0 flex-1">
                      <h4 class="text-base font-semibold text-[#5d7362] line-through">{{ element.title }}</h4>
                      <p v-if="element.description" class="mt-1 text-sm text-[#8da08f]">{{ element.description }}</p>
                      <p class="mt-2 text-xs text-[#95a497]">{{ formatDate(element.dueDate) }}</p>
                    </div>
                    <button @click="deleteTodo(element.id)" class="rounded-xl bg-white px-3 py-2 text-sm font-medium text-[#c36956] shadow-sm transition hover:bg-[#fff1eb]">删除</button>
                  </div>
                </article>
              </template>
            </draggable>
          </div>
        </section>

        <section v-if="showEditForm" class="rounded-[28px] border border-[#f1e3d9] bg-white/95 p-5 shadow-[0_18px_50px_rgba(214,177,149,0.14)] md:p-6">
          <div class="mb-5 flex items-center justify-between">
            <div>
              <p class="text-sm font-semibold text-[#d37b61]">编辑任务</p>
              <h3 class="mt-1 text-xl font-bold text-[#2f241f]">调整内容和协作配置</h3>
            </div>
            <button @click="showEditForm = false" class="rounded-full bg-[#fff3ed] px-4 py-2 text-sm font-medium text-[#b26a52] transition hover:bg-[#ffe8dd]">关闭</button>
          </div>

          <form @submit.prevent="saveEdit" class="space-y-4">
            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">标题</span>
              <input v-model="editTodoForm.title" required type="text" class="todo-input" />
            </label>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">描述</span>
              <textarea v-model="editTodoForm.description" rows="4" class="todo-input resize-none"></textarea>
            </label>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">截止日期</span>
              <input v-model="editTodoForm.dueDate" type="datetime-local" class="todo-input" />
            </label>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">协作模式</span>
              <select v-model="editTodoForm.collaborationMode" class="todo-input">
                <option value="ANY_COMPLETE">任意一人完成</option>
                <option value="ALL_COMPLETE">所有人完成</option>
              </select>
            </label>

            <div class="space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">协作人员</span>
              <div class="flex flex-wrap gap-2 rounded-2xl border border-[#f2e4db] bg-[#fffaf7] p-3">
                <label v-for="user in users" :key="user.id" class="flex items-center gap-2 rounded-full bg-white px-3 py-2 text-sm text-[#5b4b43] shadow-sm">
                  <input v-model="editTodoForm.collaboratorIds" :value="user.id" type="checkbox" class="h-4 w-4 rounded border-[#d9c1b6] text-[#f36d4f] focus:ring-[#f2a089]" />
                  <span>{{ user.username }}</span>
                </label>
              </div>
            </div>

            <div class="flex gap-3">
              <button type="submit" class="rounded-2xl bg-[#f36d4f] px-5 py-3 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:bg-[#ea6041]">保存修改</button>
              <button type="button" @click="showEditForm = false" class="rounded-2xl border border-[#f0dad0] bg-[#fff7f2] px-5 py-3 text-sm font-semibold text-[#a36855] transition hover:bg-white">取消</button>
            </div>
          </form>
        </section>
      </div>
    </section>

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
import { computed, onMounted, ref, watch } from 'vue';
import axios from 'axios';
import draggable from 'vuedraggable';
import NoticeDialog from './NoticeDialog.vue';
import { extractErrorMessage } from '../utils/http';

type ViewKey = 'today' | 'all' | 'collaborative' | 'completed' | 'created' | 'dueSoon' | 'assigned';

const props = defineProps<{
  currentUserName?: string;
  selectedView: ViewKey;
}>();

const emit = defineEmits<{
  'stats-change': [stats: Record<ViewKey, number>];
}>();

const todos = ref<any[]>([]);
const users = ref<any[]>([]);
const currentUserId = ref<number | null>(null);
const showAddForm = ref(false);
const showEditForm = ref(false);
const activeListExpanded = ref(true);
const completedListExpanded = ref(false);
const newTodo = ref({
  title: '',
  description: '',
  dueDate: '',
  collaborationMode: 'ANY_COMPLETE',
  collaboratorIds: [] as number[]
});
const editTodoForm = ref({
  id: 0,
  title: '',
  description: '',
  dueDate: '',
  completed: false,
  collaborationMode: 'ANY_COMPLETE',
  collaboratorIds: [] as number[]
});

const notice = ref({
  open: false,
  title: '',
  message: '',
  tone: 'error' as 'error' | 'info'
});

const showNotice = (title: string, message: string, tone: 'error' | 'info' = 'error') => {
  notice.value = { open: true, title, message, tone };
};

const closeNotice = () => {
  notice.value.open = false;
};

const activeTodos = computed(() => todos.value.filter((todo) => !todo.completed));
const completedTodos = computed(() => todos.value.filter((todo) => todo.completed));
const dueSoonCount = computed(() => activeTodos.value.filter((todo) => isDueSoon(todo.dueDate)).length);
const collaborativeCount = computed(() =>
  todos.value.filter((todo) => Array.isArray(todo.collaborations) && todo.collaborations.filter((collab: any) => !collab.isCreator).length > 0).length
);

const activeViewText = computed(() => {
  const labels: Record<ViewKey, string> = {
    today: '今天',
    all: '全部任务',
    collaborative: '协作事项',
    completed: '已完成',
    created: '我创建的',
    dueSoon: '即将到期',
    assigned: '分配给我的'
  };
  return labels[props.selectedView];
});

const isCreatedByCurrentUser = (todo: any) =>
  Array.isArray(todo.collaborations) &&
  todo.collaborations.some((collab: any) => collab.isCreator && collab.userId === currentUserId.value);

const isAssignedToCurrentUser = (todo: any) =>
  Array.isArray(todo.collaborations) &&
  todo.collaborations.some((collab: any) => collab.userId === currentUserId.value);

const matchesView = (todo: any, view: ViewKey) => {
  switch (view) {
    case 'all':
      return true;
    case 'today':
      return !todo.completed;
    case 'collaborative':
      return Array.isArray(todo.collaborations) && todo.collaborations.filter((collab: any) => !collab.isCreator).length > 0;
    case 'completed':
      return todo.completed;
    case 'created':
      return isCreatedByCurrentUser(todo);
    case 'dueSoon':
      return isDueSoon(todo.dueDate);
    case 'assigned':
      return isAssignedToCurrentUser(todo) && !isCreatedByCurrentUser(todo);
    default:
      return true;
  }
};

const filteredTodos = computed(() => todos.value.filter((todo) => matchesView(todo, props.selectedView)));
const filteredActiveTodos = computed(() => filteredTodos.value.filter((todo) => !todo.completed));
const filteredCompletedTodos = computed(() => filteredTodos.value.filter((todo) => todo.completed));

const viewStats = computed<Record<ViewKey, number>>(() => ({
  today: activeTodos.value.length,
  all: todos.value.length,
  collaborative: todos.value.filter((todo) => matchesView(todo, 'collaborative')).length,
  completed: completedTodos.value.length,
  created: todos.value.filter((todo) => matchesView(todo, 'created')).length,
  dueSoon: todos.value.filter((todo) => matchesView(todo, 'dueSoon') && !todo.completed).length,
  assigned: todos.value.filter((todo) => matchesView(todo, 'assigned')).length
}));

watch(
  viewStats,
  (stats) => {
    emit('stats-change', stats);
  },
  { immediate: true }
);

watch(
  () => props.selectedView,
  (view) => {
    completedListExpanded.value = view === 'completed';
    activeListExpanded.value = view !== 'completed';
  },
  { immediate: true }
);

const toggleActiveList = () => {
  activeListExpanded.value = !activeListExpanded.value;
};

const toggleCompletedList = () => {
  completedListExpanded.value = !completedListExpanded.value;
};

const fetchTodos = async () => {
  try {
    const token = localStorage.getItem('token');
    const response = await axios.get('http://localhost:8080/api/todos', {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    todos.value = response.data;
  } catch (error) {
    showNotice('获取待办失败', extractErrorMessage(error, '获取待办事项失败，请稍后重试。'));
  }
};

const fetchUsers = async () => {
  try {
    const token = localStorage.getItem('token');
    const response = await axios.get('http://localhost:8080/api/users', {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    users.value = response.data;
  } catch (error) {
    showNotice('获取用户失败', extractErrorMessage(error, '获取用户列表失败，请稍后重试。'));
  }
};

const resetNewTodo = () => {
  newTodo.value = {
    title: '',
    description: '',
    dueDate: '',
    collaborationMode: 'ANY_COMPLETE',
    collaboratorIds: [] as number[]
  };
};

const addTodo = async () => {
  try {
    const token = localStorage.getItem('token');
    const response = await axios.post('http://localhost:8080/api/todos', newTodo.value, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    todos.value.push(response.data);
    showAddForm.value = false;
    resetNewTodo();
    showNotice('创建成功', '新任务已经加入清单。', 'info');
  } catch (error) {
    showNotice('创建失败', extractErrorMessage(error, '添加待办事项失败，请稍后重试。'));
  }
};

const updateTodo = async (todo: any) => {
  try {
    const token = localStorage.getItem('token');
    const response = await axios.put(`http://localhost:8080/api/todos/${todo.id}`, todo, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    const index = todos.value.findIndex((item) => item.id === todo.id);
    if (index !== -1) {
      todos.value[index] = response.data;
    }
  } catch (error) {
    showNotice('更新失败', extractErrorMessage(error, '更新待办事项失败，请稍后重试。'));
    await fetchTodos();
  }
};

const completeTodo = async (id: number) => {
  try {
    const token = localStorage.getItem('token');
    const response = await axios.put(`http://localhost:8080/api/todos/${id}/complete`, {}, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    const index = todos.value.findIndex((t) => t.id === id);
    if (index !== -1) {
      todos.value[index] = response.data;
    }
    showNotice('任务已更新', '协作完成状态已经同步。', 'info');
  } catch (error) {
    showNotice('完成失败', extractErrorMessage(error, '完成待办事项失败，请稍后重试。'));
  }
};

const editTodo = (todo: any) => {
  editTodoForm.value = {
    id: todo.id,
    title: todo.title,
    description: todo.description,
    dueDate: todo.dueDate ? new Date(todo.dueDate).toISOString().slice(0, 16) : '',
    completed: todo.completed,
    collaborationMode: todo.collaborationMode,
    collaboratorIds: todo.collaborations ? todo.collaborations.filter((c: any) => !c.isCreator).map((c: any) => c.userId) : []
  };
  showEditForm.value = true;
};

const saveEdit = async () => {
  try {
    const token = localStorage.getItem('token');
    const response = await axios.put(`http://localhost:8080/api/todos/${editTodoForm.value.id}`, editTodoForm.value, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    const index = todos.value.findIndex((t) => t.id === editTodoForm.value.id);
    if (index !== -1) {
      todos.value[index] = response.data;
    }
    showEditForm.value = false;
    showNotice('保存成功', '任务修改已经保存。', 'info');
  } catch (error) {
    showNotice('保存失败', extractErrorMessage(error, '保存待办事项失败，请稍后重试。'));
  }
};

const deleteTodo = async (id: number) => {
  try {
    const token = localStorage.getItem('token');
    await axios.delete(`http://localhost:8080/api/todos/${id}`, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
    todos.value = todos.value.filter((t) => t.id !== id);
    showNotice('删除成功', '该任务已经从清单移除。', 'info');
  } catch (error) {
    showNotice('删除失败', extractErrorMessage(error, '删除待办事项失败，请稍后重试。'));
  }
};

const onDragEnd = () => {
  // 预留拖拽排序逻辑
};

const isDueSoon = (dueDate: string) => {
  if (!dueDate) return false;
  const now = new Date();
  const due = new Date(dueDate);
  const diffTime = due.getTime() - now.getTime();
  const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
  return diffDays <= 1 && diffDays >= 0;
};

const formatDate = (dateString: string) => {
  if (!dateString) return '未设置截止时间';
  const date = new Date(dateString);
  return date.toLocaleString();
};

const collaborationLabel = (mode: string) => (mode === 'ANY_COMPLETE' ? '任意一人完成' : '所有人完成');

const collaboratorCount = (todo: any) => {
  if (!Array.isArray(todo.collaborations)) return 0;
  return todo.collaborations.filter((collab: any) => !collab.isCreator).length;
};

const cardTone = (todo: any) => {
  if (isDueSoon(todo.dueDate)) {
    return 'border-[#ffd9cf] bg-[linear-gradient(180deg,#fff6f2_0%,#fffdfb_100%)]';
  }
  if (Array.isArray(todo.collaborations) && todo.collaborations.length > 1) {
    return 'border-[#dceafb] bg-[linear-gradient(180deg,#f7fbff_0%,#ffffff_100%)]';
  }
  return 'border-[#f2e3d8] bg-[linear-gradient(180deg,#fffaf7_0%,#ffffff_100%)]';
};

onMounted(() => {
  const userStr = localStorage.getItem('user');
  if (userStr) {
    currentUserId.value = JSON.parse(userStr)?.id ?? null;
  }
  fetchTodos();
  fetchUsers();
});
</script>
