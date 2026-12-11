export interface RoadmapStep {
  phase?: string
  task: string
  outcome?: string
}

export interface PlanRoadmap {
  steps: RoadmapStep[]
  keepOriginal: boolean
}

// Older plans may mention school terms inside prose instead of using separate rows.
const legacyPhase = /(?:^|[\r\n，：:；。！？])\s*(大[一二三四五](?:[上下](?:学期|(?=\s*[：:，、]))|[寒暑]假)|本学期|下学期|[寒暑]假)\s*[：:，、]?\s*/g

function isTableHeader(row: string[]): boolean {
  return row.length === 3
    && /^(?:阶段(?:名称)?|时间阶段|时间|学期|phase|stage)$/i.test(row[0])
    && /^(?:重点任务|主要任务|任务|key task|task)$/i.test(row[1])
    && /^(?:阶段成果|预期成果|预期产出|成果|outcome)$/i.test(row[2])
}

function isTableDivider(row?: string[]): boolean {
  return row?.length === 3 && row.every(cell => /^:?-{3,}:?$/.test(cell))
}

export function buildPlanRoadmap(body: string): PlanRoadmap {
  const lines = body.split(/\r?\n/)
    .map(line => line.trim().replace(/^(?:•\s+|\d+(?:\.\s+|[、）)]\s*))/, ''))
    .filter(Boolean)
  if (lines.some(line => /[｜|]/.test(line))) {
    const rows = lines.map(line => line.replace(/^[｜|]|[｜|]$/g, '')
      .split(/[｜|]/).map(cell => cell.trim()))
    const stages = isTableHeader(rows[0]) ? rows.slice(isTableDivider(rows[1]) ? 2 : 1) : rows
    const validStages = stages.every(row => row.length === 3 && row.every(Boolean)
      && !isTableHeader(row) && !isTableDivider(row))
    if (stages.length < 3 || stages.length > 4 || !validStages) {
      return { steps: [], keepOriginal: true }
    }
    return {
      steps: stages.map(([phase, task, outcome]) => ({ phase, task, outcome })),
      keepOriginal: false,
    }
  }

  const markers = Array.from(body.matchAll(legacyPhase))
  const datedSteps = markers.map((marker, index) => {
    const start = marker.index + marker[0].length
    const task = body.slice(start, markers[index + 1]?.index).split(/[\r\n；。！？]/, 1)[0].trim()
    return { phase: marker[1], task }
  }).filter(step => step.task)
  if (datedSteps.length >= 2) {
    return { steps: datedSteps.slice(0, 4), keepOriginal: true }
  }

  const tasks = lines.flatMap(line => line.split(/(?<=[；。！？])/))
    .map(task => task.trim())
    .filter(Boolean)
  return {
    steps: tasks.slice(0, 4).map(task => ({ task })),
    keepOriginal: tasks.length > 4,
  }
}
