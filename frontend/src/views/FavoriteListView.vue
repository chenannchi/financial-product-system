<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { favoriteApi } from '../api/favoriteApi'
import ConfirmDialog from '../components/ConfirmDialog.vue'
import FavoriteForm from '../components/FavoriteForm.vue'
import FavoriteTable from '../components/FavoriteTable.vue'
import { useUser } from '../stores/user'

const router = useRouter()
const { currentUser, logout, updateProfile } = useUser()
const favorites = ref([])
const backendQuery = ref(false)
const canEditFavorites = computed(
  () =>
    !backendQuery.value ||
    favorites.value.every(
      (favorite) => favorite.sn != null && favorite.purchaseQuantity != null,
    ),
)
const canDeleteFavorites = computed(
  () => !backendQuery.value || favorites.value.every((favorite) => favorite.sn != null),
)
const backendTotalAmount = ref(null)
const loading = ref(true)
const saving = ref(false)
const deleting = ref(false)
const error = ref('')
const formOpen = ref(false)
const editingFavorite = ref(null)
const deletingFavorite = ref(null)
const totalValue = computed(() => {
  if (backendTotalAmount.value != null) return backendTotalAmount.value
  return favorites.value.reduce((sum, favorite) => {
    const subtotal = favorite.price * favorite.purchaseQuantity
    return sum + subtotal + subtotal * favorite.feeRate
  }, 0)
})
const amount = new Intl.NumberFormat('zh-TW', { maximumFractionDigits: 2 })

