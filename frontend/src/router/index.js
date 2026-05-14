import { createRouter, createWebHistory } from 'vue-router'
import TaskList from '../views/TaskList.vue'
import PublishTask from '../views/PublishTask.vue'
import Reviews from '../views/Reviews.vue'
import Leaderboard from '../views/Leaderboard.vue'
import UserCenter from '../views/UserCenter.vue'

const routes = [
  {
    path: '/',
    name: 'TaskList',
    component: TaskList
  },
  {
    path: '/publish',
    name: 'PublishTask',
    component: PublishTask
  },
  {
    path: '/reviews',
    name: 'Reviews',
    component: Reviews
  },
  {
    path: '/leaderboard',
    name: 'Leaderboard',
    component: Leaderboard
  },
  {
    path: '/user',
    name: 'UserCenter',
    component: UserCenter
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
