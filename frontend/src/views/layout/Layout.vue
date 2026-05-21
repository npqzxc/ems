<template>
  <el-container class="app-wrapper">
    <el-aside width="200px" class="sidebar-container">
      <div class="logo">管理系统</div>
      <el-menu
        :default-active="$route.path"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router>
        <el-menu-item v-for="route in filteredRoutes" :key="route.path" :index="'/' + route.path">
          <i :class="route.meta.icon"></i>
          <span slot="title">{{ route.meta.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container class="main-container">
      <el-header class="header">
        <div class="right-menu">
          <el-dropdown trigger="click">
            <span class="el-dropdown-link">
              {{ $store.state.roleName }} <i class="el-icon-caret-bottom"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  computed: {
    filteredRoutes() {
      // Find children of main layout
      const layoutRoute = this.$router.options.routes.find(r => r.path === '/');
      const children = layoutRoute ? layoutRoute.children : [];
      if (this.$store.state.roleName === '管理员') {
        return children.filter(route => route.name !== 'Profile');
      }
      return children.filter(route => route.name === 'Profile');
    }
  },
  methods: {
    logout() {
      this.$store.dispatch('logout');
      this.$router.push('/login');
    }
  }
};
</script>

<style scoped>
.app-wrapper { height: 100vh; }
.sidebar-container { background-color: #304156; transition: width 0.28s; }
.logo { height: 50px; line-height: 50px; text-align: center; color: #fff; font-size: 18px; font-weight: bold; background: #2b2f3a; }
.main-container { min-height: 100%; transition: margin-left .28s; }
.header { height: 50px; background: #fff; box-shadow: 0 1px 4px rgba(0,21,41,.08); display: flex; align-items: center; justify-content: flex-end; padding: 0 20px;}
.el-dropdown-link { cursor: pointer; color: #666; }
.main-content { padding: 20px; }
</style>
