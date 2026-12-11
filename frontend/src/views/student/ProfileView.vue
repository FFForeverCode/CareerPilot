<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { profileApi } from '@/api'
import type { ProfileForm } from '@/api/types'
import { CAREER_DATA } from '@/mock/seed.js'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const userId = auth.user!.id
const form = reactive<ProfileForm>({
  name: '',
  grade: '',
  major: '',
  preference: '',
  rankBand: '未填',
  gender: '',
  className: '',
  phone: '',
  email: '',
  city: '',
  intro: '',
})

const completeFlag = ref(0)
const missing = ref<string[]>([])
const phoneMasked = ref('')
const clearPhone = ref(false)
const loaded = ref(false)
const loadError = ref('')
const saving = ref(false)

function updateSummary(profile: Partial<ProfileForm> & { completeFlag: number }, missingFields?: string[]) {
  completeFlag.value = profile.completeFlag
  missing.value = missingFields ?? [
    !profile.name && '姓名',
    !profile.grade && '年级',
    !profile.major && '专业',
    !profile.preference && '去向偏好',
  ].filter((field): field is string => !!field)
}

async function load() {
  loadError.value = ''
  const result = await profileApi.getProfile(userId)
  if (!result.success || !result.data) {
    loadError.value = result.message || '加载档案失败。'
    return
  }
  const { profile } = result.data
  Object.assign(form, {
    name: profile.name ?? '',
    grade: profile.grade ?? '',
    major: profile.major ?? '',
    preference: profile.preference ?? '',
    rankBand: profile.rankBand || '未填',
    gender: profile.gender ?? '',
    className: profile.className ?? '',
    phone: '',
    email: profile.email ?? '',
    city: profile.city ?? '',
    intro: profile.intro ?? '',
  })
  updateSummary(profile, result.data.missing)
  phoneMasked.value = result.data.phoneMasked || ''
  loaded.value = true
}

async function save() {
  if (saving.value) return
  saving.value = true
  const { phone, ...fields } = form
  const changedPhone = clearPhone.value ? '' : phone.trim() || undefined
  const result = await profileApi.saveProfile(userId, { ...fields, ...(changedPhone !== undefined && { phone: changedPhone }) })
  saving.value = false
  if (!result.success || !result.data) {
    ElMessage.error(result.message)
    return
  }
  updateSummary(result.data.profile, result.data.missing)
  phoneMasked.value = result.data.phoneMasked ?? (changedPhone === undefined ? phoneMasked.value : profileApi.maskPhone(changedPhone))
  form.phone = ''
  clearPhone.value = false
  await auth.restoreSession(true)
  ElMessage.success(result.data.message || result.message)
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-head">
      <div>
        <h1 class="page-title">学业档案</h1>
        <p class="page-desc">请完善姓名、年级、专业与去向偏好；信息齐全后方可生成规划方案。</p>
      </div>
    </div>

    <div v-if="!loaded" class="card"><div class="empty">{{ loadError || '正在加载档案…' }}</div></div>

    <template v-else>
      <div class="complete-banner" :class="completeFlag === 1 ? 'ok' : 'todo'">
        <div class="cb-main">
          <template v-if="completeFlag === 1">档案已完成，生成方案时不再提示缺档案。</template>
          <template v-else>
            档案未完成。
            <span v-if="missing.length">还缺：{{ missing.join('、') }}。</span>
            <span v-else>请填写姓名、年级、专业、去向偏好。</span>
          </template>
        </div>
      </div>

      <div class="card">
        <div class="form-grid">
          <div class="field"><label for="profile-name">姓名<span class="req">*</span></label><input id="profile-name" v-model="form.name" type="text" placeholder="姓名" /></div>
          <div class="field"><label for="profile-grade">年级<span class="req">*</span></label><input id="profile-grade" v-model="form.grade" type="text" placeholder="年级" /></div>
          <div class="field"><label>专业<span class="req">*</span></label><input v-model="form.major" type="text" /></div>
          <div class="field">
            <label>去向偏好<span class="req">*</span></label>
            <select v-model="form.preference">
              <option value="">请选择</option>
              <option v-for="o in CAREER_DATA.PREFERENCE_OPTIONS" :key="o" :value="o">{{ o }}</option>
            </select>
          </div>
          <div class="field">
            <label>成绩档次</label>
            <select v-model="form.rankBand">
              <option v-for="o in CAREER_DATA.RANK_BAND_OPTIONS" :key="o" :value="o">{{ o }}</option>
            </select>
            <span class="hint">不收各科分数，不参与完成判断。</span>
          </div>
          <div class="field"><label>性别</label><input v-model="form.gender" type="text" /></div>
          <div class="field"><label>班级</label><input v-model="form.className" type="text" /></div>
          <div class="field">
            <label>手机号</label>
            <input v-model="form.phone" type="tel" maxlength="11" :disabled="clearPhone" :placeholder="phoneMasked ? '留空保留当前号码' : ''" />
            <label v-if="phoneMasked" class="row"><input v-model="clearPhone" type="checkbox" /> 保存时清除手机号</label>
            <span class="hint">展示时隐藏中间四位：{{ phoneMasked || '—' }}</span>
          </div>
          <div class="field"><label>邮箱</label><input v-model="form.email" type="text" /></div>
          <div class="field"><label>意向城市</label><input v-model="form.city" type="text" /></div>
          <div class="field span-2">
            <label>自我说明（最多 300 字）</label>
            <textarea v-model="form.intro" maxlength="301" rows="4" />
            <span class="hint">{{ form.intro.length }}/300</span>
          </div>
        </div>
        <div class="row" style="margin-top: 18px">
          <button class="btn btn-primary" type="button" :disabled="saving" @click="save">保存档案</button>
        </div>
      </div>
    </template>
  </div>
</template>
