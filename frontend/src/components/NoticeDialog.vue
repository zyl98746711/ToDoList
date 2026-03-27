<template>
  <transition
    enter-active-class="transition duration-200 ease-out"
    enter-from-class="translate-y-2 opacity-0"
    enter-to-class="translate-y-0 opacity-100"
    leave-active-class="transition duration-150 ease-in"
    leave-from-class="translate-y-0 opacity-100"
    leave-to-class="translate-y-2 opacity-0"
  >
    <div
      v-if="open"
      class="fixed inset-0 z-50 flex items-center justify-center bg-[#2c1f1a]/30 px-4 backdrop-blur-sm"
      @click.self="$emit('close')"
    >
      <div class="w-full max-w-md rounded-[28px] border border-white/70 bg-white/95 p-6 shadow-[0_26px_70px_rgba(99,62,41,0.22)]">
        <div class="flex items-start gap-4">
          <div
            class="flex h-12 w-12 items-center justify-center rounded-2xl text-lg font-bold"
            :class="tone === 'error' ? 'bg-[#fff1eb] text-[#d56b50]' : 'bg-[#eef7f0] text-[#65906e]'"
          >
            {{ tone === 'error' ? '!' : 'i' }}
          </div>
          <div class="flex-1">
            <h3 class="text-lg font-semibold text-[#30241f]">{{ title }}</h3>
            <p class="mt-2 text-sm leading-6 text-[#8d776d]">{{ message }}</p>
          </div>
        </div>
        <div class="mt-6 flex justify-end">
          <button
            type="button"
            class="rounded-2xl bg-[#f36d4f] px-5 py-3 text-sm font-semibold text-white shadow-[0_14px_28px_rgba(243,109,79,0.28)] transition hover:bg-[#ea6041]"
            @click="$emit('close')"
          >
            我知道了
          </button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup lang="ts">
defineProps<{
  open: boolean;
  title: string;
  message: string;
  tone?: 'error' | 'info';
}>();

defineEmits<{
  close: [];
}>();
</script>
