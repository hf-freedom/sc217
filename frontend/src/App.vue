<template>
  <div id="app">
    <el-container style="height: 100vh; border: 1px solid #eee">
      <el-header style="text-align: right; font-size: 12px">
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          router
          style="line-height: 60px"
        >
          <el-menu-item index="/">任务列表</el-menu-item>
          <el-menu-item index="/publish">发布任务</el-menu-item>
          <el-menu-item index="/reviews">审核管理</el-menu-item>
          <el-menu-item index="/leaderboard">排行榜</el-menu-item>
          <el-menu-item index="/user">用户中心</el-menu-item>
        </el-menu>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
#app {
  font-family: 'Avenir', Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
}
.el-header {
  background-color: #b3c0d1;
  color: #333;
  line-height: 60px;
}
.el-main {
  background-color: #e9eef3;
  color: #333;
  text-align: center;
  padding: 20px;
}
</style>
