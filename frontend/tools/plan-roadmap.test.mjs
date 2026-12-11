import assert from 'node:assert/strict'
import { readFileSync } from 'node:fs'
import { test } from 'node:test'
import ts from 'typescript'

// Load the pure TypeScript parser on all Node versions the frontend supports.
const source = readFileSync(new URL('../src/views/plan/planRoadmap.ts', import.meta.url), 'utf8')
const { outputText } = ts.transpileModule(source, { compilerOptions: { module: ts.ModuleKind.ESNext } })
const { buildPlanRoadmap } = await import(`data:text/javascript;base64,${Buffer.from(outputText).toString('base64')}`)

const stages = [
  { phase: '大二下', task: '调查目标院校', outcome: '院校清单' },
  { phase: '暑假', task: '完成课程项目', outcome: '项目说明文档' },
  { phase: '大三上', task: '制定复习计划', outcome: '每周复习计划' },
  { phase: '大三下', task: '进行首次模考', outcome: '模考记录' },
]
const lines = stages.map(({ phase, task, outcome }) => `${phase}｜${task}｜${outcome}`)
const header = '阶段｜重点任务｜阶段成果'

test('识别三阶段和四阶段的完整安排', () => {
  assert.deepEqual(buildPlanRoadmap(lines.slice(0, 3).join('\n')), { steps: stages.slice(0, 3), keepOriginal: false })
  assert.deepEqual(buildPlanRoadmap(lines.join('\n')), { steps: stages, keepOriginal: false })
})

test('表头与 Markdown 分隔线不占阶段数', () => {
  assert.deepEqual(buildPlanRoadmap([header, ...lines].join('\n')), { steps: stages, keepOriginal: false })

  const table = ['| 时间阶段 | 主要任务 | 预期成果 |', '| :--- | --- | ---: |',
    ...lines.slice(0, 3).map(line => `| ${line.replaceAll('｜', ' | ')} |`)]
  assert.deepEqual(buildPlanRoadmap(table.join('\n')), { steps: stages.slice(0, 3), keepOriginal: false })
})

test('阶段数不足或超出时保留正文', () => {
  for (const rows of [[header], lines.slice(0, 1), [header, ...lines.slice(0, 2)],
    [...lines, '大四上｜确定报考范围｜报名清单']]) {
    assert.deepEqual(buildPlanRoadmap(rows.join('\n')), { steps: [], keepOriginal: true })
  }
})

test('缺少成果、混有额外段落或重复表头时保留正文', () => {
  for (const lastLine of ['大三下｜阶段复习｜', '每周保留一次复盘时间。', header]) {
    assert.deepEqual(buildPlanRoadmap([...lines.slice(0, 3), lastLine].join('\n')), {
      steps: [], keepOriginal: true,
    })
  }
})

test('旧方案仍提取学期和任务并保留其余正文', () => {
  const oldText = '大二下：调查目标院校。每周留出复盘时间；大三上：复习专业课。报名后确认准考证。'
  assert.deepEqual(buildPlanRoadmap(oldText), {
    steps: [{ phase: '大二下', task: '调查目标院校' }, { phase: '大三上', task: '复习专业课' }],
    keepOriginal: true,
  })
})

test('模拟方案仍按行动项展示', () => {
  assert.deepEqual(buildPlanRoadmap('1. 复习数据结构。\n2. 完成课程项目。'), {
    steps: [{ task: '复习数据结构。' }, { task: '完成课程项目。' }], keepOriginal: false,
  })
})
