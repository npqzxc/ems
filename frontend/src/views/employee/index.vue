<template>
  <div class="app-container">
    <!-- 搜索栏 -->
    <el-form :inline="true" :model="listQuery" class="filter-container">
      <el-form-item>
        <el-input v-model="listQuery.name" placeholder="姓名" clearable style="width: 150px;" class="filter-item" @keyup.enter.native="handleFilter" />
      </el-form-item>
      <el-form-item>
        <el-input v-model="listQuery.position" placeholder="岗位" clearable style="width: 150px;" class="filter-item" @keyup.enter.native="handleFilter" />
      </el-form-item>
      <el-form-item>
        <el-select v-model="listQuery.deptId" placeholder="部门" clearable style="width: 150px;" class="filter-item">
          <el-option v-for="item in deptOptions" :key="item.id" :label="item.name" :value="item.id"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="listQuery.gender" placeholder="性别" clearable style="width: 100px;" class="filter-item">
          <el-option label="男" :value="1" />
          <el-option label="女" :value="2" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="入职起始"
          end-placeholder="入职结束"
          value-format="yyyy-MM-dd"
          class="filter-item"
          style="width: 250px;"
          @change="handleDateRangeChange"
        />
      </el-form-item>
      <el-form-item>
        <el-button class="filter-item" type="primary" icon="el-icon-search" @click="handleFilter">搜索</el-button>
        <el-button class="filter-item" type="success" icon="el-icon-edit" @click="handleCreate">新增</el-button>
        <el-button class="filter-item" type="info" icon="el-icon-upload2" @click="handleImportClick" style="margin-left: 10px;">导入</el-button>
        <el-button class="filter-item" type="danger" icon="el-icon-delete" @click="handleBatchDelete" :disabled="multipleSelection.length === 0">批量删除</el-button>
        <el-button class="filter-item" type="warning" icon="el-icon-download" @click="handleExport">导出</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table
      v-loading="listLoading"
      :data="list"
      border
      fit
      highlight-current-row
      style="width: 100%;"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" align="center"></el-table-column>
      <el-table-column label="ID" prop="id" align="center" width="80"></el-table-column>
      <el-table-column label="姓名" prop="name" align="center"></el-table-column>
      <el-table-column label="性别" align="center">
        <template slot-scope="{row}">
          <span>{{ row.gender === 1 ? '男' : '女' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="年龄" prop="age" align="center"></el-table-column>
      <el-table-column label="部门" align="center">
        <template slot-scope="{row}">
          <span>{{ getDeptName(row.deptId) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="岗位" prop="position" align="center"></el-table-column>
      <el-table-column label="入职时间" prop="joinDate" align="center"></el-table-column>
      <el-table-column label="联系方式" prop="phone" align="center"></el-table-column>
      <el-table-column label="操作" align="center" width="200" class-name="small-padding fixed-width">
        <template slot-scope="{row}">
          <el-button type="primary" size="mini" @click="handleUpdate(row)">编辑</el-button>
          <el-button size="mini" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-show="total>0"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      :current-page="listQuery.current"
      :page-sizes="[10, 20, 30, 50]"
      :page-size="listQuery.size"
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      style="margin-top: 20px;">
    </el-pagination>

    <!-- 对话框 -->
    <el-dialog :title="dialogStatus==='create'?'新增人员':'编辑人员'" :visible.sync="dialogFormVisible" width="500px">
      <el-form ref="dataForm" :rules="rules" :model="temp" label-position="right" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="temp.name" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="temp.gender" class="filter-item" placeholder="请选择">
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="temp.age" :min="18" :max="65"></el-input-number>
        </el-form-item>
        <el-form-item label="部门" prop="deptId">
          <el-select v-model="temp.deptId" class="filter-item" placeholder="请选择">
             <el-option v-for="item in deptOptions" :key="item.id" :label="item.name" :value="item.id"/>
          </el-select>
        </el-form-item>
        <el-form-item label="岗位" prop="position">
          <el-input v-model="temp.position" />
        </el-form-item>
        <el-form-item label="手机" prop="phone">
          <el-input v-model="temp.phone" />
        </el-form-item>
        <el-form-item label="入职时间" prop="joinDate">
          <el-date-picker v-model="temp.joinDate" type="date" placeholder="选择日期" value-format="yyyy-MM-dd" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取消</el-button>
        <el-button type="primary" @click="dialogStatus==='create'?createData():updateData()">确认</el-button>
      </div>
    </el-dialog>
    <!-- 导入弹窗 -->
    <el-dialog title="导入人员信息" :visible.sync="importDialogVisible" width="400px">
      <el-upload
        class="upload-demo"
        drag
        :action="importUrl"
        :headers="uploadHeaders"
        :on-success="handleImportSuccess"
        :on-error="handleImportError"
        :show-file-list="false"
        accept=".xlsx, .xls"
      >
        <i class="el-icon-upload"></i>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <div class="el-upload__tip" slot="tip" style="text-align: center; margin-top: 15px;">
          只能上传 Excel 文件，且请先
          <el-button type="text" @click="downloadTemplate" style="padding:0; font-size:14px;">下载导入模板</el-button>
        </div>
      </el-upload>
    </el-dialog>
  </div>
</template>

<script>
import request from '@/utils/request'
import axios from 'axios'

export default {
  data() {
    return {
      list: null,
      total: 0,
      listLoading: true,
      listQuery: { current: 1, size: 10, name: undefined, position: undefined, deptId: undefined, gender: undefined, startDate: undefined, endDate: undefined },
      dateRange: [],
      deptOptions: [],
      multipleSelection: [],
      temp: { id: undefined, name: '', gender: 1, age: 25, deptId: undefined, position: '', phone: '', joinDate: '' },
      dialogFormVisible: false,
      dialogStatus: '',
      importDialogVisible: false,
      importUrl: (import.meta.env.VITE_APP_BASE_API || '/api') + '/employee/import',
      uploadHeaders: {
        Authorization: 'Bearer ' + localStorage.getItem('token')
      },
      rules: {
        name: [{ required: true, message: '姓名必填', trigger: 'blur' }],
        deptId: [{ required: true, message: '部门必选', trigger: 'change' }],
        joinDate: [{ required: true, message: '入职时间必填', trigger: 'change' }]
      }
    }
  },
  created() {
    this.getDeptList()
    this.getList()
  },
  methods: {
    getDeptList() {
      request.get('/dept/list').then(res => {
        this.deptOptions = res.data;
      })
    },
    getDeptName(deptId) {
      const dept = this.deptOptions.find(d => d.id === deptId)
      return dept ? dept.name : '未知'
    },
    getList() {
      this.listLoading = true
      request.post('/employee/page', this.listQuery).then(res => {
        this.list = res.data.records
        this.total = res.data.total
        this.listLoading = false
      })
    },
    handleFilter() {
      this.listQuery.current = 1
      this.getList()
    },
    handleDateRangeChange(val) {
      if (val && val.length === 2) {
        this.listQuery.startDate = val[0]
        this.listQuery.endDate = val[1]
      } else {
        this.listQuery.startDate = undefined
        this.listQuery.endDate = undefined
      }
      this.handleFilter()
    },
    handleSizeChange(val) {
      this.listQuery.size = val
      this.getList()
    },
    handleCurrentChange(val) {
      this.listQuery.current = val
      this.getList()
    },
    handleSelectionChange(val) {
      this.multipleSelection = val
    },
    resetTemp() {
      this.temp = { id: undefined, name: '', gender: 1, age: 25, deptId: undefined, position: '', phone: '', joinDate: '' }
    },
    handleCreate() {
      this.resetTemp()
      this.dialogStatus = 'create'
      this.dialogFormVisible = true
      this.$nextTick(() => { this.$refs['dataForm'].clearValidate() })
    },
    createData() {
      this.$refs['dataForm'].validate((valid) => {
        if (valid) {
          request.post('/employee/save', this.temp).then(() => {
            this.dialogFormVisible = false
            this.$notify({ title: '成功', message: '创建成功', type: 'success', duration: 2000 })
            this.getList()
          })
        }
      })
    },
    handleUpdate(row) {
      this.temp = Object.assign({}, row)
      this.dialogStatus = 'update'
      this.dialogFormVisible = true
      this.$nextTick(() => { this.$refs['dataForm'].clearValidate() })
    },
    updateData() {
      this.$refs['dataForm'].validate((valid) => {
        if (valid) {
          request.post('/employee/save', this.temp).then(() => {
            this.dialogFormVisible = false
            this.$notify({ title: '成功', message: '更新成功', type: 'success', duration: 2000 })
            this.getList()
          })
        }
      })
    },
    handleDelete(row) {
      this.$confirm('确认删除该记录吗?', '提示', { type: 'warning' }).then(() => {
        request.delete(`/employee/${row.id}`).then(() => {
          this.$notify({ title: '成功', message: '删除成功', type: 'success', duration: 2000 })
          this.getList()
        })
      })
    },
    handleBatchDelete() {
      const ids = this.multipleSelection.map(item => item.id)
      this.$confirm('确认批量删除选中的记录吗?', '提示', { type: 'warning' }).then(() => {
        request.post('/employee/delete/batch', { ids }).then(() => {
          this.$notify({ title: '成功', message: '批量删除成功', type: 'success', duration: 2000 })
          this.getList()
        })
      })
    },
    handleExport() {
      axios({
        url: (import.meta.env.VITE_APP_BASE_API || '/api') + '/employee/export',
        method: 'GET',
        responseType: 'blob',
        headers: { 'Authorization': 'Bearer ' + localStorage.getItem('token') }
      }).then((response) => {
         const url = window.URL.createObjectURL(new Blob([response.data]));
         const link = document.createElement('a');
         link.href = url;
         link.setAttribute('download', '人员信息.xlsx');
         document.body.appendChild(link);
         link.click();
         link.remove();
      })
    },
    handleImportClick() {
      this.importDialogVisible = true;
    },
    handleImportSuccess(res, file) {
      if (res.code === 200) {
        this.$notify({ title: '成功', message: '导入成功', type: 'success', duration: 2000 });
        this.importDialogVisible = false;
        this.getList();
      } else {
        this.$notify({ title: '失败', message: res.msg || '导入失败', type: 'error', duration: 4000 });
      }
    },
    handleImportError(err, file) {
      this.$notify({ title: '失败', message: '网络错误或文件无法解析', type: 'error', duration: 4000 });
    },
    downloadTemplate() {
      axios({
        url: (import.meta.env.VITE_APP_BASE_API || '/api') + '/employee/template',
        method: 'GET',
        responseType: 'blob',
        headers: { 'Authorization': 'Bearer ' + localStorage.getItem('token') }
      }).then((response) => {
         const url = window.URL.createObjectURL(new Blob([response.data]));
         const link = document.createElement('a');
         link.href = url;
         link.setAttribute('download', '人员导入模板.xlsx');
         document.body.appendChild(link);
         link.click();
         link.remove();
      })
    }
  }
}
</script>

<style scoped>
.app-container { padding: 20px; background-color: #fff; border-radius: 8px; box-shadow: 0 2px 12px 0 rgba(0,0,0,0.05); }
.filter-container { padding-bottom: 10px; }
.filter-item { display: inline-block; vertical-align: middle; margin-bottom: 10px; }
</style>
