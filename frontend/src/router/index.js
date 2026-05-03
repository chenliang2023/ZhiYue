import { createRouter, createWebHistory } from 'vue-router'

// 导入首页组件
import SimpleHomePage from '../views/SimpleHomePage.vue'
// 导入分类页面组件
import SimpleCategoryPage from '../views/SimpleCategoryPage.vue'
// 导入书架组件
import MyBookshelfPage from '../views/MyBookshelf.vue'
// 导入阅读页组件
import ReaderPage from '../views/ReaderPage.vue'
// 导入登录页组件
import LoginPage from '../views/LoginPage.vue'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: SimpleHomePage
  },
  {
    path: '/categories',
    name: 'Category',
    component: SimpleCategoryPage
  },
  {
    path: '/myBookshelf',
    name: 'MyBookshelf',
    component: MyBookshelfPage
  },
  {
    path: '/reader/:bookId',
    name: 'Reader',
    component: ReaderPage
  },
  {
    path: '/login',
    name: 'Login',
    component: LoginPage
  },

  // 新增搜索页路由
  {
    path: '/search',
    name: 'Search',
    component: () => import('../views/Search.vue')
  },

  // 未来可以添加更多路由
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

export default router