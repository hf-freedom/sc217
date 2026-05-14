<template>
  <div class="reviews">
    <h2>审核管理</h2>
    <el-table :data="submissions" style="width: 100%" border>
      <el-table-column prop="taskId" label="任务ID" width="150" />
      <el-table-column prop="userId" label="用户ID" width="150" />
      <el-table-column prop="content" label="提交内容" />
      <el-table-column prop="proof" label="证明材料" />
      <el-table-column prop="submitTime" label="提交时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" type="success" @click="review(scope.row, true)">
            通过
          </el-button>
          <el-button size="small" type="danger" @click="review(scope.row, false)">
            驳回
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="reviewDialogVisible" title="审核意见" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="审核意见">
          <el-input v-model="reviewForm.comment" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReview">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const submissions = ref([])
const reviewDialogVisible = ref(false)
const reviewForm = ref({
  submissionId: '',
  approved: false,
  comment: '',
  reviewerId: 'admin'
})

const fetchPendingReviews = async () => {
  try {
    const res = await api.get('/tasks/reviews/pending')
    submissions.value = res.data.data
  } catch (error) {
    console.error('获取待审核列表失败:', error)
  }
}

const review = (submission, approved) => {
  reviewForm.value.submissionId = submission.id
  reviewForm.value.approved = approved
  reviewDialogVisible.value = true
}

const confirmReview = async () => {
  try {
    const res = await api.post(`/tasks/reviews/${reviewForm.value.submissionId}`, {
      approved: reviewForm.value.approved,
      comment: reviewForm.value.comment,
      reviewerId: reviewForm.value.reviewerId
    })
    if (res.data.code === 200) {
      ElMessage.success('审核成功')
      reviewDialogVisible.value = false
      reviewForm.value.comment = ''
      fetchPendingReviews()
    } else {
      ElMessage.error(res.data.message || '审核失败')
    }
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

onMounted(() => {
  fetchPendingReviews()
})
</script>

<style scoped>
.reviews {
  text-align: left;
}
h2 {
  margin-bottom: 20px;
}
</style>
