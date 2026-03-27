<template>
  <div class="grid grid-cols-1 gap-6">
    <section class="space-y-6">
      <div v-if="!editorMode" class="rounded-[28px] border border-white/70 bg-white/92 p-5 shadow-[0_18px_50px_rgba(214,177,149,0.15)] md:p-6 xl:min-h-[calc(100vh-11rem)]">
        <div class="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
          <div>
            <p class="text-sm font-semibold text-[#d37b61]">备忘录列表</p>
            <h2 class="mt-2 text-2xl font-bold text-[#2f241f]">{{ currentFolderName }}</h2>
            <div class="mt-2 flex flex-wrap items-center gap-2 text-sm leading-6 text-[#9c867b]">
              <button
                v-for="crumb in folderBreadcrumbs"
                :key="crumb.id ?? 'root'"
                type="button"
                class="transition hover:text-[#d06a51]"
                @click="selectedFolderId = crumb.id"
              >
                {{ crumb.name }}
              </button>
            </div>
          </div>

          <div class="flex flex-wrap gap-3">
            <div class="rounded-2xl bg-[#fff7f1] px-4 py-3 text-sm text-[#8e786d]">
              共 <span class="font-semibold text-[#352823]">{{ currentItems.length }}</span> 项
            </div>
            <button
              type="button"
              class="rounded-2xl border border-[#f2ddd1] bg-[#fff8f4] px-4 py-3 text-sm font-semibold text-[#9e6654] transition hover:bg-white"
              @click="createFolder(selectedFolderId)"
            >
              + 新建文件夹
            </button>
            <button
              type="button"
              class="rounded-2xl bg-[#f36d4f] px-4 py-3 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.3)] transition hover:bg-[#ea6041]"
              @click="createNote"
            >
              + 新建笔记
            </button>
          </div>
        </div>

        <div v-if="currentItems.length === 0" class="mt-6 rounded-[24px] border border-dashed border-[#ecd8cb] bg-[#fffaf7] px-5 py-16 text-center text-[#ab9488]">
          当前目录为空，试试新建文件夹或新建一篇笔记。
        </div>

        <div v-else class="mt-6 grid gap-4 md:grid-cols-2 2xl:grid-cols-3">
          <button
            v-for="item in currentItems"
            :key="item.key"
            type="button"
            class="rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-5 text-left transition hover:-translate-y-0.5 hover:bg-[#fff8f4] hover:shadow-[0_14px_30px_rgba(213,168,133,0.14)]"
            @click="openItem(item)"
          >
            <div class="flex items-start justify-between gap-3">
              <div class="flex min-w-0 items-center gap-3">
                <span class="flex h-10 w-10 items-center justify-center rounded-2xl text-lg" :class="item.type === 'folder' ? 'bg-[#fff3d9] text-[#d39a2f]' : 'bg-[#f6f0ff] text-[#8c6bb0]'">
                  {{ item.type === 'folder' ? 'D' : 'N' }}
                </span>
                <h3 class="min-w-0 truncate text-lg font-semibold text-[#342925]">{{ item.title }}</h3>
              </div>
              <span class="shrink-0 rounded-full bg-white px-2.5 py-1 text-xs text-[#a38b80]">{{ item.meta }}</span>
            </div>

            <div v-if="item.type === 'note' && item.category" class="mt-3">
              <span class="rounded-full bg-[#eef7f0] px-2.5 py-1 text-xs text-[#66866d]">{{ item.category }}</span>
            </div>

            <p class="mt-3 line-clamp-5 text-sm leading-7 text-[#8e786d]">{{ item.preview }}</p>
          </button>
        </div>
      </div>

      <div v-else class="rounded-[28px] border border-white/70 bg-white/92 p-5 shadow-[0_18px_50px_rgba(214,177,149,0.15)] md:p-6 xl:min-h-[calc(100vh-11rem)]">
        <div class="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
          <div>
            <p class="text-sm font-semibold text-[#d37b61]">记事工作台</p>
            <h2 class="mt-2 text-2xl font-bold text-[#2f241f]">{{ draft.title || '未命名笔记' }}</h2>
            <p class="mt-2 text-sm leading-6 text-[#9c867b]">默认收起实时预览，优先保证编辑面积；输入 `/` 会弹出命令菜单。</p>
          </div>
          <div class="flex flex-wrap gap-3">
            <button type="button" class="rounded-2xl border border-[#f2ddd1] bg-white px-4 py-3 text-sm font-semibold text-[#9e6654] transition hover:bg-[#fff8f4]" @click="closeEditor">
              返回列表
            </button>
            <button
              type="button"
              class="rounded-2xl border border-[#e1eadf] bg-[#eef7f0] px-4 py-3 text-sm font-semibold text-[#66866d] transition hover:bg-[#e5f3e8]"
              @click="previewExpanded = !previewExpanded"
            >
              {{ previewExpanded ? '收起实时预览' : '显示实时预览' }}
            </button>
            <button type="button" class="rounded-2xl border border-[#f2ddd1] bg-[#fff8f4] px-4 py-3 text-sm font-semibold text-[#9e6654] transition hover:bg-white" @click="saveNote">
              保存笔记
            </button>
            <button
              type="button"
              class="rounded-2xl bg-[#fff0eb] px-4 py-3 text-sm font-semibold text-[#d06a51] transition hover:bg-[#ffe5dc]"
              :disabled="!selectedNoteId"
              @click="deleteNote"
            >
              删除笔记
            </button>
          </div>
        </div>

        <div class="mt-4 grid gap-4" :class="previewExpanded ? '2xl:grid-cols-[minmax(0,1fr)_minmax(0,1fr)]' : 'grid-cols-1'">
          <div class="space-y-4 rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-4 md:p-5">
            <div class="flex items-center justify-between">
              <p class="text-sm font-semibold text-[#6e5b52]">编辑区</p>
              <span class="rounded-full bg-[#fff3ed] px-3 py-1.5 text-xs font-medium text-[#aa6b56]">
                {{ previewExpanded ? 'Markdown 输入' : '全宽编辑' }}
              </span>
            </div>

            <div class="grid gap-4 md:grid-cols-2">
              <label class="block space-y-2">
                <span class="text-sm font-medium text-[#6e5b52]">标题</span>
                <input v-model="draft.title" type="text" class="todo-input" placeholder="输入笔记标题" />
              </label>
              <label class="block space-y-2">
                <span class="text-sm font-medium text-[#6e5b52]">分类</span>
                <input v-model="draft.category" type="text" class="todo-input" placeholder="例如：工作、灵感、资料" />
              </label>
            </div>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">所属文件夹</span>
              <select v-model="draft.folderId" class="todo-input">
                <option :value="null">不放入文件夹</option>
                <option v-for="option in flatFolderOptions" :key="option.id" :value="option.id">{{ option.label }}</option>
              </select>
            </label>

            <label class="block space-y-2">
              <span class="text-sm font-medium text-[#6e5b52]">Markdown 内容</span>
              <div class="relative">
                <textarea
                  ref="editorRef"
                  v-model="draft.content"
                  rows="24"
                  class="todo-input resize-y font-mono text-[13px] leading-6"
                  :class="previewExpanded ? 'min-h-[640px] xl:min-h-[calc(100vh-23rem)]' : 'min-h-[720px] xl:min-h-[calc(100vh-18rem)]'"
                  placeholder="# 我的备忘录&#10;&#10;输入 / 可以快速插入标题、列表、代码块、图片、音频、视频。"
                  @keydown="handleEditorKeydown"
                ></textarea>

                <div
                  v-if="showSlashMenu"
                  class="absolute left-4 top-4 z-20 w-56 rounded-2xl border border-[#f0ddd2] bg-white p-2 shadow-[0_18px_40px_rgba(213,168,133,0.2)]"
                >
                  <button
                    v-for="(action, index) in snippets"
                    :key="action.label"
                    type="button"
                    class="flex w-full items-center justify-between rounded-xl px-3 py-2 text-left text-sm text-[#6e5b52] transition"
                    :class="index === activeSlashIndex ? 'bg-[#fff3ed]' : 'hover:bg-[#fff3ed]'"
                    @mouseenter="activeSlashIndex = index"
                    @click="applySlashCommand(action)"
                  >
                    <span>{{ action.label }}</span>
                    <span class="text-xs text-[#c19989]">/{{ action.command }}</span>
                  </button>
                </div>
              </div>
            </label>
          </div>

          <div v-if="previewExpanded" class="space-y-4 rounded-[24px] border border-[#f2e3d8] bg-[#fffdfb] p-4 md:p-5">
            <div class="rounded-[24px] border border-[#f2e3d8] bg-white p-5">
              <div class="flex items-center justify-between">
                <p class="text-sm font-semibold text-[#6e5b52]">实时预览</p>
                <span class="rounded-full bg-[#eef7f0] px-3 py-1.5 text-xs font-medium text-[#66866d]">左右分屏</span>
              </div>
              <div class="note-preview mt-4 min-h-[640px] rounded-[20px] bg-[#fffdfb] p-5 xl:min-h-[calc(100vh-23rem)] xl:max-h-[calc(100vh-23rem)] xl:overflow-y-auto" v-html="renderedHtml"></div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <NoticeDialog
      :open="notice.open"
      :title="notice.title"
      :message="notice.message"
      :tone="notice.tone"
      @close="closeNotice"
    />
    <DrivePickerModal :open="drivePickerOpen" @close="drivePickerOpen = false" @select="insertSnippetAtCursor" />
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import axios from 'axios';
import { marked } from 'marked';
import DrivePickerModal from './DrivePickerModal.vue';
import NoticeDialog from './NoticeDialog.vue';
import { extractErrorMessage } from '../utils/http';

