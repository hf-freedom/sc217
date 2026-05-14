<template>
  <div class="leaderboard">
    <h2>排行榜</h2>
    <el-table :data="users" style="width: 100%" border>
      <el-table-column type="index" label="排名" width="80" />
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="availablePoints" label="可用积分" width="120" />
      <el-table-column prop="frozenPoints" label="冻结积分" width="120" />
      <el-table-column prop="level" label="等级" width="120">
        <template #default="scope">
          <el-tag type="warning">{{ getLevelLabel(scope.row.level) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="creditScore" label="信用分" width="100" />
      <el-table-column prop="completedTasks" label="完成任务数" width="120" />
      <el-table-column prop="consecutiveDays" label="连续天数" width="120" />
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const users = ref([])

const getLevelLabel = (level) => {
  const labels = {
    BRONZE: '青铜',
    SILVER: '白银',
    GOLD: '黄金',
    PLATINUM: '铂金',
    DIAMOND: '钻石'
  }
  return labels[level] || level
}

const fetchLeaderboard = async () => {
  try {
    const res = await api.get('/users/leaderboard')
    users.value = res.data.data
  } catch (error) {
    console.error('获取排行榜失败:', error)
  }
}

onMounted(() => {
  fetchLeaderboard()
})
</script>

<style scoped>
.leaderboard {
  text-align: left;
}
h2 {
  margin-bottom: 20px;
}
</style>
