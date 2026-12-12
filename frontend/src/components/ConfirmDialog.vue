<script setup>
defineProps({
  productName: { type: String, required: true },
  deleting: { type: Boolean, default: false },
})
const emit = defineEmits(['confirm', 'cancel'])
</script>

<template>
  <div class="modal-backdrop" @click.self="emit('cancel')">
    <section class="modal-card confirm-card" role="alertdialog" aria-modal="true">
      <p class="eyebrow">刪除喜好紀錄</p>
      <h2>確定要刪除嗎？</h2>
      <p>「{{ productName }}」將從您的喜好清單中移除。</p>
      <div class="form-actions">
        <button class="button button-secondary" type="button" @click="emit('cancel')">取消</button>
        <button class="button button-danger" type="button" :disabled="deleting" @click="emit('confirm')">
          {{ deleting ? '刪除中…' : '確認刪除' }}
        </button>
      </div>
    </section>
  </div>
</template>
