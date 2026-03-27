<template>
  <div class="space-y-6">
    <section class="rounded-[28px] border border-white/70 bg-white/92 p-5 shadow-[0_18px_50px_rgba(214,177,149,0.15)] md:p-6 xl:min-h-[calc(100vh-11rem)]">
      <div class="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
        <div>
          <p class="text-sm font-semibold text-[#d37b61]">个人网盘</p>
          <h2 class="mt-2 text-2xl font-bold text-[#2f241f]">{{ currentFolderName }}</h2>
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

        <div class="flex flex-wrap gap-3">
          <button type="button" class="rounded-2xl border border-[#f2ddd1] bg-[#fff8f4] px-4 py-3 text-sm font-semibold text-[#9e6654] transition hover:bg-white" @click="createFolder">
            + 新建文件夹
          </button>
          <label v-if="!uploading" class="rounded-2xl bg-[#f36d4f] px-4 py-3 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:bg-[#ea6041] cursor-pointer">
            上传文件
            <input class="hidden" type="file" multiple @change="uploadFiles" />
          </label>
          <div v-else class="rounded-2xl bg-[#fff3ed] px-4 py-3 text-sm font-semibold text-[#d06a51]">
            上传中... {{ uploadProgress }}%
          </div>
        </div>
      </div>

      <!-- 上传进度条 -->
      <div v-if="uploading" class="mt-4">
        <div class="flex items-center justify-between mb-2">
          <span class="text-sm text-[#6e5b52]">上传进度</span>
          <span class="text-sm font-semibold text-[#d06a51]">{{ uploadProgress }}%</span>
        </div>
        <div class="h-3 rounded-full bg-[#f2e3d8] overflow-hidden">
          <div
            class="h-full rounded-full bg-gradient-to-r from-[#f36d4f] to-[#ea6041] transition-all duration-300"
            :style="{ width: `${uploadProgress}%` }"
          ></div>
        </div>
      </div>

      <p class="mt-4 text-xs text-[#ab9488]">提示：使用方向键选择文件，按空格键预览</p>

      <div v-if="items.length === 0" class="mt-4 rounded-[24px] border border-dashed border-[#ecd8cb] bg-[#fffaf7] px-5 py-16 text-center text-[#ab9488]">
        当前目录没有内容，上传一些文件试试看。
      </div>

      <div v-else class="mt-6 grid gap-4 md:grid-cols-2 2xl:grid-cols-3">
        <button
          v-for="(item, index) in items"
          :key="item.key"
          type="button"
          class="rounded-[24px] border p-5 text-left transition hover:-translate-y-0.5 hover:bg-[#fff8f4] hover:shadow-[0_14px_30px_rgba(213,168,133,0.14)]"
          :class="item.type === 'folder' ? 'border-[#f2e3d8] bg-[#fffdfb]' : (isFileSelected(index) ? 'border-[#d06a51] bg-[#fff3ed]' : 'border-[#f2e3d8] bg-[#fffdfb]')"
          @click="openItem(item)"
        >
          <div class="flex items-start justify-between gap-3">
            <div class="flex min-w-0 items-center gap-3">
              <span class="flex h-10 w-10 items-center justify-center rounded-2xl text-lg" :class="item.type === 'folder' ? 'bg-[#fff3d9] text-[#d39a2f]' : 'bg-[#f6f0ff] text-[#8c6bb0]'">
                {{ item.type === 'folder' ? 'D' : 'F' }}
              </span>
              <h3 class="min-w-0 truncate text-lg font-semibold text-[#342925]">{{ item.title }}</h3>
            </div>
            <span class="rounded-full bg-white px-2.5 py-1 text-xs text-[#a38b80]">{{ item.meta }}</span>
          </div>

          <div v-if="item.type === 'file'" class="mt-4 overflow-hidden rounded-[20px] border border-[#f2e3d8] bg-white p-3">
            <img v-if="isImage(item.file.contentType)" :src="absoluteUrl(item.file.previewUrl)" alt="" class="h-40 w-full rounded-2xl object-cover" />
            <audio v-else-if="isAudio(item.file.contentType)" :src="absoluteUrl(item.file.previewUrl)" controls class="w-full"></audio>
            <video v-else-if="isVideo(item.file.contentType)" :src="absoluteUrl(item.file.previewUrl)" controls class="w-full rounded-2xl"></video>
            <div v-else-if="isText(item.file.contentType)" class="line-clamp-6 whitespace-pre-wrap text-sm leading-6 text-[#8e786d]">{{ textPreviews[item.file.id] || '文本预览加载中...' }}</div>
            <div v-else class="text-sm text-[#8e786d]">暂不支持直接预览，仍可复制链接或下载。</div>
          </div>

          <div v-if="item.type === 'file'" class="mt-4 flex flex-wrap gap-2">
            <button type="button" class="rounded-full bg-[#fff3ed] px-3 py-2 text-sm text-[#a96a55]" @click.stop="copyLink(item.file)">复制链接</button>
            <a :href="absoluteUrl(item.file.publicUrl)" target="_blank" rel="noreferrer" class="rounded-full bg-[#eef7f0] px-3 py-2 text-sm text-[#66866d]" @click.stop>打开</a>
            <button type="button" class="rounded-full bg-[#fff8f4] px-3 py-2 text-sm text-[#9e6654]" @click.stop="renameFile(item.file)">重命名</button>
            <button type="button" class="rounded-full bg-[#ffe8e0] px-3 py-2 text-sm text-[#d06a51]" @click.stop="deleteFile(item.file)">删除</button>
          </div>
        </button>
      </div>
    </section>

    <NoticeDialog :open="notice.open" :title="notice.title" :message="notice.message" :tone="notice.tone" @close="closeNotice" />
    <FilePreviewModal
      :open="previewModal.open"
      :file="previewModal.file"
      :has-prev="previewModal.currentIndex > 0"
      :has-next="previewModal.currentIndex < browse.files.length - 1"
      @close="closePreview"
      @prev="previewPrev"
      @next="previewNext"
    />
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import axios from 'axios';
import NoticeDialog from './NoticeDialog.vue';
import FilePreviewModal from './FilePreviewModal.vue';
import { API_BASE } from '../utils/config';
import { extractErrorMessage } from '../utils/http';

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

