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
const legacyPhase = /(?:^|[\r\n，：；。！？])\s*(大[一二三四五](?:[上下]学期|[寒暑]假)|本学期|下学期|[寒暑]假)\s*[：，、]?\s*/g

export function buildPlanRoadmap(body: string): PlanRoadmap {
  const lines = body.split(/\r?\n/)
    .map(line => line.trim().replace(/^(?:•\s+|\d+(?:\.\s+|[、）)]\s*))/, ''))
    .filter(Boolean)
  const rows = lines.map(line => line.split(/[｜|]/).map(cell => cell.trim()))
  if (rows.length && rows.every(row => row.length === 3 && row.every(Boolean))) {
    return {
      steps: rows.map(([phase, task, outcome]) => ({ phase, task, outcome })),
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
