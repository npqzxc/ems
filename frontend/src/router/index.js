import Vue from 'vue';
import VueRouter from 'vue-router';

Vue.use(VueRouter);

export const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('@/views/login/index.vue'),
        hidden: true
    },
    {
        path: '/',
        component: () => import('@/views/layout/Layout.vue'),
        children: [
            {
                path: 'employee',
                name: 'Employee',
                component: () => import('@/views/employee/index.vue'),
                meta: { title: '人员管理', icon: 'el-icon-user' }
            },
            {
                path: 'dept',
                name: 'Dept',
                component: () => import('@/views/dept/index.vue'),
                meta: { title: '部门管理', icon: 'el-icon-office-building' }
            },
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('@/views/profile/index.vue'),
                meta: { title: '个人信息', icon: 'el-icon-user-solid' }
            }
        ]
    }
];

const router = new VueRouter({
    mode: 'history',
    scrollBehavior: () => ({ y: 0 }),
    routes
});

// 路由守卫
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token');
    const roleName = localStorage.getItem('roleName');
    if (token) {
        if (to.path === '/login') {
            next({ path: '/' });
        } else if (to.path === '/employee' && roleName !== '管理员') {
            next({ path: '/profile' });
        } else if (to.path === '/dept' && roleName !== '管理员') {
            next({ path: '/profile' });
        } else if (to.path === '/profile' && roleName === '管理员') {
            next({ path: '/employee' });
        } else if (to.path === '/') {
            if (roleName === '管理员') {
                next({ path: '/employee' });
            } else {
                next({ path: '/profile' });
            }
        } else {
            next();
        }
    } else {
        if (to.path === '/login') {
            next();
        } else {
            next(`/login?redirect=${to.fullPath}`);
        }
    }
});

export default router;