type DriveItem =
  | { key: string; type: 'folder'; id: number | null; title: string; meta: string }
  | { key: string; type: 'file'; id: number; title: string; meta: string; file: DriveFile };

const browse = ref<BrowseResponse>({
  currentFolderId: null,
  breadcrumbs: [],
  folders: [],
  files: []
});
const textPreviews = ref<Record<number, string>>({});
const notice = ref({
  open: false,
  title: '',
  message: '',
  tone: 'error' as 'error' | 'info'
});

const uploading = ref(false);
const uploadProgress = ref(0);

const selectedFileIndex = ref<number | null>(null);
const previewModal = ref({
  open: false,
  file: null as DriveFile | null
});

const authHeaders = () => ({
  Authorization: `Bearer ${localStorage.getItem('token') || ''}`
});

const absoluteUrl = (path: string) => `${API_BASE}${path}`;
const currentFolderName = computed(() => {
  const breadcrumbs = browse.value.breadcrumbs;
  return (breadcrumbs.length > 0 ? breadcrumbs[breadcrumbs.length - 1].name : null) || '全部文件';
});
const items = computed<DriveItem[]>(() => [
  ...browse.value.folders.map((folder) => ({ key: `folder-${folder.id}`, type: 'folder' as const, id: folder.id, title: folder.name, meta: '文件夹' })),
  ...browse.value.files.map((file) => ({ key: `file-${file.id}`, type: 'file' as const, id: file.id, title: file.name, meta: formatSize(file.size), file }))
]);

const showNotice = (title: string, message: string, tone: 'error' | 'info' = 'error') => {
  notice.value = { open: true, title, message, tone };
};
const closeNotice = () => {
  notice.value.open = false;
};

const loadBrowse = async (folderId: number | null = null) => {
  try {
    const response = await axios.get(`${API_BASE}/api/drive/browse`, {
      params: folderId ? { parentId: folderId } : {},
      headers: authHeaders()
    });
    browse.value = response.data;
    await loadTextPreviews();
  } catch (error) {
    showNotice('获取网盘失败', extractErrorMessage(error, '获取网盘内容失败，请稍后重试。'));
  }
};

const loadTextPreviews = async () => {
  const textFiles = browse.value.files.filter((file) => isText(file.contentType));
  await Promise.all(
    textFiles.map(async (file) => {
      try {
        const response = await fetch(absoluteUrl(file.previewUrl));
        textPreviews.value[file.id] = (await response.text()).slice(0, 300);
      } catch {
        textPreviews.value[file.id] = '文本预览加载失败。';
      }
    })
  );
};

const createFolder = async () => {
  const name = window.prompt('输入文件夹名称');
  if (!name?.trim()) return;
  try {
    await axios.post(`${API_BASE}/api/drive/folders`, { name: name.trim(), parentId: browse.value.currentFolderId }, { headers: authHeaders() });
    await loadBrowse(browse.value.currentFolderId);
    showNotice('创建成功', '文件夹已经创建。', 'info');
  } catch (error) {
    showNotice('创建失败', extractErrorMessage(error, '创建文件夹失败，请稍后重试。'));
  }
};

