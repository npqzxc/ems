<template>
  <div class="app-container">
    <el-card v-loading="loading" class="profile-card">
      <div slot="header" class="card-header">
        <span>个人基础信息</span>
      </div>

      <el-empty v-if="!loading && !profile" description="未查询到个人信息"></el-empty>

      <el-descriptions v-else-if="profile" :column="2" border>
        <el-descriptions-item label="姓名">{{ profile.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ formatGender(profile.gender) }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ profile.age || '-' }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ getDeptName(profile.deptId) }}</el-descriptions-item>
        <el-descriptions-item label="岗位">{{ profile.position || '-' }}</el-descriptions-item>
        <el-descriptions-item label="入职时间">{{ profile.joinDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="联系方式" :span="2">{{ profile.phone || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  data() {
    return {
      loading: false,
      profile: null,
      deptOptions: []
    }
  },
  created() {
    this.getProfile()
  },
  methods: {
    async getProfile() {
      this.loading = true
      try {
        const profileRes = await request.get('/employee/me')
        this.profile = profileRes.data
        try {
          const deptRes = await request.get('/dept/list')
          this.deptOptions = deptRes.data || []
        } catch (e) {
          this.deptOptions = []
        }
      } catch (e) {
        this.profile = null
      } finally {
        this.loading = false
      }
    },
    formatGender(gender) {
      if (gender === 1) {
        return '男'
      }
      if (gender === 2) {
        return '女'
      }
      return '-'
    },
    getDeptName(deptId) {
      if (!deptId) {
        return '-'
      }
      const dept = this.deptOptions.find(item => item.id === deptId)
      return dept ? dept.name : `部门ID: ${deptId}`
    }
  }
}
</script>

<style scoped>
.app-container { padding: 20px; }

.profile-card {
  max-width: 980px;
  margin: 0 auto;
  border-radius: 8px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}
</style>
