<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { chatApi } from '@/api'
import type { ChatMessage } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import { TEXTS } from '@/constants/texts'

const router = useRouter()
const auth = useAuthStore()
const userId = auth.user!.id

const page = ref<Awaited<ReturnType<typeof chatApi.getChatPage>> | null>(null)
const sessionId = ref<number | null>(null)
const titleInput = ref('')
const content = ref('')
const messages = ref<ChatMessage[]>([])
const historyError = ref('')
const historyLoading = ref(false)
const historyRevision = ref(0)
const readiness = ref<Awaited<ReturnType<typeof chatApi.planPreconditions>> | null>(null)
const busy = ref(false)

const sessions = computed(() => page.value?.data?.sessions ?? [])
const needAssessment = computed(() => page.value?.data?.needAssessment === true)
const assistantOn = computed(() => page.value?.data?.assistantOn === true)
const mockOn = computed(() => page.value?.data?.mockOn === true)
const missing = computed(() => readiness.value?.data?.missing ?? [])
const canGenerate = computed(() => readiness.value?.success && missing.value.length === 0 && assistantOn.value)
const currentSession = computed(() => sessions.value.find((session) => session.id === sessionId.value))

watch([sessionId, historyRevision], async ([id], [previousId], onCleanup) => {
  if (id !== previousId) messages.value = []
  historyError.value = ''
  historyLoading.value = !!id
  if (!id) return
  let active = true
  onCleanup(() => { active = false })
  const response = await chatApi.listMessages(id)
  if (!active) return
  historyLoading.value = false
  if (response.success) messages.value = response.data ?? []
  else historyError.value = response.message
})

async function refresh(preferred = sessionId.value) {
  const [chatPage, preconditions] = await Promise.all([
    chatApi.getChatPage(userId),
    chatApi.planPreconditions(userId),
  ])
  page.value = chatPage
  readiness.value = preconditions
  sessionId.value = sessions.value.some((session) => session.id === preferred)
    ? preferred
    : sessions.value[0]?.id ?? null
}

onMounted(() => refresh())

async function createSession() {
  if (busy.value) return
  busy.value = true
  const result = await chatApi.createSession(userId, titleInput.value)
  if (result.success && result.data) {
    titleInput.value = ''
    await refresh(result.data.id)
    ElMessage.success(result.message)
  } else {
    ElMessage.error(result.message)
  }
  busy.value = false
}

async function removeSession(id: number) {
  if (busy.value) return
  try {
    await ElMessageBox.confirm('删除后会话将从列表消失。确认删除？', '删除会话', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }
  if (busy.value) return
  busy.value = true
  const result = await chatApi.deleteSession(userId, id)
  if (result.success) {
    await refresh()
    ElMessage.success(result.message)
  } else {
    ElMessage.error(result.message)
  }
  busy.value = false
}

async function send() {
  if (busy.value || !sessionId.value) return
  const text = content.value.trim()
  if (!text || text.length > 500) {
    ElMessage.error('消息需要 1～500 字。')
    return
  }
  busy.value = true
  const result = await chatApi.sendMessage(userId, sessionId.value, text)
  if (result.success) {
    content.value = ''
    historyRevision.value++
    await refresh()
    ElMessage.success(result.message)
  } else {
    ElMessage.error(result.message)
  }
  busy.value = false
}

async function generate() {
  if (busy.value || !canGenerate.value || !sessionId.value) return
  busy.value = true
  const result = await chatApi.generatePlan(userId, sessionId.value)
  if (result.success && result.data) {
    ElMessage.success(result.message)
    await router.push(`/plans/${result.data.id}`)
  } else {
    ElMessage.error(result.message)
    await refresh()
  }
  busy.value = false
}
</script>

<template>
  <div>
    <div class="declaration">{{ TEXTS.T01 }}</div>
    <div v-if="needAssessment" class="notice notice-warn" style="margin-top: 12px">{{ TEXTS.T04 }}</div>
    <div v-if="mockOn" class="notice notice-warn" style="margin-top: 12px">{{ TEXTS.T05 }}</div>
    <div v-else-if="assistantOn" class="notice notice-info" style="margin-top: 12px">
      当前未开启模拟回复。请联系管理员在「模型参数」中打开「模拟回复开关」后，再发送消息或生成方案。
    </div>
    <div v-if="!page" class="card"><div class="empty">正在加载对话…</div></div>
    <div v-else-if="!page.success" class="card"><div class="empty">{{ page.message }}</div></div>
    <div v-else-if="!assistantOn" class="card" style="margin-top: 14px">
      <div class="empty" style="font-size: 18px; padding: 48px 16px">{{ TEXTS.T08 }}</div>
    </div>

    <div v-else class="chat-layout" style="margin-top: 14px">
      <div class="card">
        <div class="card-head"><div class="card-title">会话列表</div></div>
        <div class="stack" style="margin-bottom: 12px">
          <input v-model="titleInput" type="text" maxlength="20" placeholder="标题可空，默认「新的规划对话」" />
          <button class="btn btn-ghost btn-sm" type="button" :disabled="busy" @click="createSession">新建会话</button>
        </div>
        <div class="session-list">
          <button
            v-for="s in sessions"
            :key="s.id"
            class="session-item"
            :class="{ active: sessionId === s.id }"
            type="button"
            @click="!busy && (sessionId = s.id)"
          >
            <span class="s-title">{{ s.title }}</span>
            <span class="s-meta">{{ s.createdAt }}</span>
            <span class="s-del">
              <button class="btn btn-plain btn-sm" type="button" :disabled="busy" @click.stop="removeSession(s.id)">删除</button>
            </span>
          </button>
          <div v-if="!sessions.length" class="empty">还没有会话</div>
        </div>
      </div>

      <div class="card chat-panel">
        <div class="chat-head">
          <div class="chat-title">{{ currentSession?.title || '请选择会话' }}</div>
        </div>
        <div class="chat-body">
          <div
            v-for="m in messages"
            :key="m.id"
            class="msg"
            :class="m.sender === 'user' ? 'msg-user' : 'msg-ai'"
          >
            <div class="msg-meta">{{ m.sender === 'user' ? '我' : '助手' }} · {{ m.createdAt || m.at }}</div>
            <div class="bubble" :class="{ mock: m.mock }">{{ m.content }}</div>
          </div>
          <div v-if="historyError || historyLoading" class="empty">{{ historyError || '正在加载消息…' }}</div>
          <div v-else-if="sessionId && !messages.length" class="empty">发送第一条消息开始对话</div>
        </div>
        <div class="chat-composer">
          <div class="composer-row">
            <textarea v-model="content" maxlength="501" placeholder="输入 1～500 字" :disabled="busy || !sessionId" />
            <div class="composer-side">
              <button class="btn btn-primary" type="button" :disabled="busy || !sessionId" @click="send">发送</button>
              <button class="btn btn-accent" type="button" :disabled="busy || !canGenerate || !sessionId" @click="generate">生成方案</button>
            </div>
          </div>
          <div class="composer-foot">
            <span class="counter" :class="{ warn: content.length > 500 }">{{ content.length }}/500</span>
            <span v-if="readiness && !readiness.success" class="gen-hint">{{ readiness.message }}</span>
            <span v-else-if="missing.length" class="gen-hint">生成方案还缺：{{ missing.join('、') }}</span>
            <span v-else class="gen-hint">前置条件已满足，可生成方案</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