const uploadFiles = async (event: Event) => {
  const input = event.target as HTMLInputElement;
  if (!input.files?.length) return;

  const formData = new FormData();
  Array.from(input.files).forEach((file) => formData.append('files', file));

  uploading.value = true;
  uploadProgress.value = 0;

  try {
    await axios.post(`${API_BASE}/api/drive/files`, formData, {
      params: browse.value.currentFolderId ? { parentId: browse.value.currentFolderId } : {},
      headers: {
        ...authHeaders(),
        'Content-Type': 'multipart/form-data'
      },
      onUploadProgress: (progressEvent) => {
        if (progressEvent.total) {
          uploadProgress.value = Math.round((progressEvent.loaded * 100) / progressEvent.total);
        }
      }
    });
    input.value = '';
    await loadBrowse(browse.value.currentFolderId);
    showNotice('上传成功', '文件已经上传到网盘。', 'info');
  } catch (error) {
    showNotice('上传失败', extractErrorMessage(error, '上传文件失败，请稍后重试。'));
  } finally {
    uploading.value = false;
    uploadProgress.value = 0;
  }
};

const openItem = (item: DriveItem) => {
  if (item.type === 'folder') {
    loadBrowse(item.id);
  }
};

const copyLink = async (file: DriveFile) => {
  try {
    await navigator.clipboard.writeText(absoluteUrl(file.publicUrl));
    showNotice('复制成功', '公开链接已经复制到剪贴板。', 'info');
  } catch {
    showNotice('复制失败', '复制链接失败，请手动打开文件链接。');
  }
};

const renameFile = async (file: DriveFile) => {
  const newName = window.prompt('输入新文件名', file.name);
  if (!newName?.trim() || newName.trim() === file.name) return;
  try {
    await axios.put(`${API_BASE}/api/drive/files/${file.id}`, { name: newName.trim() }, { headers: authHeaders() });
    await loadBrowse(browse.value.currentFolderId);
    showNotice('重命名成功', '文件已经重命名。', 'info');
  } catch (error) {
    showNotice('重命名失败', extractErrorMessage(error, '重命名文件失败，请稍后重试。'));
  }
};

const deleteFile = async (file: DriveFile) => {
  if (!window.confirm(`确定要删除文件 "${file.name}" 吗？`)) return;
  try {
    await axios.delete(`${API_BASE}/api/drive/files/${file.id}`, { headers: authHeaders() });
    await loadBrowse(browse.value.currentFolderId);
    showNotice('删除成功', '文件已经删除。', 'info');
  } catch (error) {
    showNotice('删除失败', extractErrorMessage(error, '删除文件失败，请稍后重试。'));
  }
};

const isImage = (type?: string) => !!type?.startsWith('image/');
const isAudio = (type?: string) => !!type?.startsWith('audio/');
const isVideo = (type?: string) => !!type?.startsWith('video/');
const isText = (type?: string) => !!type?.startsWith('text/');

const handleKeydown = (event: KeyboardEvent) => {
  if (previewModal.value.open) {
    return;
  }

  const allItems = items.value;
  if (allItems.length === 0) return;

  if (event.key === 'ArrowRight' || event.key === 'ArrowDown') {
    event.preventDefault();
    if (selectedFileIndex.value === null) {
      selectedFileIndex.value = 0;
    } else if (selectedFileIndex.value < allItems.length - 1) {
      selectedFileIndex.value++;
    }
    return;
  }

  if (event.key === 'ArrowLeft' || event.key === 'ArrowUp') {
    event.preventDefault();
    if (selectedFileIndex.value === null) {
      selectedFileIndex.value = allItems.length - 1;
    } else if (selectedFileIndex.value > 0) {
      selectedFileIndex.value--;
    }
    return;
  }

  if (event.key === ' ' && selectedFileIndex.value !== null) {
    const selectedItem = allItems[selectedFileIndex.value];
    if (selectedItem.type === 'file') {
      event.preventDefault();
      previewModal.value = {
        open: true,
        file: selectedItem.file
      };
    }
    return;
  }

  if (event.key === 'Escape') {
    selectedFileIndex.value = null;
  }
};

const closePreview = () => {
  previewModal.value.open = false;
};

const isFileSelected = (index: number) => selectedFileIndex.value === index;

const formatSize = (size: number) => {
  if (size < 1024) return `${size} B`;
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`;
  return `${(size / 1024 / 1024).toFixed(1)} MB`;
};

loadBrowse();

if (typeof window !== 'undefined') {
  window.addEventListener('keydown', handleKeydown);
}
</script>
