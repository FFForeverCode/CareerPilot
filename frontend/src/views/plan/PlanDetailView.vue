<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { planApi } from '@/api'
import type { PlanDetail } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import { TEXTS } from '@/constants/texts'
import PlanRoadmap from './PlanRoadmap.vue'
import { buildPlanRoadmap } from './planRoadmap'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const detail = ref<PlanDetail | null>(null)
const errorMessage = ref('')
const plan = computed(() => detail.value?.plan)
const sourceLabel = computed(() => plan.value?.source === 'mock' ? '模拟回复' : '模型生成')
const comment = computed(() => detail.value?.comment)
const ownerName = computed(() => detail.value?.ownerName || (auth.role === 'student' ? auth.user?.realName : ''))
const teacherName = computed(() => detail.value?.teacherName)

watch(() => route.params.id, async (id, _, onCleanup) => {
  detail.value = null
  errorMessage.value = ''
  const planId = Number(id)
  if (!Number.isSafeInteger(planId) || planId <= 0) {
    errorMessage.value = '方案不存在。'
    return
  }
  let active = true
  onCleanup(() => { active = false })
  const user = auth.user!
  const result = await planApi.getPlanDetail(user.id, user.role, planId)
  if (!active) return
  if (result.success && result.data) detail.value = result.data
  else errorMessage.value = result.message
}, { immediate: true })

const planHeading = new RegExp(`(${TEXTS.T09_LIST.join('|')})`)
const scheduleHeading = TEXTS.T09_LIST[2]
const planParts = computed(() => (plan.value?.content ?? '')
  .replace(/^[\t ]*#{1,6}[\t ]+/gm, '')
  .replace(/(\*\*|__)([^\r\n]+?)\1/g, '$2')
  .replace(/^([\t ]*)[-*+][\t ]+/gm, '$1• ')
  .split(planHeading))
const sections = computed(() => {
  const parts = planParts.value
  const result = []
  for (let index = 1; index < parts.length; index += 2) {
    result.push({ heading: parts[index], text: parts[index + 1].trim() })
  }
  return result
})
const schedule = computed(() => sections.value.find(section => section.heading === scheduleHeading))
const roadmap = computed(() => buildPlanRoadmap(schedule.value?.text ?? ''))
const textSections = computed(() => sections.value.filter(section =>
  section !== schedule.value || !roadmap.value.steps.length || roadmap.value.keepOriginal,
))

function printPlan() {
  window.print()
}
</script>

<template>
  <div v-if="plan">
    <div class="page-head no-print">
      <div>
        <h1 class="page-title">方案详情</h1>
        <p class="page-desc">方案正文只读展示；如需调整，请返回对话后重新生成。</p>
      </div>
      <div class="page-actions">
        <span class="badge badge-demo">{{ TEXTS.T02 }}</span>
        <button class="btn btn-primary" type="button" @click="printPlan">打印</button>
        <button
          class="btn btn-ghost"
          type="button"
          @click="router.push(auth.role === 'teacher' ? '/teacher/students' : '/plans')"
        >
          返回
        </button>
      </div>
    </div>

    <div class="declaration no-print">{{ TEXTS.T01 }}</div>

    <div class="card" style="margin-top: 14px">
      <div class="plan-sheet-head">
        <div class="ps-title">职业生涯规划方案</div>
        <div class="ps-sub">{{ TEXTS.T02 }} · {{ plan.createdAt }} · 来源：{{ sourceLabel }} · {{ TEXTS.T01 }}</div>
      </div>
      <div class="plan-meta no-print">
        <span>学生：{{ ownerName }}</span>
        <span>生成时间：{{ plan.createdAt }}</span>
        <span>来源：{{ sourceLabel }}</span>
      </div>
      <p v-if="planParts[0].trim()" class="plan-content plan-intro">{{ planParts[0].trim() }}</p>
      <PlanRoadmap v-if="roadmap.steps.length" :heading="scheduleHeading" :steps="roadmap.steps" />
      <div class="plan-content plan-sections">
        <section v-for="(part, index) in textSections" :key="index">
          <h2 class="plan-h">{{ part.heading }}</h2>
          <p v-if="part.text">{{ part.text }}</p>
        </section>
      </div>
    </div>

    <div class="card no-print">
      <div class="card-head"><div class="card-title">老师评语</div></div>
      <div v-if="comment" class="comment-box">
        <div>{{ comment.content }}</div>
        <div class="hint" style="margin-top: 8px">{{ teacherName }} · {{ comment.createdAt || comment.at }}</div>
      </div>
      <div v-else class="empty">暂无评语</div>
    </div>
  </div>
  <div v-else class="card"><div class="empty">{{ errorMessage || '正在加载方案…' }}</div></div>
</template>

<style scoped>
.plan-intro,
.plan-sections {
  margin-top: 14px;
  overflow-wrap: anywhere;
}

.plan-sections section + section {
  margin-top: 18px;
}

.plan-h {
  margin-bottom: 4px;
  font-size: inherit;
  break-after: avoid;
}
</style>
