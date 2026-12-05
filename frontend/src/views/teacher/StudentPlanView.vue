<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { metaApi, planApi, teacherApi } from '@/api'
import type { TeacherStudent } from '@/api/modules/teacher'
import AnnouncementCard from '@/components/AnnouncementCard.vue'
import { CAREER_DATA } from '@/mock/seed.js'

const router = useRouter()
const route = useRoute()
const keyword = ref('')
const listRes = ref<Awaited<ReturnType<typeof teacherApi.searchStudents>> | null>(null)
const selected = ref<TeacherStudent | null>(null)
const detail = ref<Awaited<ReturnType<typeof teacherApi.getStudentDetail>>['data']>(null)
const commentText = ref('')
const saving = ref(false)
let searchSequence = 0
let detailSequence = 0

async function search() {
  const sequence = ++searchSequence
  const response = await teacherApi.searchStudents(keyword.value)
  if (sequence === searchSequence) listRes.value = response
}

async function openStudent(student: TeacherStudent) {
  const sequence = ++detailSequence
  selected.value = student
  if (detail.value?.student.id !== student.id) detail.value = null
  const result = await teacherApi.getStudentDetail(student)
  if (sequence !== detailSequence) return
  if (!result.success || !result.data) {
    ElMessage.error(result.message)
    return
  }
  detail.value = result.data
  commentText.value = ''
}

onMounted(async () => {
  await search()
  const id = Number(route.query.studentId)
  const student = listRes.value?.data?.list.find((item) => item.id === id)
  if (student) await openStudent(student)
})

function typeName(code: string) {
  return metaApi.typeName(code)
}

async function saveComment(planId: number, hasOld: boolean) {
  if (saving.value) return
  const student = selected.value
  const content = commentText.value
  if (hasOld) {
    try {
      await ElMessageBox.confirm('该方案已有评语，覆盖前请确认。', '覆盖评语', {
        confirmButtonText: '覆盖',
        cancelButtonText: '取消',
        type: 'warning',
      })
    } catch {
      return
    }
  }
  if (saving.value || !student || student.id !== selected.value?.id) return
  saving.value = true
  const result = await planApi.saveComment(planId, content, hasOld)
  if (result.success) {
    ElMessage.success(result.message)
    if (selected.value?.id === student.id) await openStudent(student)
  } else {
    ElMessage.error(result.message)
  }
  saving.value = false
}
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">学生方案</h1>
        <p class="page-desc">按姓名或学号查询学生，查看方案摘要并填写评语。</p>
      </div>
    </div>

    <AnnouncementCard class="teacher-announcements" />

    <div class="grid grid-2">
      <div class="card">
        <div class="card-head"><div class="card-title">学生列表</div></div>
        <div class="row" style="margin-bottom: 12px">
          <input v-model="keyword" type="text" placeholder="姓名或学号" @keyup.enter="search" />
          <button class="btn btn-primary btn-sm" type="button" @click="search">查询</button>
        </div>
        <table>
          <thead><tr><th>姓名</th><th>学号</th><th>方案数</th><th></th></tr></thead>
          <tbody>
            <tr v-for="s in listRes?.data?.list || []" :key="s.id">
              <td>{{ s.name }}</td>
              <td>{{ s.studentNo }}</td>
              <td>{{ s.planCount }}</td>
              <td><button class="btn btn-ghost btn-sm" type="button" @click="openStudent(s)">打开</button></td>
            </tr>
          </tbody>
        </table>
        <div v-if="!listRes?.data?.list.length" class="empty" style="margin-top: 12px">
          {{ !listRes ? '正在加载学生列表…' : listRes.success ? '没有匹配的学生' : listRes.message }}
        </div>
      </div>

      <div class="card" v-if="detail">
        <div class="card-head">
          <div class="card-title">{{ detail.student.name }}（{{ detail.student.studentNo }}）</div>
        </div>
        <dl class="kv">
          <dt>年级</dt><dd>{{ detail.profile?.grade || '—' }}</dd>
          <dt>专业</dt><dd>{{ detail.profile?.major || '—' }}</dd>
          <dt>档案</dt><dd>{{ detail.profile?.completeFlag === 1 ? '已完成' : '未完成' }}</dd>
          <dt>最近测评</dt>
          <dd>
            <template v-if="detail.latest">
              {{ typeName(detail.latest.top1) }}、{{ typeName(detail.latest.top2) }}（{{ detail.latest.createdAt || detail.latest.at }}）
            </template>
            <template v-else>暂无</template>
          </dd>
        </dl>
        <dl v-if="detail.latest" class="assessment-scores" aria-label="最近测评六型得分">
          <div v-for="type in CAREER_DATA.HOLLAND" :key="type.code">
            <dt>{{ type.name }}</dt>
            <dd>{{ detail.latest.scores[type.code] }}</dd>
          </div>
        </dl>
        <div class="notice notice-info" style="margin: 14px 0">为保护学生隐私，此处仅展示最近一次测评类型与得分，不提供逐题答案与对话记录。</div>

        <div class="card-title" style="margin-bottom: 10px">已保存方案</div>
        <div v-if="!detail.plans.length" class="empty">该生暂无方案</div>
        <div v-else class="plan-list">
          <div v-for="p in detail.plans" :key="p.id" class="plan-row" style="flex-direction: column; align-items: stretch">
            <div class="row" style="justify-content: space-between">
              <div>
                <div class="pr-title">方案 #{{ p.id }} · {{ p.createdAt }} · {{ p.source === 'mock' ? '模拟回复' : '模型生成' }}</div>
                <div class="pr-meta">{{ p.preview }}</div>
              </div>
              <button class="btn btn-ghost btn-sm" type="button" @click="router.push(`/plans/${p.id}`)">看详情</button>
            </div>
            <div class="hint" style="margin-top: 8px">原评语：{{ p.comment || (p.hasComment ? '已有评语，可在详情查看' : '暂无') }}</div>
          </div>
        </div>

        <div style="margin-top: 16px">
          <div class="field">
            <label>写评语（1～200 字）</label>
            <textarea v-model="commentText" maxlength="201" rows="3" placeholder="选择下方按钮，把评语保存到对应方案。" />
          </div>
          <div class="row" style="margin-top: 10px; flex-wrap: wrap">
            <button
              v-for="p in detail.plans"
              :key="'c' + p.id"
              class="btn btn-primary btn-sm"
              type="button"
              :disabled="saving" @click="saveComment(p.id, p.hasComment || !!p.comment)"
            >
              保存到方案 #{{ p.id }}
            </button>
          </div>
        </div>
      </div>

      <div v-else class="card"><div class="empty">从左侧打开一名学生</div></div>
    </div>
  </div>
</template>

<style scoped>
.teacher-announcements { margin-bottom: 16px; }

.assessment-scores {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(92px, 1fr));
  gap: 8px 16px;
  margin: 12px 0 0;
  padding: 12px 0 0;
  border-top: 1px solid var(--line);
}
.assessment-scores div {
  display: flex;
  justify-content: space-between;
  gap: 6px;
  font-size: 13px;
}
.assessment-scores dt { color: var(--muted); }
.assessment-scores dd {
  margin: 0;
  color: var(--ink);
  font-weight: 600;
  font-variant-numeric: tabular-nums;
}
</style>
