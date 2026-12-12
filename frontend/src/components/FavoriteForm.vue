<script setup>
import { computed, reactive, watch } from 'vue'

const props = defineProps({
  favorite: { type: Object, default: null },
  defaultAccount: { type: String, required: true },
  saving: { type: Boolean, default: false },
})
const emit = defineEmits(['submit', 'cancel'])

const form = reactive({
  productName: '',
  price: '',
  feeRatePercent: '',
  purchaseQuantity: 1,
  plannedDebitAccount: props.defaultAccount,
})
const isEditing = computed(() => Boolean(props.favorite))

watch(
  () => props.favorite,
  (favorite) => {
    form.productName = favorite?.productName ?? ''
    form.price = favorite?.price ?? ''
    form.feeRatePercent = favorite ? favorite.feeRate * 100 : ''
    form.purchaseQuantity = favorite?.purchaseQuantity ?? 1
    form.plannedDebitAccount = favorite?.plannedDebitAccount ?? props.defaultAccount
  },
  { immediate: true },
)

function submit() {
  const payload = {
    purchaseQuantity: Number(form.purchaseQuantity),
    plannedDebitAccount: form.plannedDebitAccount.trim(),
  }
  if (!isEditing.value) {
    payload.productName = form.productName.trim()
    payload.price = Number(form.price)
    payload.feeRate = Number(form.feeRatePercent) / 100
  }
  emit('submit', payload)
}
</script>

<template>
  <div class="modal-backdrop" @click.self="emit('cancel')">
    <section class="modal-card" role="dialog" aria-modal="true" aria-labelledby="form-title">
      <div class="modal-heading">
        <div>
          <p class="eyebrow">商品喜好紀錄</p>
          <h2 id="form-title">{{ isEditing ? '修改商品' : '新增商品' }}</h2>
        </div>
        <button class="icon-button" type="button" aria-label="關閉" @click="emit('cancel')">×</button>
      </div>
      <form class="form-grid" @submit.prevent="submit">
        <label v-if="!isEditing">
          商品名稱
          <input v-model="form.productName" required maxlength="100" placeholder="例如：穩健收益債券基金" />
        </label>
        <label v-if="!isEditing">
          商品價格（NT$）
          <input v-model.number="form.price" required type="number" min="0.01" step="0.01" />
        </label>
        <label v-if="!isEditing">
          手續費率（%）
          <input v-model.number="form.feeRatePercent" required type="number" min="0" step="0.01" />
        </label>
        <label>
          購買數量
          <input v-model.number="form.purchaseQuantity" required type="number" min="1" step="1" />
        </label>
        <label class="full-width">
          預計扣款帳號
          <input v-model="form.plannedDebitAccount" required maxlength="50" />
        </label>
        <div class="form-actions full-width">
          <button class="button button-secondary" type="button" @click="emit('cancel')">取消</button>
          <button class="button button-primary" type="submit" :disabled="saving">
            {{ saving ? '處理中…' : isEditing ? '儲存修改' : '新增商品' }}
          </button>
        </div>
      </form>
    </section>
  </div>
</template>
