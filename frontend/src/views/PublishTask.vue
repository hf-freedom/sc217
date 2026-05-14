<template>
  <div class="publish-task">
    <h2>发布任务</h2>
    <el-form :model="taskForm" label-width="100px" style="max-width: 600px; margin: 0 auto">
      <el-form-item label="任务标题">
        <el-input v-model="taskForm.title" />
      </el-form-item>
      <el-form-item label="任务描述">
        <el-input v-model="taskForm.description" type="textarea" :rows="4" />
      </el-form-item>
      <el-form-item label="任务类型">
        <el-select v-model="taskForm.type" style="width: 100%">
          <el-option label="普通任务" value="NORMAL" />
          <el-option label="限时任务" value="TIME_LIMITED" />
          <el-option label="连续任务" value="CONTINUOUS" />
          <el-option label="团队任务" value="TEAM" />
        </el-select>
      </el-form-item>
      <el-form-item label="积分奖励">
        <el-input-number v-model="taskForm.points" :min="1" :max="1000" />
      </el-form-item>
      <el-form-item label="截止时间" v-if="taskForm.type === 'TIME_LIMITED'">
        <el-date-picker
          v-model="taskForm.deadline"
          type="datetime"
          placeholder="选择截止时间"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="团队人数" v-if="taskForm.type === 'TEAM'">
        <el-input-number v-model="taskForm.maxTeamSize" :min="2" :max="10" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="publishTask">发布任务</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'

const router = useRouter()

const taskForm = ref({
  title: '',
  description: '',
  type: 'NORMAL',
  points: 10,
  deadline: null,
  maxTeamSize: 2,
  publisherId: 'admin'
})

const publishTask = async () => {
  try {
    const res = await api.post('/tasks/publish', taskForm.value)
    if (res.data.code === 200) {
      ElMessage.success('任务发布成功')
      router.push('/')
    } else {
      ElMessage.error(res.data.message || '发布失败')
    }
  } catch (error) {
    ElMessage.error('发布失败')
  }
}
</script>

<style scoped>
.publish-task {
  text-align: left;
}
h2 {
  margin-bottom: 20px;
  text-align: center;
}
</style>
