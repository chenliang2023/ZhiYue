<template>
  <div class="loading-spinner-overlay">
    <div class="spinner">
      <div v-for="i in 12" :key="i" class="bar" :style="{ transform: `rotate(${(i - 1) * 30}deg) translate(0, -150%)` }"></div>
    </div>
  </div>
</template>

<style scoped>
.loading-spinner-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: var(--bg-card, rgba(255, 255, 255, 0.9));
  z-index: 2000;
}

.spinner {
  position: relative;
  width: 40px;
  height: 40px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.bar {
  position: absolute;
  width: 2px;
  height: 6px;
  background: #ccc;
  border-radius: 2px;
  animation: fade 1s linear infinite;
}

.bar:nth-child(1) { animation-delay: -1.0s; }
.bar:nth-child(2) { animation-delay: -0.9166s; }
.bar:nth-child(3) { animation-delay: -0.8333s; }
.bar:nth-child(4) { animation-delay: -0.75s; }
.bar:nth-child(5) { animation-delay: -0.6666s; }
.bar:nth-child(6) { animation-delay: -0.5833s; }
.bar:nth-child(7) { animation-delay: -0.5s; }
.bar:nth-child(8) { animation-delay: -0.4166s; }
.bar:nth-child(9) { animation-delay: -0.3333s; }
.bar:nth-child(10) { animation-delay: -0.25s; }
.bar:nth-child(11) { animation-delay: -0.1666s; }
.bar:nth-child(12) { animation-delay: -0.0833s; }

@keyframes fade {
  0% { background: #333; }
  100% { background: #ccc; }
}
</style>
