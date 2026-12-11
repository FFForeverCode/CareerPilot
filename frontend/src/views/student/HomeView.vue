<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import type { AssessmentResult, ChatSession, ProfileData } from '@/api/types'
import AnnouncementCard from '@/components/AnnouncementCard.vue'
import { useRouter } from 'vue-router'
import { assessmentApi, chatApi, metaApi, profileApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { TEXTS } from '@/constants/texts'

const router = useRouter()
const auth = useAuthStore()

const profile = ref<ProfileData['profile'] | null>(null)
const latest = ref<AssessmentResult | null>(null)
const sessions = ref<ChatSession[]>([])
const loadError = ref('')

async function load() {
  const userId = auth.user!.id
  const [profileRes, resultRes, chatRes] = await Promise.all([
    profileApi.getProfile(userId),
    assessmentApi.getResults(userId),
    chatApi.getChatPage(userId),
  ])
  profile.value = profileRes.data?.profile ?? null
  latest.value = resultRes.data?.latest ?? null
  sessions.value = chatRes.data?.sessions ?? []
  loadError.value = [profileRes, resultRes, chatRes].find((result) => !result.success)?.message ?? ''
}

onMounted(load)

const missing = computed(() => {
  const p = profile.value
  if (!p) return [] as string[]
  const m: string[] = []
  if (!p.name) m.push('姓名')
  if (!p.grade) m.push('年级')
  if (!p.major) m.push('专业')
  if (!p.preference) m.push('去向偏好')
  return m
})

const complete = computed(() => !!(profile.value && profile.value.completeFlag === 1))

function typeName(code: string) {
  return metaApi.typeName(code)
}
</script>

<template>
  <div>
    <div class="declaration">{{ TEXTS.T01 }}</div>
    <div v-if="loadError" class="notice notice-warn">{{ loadError }}</div>
    <div class="card hero-card" style="margin-top: 14px">
      <div class="row" style="justify-content: space-between">
        <div>
          <h2>你好，{{ auth.user?.realName }}</h2>
          <p>欢迎使用 CareerPilot。可按档案、测评、方向参考与规划对话的顺序推进。</p>
        </div>
        <span class="badge badge-demo">{{ TEXTS.T02 }}</span>
      </div>
      <div class="hero-meta">
        <div>档案<strong>{{ complete ? '已完成' : '未完成' }}</strong></div>
        <div>最近测评<strong>{{ latest ? `${typeName(latest.top1)} / ${typeName(latest.top2)}` : '暂无' }}</strong></div>
        <div>会话<strong>{{ sessions.length }}</strong></div>
      </div>
    </div>

    <div class="grid grid-2" style="margin-top: 16px">
      <div class="card">
        <div class="card-head"><div class="card-title">当前状态</div></div>
        <div class="status-list">
          <div class="status-item">
            <span>
              <span class="st-title">{{ complete ? '档案已完成' : '档案未完成' }}</span>
              <div v-if="!complete" class="st-sub">还缺：{{ missing.length ? missing.join('、') : '暂无' }}</div>
            </span>
            <span class="st-flag">
              <span v-if="complete" class="badge badge-ok">已完成</span>
              <button v-else class="btn btn-ghost btn-sm" type="button" @click="router.push('/profile')">去补全</button>
            </span>
          </div>
          <div class="status-item">
            <span>
              <span class="st-title">最近一次测评</span>
              <div class="st-sub">
                <template v-if="latest">{{ latest.createdAt || latest.at }} · {{ typeName(latest.top1) }}、{{ typeName(latest.top2) }}</template>
                <template v-else>还没有测评，建议先完成测评。</template>
              </div>
            </span>
            <span class="st-flag">
              <button class="btn btn-ghost btn-sm" type="button" @click="router.push(latest ? '/assessment/result' : '/assessment')">
                {{ latest ? '看结果' : '去测评' }}
              </button>
            </span>
          </div>
          <div class="status-item">
            <span>
              <span class="st-title">继续对话</span>
              <div class="st-sub">未测评也可以进入对话页。</div>
            </span>
            <span class="st-flag">
              <button class="btn btn-primary btn-sm" type="button" @click="router.push('/chat')">继续对话</button>
            </span>
          </div>
        </div>
      </div>

      <AnnouncementCard />
    </div>
  </div>
</template>
