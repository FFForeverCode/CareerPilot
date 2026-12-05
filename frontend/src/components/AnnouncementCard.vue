<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { metaApi } from '@/api'

const result = ref<Awaited<ReturnType<typeof metaApi.listAnnouncements>> | null>(null)

onMounted(async () => {
  result.value = await metaApi.listAnnouncements()
})
</script>

<template>
  <section class="card" aria-label="公告">
    <div class="card-head"><div class="card-title">公告</div></div>
    <div v-if="result?.data?.length" class="ann-list">
      <div v-for="announcement in result.data" :key="announcement.id" class="ann-item">
        <div class="ann-title">
          <span v-if="announcement.pinned" class="badge badge-warn">置顶</span>
          {{ announcement.title }}
        </div>
        <div class="ann-body">{{ announcement.content }}</div>
        <div class="ann-meta">{{ announcement.createdAt || announcement.at }}</div>
      </div>
    </div>
    <div v-else class="empty">
      {{ !result ? '正在加载公告…' : result.success ? '暂无公告' : result.message }}
    </div>
  </section>
</template>
