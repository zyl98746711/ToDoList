<template>
  <div class="space-y-2">
    <div
      class="flex items-center justify-between rounded-2xl px-3 py-2 text-sm transition"
      :class="selectedFolderId === folder.id ? 'bg-white text-[#d06a51] shadow-sm' : 'text-[#7f6d63] hover:bg-white'"
    >
      <button type="button" class="min-w-0 flex-1 truncate text-left" @click="$emit('select', folder.id)">
        {{ folder.name }}
      </button>
      <button type="button" class="ml-2 text-xs text-[#c19989]" @click="$emit('create-child', folder.id)">+</button>
    </div>

    <div v-for="child in folder.children" :key="child.id" class="ml-4">
      <FolderTreeItem
        :folder="child"
        :selected-folder-id="selectedFolderId"
        @select="$emit('select', $event)"
        @create-child="$emit('create-child', $event)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
type FolderItem = {
  id: number;
  name: string;
  parentId?: number | null;
  children: FolderItem[];
};

defineProps<{
  folder: FolderItem;
  selectedFolderId?: number | null;
}>();

defineEmits<{
  select: [id: number];
  'create-child': [id: number | null];
}>();
</script>
