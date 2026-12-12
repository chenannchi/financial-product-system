<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUser } from '../stores/user'

const router = useRouter()
const { login } = useUser()
const userId = ref('')
const error = ref('')

function submit() {
  if (!userId.value.trim()) {
    error.value = '請輸入使用者 ID'
    return
  }
  login(userId.value)
  router.push('/favorites')
}
</script>

<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="brand-mark" aria-hidden="true">F</div>
      <p class="eyebrow">FINANCIAL SERVICES</p>
      <h1>金融商品<br />喜好紀錄系統</h1>
      <p class="login-description">登入後即可查看及管理您的金融商品喜好紀錄。</p>
      <form class="login-form" @submit.prevent="submit">
        <label for="user-id">使用者 ID</label>
        <input id="user-id" v-model="userId" autocomplete="username" placeholder="請輸入使用者 ID" />
        <p v-if="error" class="field-error" role="alert">{{ error }}</p>
        <button class="button button-primary login-button" type="submit">登入系統 <span aria-hidden="true">→</span></button>
        <p class="hint">MVP 示範登入，不需密碼。可輸入 <strong>demo</strong> 查看範例資料。</p>
      </form>
    </section>
    <aside class="login-aside">
      <div class="aside-orb orb-one"></div>
      <div class="aside-orb orb-two"></div>
      <div class="aside-content">
        <span class="aside-kicker">YOUR FINANCIAL JOURNEY</span>
        <h2>讓每一份喜好，<br />都清晰有序。</h2>
        <p>集中管理您關注的金融商品，掌握預計扣款金額與手續費。</p>
        <div class="aside-rule"></div>
        <span class="aside-foot">安全、簡單、清楚</span>
      </div>
    </aside>
  </main>
</template>