type NoteItem = {
  id: number | null;
  title: string;
  content: string;
  category?: string;
  folderId?: number | null;
  folderName?: string | null;
  createdAt?: string;
  updatedAt?: string;
};

type FolderItem = {
  id: number;
  name: string;
  parentId?: number | null;
  children: FolderItem[];
};

type BrowserItem =
  | { key: string; type: 'folder'; id: number; title: string; meta: string; preview: string; category: string }
  | { key: string; type: 'note'; id: number | null; title: string; meta: string; preview: string; category: string };

defineProps<{
  currentUserName?: string;
}>();

const notes = ref<NoteItem[]>([]);
const folders = ref<FolderItem[]>([]);
const selectedNoteId = ref<number | null>(null);
const selectedFolderId = ref<number | null>(null);
const editorMode = ref(false);
const previewExpanded = ref(false);
const draft = ref<NoteItem>({
  id: null,
  title: '',
  content: '',
  category: '',
  folderId: null
});

const editorRef = ref<HTMLTextAreaElement | null>(null);
const showSlashMenu = ref(false);
const activeSlashIndex = ref(0);
const drivePickerOpen = ref(false);

const snippets = [
  { label: '标题', command: 'title', value: '## 小节标题\n' },
  { label: '列表', command: 'list', value: '- 待补充内容\n- 再写一条\n' },
  { label: '代码块', command: 'code', value: '```text\n在这里记录代码或配置\n```\n' },
  { label: '图片', command: 'image', value: '![图片说明](https://images.unsplash.com/photo-1500530855697-b586d89ba3ee)\n' },
  { label: '音频', command: 'audio', value: '<audio controls src="https://www.w3schools.com/html/horse.mp3"></audio>\n' },
  { label: '视频', command: 'video', value: '<video controls width="100%" src="https://www.w3schools.com/html/mov_bbb.mp4"></video>\n' },
  { label: '网盘文件', command: 'drive', value: '' }
];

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

