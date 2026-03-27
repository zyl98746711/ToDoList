<template>
  <transition
    enter-active-class="transition duration-200 ease-out"
    enter-from-class="translate-y-2 opacity-0"
    enter-to-class="translate-y-0 opacity-100"
    leave-active-class="transition duration-150 ease-in"
    leave-from-class="translate-y-0 opacity-100"
    leave-to-class="translate-y-2 opacity-0"
  >
    <div v-if="open" class="fixed inset-0 z-50 flex items-center justify-center bg-[#2c1f1a]/50 px-4 backdrop-blur-sm" @click.self="$emit('close')" @keydown.esc="$emit('close')">
      <div class="w-full max-w-5xl max-h-[90vh] overflow-hidden rounded-[28px] border border-white/70 bg-white/95 p-6 shadow-[0_26px_70px_rgba(99,62,41,0.22)]">
        <div class="flex items-start justify-between gap-4">
          <div class="min-w-0 flex-1">
            <p class="text-sm font-semibold text-[#d37b61]">文件预览</p>
            <h3 class="mt-2 truncate text-2xl font-bold text-[#2f241f]">{{ file?.name || '未知文件' }}</h3>
            <div class="mt-2 flex flex-wrap gap-3 text-sm text-[#9c867b]">
              <span class="rounded-full bg-[#fff3ed] px-3 py-1">{{ fileTypeLabel }}</span>
              <span class="rounded-full bg-[#eef7f0] px-3 py-1 text-[#66866d]">{{ formatSize(file?.size || 0) }}</span>
            </div>
          </div>
          <div class="flex gap-2">
            <button type="button" class="rounded-2xl border border-[#f2ddd1] px-4 py-3 text-sm font-semibold text-[#9e6654] transition hover:bg-[#fff8f4]" @click="$emit('close')">
              关闭 (Esc)
            </button>
          </div>
        </div>

        <div class="mt-6 overflow-auto max-h-[calc(90vh-12rem)]">
          <!-- 图片预览 -->
          <div v-if="isImage" class="flex items-center justify-center rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-6">
            <img :src="previewUrl" :alt="file?.name" class="max-h-[60vh] max-w-full rounded-2xl object-contain" />
          </div>

          <!-- 音频预览 -->
          <div v-else-if="isAudio" class="flex flex-col items-center justify-center gap-6 rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-10">
            <div class="flex h-24 w-24 items-center justify-center rounded-full bg-[#f6f0ff] text-4xl text-[#8c6bb0]">♪</div>
            <audio :src="previewUrl" controls class="w-full max-w-md"></audio>
          </div>

          <!-- 视频预览 -->
          <div v-else-if="isVideo" class="flex items-center justify-center rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-6">
            <video :src="previewUrl" controls class="max-h-[60vh] max-w-full rounded-2xl"></video>
          </div>

          <!-- PDF 预览 -->
          <div v-else-if="isPdf" class="flex items-center justify-center rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-6">
            <iframe :src="previewUrl" class="h-[60vh] w-full rounded-2xl border-0"></iframe>
          </div>

          <!-- 文本预览 -->
          <div v-else-if="isText" class="rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-6">
            <div v-if="textContent" class="whitespace-pre-wrap font-mono text-sm leading-7 text-[#342925]">{{ textContent }}</div>
            <div v-else class="py-10 text-center text-[#ab9488]">文本内容加载中...</div>
          </div>

          <!-- 不支持的类型 -->
          <div v-else class="flex flex-col items-center justify-center gap-4 rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] py-16">
            <div class="flex h-20 w-20 items-center justify-center rounded-full bg-[#f6f0ff] text-3xl text-[#8c6bb0]">?</div>
            <p class="text-[#9c867b]">暂不支持该文件类型预览</p>
            <a :href="previewUrl" target="_blank" rel="noreferrer" class="rounded-2xl bg-[#f36d4f] px-6 py-3 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:bg-[#ea6041]">
              下载文件
            </a>
          </div>
        </div>

        <!-- 底部操作栏 -->
        <div v-if="file" class="mt-4 flex justify-end gap-3 border-t border-[#f2e3d8] pt-4">
          <button type="button" class="rounded-2xl border border-[#f2ddd1] bg-white px-4 py-2 text-sm font-semibold text-[#9e6654] transition hover:bg-[#fff8f4]" @click="copyLink">
            复制链接
          </button>
          <a :href="publicUrl" target="_blank" rel="noreferrer" class="rounded-2xl bg-[#eef7f0] px-4 py-2 text-sm font-semibold text-[#66866d] transition hover:bg-[#e5f3e8]">
            在新窗口打开
          </a>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { API_BASE } from '../utils/config';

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

const props = defineProps<{ open: boolean; file: DriveFile | null }>();

const textContent = ref<string>('');

const previewUrl = computed(() => props.file ? `${API_BASE}${props.file.previewUrl}` : '');
const publicUrl = computed(() => props.file ? `${API_BASE}${props.file.publicUrl}` : '');

const fileTypeLabel = computed(() => {
  const type = props.file?.contentType || '';
  if (type.startsWith('image/')) return '图片';
  if (type.startsWith('audio/')) return '音频';
  if (type.startsWith('video/')) return '视频';
  if (type === 'application/pdf') return 'PDF 文档';
  if (type.startsWith('text/')) return '文本文件';
  return '文件';
});

const isImage = computed(() => props.file?.contentType?.startsWith('image/'));
const isAudio = computed(() => props.file?.contentType?.startsWith('audio/'));
const isVideo = computed(() => props.file?.contentType?.startsWith('video/'));
const isPdf = computed(() => props.file?.contentType === 'application/pdf');
const isText = computed(() => props.file?.contentType?.startsWith('text/'));

const formatSize = (size: number) => {
  if (size < 1024) return `${size} B`;
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`;
  return `${(size / 1024 / 1024).toFixed(1)} MB`;
};

const copyLink = async () => {
  if (!props.file) return;
  try {
    await navigator.clipboard.writeText(publicUrl.value);
    alert('链接已复制到剪贴板');
  } catch {
    alert('复制失败，请手动复制链接');
  }
};

// 加载文本内容
watch(
  () => props.open,
  async (open) => {
    if (open && props.file && isText.value) {
      try {
        const response = await fetch(previewUrl.value);
        textContent.value = (await response.text()).slice(0, 5000);
      } catch {
        textContent.value = '文本内容加载失败';
      }
    }
  }
);
</script>
