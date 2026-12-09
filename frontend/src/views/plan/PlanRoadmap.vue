<script setup lang="ts">
import type { RoadmapStep } from './planRoadmap'

defineProps<{ steps: RoadmapStep[]; heading: string }>()
</script>

<template>
  <section class="roadmap" aria-labelledby="roadmap-title">
    <h2 id="roadmap-title"><span>{{ heading }}</span>路线图</h2>
    <ol class="roadmap-steps" role="list">
      <li
        v-for="(step, index) in steps"
        :key="index"
        class="roadmap-step"
        :class="{ 'with-phase': step.phase, 'with-outcome': step.outcome }"
      >
        <span class="roadmap-node" aria-hidden="true"></span>
        <span v-if="step.phase" class="roadmap-phase">{{ step.phase }}</span>
        <p class="roadmap-task">{{ step.task }}</p>
        <div v-if="step.outcome" class="roadmap-outcome">
          <span>阶段成果</span>
          <p>{{ step.outcome }}</p>
        </div>
      </li>
    </ol>
  </section>
</template>

<style scoped>
.roadmap {
  margin: 18px 0 24px;
  padding: 18px 20px 20px;
  border: 1px solid #d6e1ec;
  border-radius: var(--radius);
  background: #f1f5fa;
}

.roadmap h2 {
  margin-bottom: 12px;
  color: var(--primary);
  font-size: 17px;
  break-after: avoid;
}

.roadmap-steps {
  margin: 0;
  padding: 0;
  list-style: none;
}

.roadmap-step {
  position: relative;
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  align-items: start;
  gap: 6px 14px;
  margin-left: 9px;
  padding: 12px 14px;
  border: 1px solid #d6e1ec;
  border-radius: 9px;
  background: var(--white);
  line-height: 1.6;
  overflow-wrap: anywhere;
  break-inside: avoid;
}

.roadmap-step + .roadmap-step {
  margin-top: 8px;
}

.roadmap-node {
  position: absolute;
  top: 17px;
  left: -6px;
  z-index: 1;
  width: 10px;
  height: 10px;
  border: 2px solid var(--primary);
  border-radius: 50%;
  background: var(--white);
}

.with-phase:not(:last-child)::after {
  position: absolute;
  top: 22px;
  bottom: -31px;
  left: -1px;
  border-left: 1px solid #8ba7c3;
  content: '';
}

.roadmap-phase {
  color: var(--primary);
  font-weight: 700;
}

.roadmap-task {
  color: var(--ink);
}

.roadmap-outcome {
  padding-left: 10px;
  border-left: 2px solid var(--accent);
  color: var(--ink-2);
}

.roadmap-outcome > span {
  display: block;
  color: #805123;
  font-size: 12px;
  font-weight: 700;
}

@media screen and (min-width: 960px), screen and (min-width: 680px) and (max-width: 820px), print {
  .with-phase {
    grid-template-columns: minmax(7.5rem, 1fr) minmax(0, 5fr);
  }

  .with-outcome {
    grid-template-columns: minmax(7.5rem, 1fr) minmax(0, 3fr) minmax(0, 2fr);
  }
}

@media screen and (max-width: 480px) {
  .roadmap {
    padding: 14px 12px;
  }
}

@media print {
  .roadmap {
    padding: 0;
    border: 0;
    background: none;
  }

  .roadmap-step {
    border-color: #aeb9c4;
  }

  .with-phase::after {
    display: none;
  }
}
</style>