const renderedHtml = computed(() =>
  marked.parse(draft.value.content || '*这里会实时显示 Markdown 预览*', {
    breaks: true,
    gfm: true
  }) as string
);

const flattenFolders = (items: FolderItem[]): FolderItem[] =>
  items.flatMap((item) => [item, ...flattenFolders(item.children || [])]);

const allFolders = computed(() => flattenFolders(folders.value));

const currentFolder = computed(() => allFolders.value.find((folder) => folder.id === selectedFolderId.value) || null);
const currentFolderName = computed(() => currentFolder.value?.name || '全部备忘录');

const folderBreadcrumbs = computed(() => {
  const crumbs: Array<{ id: number | null; name: string }> = [{ id: null, name: '全部备忘录' }];
  if (!currentFolder.value) return crumbs;

  const byId = new Map(allFolders.value.map((folder) => [folder.id, folder]));
  let cursor: FolderItem | null = currentFolder.value;
  const stack: Array<{ id: number; name: string }> = [];
  while (cursor) {
    stack.unshift({ id: cursor.id, name: cursor.name });
    cursor = cursor.parentId ? byId.get(cursor.parentId) || null : null;
  }
  return crumbs.concat(stack);
});

const currentChildFolders = computed(() => allFolders.value.filter((folder) => (folder.parentId ?? null) === selectedFolderId.value));
const currentNotes = computed(() => notes.value.filter((note) => (note.folderId ?? null) === selectedFolderId.value));

