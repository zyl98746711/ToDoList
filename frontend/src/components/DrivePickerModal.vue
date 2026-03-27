<template>
  <transition
    enter-active-class="transition duration-200 ease-out"
    enter-from-class="translate-y-2 opacity-0"
    enter-to-class="translate-y-0 opacity-100"
    leave-active-class="transition duration-150 ease-in"
    leave-from-class="translate-y-0 opacity-100"
    leave-to-class="translate-y-2 opacity-0"
  >
    <div v-if="open" class="fixed inset-0 z-50 flex items-center justify-center bg-[#2c1f1a]/30 px-4 backdrop-blur-sm" @click.self="$emit('close')">
      <div class="w-full max-w-4xl rounded-[28px] border border-white/70 bg-white/95 p-6 shadow-[0_26px_70px_rgba(99,62,41,0.22)]">
        <div class="flex items-start justify-between gap-4">
          <div>
            <p class="text-sm font-semibold text-[#d37b61]">从网盘插入</p>
            <h3 class="mt-2 text-2xl font-bold text-[#2f241f]">选择一个文件插入到 Markdown</h3>
            <div class="mt-2 flex flex-wrap gap-2 text-sm text-[#9c867b]">
              <button
                v-for="crumb in browse.breadcrumbs"
                :key="crumb.id ?? 'root'"
                type="button"
                class="transition hover:text-[#d06a51]"
                @click="loadBrowse(crumb.id)"
              >
                {{ crumb.name }}
              </button>
            </div>
          </div>
          <button type="button" class="rounded-2xl border border-[#f2ddd1] px-4 py-3 text-sm font-semibold text-[#9e6654] transition hover:bg-[#fff8f4]" @click="$emit('close')">关闭</button>
        </div>

        <div v-if="items.length === 0" class="mt-6 rounded-[24px] border border-dashed border-[#ecd8cb] bg-[#fffaf7] px-5 py-16 text-center text-[#ab9488]">
          当前目录没有可插入文件。
        </div>

        <div v-else class="mt-6 grid gap-4 md:grid-cols-2">
          <button
            v-for="item in items"
            :key="item.key"
            type="button"
            class="rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-5 text-left transition hover:-translate-y-0.5 hover:bg-[#fff8f4]"
            @click="chooseItem(item)"
          >
            <div class="flex items-start justify-between gap-3">
              <div class="flex min-w-0 items-center gap-3">
                <span class="flex h-10 w-10 items-center justify-center rounded-2xl text-lg" :class="item.type === 'folder' ? 'bg-[#fff3d9] text-[#d39a2f]' : 'bg-[#f6f0ff] text-[#8c6bb0]'">
                  {{ item.type === 'folder' ? 'D' : 'F' }}
                </span>
                <h4 class="min-w-0 truncate text-lg font-semibold text-[#342925]">{{ item.title }}</h4>
              </div>
              <span class="rounded-full bg-white px-2.5 py-1 text-xs text-[#a38b80]">{{ item.meta }}</span>
            </div>
            <p class="mt-3 line-clamp-4 text-sm leading-7 text-[#8e786d]">{{ item.preview }}</p>
          </button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import axios from 'axios';
import { API_BASE } from '../utils/config';

type DriveFolder = {
  id: number | null;
  name: string;
  parentId?: number | null;
};

type DriveFile = {
  id: number;
  name: string;
  contentType?: string;
  size: number;
  folderId?: number | null;
  previewUrl: string;
  publicUrl: string;
  createdAt?: string;
};

type BrowseResponse = {
  currentFolderId: number | null;
  breadcrumbs: DriveFolder[];
  folders: DriveFolder[];
  files: DriveFile[];
};

const props = defineProps<{ open: boolean }>();
const emit = defineEmits<{
  close: [];
  select: [markdown: string];
}>();

const browse = ref<BrowseResponse>({
  currentFolderId: null,
  breadcrumbs: [],
  folders: [],
  files: []
});

const items = computed(() => [
  ...browse.value.folders.map((folder) => ({
    key: `folder-${folder.id}`,
    type: 'folder' as const,
    id: folder.id,
    title: folder.name,
    meta: '文件夹',
    preview: '点击进入该目录'
  })),
  ...browse.value.files.map((file) => ({
    key: `file-${file.id}`,
    type: 'file' as const,
    id: file.id,
    title: file.name,
    meta: file.contentType || '文件',
    preview: formatSize(file.size),
    file
  }))
]);

const authHeaders = () => ({
  Authorization: `Bearer ${localStorage.getItem('token') || ''}`
});

const loadBrowse = async (folderId: number | null) => {
  const response = await axios.get(`${API_BASE}/api/drive/browse`, {
    params: folderId ? { parentId: folderId } : {},
    headers: authHeaders()
  });
  browse.value = response.data;
};

const formatSize = (size: number) => {
  if (size < 1024) return `${size} B`;
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`;
  return `${(size / 1024 / 1024).toFixed(1)} MB`;
};

const chooseItem = async (item: (typeof items.value)[number]) => {
  if (item.type === 'folder') {
    await loadBrowse(item.id);
    return;
  }

  const file = item.file;
  const url = `${API_BASE}${file.publicUrl}`;
  const type = file.contentType || '';
  let markdown = `[${file.name}](${url})`;
  if (type.startsWith('image/')) {
    markdown = `![${file.name}](${url})`;
  } else if (type.startsWith('audio/')) {
    markdown = `<audio controls src="${url}"></audio>`;
  } else if (type.startsWith('video/')) {
    markdown = `<video controls width="100%" src="${url}"></video>`;
  } else if (type.startsWith('text/')) {
    markdown = `[${file.name}](${url})`;
  }
  emit('select', `${markdown}\n`);
  emit('close');
};

watch(
  () => props.open,
  (open) => {
    if (open) {
      loadBrowse(null);
    }
  }
);
</script>
