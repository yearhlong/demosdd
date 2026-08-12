import { createRouter, createWebHistory } from 'vue-router';
import BlacklistListPage from '../pages/gov-enterprise-blacklist/BlacklistListPage.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/gov-enterprise-blacklist',
    },
    {
      path: '/gov-enterprise-blacklist',
      name: 'gov-enterprise-blacklist',
      component: BlacklistListPage,
    },
  ],
});

export default router;