const currentItems = computed<BrowserItem[]>(() => [
  ...currentChildFolders.value.map((folder) => ({
    key: `folder-${folder.id}`,
    type: 'folder' as const,
    id: folder.id,
    title: folder.name,
    meta: '文件夹',
    preview: '点击进入文件夹内部',
    category: ''
  })),
  ...currentNotes.value.map((note) => ({
    key: `note-${note.id}`,
    type: 'note' as const,
    id: note.id,
    title: note.title || '未命名笔记',
    meta: formatDate(note.updatedAt),
    preview: excerpt(note.content),
    category: note.category || ''
  }))
]);

const flatFolderOptions = computed(() => {
  const result: Array<{ id: number; label: string }> = [];
  const visit = (items: FolderItem[], depth = 0) => {
    items.forEach((item) => {
      result.push({ id: item.id, label: `${'  '.repeat(depth)}${item.name}` });
      visit(item.children || [], depth + 1);
    });
  };
  visit(folders.value);
  return result;
});

const authHeaders = () => ({
  Authorization: `Bearer ${localStorage.getItem('token') || ''}`
});

const excerpt = (content?: string) => {
  if (!content?.trim()) return '还没有内容，点击进入后开始记录。';
  return content.replace(/[#>*_`\-\[\]\(\)!]/g, ' ').replace(/\s+/g, ' ').trim().slice(0, 90);
};

const formatDate = (dateString?: string) => {
  if (!dateString) return '刚刚';
  return new Date(dateString).toLocaleDateString();
};

const syncDraft = (note: NoteItem | undefined) => {
  if (!note) {
    draft.value = { id: null, title: '', content: '', category: '', folderId: null };
    selectedNoteId.value = null;
    return;
  }

  draft.value = {
    id: note.id,
    title: note.title,
    content: note.content,
    category: note.category || '',
    folderId: note.folderId ?? null,
    folderName: note.folderName,
    createdAt: note.createdAt,
    updatedAt: note.updatedAt
  };
  selectedNoteId.value = note.id;
};

const fetchFolders = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/note-folders', {
      headers: authHeaders()
    });
    folders.value = response.data;
  } catch (error) {
    showNotice('获取文件夹失败', extractErrorMessage(error, '获取备忘录文件夹失败，请稍后重试。'));
  }
};

const fetchNotes = async () => {
  try {
    const response = await axios.get('http://localhost:8080/api/notes', {
      headers: authHeaders()
    });
    notes.value = response.data;

    if (selectedNoteId.value) {
      const current = notes.value.find((note) => note.id === selectedNoteId.value);
      if (current) {
        syncDraft(current);
        return;
      }
    }

    if (notes.value.length === 0) {
      syncDraft(undefined);
      editorMode.value = false;
    }
  } catch (error) {
    showNotice('获取备忘录失败', extractErrorMessage(error, '获取备忘录失败，请稍后重试。'));
  }
};

const createFolder = async (parentId: number | null) => {
  const name = window.prompt(parentId ? '输入子文件夹名称' : '输入文件夹名称');
  if (!name?.trim()) return;

  try {
    await axios.post(
      'http://localhost:8080/api/note-folders',
      {
        name: name.trim(),
        parentId
      },
      { headers: authHeaders() }
    );
    await fetchFolders();
    showNotice('创建成功', '文件夹已经创建。', 'info');
  } catch (error) {
    showNotice('创建文件夹失败', extractErrorMessage(error, '创建文件夹失败，请稍后重试。'));
  }
};

const createNote = () => {
  editorMode.value = true;
  previewExpanded.value = false;
  showSlashMenu.value = false;
  draft.value = {
    id: null,
    title: '新的备忘录',
    content: '# 新的备忘录\n\n开始记录你的想法吧。',
    category: '',
    folderId: selectedFolderId.value
  };
  selectedNoteId.value = null;
};

const selectNote = (id: number | null) => {
  const note = notes.value.find((item) => item.id === id);
  syncDraft(note);
};

const openEditor = (id: number | null) => {
  selectNote(id);
  editorMode.value = true;
  previewExpanded.value = false;
  showSlashMenu.value = false;
};

