<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getHealth, type HealthVO } from '@/api/health'

const loading = ref(false)
const health = ref<HealthVO | null>(null)
const errorMsg = ref<string>('')

const checkHealth = async () => {
  loading.value = true
  errorMsg.value = ''
  try {
    health.value = await getHealth()
  } catch (e: any) {
    errorMsg.value = e?.message || '调用失败'
  } finally {
    loading.value = false
  }
}

onMounted(checkHealth)
</script>

<template>
  <div class="home">
    <el-card>
      <template #header>
        <span>AI 短剧创作教学平台 · 切片 1 验收页</span>
      </template>

      <div v-loading="loading">
        <el-result
          v-if="health"
          icon="success"
          title="数据库连接正常"
          :sub-title="`数据库时间:${health.dbTime}(记录 #${health.recordId})`"
        />

        <el-result
          v-else-if="errorMsg"
          icon="error"
          title="连接失败"
          :sub-title="errorMsg"
        />
      </div>

      <el-button type="primary" @click="checkHealth">重新检查</el-button>
    </el-card>
  </div>
</template>

<style scoped>
.home {
  max-width: 720px;
  margin: 80px auto;
  padding: 0 16px;
}
</style>
