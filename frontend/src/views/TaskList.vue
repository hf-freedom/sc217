<template>
  <div class="task-list">
    <h2>任务列表</h2>
    <el-table :data="tasks" style="width: 100%" border>
      <el-table-column prop="title" label="任务标题" width="180" />
      <el-table-column prop="description" label="任务描述" />
      <el-table-column prop="type" label="任务类型" width="120">
        <template #default="scope">
          <el-tag>{{ getTaskTypeLabel(scope.row.type) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" width="80" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusTagType(scope.row.status)">{{ getStatusLabel(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <el-button size="small" @click="takeTask(scope.row.id)" v-if="canTakeTask(scope.row)">
            领取任务
          </el-button>
          <el-button size="small" @click="submitTask(scope.row)" v-if="canSubmitTask(scope.row)">
            {{ hasRejectedSubmission(scope.row.id) ? '重新提交' : '提交任务' }}
          </el-button>
          <el-tag type="warning" v-if="isTaskInProgress(scope.row)" size="small">进行中</el-tag>
          <el-tag type="info" v-if="isTaskPendingReview(scope.row)" size="small">待审核</el-tag>
          <el-tag type="success" v-if="scope.row.status === 'COMPLETED'" size="small">已完成</el-tag>
          <el-tag type="danger" v-if="scope.row.status === 'EXPIRED'" size="small">已过期</el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="submitDialogVisible" :title="isResubmit ? '重新提交任务' : '提交任务'" width="600px">
      <div v-if="rejectedSubmission">
        <el-alert
          :title="'上次提交被驳回，原因：' + (rejectedSubmission.reviewComment || '无')"
          type="error"
          :closable="false"
          style="margin-bottom: 20px"
        />
        <el-descriptions :column="1" border style="margin-bottom: 20px">
          <el-descriptions-item label="上次提交内容">{{ rejectedSubmission.content }}</el-descriptions-item>
          <el-descriptions-item label="上次证明材料">{{ rejectedSubmission.proof }}</el-descriptions-item>
        </el-descriptions>
      </div>
      <el-form :model="submitForm" label-width="80px">
        <el-form-item label="提交内容">
          <el-input v-model="submitForm.content" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="证明材料">
          <el-input v-model="submitForm.proof" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmSubmit">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const tasks = ref([])
const submitDialogVisible = ref(false)
const submitForm = ref({
  taskId: '',
  content: '',
  proof: ''
})
const userSubmissions = ref([])
const rejectedSubmission = ref(null)
const isResubmit = ref(false)

const getCurrentUserId = () => {
  return localStorage.getItem('userId') || 'default-user'
}

const getTaskTypeLabel = (type) => {
  const labels = {
    NORMAL: '普通任务',
    TIME_LIMITED: '限时任务',
    CONTINUOUS: '连续任务',
    TEAM: '团队任务'
  }
  return labels[type] || type
}

const getStatusLabel = (status) => {
  const labels = {
    PUBLISHED: '已发布',
    IN_PROGRESS: '进行中',
    PENDING_REVIEW: '待审核',
    COMPLETED: '已完成',
    EXPIRED: '已过期'
  }
  return labels[status] || status
}

const getStatusTagType = (status) => {
  const types = {
    PUBLISHED: 'success',
    IN_PROGRESS: 'warning',
    PENDING_REVIEW: 'info',
    COMPLETED: 'success',
    EXPIRED: 'danger'
  }
  return types[status] || ''
}

const hasUserTakenTask = (task) => {
  const userId = getCurrentUserId()
  return task.participantIds && task.participantIds.includes(userId)
}

const canTakeTask = (task) => {
  if (task.status !== 'PUBLISHED') return false
  if (hasUserTakenTask(task)) return false
  return true
}

const canSubmitTask = (task) => {
  if (task.status !== 'IN_PROGRESS') return false
  if (!hasUserTakenTask(task)) return false
  return true
}

const isTaskInProgress = (task) => {
  return task.status === 'IN_PROGRESS' && hasUserTakenTask(task)
}

const isTaskPendingReview = (task) => {
  return task.status === 'PENDING_REVIEW' && hasUserTakenTask(task)
}

const hasRejectedSubmission = (taskId) => {
  return userSubmissions.value.some(s => s.taskId === taskId && s.reviewStatus === 'REJECTED')
}

const fetchUserSubmissions = async () => {
  try {
    const userId = getCurrentUserId()
    const res = await api.get(`/tasks/submissions/${userId}`)
    userSubmissions.value = res.data.data
  } catch (error) {
    console.error('获取提交记录失败:', error)
  }
}

const fetchTasks = async () => {
  try {
    const res = await api.get('/tasks')
    tasks.value = res.data.data
  } catch (error) {
    console.error('获取任务失败:', error)
  }
}

const takeTask = async (taskId) => {
  try {
    const userId = getCurrentUserId()
    const res = await api.post(`/tasks/${taskId}/take`, { userId })
    if (res.data.code === 200) {
      ElMessage.success('领取任务成功')
      fetchTasks()
    } else {
      ElMessage.error(res.data.message || '领取任务失败')
    }
  } catch (error) {
    ElMessage.error('领取任务失败')
  }
}

const submitTask = (task) => {
  submitForm.value.taskId = task.id
  isResubmit.value = hasRejectedSubmission(task.id)
  if (isResubmit.value) {
    rejectedSubmission.value = userSubmissions.value.find(
      s => s.taskId === task.id && s.reviewStatus === 'REJECTED'
    )
    submitForm.value.content = rejectedSubmission.value.content
    submitForm.value.proof = rejectedSubmission.value.proof
  } else {
    rejectedSubmission.value = null
    submitForm.value.content = ''
    submitForm.value.proof = ''
  }
  submitDialogVisible.value = true
}

const confirmSubmit = async () => {
  try {
    const userId = getCurrentUserId()
    const res = await api.post(`/tasks/${submitForm.value.taskId}/submit`, {
      userId,
      content: submitForm.value.content,
      proof: submitForm.value.proof
    })
    if (res.data.code === 200) {
      ElMessage.success(isResubmit.value ? '重新提交成功' : '提交成功')
      submitDialogVisible.value = false
      submitForm.value.content = ''
      submitForm.value.proof = ''
      fetchTasks()
      fetchUserSubmissions()
    } else {
      ElMessage.error(res.data.message || '提交失败')
    }
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

onMounted(() => {
  if (!localStorage.getItem('userId')) {
    localStorage.setItem('userId', 'default-user')
  }
  fetchTasks()
  fetchUserSubmissions()
})
</script>

<style scoped>
.task-list {
  text-align: left;
}
h2 {
  margin-bottom: 20px;
}
</style>
