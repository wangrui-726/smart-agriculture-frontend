<template>
  <svg class="video-scene" viewBox="0 0 160 90" preserveAspectRatio="xMidYMid slice">
    <defs>
      <linearGradient :id="skyId" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#9fc9e8" />
        <stop offset="55%" stop-color="#dbeef7" />
        <stop offset="100%" stop-color="#eef6ea" />
      </linearGradient>
    </defs>

    <rect x="0" y="0" width="160" height="90" :fill="`url(#${skyId})`" />
    <circle cx="128" cy="20" r="9" fill="#ffe8a3" opacity="0.85" />
    <rect x="0" y="60" width="160" height="30" fill="#7d9c68" />
    <rect x="0" y="60" width="160" height="4" fill="#a8c48f" />

    <g v-if="scene === 'greenhouse'">
      <path
        d="M22 60 L22 34 Q80 12 138 34 L138 60 Z"
        fill="#eef5f8"
        fill-opacity="0.72"
        stroke="#ffffff"
        stroke-width="1.4"
      />
      <path d="M22 44 Q80 24 138 44" fill="none" stroke="#cfe3ef" stroke-width="0.9" />
      <line x1="44" y1="30" x2="44" y2="60" stroke="#ffffff" stroke-width="1.1" />
      <line x1="80" y1="24" x2="80" y2="60" stroke="#ffffff" stroke-width="1.1" />
      <line x1="116" y1="30" x2="116" y2="60" stroke="#ffffff" stroke-width="1.1" />
      <rect x="28" y="46" width="104" height="4" rx="1.5" fill="#3f7d4e" />
      <rect x="28" y="52" width="104" height="4" rx="1.5" fill="#4f925d" />
      <rect x="28" y="58" width="104" height="3" rx="1.5" fill="#357042" />
    </g>

    <g v-else-if="scene === 'seedling'">
      <rect x="18" y="48" width="124" height="12" rx="2" fill="#d6ddcf" />
      <rect x="24" y="40" width="34" height="8" rx="1.5" fill="#8b5a3c" />
      <rect x="63" y="40" width="34" height="8" rx="1.5" fill="#8b5a3c" />
      <rect x="102" y="40" width="34" height="8" rx="1.5" fill="#8b5a3c" />
      <path
        v-for="index in 9"
        :key="index"
        d="M0 0 q3 -5 6 0"
        :transform="`translate(${24 + (index - 1) * 13}, 37)`"
        fill="none"
        stroke="#4f925d"
        stroke-width="1.4"
      />
      <rect x="24" y="52" width="112" height="2" fill="#b7c3aa" />
      <rect x="14" y="22" width="132" height="10" rx="2" fill="#e8f1f4" opacity="0.65" />
    </g>

    <g v-else-if="scene === 'field'">
      <rect x="0" y="64" width="160" height="26" fill="#6f8f5f" />
      <path
        v-for="index in 7"
        :key="index"
        d="M4 68 L156 68"
        :transform="`translate(0, ${index * 3.4})`"
        stroke="#89ad74"
        stroke-width="1.2"
        stroke-dasharray="3 2"
      />
      <rect x="28" y="34" width="3" height="30" fill="#9a7a4c" />
      <rect x="127" y="34" width="3" height="30" fill="#9a7a4c" />
      <path d="M25 34 L31 34 L34 38 L22 38 Z" fill="#b0905c" />
      <path d="M124 34 L130 34 L133 38 L121 38 Z" fill="#b0905c" />
    </g>

    <g v-else-if="scene === 'storage'">
      <rect x="10" y="50" width="140" height="10" fill="#8b949e" />
      <rect x="10" y="30" width="140" height="10" fill="#a3adb8" />
      <rect x="18" y="54" width="18" height="10" fill="#c48b5a" />
      <rect x="42" y="54" width="18" height="10" fill="#b77849" />
      <rect x="66" y="54" width="18" height="10" fill="#c48b5a" />
      <rect x="18" y="34" width="18" height="10" fill="#d7a471" />
      <rect x="42" y="34" width="18" height="10" fill="#c48b5a" />
      <rect x="98" y="40" width="40" height="20" rx="2" fill="#9aa7b2" stroke="#ffffff" stroke-width="0.7" />
      <line x1="98" y1="50" x2="138" y2="50" stroke="#ffffff" stroke-width="0.7" />
    </g>

    <g v-else>
      <rect x="26" y="34" width="14" height="26" fill="#b9c4cd" />
      <rect x="120" y="34" width="14" height="26" fill="#b9c4cd" />
      <rect x="26" y="30" width="14" height="4" fill="#8d9aa5" />
      <rect x="120" y="30" width="14" height="4" fill="#8d9aa5" />
      <rect x="40" y="44" width="80" height="4" rx="1" fill="#f1f5f9" />
      <rect x="54" y="48" width="52" height="3" rx="1" fill="#dfe8f2" />
      <path d="M66 60 L94 60 L101 90 L59 90 Z" fill="#59646e" opacity="0.75" />
    </g>

    <rect v-if="!online" x="0" y="0" width="160" height="90" fill="#1c2733" opacity="0.62" />
  </svg>
</template>

<script setup>
import { useId } from 'vue'

defineProps({
  scene: { type: String, default: 'greenhouse' },
  online: { type: Boolean, default: true }
})

const skyId = useId()
</script>

<style scoped>
.video-scene {
  display: block;
  width: 100%;
  height: 100%;
}
</style>