async function loadFavorites({ preserveOnError = false, successfulAction = '操作' } = {}) {
  loading.value = true
  error.value = ''
  backendQuery.value = true
  backendTotalAmount.value = null
  try {
    const response = await favoriteApi.getFavorites(currentUser.value.userId)
    if (Array.isArray(response)) {
      backendQuery.value = false
      favorites.value = response
      return
    }

    backendQuery.value = true
    backendTotalAmount.value = Number(response.totalAmount ?? 0)
    favorites.value = response.products.map((product) => ({
      ...product,
      price: product.price == null ? null : Number(product.price),
      feeRate: product.feeRate == null ? null : Number(product.feeRate),
      purchaseQuantity:
        product.purchaseQuantity == null ? null : Number(product.purchaseQuantity),
      totalFee: Number(product.totalFee),
      totalAmount: Number(product.totalAmount),
    }))
    updateProfile({
      email: response.email,
      debitAccount: response.debitAccount,
    })
  } catch (requestError) {
    if (!preserveOnError) favorites.value = []
    const message = requestError.message || '載入商品清單失敗，請稍後再試。'
    error.value = preserveOnError
      ? `${successfulAction}已成功，但清單更新失敗：${message}`
      : message
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingFavorite.value = null
  formOpen.value = true
}

function openEdit(favorite) {
  editingFavorite.value = favorite
  formOpen.value = true
}

async function saveFavorite(payload) {
  saving.value = true
  error.value = ''
  const isEditing = Boolean(editingFavorite.value)
  try {
    if (isEditing) {
      const updated = await favoriteApi.updateFavorite(
        editingFavorite.value.sn,
        currentUser.value.userId,
        payload,
      )
      if (!backendQuery.value) {
        favorites.value = favorites.value.map((favorite) =>
          favorite.sn === updated.sn ? updated : favorite,
        )
      }
    } else {
      const requestPayload = {
        ...payload,
        userId: currentUser.value.userId,
      }
      const response = await favoriteApi.addFavorite(requestPayload)
      const created = { ...requestPayload, ...response }
      favorites.value = [...favorites.value, created]
      if (backendQuery.value) {
        backendTotalAmount.value =
          Number(backendTotalAmount.value || 0) + Number(created.totalAmount || 0)
      }
    }
    formOpen.value = false
    if (backendQuery.value) {
      await loadFavorites({
        preserveOnError: true,
        successfulAction: isEditing ? '修改' : '新增',
      })
    }
  } catch (requestError) {
    error.value = requestError.message || '儲存失敗，請稍後再試。'
  } finally {
    saving.value = false
  }
}

async function removeFavorite() {
  deleting.value = true
  error.value = ''
  const favorite = deletingFavorite.value
  try {
    await favoriteApi.deleteFavorite(favorite.sn, currentUser.value.userId)
    favorites.value = favorites.value.filter(
      (item) => item.sn !== favorite.sn,
    )
    deletingFavorite.value = null
    if (backendQuery.value) {
      await loadFavorites({ preserveOnError: true, successfulAction: '刪除' })
    }
  } catch (requestError) {
    error.value = requestError.message || '刪除失敗，請稍後再試。'
  } finally {
    deleting.value = false
  }
}

function signOut() {
  logout()
  router.push('/login')
}

onMounted(loadFavorites)
</script>

<template>
  <main v-if="currentUser" class="app-shell">
    <header class="topbar">
      <a class="brand" href="/favorites" aria-label="金融商品喜好紀錄系統首頁">
        <span class="brand-mark small-mark">F</span>
        <span>金融商品喜好紀錄系統</span>
      </a>
      <div class="topbar-user">
        <span class="user-avatar">{{ currentUser.userId.slice(0, 1).toUpperCase() }}</span>
        <div class="user-identity">
          <strong>{{ currentUser.userId }}</strong>
          <span>已登入</span>
        </div>
        <button class="logout-button" type="button" @click="signOut">登出</button>
      </div>
    </header>

    <div class="page-content">
      <nav class="breadcrumbs" aria-label="麵包屑">首頁 <span>/</span> 商品喜好清單</nav>
      <section class="page-heading">
        <div>
          <p class="eyebrow">MY PORTFOLIO</p>
          <h1>商品喜好清單</h1>
          <p class="page-subtitle">檢視並管理您收藏的金融商品與預計扣款金額。</p>
        </div>
        <button
          class="button button-primary add-button"
          type="button"
          :disabled="loading || saving"
          @click="openCreate"
        >
          <span aria-hidden="true">＋</span> 新增商品
        </button>
      </section>

      <section class="account-strip" aria-label="使用者資訊">
        <div class="account-item">
          <span class="account-icon">ID</span>
          <div><span>使用者</span><strong>{{ currentUser.userId }}</strong></div>
        </div>
        <div class="account-item">
          <span class="account-icon">@</span>
          <div><span>電子郵件</span><strong>{{ currentUser.email || '—' }}</strong></div>
        </div>
        <div class="account-item">
          <span class="account-icon">帳</span>
          <div><span>預設扣款帳號</span><strong>{{ currentUser.debitAccount || '—' }}</strong></div>
        </div>
      </section>

      <section class="summary-card">
        <div class="summary-copy">
          <span>喜好商品筆數</span>
          <strong>{{ favorites.length }} <small>項</small></strong>
        </div>
        <div class="summary-divider"></div>
        <div class="summary-copy">
          <span>預計扣款總金額</span>
          <strong>NT$ {{ amount.format(totalValue) }}</strong>
        </div>
        <span class="summary-note">含商品金額與手續費</span>
      </section>

      <section class="list-card">
        <div class="list-heading">
          <div>
            <h2>我的喜好商品</h2>
            <p>以下金額依商品價格、購買數量與手續費率計算</p>
          </div>
          <span class="record-count">{{ backendQuery ? '後端查詢' : `${favorites.length} 筆紀錄` }}</span>
        </div>
        <p v-if="backendQuery" class="data-note">
          {{
            canEditFavorites
              ? '可修改購買數量及預計扣款帳號，也可刪除喜好紀錄；商品價格及手續費率僅供參考。'
              : '查詢回應尚未包含修改所需的 sn 或購買數量，請確認後端已部署更新後的 API 契約。'
          }}
        </p>
        <div v-if="error" class="alert-error" role="alert">{{ error }}</div>
        <div v-if="loading" class="loading-state">正在載入商品資料…</div>
        <FavoriteTable
          v-else
          :favorites="favorites"
          :allow-edit="canEditFavorites"
          :allow-delete="canDeleteFavorites"
          @edit="openEdit"
          @delete="deletingFavorite = $event"
        />
        <div class="table-footnote"><span class="info-dot">i</span> 金額為試算結果，實際扣款金額以交易確認資訊為準。</div>
      </section>
      <footer class="page-footer">© 2026 金融商品喜好紀錄系統 <span>資料僅供個人管理使用</span></footer>
    </div>

    <FavoriteForm
      v-if="formOpen"
      :favorite="editingFavorite"
      :default-account="currentUser.debitAccount"
      :saving="saving"
      @submit="saveFavorite"
      @cancel="formOpen = false"
    />
    <ConfirmDialog
      v-if="deletingFavorite"
      :product-name="deletingFavorite.productName"
      :deleting="deleting"
      @confirm="removeFavorite"
      @cancel="deletingFavorite = null"
    />
  </main>
</template>
