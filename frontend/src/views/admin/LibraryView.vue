<script setup lang="ts">
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api'
import type { AdminDirection, AdminQuestion } from '@/api/modules/admin'
import { CAREER_DATA } from '@/mock/seed.js'

const qData = ref<Awaited<ReturnType<typeof adminApi.listQuestions>> | null>(null)
const dData = ref<Awaited<ReturnType<typeof adminApi.listDirections>> | null>(null)
const tab = ref<'questions' | 'directions'>('questions')
const editingQuestionId = ref<number | null>(null)
const questionStemInput = ref<HTMLInputElement | null>(null)
const savingQuestion = ref(false)
const editingDirectionId = ref<number | null>(null)
const directionNameInput = ref<HTMLInputElement | null>(null)
const savingDirection = ref(false)

const initialQuestion = {
  stem: '',
  optionA: '',
  typeA: 'R',
  optionB: '',
  typeB: 'I',
}
const qForm = reactive({ ...initialQuestion })

const initialDirection = {
  name: '',
  category: '就业',
  tagsText: 'I,C',
  summary: '',
  action1: '',
  action2: '',
}
const dForm = reactive({ ...initialDirection })

async function refresh() {
  const [questions, directions] = await Promise.all([adminApi.listQuestions(), adminApi.listDirections()])
  qData.value = questions
  dData.value = directions
}

onMounted(refresh)

async function editQuestion(question: AdminQuestion) {
  const { id, stem, optionA, typeA, optionB, typeB } = question
  editingQuestionId.value = id
  Object.assign(qForm, { stem, optionA, typeA, optionB, typeB })
  await nextTick()
  questionStemInput.value?.focus()
}

function clearQuestionForm() {
  editingQuestionId.value = null
  Object.assign(qForm, initialQuestion)
}

async function saveQuestion() {
  if (savingQuestion.value) return
  savingQuestion.value = true
  try {
    const id = editingQuestionId.value
    const response = id === null
      ? await adminApi.addQuestion({ ...qForm })
      : await adminApi.updateQuestion(id, { ...qForm })
    if (!response.success) {
      ElMessage.error(response.message)
      return
    }
    clearQuestionForm()
    qData.value = await adminApi.listQuestions()
    ElMessage.success(response.message)
  } finally {
    savingQuestion.value = false
  }
}

async function toggleQuestion(id: number, enabled: boolean) {
  const res = await adminApi.setQuestionEnabled(id, enabled)
  if (!res.success) {
    ElMessage.error(res.message)
    return
  }
  ElMessage.success(res.message)
  await refresh()
}

async function editDirection(direction: AdminDirection) {
  editingDirectionId.value = direction.id
  Object.assign(dForm, {
    name: direction.name,
    category: direction.category,
    tagsText: direction.tags.join(','),
    summary: direction.summary,
    action1: direction.actions[0] ?? '',
    action2: direction.actions[1] ?? '',
  })
  await nextTick()
  directionNameInput.value?.focus()
}

function clearDirectionForm() {
  editingDirectionId.value = null
  Object.assign(dForm, initialDirection)
}

async function saveDirection() {
  if (savingDirection.value) return
  savingDirection.value = true
  try {
    const response = await adminApi.saveDirection(editingDirectionId.value, {
      name: dForm.name,
      category: dForm.category,
      tags: dForm.tagsText.split(/[,，]/).map((tag) => tag.trim()),
      summary: dForm.summary,
      actions: [dForm.action1, dForm.action2],
    })
    if (!response.success) {
      ElMessage.error(response.message)
      return
    }
    clearDirectionForm()
    dData.value = await adminApi.listDirections()
    ElMessage.success(response.message)
  } finally {
    savingDirection.value = false
  }
}

