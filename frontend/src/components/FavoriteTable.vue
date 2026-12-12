<script setup>
import { computed } from 'vue'

const props = defineProps({
  favorites: { type: Array, required: true },
  allowEdit: { type: Boolean, default: true },
  allowDelete: { type: Boolean, default: true },
})
defineEmits(['edit', 'delete'])

const showActions = computed(() => props.allowEdit || props.allowDelete)
const number = new Intl.NumberFormat('zh-TW', { maximumFractionDigits: 2 })
const moneyFormat = new Intl.NumberFormat('zh-TW', { maximumFractionDigits: 2 })

function money(value) {
  return `NT$ ${moneyFormat.format(value)}`
}

function totalFee(favorite) {
  if (favorite.totalFee != null) return favorite.totalFee
  return favorite.price * favorite.purchaseQuantity * favorite.feeRate
}

function totalAmount(favorite) {
  if (favorite.totalAmount != null) return favorite.totalAmount
  return favorite.price * favorite.purchaseQuantity + totalFee(favorite)
}
</script>

<template>
  <div class="table-wrap">
    <table>
      <thead>
        <tr>
          <th>商品名稱</th>
          <th>商品價格</th>
          <th>手續費率</th>
          <th>購買數量</th>
          <th>預計扣款帳號</th>
          <th>總手續費</th>
          <th>預計扣款總金額</th>
          <th v-if="showActions" class="actions-heading">操作</th>
        </tr>
      </thead>
      <tbody>
        <tr
          v-for="(favorite, index) in favorites"
          :key="favorite.sn ?? `${favorite.productName}-${favorite.plannedDebitAccount}-${index}`"
        >
          <td class="product-name">{{ favorite.productName }}</td>
          <td>{{ favorite.price == null ? '—' : money(favorite.price) }}</td>
          <td>{{ favorite.feeRate == null ? '—' : `${number.format(favorite.feeRate * 100)}%` }}</td>
          <td>{{ favorite.purchaseQuantity == null ? '—' : number.format(favorite.purchaseQuantity) }}</td>
          <td>{{ favorite.plannedDebitAccount }}</td>
          <td>{{ favorite.totalFee == null && favorite.price == null ? '—' : money(totalFee(favorite)) }}</td>
          <td class="amount-cell">
            {{ favorite.totalAmount == null && favorite.price == null ? '—' : money(totalAmount(favorite)) }}
          </td>
          <td v-if="showActions">
            <div class="row-actions">
              <button
                v-if="props.allowEdit && favorite.sn != null"
                class="text-button"
                type="button"
                @click="$emit('edit', favorite)"
              >
                修改
              </button>
              <button
                v-if="props.allowDelete && favorite.sn != null"
                class="text-button danger-text"
                type="button"
                @click="$emit('delete', favorite)"
              >
                刪除
              </button>
            </div>
          </td>
        </tr>
        <tr v-if="favorites.length === 0">
          <td class="empty-state" :colspan="showActions ? 8 : 7">
            <strong>目前還沒有喜好商品</strong>
            <span>新增一筆商品，開始管理您的投資喜好。</span>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