const openItem = (item: BrowserItem) => {
  if (item.type === 'folder') {
    selectedFolderId.value = item.id;
    return;
  }
  openEditor(item.id);
};

const closeEditor = () => {
  editorMode.value = false;
  previewExpanded.value = false;
  showSlashMenu.value = false;
};

const saveNote = async () => {
  if (!draft.value.title?.trim()) {
    showNotice('标题不能为空', '请先填写一个笔记标题。');
    return;
  }

  try {
    const payload = {
      title: draft.value.title,
      content: draft.value.content,
      category: draft.value.category || null,
      folderId: draft.value.folderId
    };

    if (draft.value.id) {
      const response = await axios.put(`http://localhost:8080/api/notes/${draft.value.id}`, payload, { headers: authHeaders() });
      showNotice('保存成功', '备忘录已经更新。', 'info');
      await Promise.all([fetchNotes(), fetchFolders()]);
      syncDraft(response.data);
    } else {
      const response = await axios.post('http://localhost:8080/api/notes', payload, { headers: authHeaders() });
      showNotice('创建成功', '新的备忘录已经创建。', 'info');
      await Promise.all([fetchNotes(), fetchFolders()]);
      syncDraft(response.data);
    }
    editorMode.value = true;
  } catch (error) {
    showNotice('保存失败', extractErrorMessage(error, '保存备忘录失败，请稍后重试。'));
  }
};

const deleteNote = async () => {
  if (!draft.value.id) {
    draft.value = { id: null, title: '', content: '', category: '', folderId: null };
    return;
  }

  try {
    await axios.delete(`http://localhost:8080/api/notes/${draft.value.id}`, { headers: authHeaders() });
    showNotice('删除成功', '备忘录已经删除。', 'info');
    await fetchNotes();
    editorMode.value = false;
    previewExpanded.value = false;
  } catch (error) {
    showNotice('删除失败', extractErrorMessage(error, '删除备忘录失败，请稍后重试。'));
  }
};

const insertSnippetAtCursor = (value: string) => {
  const editor = editorRef.value;
  if (!editor) {
    draft.value.content = `${draft.value.content || ''}${value}`;
    return;
  }
  const start = editor.selectionStart ?? draft.value.content.length;
  const end = editor.selectionEnd ?? draft.value.content.length;
  const current = draft.value.content || '';
  draft.value.content = `${current.slice(0, start)}${value}${current.slice(end)}`;
  requestAnimationFrame(() => {
    const next = start + value.length;
    editor.focus();
    editor.setSelectionRange(next, next);
  });
};

const applySlashCommand = (action: (typeof snippets)[number]) => {
  if (action.command === 'drive') {
    showSlashMenu.value = false;
    drivePickerOpen.value = true;
    return;
  }
  const editor = editorRef.value;
  if (!editor) {
    insertSnippetAtCursor(action.value);
    showSlashMenu.value = false;
    return;
  }
  const start = editor.selectionStart ?? 0;
  const current = draft.value.content || '';
  const slashStart = current.lastIndexOf('/', start - 1);
  if (slashStart >= 0 && start - slashStart <= 20) {
    draft.value.content = `${current.slice(0, slashStart)}${action.value}${current.slice(start)}`;
    requestAnimationFrame(() => {
      const next = slashStart + action.value.length;
      editor.focus();
      editor.setSelectionRange(next, next);
    });
  } else {
    insertSnippetAtCursor(action.value);
  }
  showSlashMenu.value = false;
};

const handleEditorKeydown = (event: KeyboardEvent) => {
  if (event.key === '/') {
    showSlashMenu.value = true;
    activeSlashIndex.value = 0;
    return;
  }

  if (!showSlashMenu.value) {
    return;
  }

  if (event.key === 'ArrowDown') {
    event.preventDefault();
    activeSlashIndex.value = (activeSlashIndex.value + 1) % snippets.length;
    return;
  }

  if (event.key === 'ArrowUp') {
    event.preventDefault();
    activeSlashIndex.value = (activeSlashIndex.value - 1 + snippets.length) % snippets.length;
    return;
  }

  if (event.key === 'Enter') {
    event.preventDefault();
    applySlashCommand(snippets[activeSlashIndex.value]);
    return;
  }

  if (event.key === 'Escape') {
    showSlashMenu.value = false;
  }
};

onMounted(() => {
  fetchNotes();
  fetchFolders();
});
</script>
