<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { planApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()
const userId = auth.user!.id
const data = ref<Awaited<ReturnType<typeof planApi.listPlans>> | null>(null)
const deleting = ref(false)

async function refresh() {
  data.value = await planApi.listPlans(userId)
}

onMounted(refresh)

async function remove(id: number) {
  if (deleting.value) return
  try {
    await ElMessageBox.confirm('删除后方案和评语一起删除，确认继续？', '删除方案', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  if (deleting.value) return
  deleting.value = true
  const res = await planApi.deletePlan(userId, id)
  if (res.success) {
    ElMessage.success(res.message)
    await refresh()
  } else {
    ElMessage.error(res.message)
  }
  deleting.value = false
}
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">我的方案</h1>
        <p class="page-desc">每位学生最多保存 5 份方案，可查看来源与评语状态。</p>
      </div>
    </div>

    <div v-if="!data" class="card"><div class="empty">正在加载方案…</div></div>
    <div v-else-if="!data.data" class="card"><div class="empty">{{ data.message }}</div></div>
    <div v-else-if="!data.data.plans.length" class="card"><div class="empty">还没有保存的方案</div></div>
    <div v-else class="plan-list">
      <div v-for="p in data.data.plans" :key="p.id" class="plan-row">
        <RouterLink class="pr-main" :to="`/plans/${p.id}`">
          <div class="pr-title">方案 #{{ p.id }}</div>
          <div class="pr-meta">
            <span>{{ p.createdAt }}</span>
            <span>来源：{{ p.source === 'mock' ? '模拟回复' : '模型生成' }}</span>
            <span>{{ p.hasComment ? '有评语' : '暂无评语' }}</span>
          </div>
        </RouterLink>
        <div class="pr-actions">
          <button class="btn btn-ghost btn-sm" type="button" @click="router.push(`/plans/${p.id}`)">查看</button>
          <button class="btn btn-danger btn-sm" type="button" :disabled="deleting" @click="remove(p.id)">删除</button>
        </div>
      </div>
      <div class="hint" style="margin-top: 8px">已保存 {{ data.data.plans.length }} / {{ data.data.limit }} 份</div>
    </div>
  </div>
</template>