async function setStatus(id: number, status: boolean) {
  const res = await adminApi.setDirectionStatus(id, status)
  if (!res.success) {
    ElMessage.error(res.message)
    return
  }
  ElMessage.success(res.message)
  await refresh()
}
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">题目与方向</h1>
        <p class="page-desc">维护测评题目与发展方向库。已作答题目仅可停用，不可删除。</p>
      </div>
    </div>

    <div class="tabs">
      <button class="tab" :class="{ active: tab === 'questions' }" type="button" @click="tab = 'questions'">测评题目</button>
      <button class="tab" :class="{ active: tab === 'directions' }" type="button" @click="tab = 'directions'">发展方向</button>
    </div>

    <template v-if="tab === 'questions'">
      <div class="card">
        <div class="card-head">
          <div class="card-title">题目列表</div>
          <div v-if="qData?.data" class="card-sub">当前启用 {{ qData.data.enabledCount }} 道题目</div>
        </div>
        <div v-if="!qData?.data" class="empty">{{ qData?.message || '正在加载题目…' }}</div>
        <table v-else>
          <thead><tr><th>#</th><th>题干</th><th>A</th><th>B</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="q in qData.data.questions" :key="q.id">
              <td>{{ q.id }}</td>
              <td>{{ q.stem }}</td>
              <td>{{ q.typeA }}</td>
              <td>{{ q.typeB }}</td>
              <td>{{ q.enabled ? '启用' : '停用' }}{{ q.answered ? ' · 已作答' : '' }}</td>
              <td>
                <div class="row">
                  <button v-if="!q.answered" class="btn btn-ghost btn-sm" type="button" :disabled="savingQuestion" @click="editQuestion(q)">编辑</button>
                  <button class="btn btn-ghost btn-sm" type="button" :disabled="savingQuestion" @click="toggleQuestion(q.id, !q.enabled)">
                    {{ q.enabled ? '停用' : '启用' }}
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <form class="card" @submit.prevent="saveQuestion">
        <div class="card-head"><div class="card-title">{{ editingQuestionId === null ? '新增题目' : `编辑题目 #${editingQuestionId}` }}</div></div>
        <div class="form-grid">
          <div class="field span-2"><label for="question-stem">题干</label><input id="question-stem" ref="questionStemInput" v-model="qForm.stem" maxlength="200" required type="text" /></div>
          <div class="field"><label for="question-option-a">选项 A</label><input id="question-option-a" v-model="qForm.optionA" maxlength="100" required type="text" /></div>
          <div class="field">
            <label for="question-type-a">类型 A</label>
            <select id="question-type-a" v-model="qForm.typeA"><option v-for="h in CAREER_DATA.HOLLAND" :key="h.code" :value="h.code">{{ h.code }} {{ h.name }}</option></select>
          </div>
          <div class="field"><label for="question-option-b">选项 B</label><input id="question-option-b" v-model="qForm.optionB" maxlength="100" required type="text" /></div>
          <div class="field">
            <label for="question-type-b">类型 B</label>
            <select id="question-type-b" v-model="qForm.typeB"><option v-for="h in CAREER_DATA.HOLLAND" :key="h.code" :value="h.code">{{ h.code }} {{ h.name }}</option></select>
          </div>
        </div>
        <div class="row" style="margin-top: 14px">
          <button class="btn btn-primary" type="submit" :disabled="savingQuestion">{{ editingQuestionId === null ? '新增' : '保存修改' }}</button>
          <button v-if="editingQuestionId !== null" class="btn btn-ghost" type="button" :disabled="savingQuestion" @click="clearQuestionForm">取消</button>
        </div>
      </form>
    </template>

    <template v-else>
      <div class="card">
        <div class="card-head"><div class="card-title">方向库</div></div>
        <div v-if="!dData?.data" class="empty">{{ dData?.message || '正在加载方向库…' }}</div>
        <div v-else-if="!dData.data.directions.length" class="empty">暂无方向</div>
        <table v-else>
          <thead><tr><th>名称</th><th>类别</th><th>标签</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="d in dData.data.directions" :key="d.id">
              <td>{{ d.name }}</td>
              <td>{{ d.category }}</td>
              <td>{{ d.tags.join(',') }}</td>
              <td>{{ d.status === 1 ? '上架' : '下架' }}</td>
              <td>
                <div class="row">
                  <button class="btn btn-ghost btn-sm" type="button" :disabled="savingDirection" @click="editDirection(d)">编辑</button>
                  <button class="btn btn-ghost btn-sm" type="button" :disabled="savingDirection" @click="setStatus(d.id, d.status !== 1)">
                    {{ d.status === 1 ? '下架' : '上架' }}
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <form class="card" @submit.prevent="saveDirection">
        <div class="card-head"><div class="card-title">{{ editingDirectionId === null ? '新增方向' : '编辑方向' }}</div></div>
        <div class="form-grid">
          <div class="field"><label for="direction-name">名称</label><input id="direction-name" ref="directionNameInput" v-model="dForm.name" maxlength="20" required type="text" /></div>
          <div class="field">
            <label for="direction-category">类别</label>
            <select id="direction-category" v-model="dForm.category">
              <option v-for="c in CAREER_DATA.DIRECTION_CATEGORIES" :key="c" :value="c">{{ c }}</option>
            </select>
          </div>
          <div class="field"><label for="direction-tags">标签（如 I,C）</label><input id="direction-tags" v-model="dForm.tagsText" required type="text" /></div>
          <div class="field span-2"><label for="direction-summary">简介（最多 200 字）</label><textarea id="direction-summary" v-model="dForm.summary" maxlength="200" required rows="3" /></div>
          <div class="field"><label for="direction-action-1">在校可做的事 1</label><input id="direction-action-1" v-model="dForm.action1" required type="text" /></div>
          <div class="field"><label for="direction-action-2">在校可做的事 2</label><input id="direction-action-2" v-model="dForm.action2" required type="text" /></div>
        </div>
        <div class="row" style="margin-top: 14px">
          <button class="btn btn-primary" type="submit" :disabled="savingDirection">{{ editingDirectionId === null ? '新增' : '保存修改' }}</button>
          <button v-if="editingDirectionId !== null" class="btn btn-ghost" type="button" :disabled="savingDirection" @click="clearDirectionForm">取消</button>
        </div>
      </form>
    </template>
  </div>
</template>
